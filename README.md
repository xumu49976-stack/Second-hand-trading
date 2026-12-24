# 二手交易互助平台

一个用 Java 从零迭代的二手商品交易项目：从控制台商品管理起步，逐步接入 MySQL 持久化、用户注册登录、商品发布、详情、分页、模糊搜索和基础权限校验。

**当前版本：V0.3（质量收口阶段；另含内存会话）**

> 这是一个学习型项目，代码以清晰分层为主：`Main` 负责组织流程，`Manager` 放业务规则和异常处理，`Dao` 只负责 JDBC 数据访问。

## 当前版本：V0.3

| 功能        | 说明                                                                                                                                                   |
| --------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| 用户注册 / 登录 | 用户名数据库唯一（`UNIQUE`）；注册先预检再入库，并用 `SQLIntegrityConstraintViolationException` 兜底；密码使用 BCrypt 哈希，不保存明文；登录失败统一抛 `LoginFailedException`                     |
| 发布商品      | 商品带 `owner_id` 外键关联发布者；`ProductManager.publish(ownerId, product)` 校验发布者并设置归属后入库                                                                         |
| 商品详情      | 通过 `ProductDetail` 返回商品和卖家昵称，`ProductDao.getDetail` 使用关联查询读取 `users.nickname`                                                                        |
| 列表分页 + 总数 | `ProductManager.findPage(offset, size)` 与 `countAll()`，列表按商品 id 排序，一次 join 带出卖家昵称                                                                    |
| 模糊搜索      | `findByName` 使用参数化 `LIKE`，对 `%`、`_`、`\` 转义，并以 `ESCAPE '\\'` 显式声明转义符                                                                                  |
| 修改权限      | 只能修改自己发布的商品库存；商品不存在抛 `ProductNotFoundException`，越权抛 `NoPermissionException`                                                                          |
| 删除权限      | Manager 先检查商品是否存在和归属，DAO 的 `deleteById(id, ownerId)` 再带 `owner_id` 条件校验归属，只能删除自己的商品                                                                  |
| 会话        | `MemorySessionStore` 保存 `sessionId → UserSession(userId, expiresAt)`；`sessionId` 用 `UUID.randomUUID()` 生成，默认 30 分钟 TTL，支持注入时间源 `LongSupplier` 做确定性测试 |

异常约定：DAO 抛出受检的 `SQLException`；Manager 捕获后包装为 `DatabaseException`（保留 `cause` 原始堆栈）；可预期的业务失败使用业务异常，例如 `UsernameAlreadyExistsException`、`LoginFailedException`、`NoPermissionException`、`ProductNotFoundException`、`InvalidPriceException`。

## V0.3 验收清单

> 建议在 `second_hand` 已按 01→02→03 初始化、且已准备测试用户和商品的前提下逐条验证；数据库结果可在 DBeaver 中用 SQL 核对。

| # | 功能 | 对应类 / 方法 | 怎么验证 |
| --- | --- | --- | --- |
| 1 | 用户注册 / 登录 | `UserManager.register(username, plainPassword, nickname)`、`UserManager.login(username, plainPassword)`；`UserDao.register` / `existsByUsername` / `findByUsername`；`BCryptPasswordEncoder` | 用新用户名注册 → 返回 `true`；查 `SELECT username, password_hash FROM users`，`password_hash` 应是 `$2` 开头的 BCrypt 串且不等于明文；用同一用户名再注册 → `UsernameAlreadyExistsException`；正确密码登录 → 返回 `User`；错误密码或不存在用户登录 → `LoginFailedException`（消息为“用户名或密码错误”）。 |
| 2 | 发布商品（归属） | `ProductManager.publish(Long ownerId, Product p)` → `ProductDao.insert(Product)`；三参 `Product(name, price, stock)` 创建 owner 为 `null` 的草稿 | 用已登录用户 id（确保 `users` 表存在该 id，例如 1）调用 `publish(1L, new Product("紫薯", new BigDecimal("9.1"), 78))` → 返回 `true` 且 `p.getId() != 0`；查 `SELECT id, name, owner_id FROM product WHERE id = p.getId()`，`owner_id` 等于发布者 id。异常分支：草稿先 `setOwnerId(2L)` 再 `publish(1L, p)` → `NoPermissionException`；`ownerId` 为 `null` 或 `<= 0` → `IllegalArgumentException`；对已入库（`id != 0`）的商品再 publish → `IllegalArgumentException`。 |
| 3 | 商品详情（含卖家昵称） | `ProductManager.getDetail(long id)` → `ProductDao.getDetail(long id)` → `ProductDetail`（`getId` / `getName` / `getPrice` / `getStock` / `getOwnerNickname`） | 查一个有归属的商品：`ProductDetail d = productManager.getDetail(id)`，字段与 `product` 行一致，`d.getOwnerNickname()` 等于 `users.nickname`；查不存在的 id（如 `9999`）→ `ProductNotFoundException`。SQL 核对：`SELECT p.id, p.name, u.nickname FROM product p LEFT JOIN users u ON p.owner_id = u.id WHERE p.id = ?`。 |
| 4 | 列表分页 + 总数 | `ProductManager.findPage(int offset, int size)`、`ProductManager.countAll()` → `ProductDao.findPage` / `countAll`；列表元素为 `ProductDetail` | 调 `findPage(0, 2)` 与 `findPage(2, 2)`：元素按 `id` 升序、不重复，每页最多 2 条且带卖家昵称；`countAll()` 等于 `SELECT COUNT(*) FROM product`。边界：`offset < 0` 按 0 处理；`size <= 0` 或 `size > 100` 回退为 10。 |
| 5 | 模糊搜索（通配符转义） | `ProductManager.searchByName(String name)` → `ProductDao.findByName(String name)`（参数化 `LIKE` + 转义 `\`、`%`、`_` + 显式 `ESCAPE`）；`ProductManager.exists(String name)` | `searchByName("米")` / `searchByName("米雪")` 返回名称包含关键字的商品；在测试数据里搜 `"%"`、`"_"`：应只匹配名称里真的含有这些字符的行，不能返回全表；名称含反斜杠时也不会报错。结果应为 `List<Product>`，无匹配返回空列表。 |
| 6 | 修改库存权限 | `ProductManager.updateStock(long id, int stock, long ownerId)` → `ProductDao.updateStock(long id, int stock)` | 用 owner 的 `id` 和 `ownerId` 调 `updateStock(id, 新的非负库存, ownerId)` → 返回 `true`，数据库该行 `stock` 已变；换成别人的 `ownerId` → `NoPermissionException` 且库存不变；`stock < 0` → `IllegalArgumentException`；商品不存在（如 `id = 9999`）→ `ProductNotFoundException`。 |
| 7 | 删除权限 | `ProductManager.deleteById(long id, long ownerId)`；`ProductDao.deleteById(long id, long ownerId)`（SQL 带 `id = ? AND owner_id = ?`） | 新建或选一个测试商品：用错误的 `ownerId` 调 `deleteById(id, 别人的id)` → `NoPermissionException`，数据库里该行仍在；用正确 `ownerId` → 返回 `true` 且该行消失；删除不存在的 id → `ProductNotFoundException`。验证结束把测试数据清理掉，保证商品总数回到验证前。 |

**7 项之外 · 内存会话**：`MemorySessionStore.createSession(long userId)`、`findUserId(String sessionId)`、`invalidate(String sessionId)`、`invalidateAll(long userId)`；`UserSession` 保存 `userId` 与 `expiresAtMillis`。验证：`mvn test` 中的 `MemorySessionStoreTest` 与 `UserSessionTest` 覆盖创建、查询、登出、批量失效、默认 30 分钟 TTL，以及用注入的 `LongSupplier` 假时钟推进到过期时刻（`>=` 即失效）。手动验证：`createSession` 后 `findUserId(id)` 返回 userId，`invalidate(id)` 后返回 `null`。

## 技术栈

| 层         | 技术                                                                                   |
| --------- | ------------------------------------------------------------------------------------ |
| 语言 / 语言版本 | JDK 17                                                                               |
| 构建        | Maven（验证环境使用 3.10.0）                                                                 |
| 数据库       | MySQL 8.0、InnoDB、utf8mb4                                                             |
| 数据访问      | JDBC、`mysql-connector-j 9.7.0`；`DbUtil` 读取配置并获取连接                                    |
| 安全        | `spring-security-crypto 7.0.2` 的 `BCryptPasswordEncoder`（依赖 `commons-logging 1.3.6`） |
| 测试        | JUnit 5（`junit-jupiter 5.14.5`）、`maven-surefire-plugin 3.7.0`                        |
| 金额        | `BigDecimal`（数据库对应 `DECIMAL(10,2)`）                                                  |

## 目录结构

主包是 `com.campus.trade`（异常类和实验类分别在 `exception/`、`lab/` 子包），按职责分组如下：

```text
Second-hand trading/
├── pom.xml
├── README.md
├── docs/
│   ├── sql/
│   │   ├── 01_建库建表.sql          # 建库、product 表、初始商品
│   │   ├── 02_建用户表.sql          # users 表
│   │   └── 03_商品归属.sql          # product.owner_id 外键
│   ├── 每日任务.md
│   ├── 进度记录.md
│   ├── 学习路线-初步版.md
│   └── 学习任务大纲.md
└── src/
    ├── main/
    │   ├── java/com/campus/trade/
    │   │   ├── Main.java              # 控制台演示入口
    │   │   ├── Product.java           # 商品实体
    │   │   ├── User.java              # 用户实体
    │   │   ├── ProductDetail.java     # 商品详情展示对象（含卖家昵称）
    │   │   ├── UserSession.java       # 会话数据：userId + expiresAtMillis
    │   │   ├── ProductManager.java    # 商品业务层（发布、查询、分页、权限）
    │   │   ├── UserManager.java       # 用户业务层（注册、登录、BCrypt）
    │   │   ├── ProductDao.java        # 商品 JDBC 数据访问
    │   │   ├── UserDao.java           # 用户 JDBC 数据访问
    │   │   ├── DbUtil.java            # 读取 jdbc.properties、获取 Connection
    │   │   ├── MemorySessionStore.java# 内存会话存储
    │   │   ├── exception/             # 业务异常类
    │   │   └── lab/PasswordLab.java   # BCrypt 与 SHA-256 对比实验（教学用，不参与主流程）
    │   └── resources/
    │       └── jdbc.properties        # 本机数据库配置（已在 .gitignore 中，需自行创建）
    └── test/java/com/campus/trade/
        ├── ProductTest.java
        ├── UserSessionTest.java
        └── MemorySessionStoreTest.java
```

## 快速开始

### 1. 准备环境

- JDK 17
- Maven 3.x
- MySQL 8.0（服务运行中，默认端口 3306）
- IntelliJ IDEA（可选，直接运行 `Main` 最方便）
- DBeaver 或其他 MySQL 客户端（执行 SQL 脚本）

### 2. 初始化数据库

⚠️ **注意：`docs/sql/01_建库建表.sql` 中包含 `TRUNCATE TABLE product`，会清空现有 `product` 表并重置自增 id。只在全新空库或首次初始化时执行；已有数据的库不要直接运行它。**  
如果需要验证“脚本能否重建数据库”，请新建临时库（如 `second_hand_rebuild_test`），把脚本里的库名改成临时库名后按顺序执行，验证完删除临时库。

初始化顺序：

1. 执行 `docs/sql/01_建库建表.sql`：创建 `second_hand` 数据库和 `product` 表，并插入 3 条示例商品。
2. 在 MySQL 客户端中先选中 `second_hand` 数据库，再执行 `docs/sql/02_建用户表.sql`：创建 `users` 表（`username` 有唯一约束，保存的是 BCrypt 哈希而不是明文密码）。注意该脚本没有 `USE` 语句，需先选中 `second_hand`。
3. 执行 `docs/sql/03_商品归属.sql`：给 `product` 添加 `owner_id` 列和外键 `fk_product_owner → users(id)`（`ON DELETE CASCADE`）。该 `ALTER` 重复执行会报 `Duplicate column name`，属正常，不要重复执行。

> 说明：`docs/sql/` 的三个脚本只维护 `product`、`users` 和 `product.owner_id`。当前本机库里还留有早期手工建的 `category` 表和 `product.category_id` 外键（V0.3 代码不读取它，脚本也不会重建它）；全新库按 01→02→03 跑出来即可运行 V0.3。

DBeaver 中可以在 SQL 编辑器里逐个打开脚本执行；修改数据的 `ALTER` 后记得刷新数据库对象树。  
也可以用 MySQL 命令行（在项目根目录）：

```bash
mysql -u root -p --default-character-set=utf8mb4 < "docs/sql/01_建库建表.sql"
mysql -u root -p --default-character-set=utf8mb4 second_hand < "docs/sql/02_建用户表.sql"
mysql -u root -p --default-character-set=utf8mb4 second_hand < "docs/sql/03_商品归属.sql"
```

上面的 `<` 重定向是 bash 写法（Git Bash / WSL 可以用）；Windows 的 PowerShell 不支持 `<`，请在 cmd 里跑或用 MySQL 客户端/GUI 执行。

### 3. 配置数据库连接

在 `src/main/resources/` 下新建 `jdbc.properties`（`DbUtil` 通过类加载器从 classpath 读取它）：

```properties
jdbc.url=jdbc:mysql://localhost:3306/second_hand?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=你的MySQL密码
```

说明：

- `jdbc.properties` 已在 `.gitignore` 中，**不要提交真实密码**；
- 密码请替换成你本机的 MySQL 密码；
- MySQL 8 如果报 `Public Key Retrieval is not allowed`，确认 URL 中带有 `allowPublicKeyRetrieval=true`；
- `DbUtil` 会在读取配置失败时抛出 `RuntimeException` / `ExceptionInInitializerError`，优先检查文件位置和键名。

### 4. 在 IDEA 中运行

1. 用 IDEA 打开项目根目录，按 Maven 项目导入（会自动读取 `pom.xml`）；
2. 确认 Project SDK 为 JDK 17，并等待 Maven 下载完依赖；
3. 打开 `src/main/java/com/campus/trade/Main.java`，运行 `main()` 方法。

> `Main` 是开发期的控制台演示脚本，不是完整的命令行菜单：它演示 V0.3 全流程——注册用户 `灭霸` / `787878`（昵称 `扎啤`）、同名注册被拒、登录（密码对 / 错 / 不存在）、发布商品 `紫薯`、详情、分页、总数、模糊搜索、改库存（成功 / 越权 / 负库存 / 不存在）、删商品（越权 / 成功）。注意：第一次运行会把测试用户 `灭霸` 注册进 `users` 表（重复运行会打印“用户名已被占用”，属正常），跑完只删除自己发布的商品、**不会删除测试用户**；`Main` 用了 `Product(name, price, stock)` 三参构造创建 `ownerId=null` 的草稿，发布时才设置归属。只想验证核心逻辑时，`mvn test` 的单元测试不依赖数据库。

### 5. 用 Maven 构建和测试

```bash
# 编译并运行单元测试
mvn clean test

# 打包（生成 target/second-hand-trading-1.0-SNAPSHOT.jar）
mvn clean package
```

当前单元测试共 12 个用例，覆盖：

- `ProductTest`：商品正常构造、负价格/负库存/空名称异常、`equals`/`hashCode`；
- `UserSessionTest`：默认 30 分钟 TTL、自定义 TTL、假时钟下的过期；
- `MemorySessionStoreTest`：创建/查询会话、`invalidate`、`invalidateAll` 及跨用户隔离。

`mvn test` 不需要连接数据库。  
如需从命令行直接运行 `Main`（首次会下载 `exec` 插件）：

```bash
mvn -q compile exec:java -Dexec.mainClass=com.campus.trade.Main
```

## 已知限制 / 待办

- **没有连接池**：每次 DAO 调用都通过 `DbUtil.getConnection()` 新建 MySQL 连接，用完由 `try-with-resources` 关闭；高并发或频繁访问时开销很大，后续引入连接池（如 HikariCP）。
- **`HashMap` 会话非线程安全**：`MemorySessionStore` 内部使用 `HashMap`，当前控制台单线程环境可用；上 Web / 多线程请求前需换 `ConcurrentHashMap` 或迁移到 Redis。会话只存在当前 JVM 内存，重启会丢失。
- **会话过期靠惰性删除**：只在 `findUserId(sessionId)` 被调用时才检查和移除过期会话；长期无人访问的过期条目会一直占用内存，后续需定时清理或使用 Redis 的 TTL。
- **登录有时序差异**：`UserManager.login` 在“用户不存在”时直接失败，在“用户存在但密码错误”时还要执行 BCrypt `matches`，两条路径耗时不同，理论上可被用于枚举用户名。对外错误文案已经统一为“用户名或密码错误”，后续可做等时处理。
- **`LIKE` 前导 `%` 全表扫描**：`findByName` 是双侧模糊匹配（`%keyword%`），无法使用普通 B-Tree 索引，数据量大时性能差；后续可考虑全文索引或搜索引擎。
- 目前还是控制台程序，没有 Web / HTTP 接口和前端；`Main` 是演示脚本而非通用命令行工具。
- `product.owner_id` 当前采用 `ON DELETE CASCADE`；将来引入订单表后需要重新评估删除策略（交易记录不应被级联删除）。

## 版本与后续计划

| 版本   | 状态                | 内容                                                 |
| ---- | ----------------- | -------------------------------------------------- |
| V0.1 | 已完成               | 控制台商品管理程序：封装、校验、ArrayList 增删查                      |
| V0.2 | 数据层已完成（接口层推迟到 P4） | Maven 工程化，商品持久化到 MySQL；接口层按计划在 P4 用 Spring Boot 补齐 |
| V0.3 | 功能 7/7 完成，质量收口中   | 用户注册登录、商品归属与发布、详情、分页、模糊搜索、修改/删除权限、内存会话             |

接下来三周（12/21–1/10）：

- **第 17 周（本周）· 质量周**：JUnit 5 单元测试、README 更新、V0.3 收口验收；
- **第 18 周（12/28–1/3）· 无框架 HTTP + JSON**：用 JDK 自带 `HttpServer` 做最小「商品列表」接口，手写 JSON；
- **第 19 周（1/4–1/10）· V0.3 → P4 桥梁**：把列表、详情、登录接口串起来，复盘并做 P4 预热。

之后：

- **P4（2027-01-11 起）**：Spring Boot + MyBatis-Plus + REST，补齐 V0.2 的接口层；
- **P5（2027-02-22 起）**：V1.0，订单流程、管理员、Redis（按需）、测试与部署等。

## 文档

- [学习路线-初步版](docs/学习路线-初步版.md)：长期路线与验收标准
- [学习任务大纲](docs/学习任务大纲.md)：可执行任务与阶段计划
- [每日任务](docs/每日任务.md)：每天只改这一个文件
- [进度记录](docs/进度记录.md)：实际完成情况与复盘
- [Maven 笔记](docs/Maven笔记.md)：依赖、生命周期与 pom 模板

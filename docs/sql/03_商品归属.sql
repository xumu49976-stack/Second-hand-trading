-- ============================================================
-- 商品归属：给 product 加 owner_id（第 14 周 · 周五）
-- 依赖：先执行 02_建用户表.sql（users 表必须先存在）
-- 幂等：重复执行会报 "Duplicate column name 'owner_id'"，属预期，可忽略
-- 目的：让"发布商品"知道是谁发的，"我的商品"能按人查
-- ============================================================

USE second_hand;

ALTER TABLE product
    ADD COLUMN owner_id BIGINT UNSIGNED DEFAULT NULL COMMENT '发布者（users.id）；NULL 表示无主',
    ADD CONSTRAINT fk_product_owner FOREIGN KEY (owner_id) REFERENCES users (id)
        ON DELETE CASCADE;

-- 验证
SHOW CREATE TABLE product;                              -- 应该能看到 fk_product_owner ... ON DELETE CASCADE
SELECT id, name, owner_id FROM product;                  -- 老数据的 owner_id 是 NULL
SELECT * FROM product WHERE owner_id = 1;                -- 王林发布的商品

-- ============================================================
-- 为什么是 ON DELETE CASCADE —— 写下前提，免得以后忘
-- ------------------------------------------------------------
-- 前提假设：**商品只属于用户，没有被任何别的表引用。**
--   在当前项目里这个假设成立：还没有 order / 收藏 / 评论 表引用 product。
--
-- 但一旦有了 order 表（V1.0），这个决定必须重新审视：
--
--   1) 如果每一层都照今天这样选 CASCADE：
--      users → product → order → payment
--      删掉一个用户，会连锁删掉他的商品、订单、支付记录。
--      业务上是数据灾难，审计上是"交易记录不可删除"的硬红线。
--
--   2) 如果 order 对 product 用 RESTRICT：
--      删用户 → 级联删商品 → 被订单挡住 → 删用户反而报 1451。
--      你以为选了"能删"，实际还是删不掉——CASCADE 也会失败。
--
--   3) 成熟系统通常选软删除：
--      users 加 status / deleted_at，注销只打标记，商品同步下架，
--      数据永久保留、界面看不见。"删除"和"数据保留"从此分开。
--
-- 判断原则（记住这一句就够）：
--   外键的删除策略，取决于"这张表的数据有没有独立的留存价值"。
--     商品在被交易**之前**只属于用户      → CASCADE 说得通
--     商品在被交易**之后**是交易记录的一部分 → 不能再删
-- ============================================================

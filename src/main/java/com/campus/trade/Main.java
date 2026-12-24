package com.campus.trade;

import com.campus.trade.exception.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 程序入口（对应路线 V0.1 · 验收）
 *
 * ── 验收标准 ─────────────────────────────────────────────
 * 1. 创建至少两个不同的商品对象
 * 2. 展示它们的信息
 * 3. 测试正常修改库存
 * 4. 测试非法输入（价格为负、库存为负）
 *
 * 暂时不做数据库、不做网页、不写菜单。
 *
 * ── 提醒 ────────────────────────────────────────────────
 * 第 4 条容易被糊弄过去：如果你在构造方法里"拦住"了非法价格，
 * 那 main 里那句 new Product("坏商品", -5, 1) 会直接抛异常、程序中断。
 * 这正是你要观察的现象——但要想清楚：这算"处理好"了，还是算"崩了"？
 * 两种答案都可能有道理，取决于你想让程序在这种情况下怎么表现。
 * 先做出来，再想这个。
 */
public class Main {
    public static void main(String[] args) {
        /*
         V0.3 全流程实跑一遍并记录：
  - 注册新用户 → 同名注册被拒 → 登录（密码对 / 错 / 用户不存在）→ 发布商品 → 详情（含卖家昵称）→ 分页两页 + 总数 → 搜索（模糊 + `%` 转义）→ 改库存（有权 / 无权 / 负库存 / 不存在）→ 删商品（有权 / 无权）
  - 跑完 `exit 0`，库回到跑之前的状态
         */

        UserManager userManager = new UserManager(new UserDao());
        ProductManager productManager = new ProductManager(new ProductDao());

        // 1、注册新用户
        try{
            if(userManager.register("灭霸", "787878", "扎啤")) {
                System.out.println("用户注册成功！");
            }
        } catch (UsernameAlreadyExistsException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //2、同名注册被拒
        try{
            if(userManager.register("灭霸", "123456", "扎啤吧")) {
                System.out.println("用户注册成功！");
            }
        } catch (UsernameAlreadyExistsException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //3、登录（密码对 / 错 / 用户不存在）
        try{
            User user = userManager.login("灭霸", "787878");
            if(user != null){
                System.out.println("登录成功！");
            }
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }
        try{
            User user = userManager.login("灭霸", "密码不知道");
            if(user != null){
                System.out.println("登录成功！");
            }
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }
        try{
            User user = userManager.login("用户不存在", "787878");
            if(user != null){
                System.out.println("登录成功！");
            }
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //4、发布商品
        Product p = new Product( "紫薯", new BigDecimal ("9.1"), 78);
        try{
            User user = userManager.login("灭霸", "787878");
            if(productManager.publish(user.getId(), p)) {
                System.out.println("商品发布成功！");
            }
            System.out.println("发布后 p.id = " + p.getId());
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        } catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        } catch (NoPermissionException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //5、详情（含卖家昵称）
        System.out.println("商品详情：");
        try{
            System.out.println( productManager.getDetail(p.getId()) );
        } catch (ProductNotFoundException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //6、分页两页
        try {
            // 查第一页
            System.out.println("--- 第一页 ---");
            List<ProductDetail> productList_1 = productManager.findPage(0, 3);
            System.out.println(productList_1);
        } catch (DatabaseException e) {
            System.out.println("分页查询发生异常: " + e.getMessage() + " | 原因：" + e.getCause());
        }
        try{
            // 查第二页
            System.out.println("--- 第二页 ---");
            List<ProductDetail> productList_2 = productManager.findPage(3, 3);
            System.out.println(productList_2);
        } catch (DatabaseException e) {
            System.out.println("分页查询发生异常: " + e.getMessage() + " | 原因：" + e.getCause());
        }

        //7、查商品总数
        try{
            long count = productManager.countAll();
            System.out.println("商品总数：" + count);
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //8、搜索（模糊 + `%` 转义）
        try{
            List<Product> productList = productManager.searchByName("薯");
            System.out.println("模糊搜索结果：");
            System.out.println(productList);
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //9、改库存（有权 / 无权 / 负库存 / 不存在）
        try{
            User user = userManager.login("灭霸", "787878");
            if(productManager.updateStock(p.getId(), 999, user.getId()) ){
                System.out.println("库存更新成功！");
            }
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        } catch (ProductNotFoundException e){
            System.out.println(e.getMessage());
        } catch (NoPermissionException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }
        //无权
        try{
            if(productManager.updateStock(p.getId(), 999, 111)) {
                System.out.println("库存更新成功！");
            }
        } catch (ProductNotFoundException e){
            System.out.println(e.getMessage());
        } catch (NoPermissionException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }
        //负库存
        try{
            User user = userManager.login("灭霸", "787878");
            if(productManager.updateStock(p.getId(), -999, user.getId())) {
                System.out.println("库存更新成功！");
            }
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        } catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        } catch (ProductNotFoundException e){
            System.out.println(e.getMessage());
        } catch (NoPermissionException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }
        //不存在
        try{
            User user = userManager.login("灭霸", "787878");
            if(productManager.updateStock(111, 999, user.getId())) {
                System.out.println("库存更新成功！");
            }
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        } catch (ProductNotFoundException e){
            System.out.println(e.getMessage());
        } catch (NoPermissionException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }


        //10、删商品（有权 / 无权）
        try{
            if(productManager.deleteById(p.getId(), 1111)) {
                System.out.println("删除成功！");
            }
        } catch (ProductNotFoundException e){
            System.out.println(e.getMessage());
        } catch (NoPermissionException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }
        try{
            User user = userManager.login("灭霸", "787878");
            if(productManager.deleteById(p.getId(), user.getId())) {
                System.out.println("删除成功！");
            }
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        } catch (ProductNotFoundException e){
            System.out.println(e.getMessage());
        } catch (NoPermissionException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }


    }
}

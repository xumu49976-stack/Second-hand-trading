package com.campus.trade;

import com.campus.trade.exception.DatabaseException;
import com.campus.trade.exception.LoginFailedException;

import java.math.BigDecimal;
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

        ProductDao productDao = new ProductDao();
        ProductManager productManager = new ProductManager(productDao);

        List<Product> productList = new ArrayList<>();

        //查库展示
        try {
            productList = productManager.findAll();
            System.out.println(productList);
        } catch (DatabaseException e) {
            System.out.println(e.getMessage());
        }

        //查询
        try {
            List<Product> products = productManager.searchByName("米雪");
            System.out.println(products);
        }catch (DatabaseException e){
            System.out.println(e.getMessage());
        }

        //增加
        long keyid = 0;
        try {
            Product product = new Product("鸡腿", new BigDecimal("5.00"), 66);
            if( productManager.addProduct(product) ){
                System.out.println("商品增加成功！");
                keyid = product.getId();
            } else {
                System.out.println("商品增加失败！！");
            }
        }catch (DatabaseException e){
            System.out.println(e.getMessage());
        }

        //修改库存
        try {
            if( productManager.updateStock(keyid, 666) ){
                System.out.println("商品库存修改成功！");
            } else {
                System.out.println("商品库存修改失败！！");
            }
        }catch (DatabaseException e){
            System.out.println(e.getMessage());
        }

        //删除
        try {
            if( productManager.deleteById(keyid) ){
                System.out.println("商品删除成功！");
            } else {
                System.out.println("商品删除失败！！");
            }
        }catch (DatabaseException e){
            System.out.println(e.getMessage());
        }

        //查库展示
        try {
            productList = productManager.findAll();
            System.out.println(productList);
        } catch (DatabaseException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("-----------------------------------------------------");

        UserDao userDao = new UserDao();
        UserManager userManager = new UserManager(userDao);



        LoginSession loginSession = new LoginSession();
        try{
            User user = userManager.login("王林", "123");
            loginSession.login(user.getId());
            System.out.println("登录成功");
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        }


        try{
            User user = userManager.login("王林", "123456");
            loginSession.login(user.getId());
            System.out.println("登录成功");
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        }

        try{
            User user = userManager.login("许木", "123");
            loginSession.login(user.getId());
            System.out.println("登录成功");
        } catch (LoginFailedException e){
            System.out.println(e.getMessage());
        }


        System.out.println("当前登录状态: " + loginSession.isLoggedIn());


 

        //演示代码
        MemorySessionStore memorySessionStore = new MemorySessionStore();
        String sessionId_1 = memorySessionStore.createSession(1);
        System.out.println(memorySessionStore.findUserId(sessionId_1));
        System.out.println(memorySessionStore.findUserId("aaa"));
        memorySessionStore.invalidate(sessionId_1);
        System.out.println(memorySessionStore.findUserId(sessionId_1));

        //同一用户连开两个会话，invalidateAll(1) 之后两个都查不到
        String sessionId_21 = memorySessionStore.createSession(2);
        String sessionId_22 = memorySessionStore.createSession(2);
        System.out.println(memorySessionStore.findUserId(sessionId_21));
        System.out.println(memorySessionStore.findUserId(sessionId_22));
        memorySessionStore.invalidateAll(2);
        System.out.println(memorySessionStore.findUserId(sessionId_21));
        System.out.println(memorySessionStore.findUserId(sessionId_22));
    }
}

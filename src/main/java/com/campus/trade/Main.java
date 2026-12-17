package com.campus.trade;

import com.campus.trade.exception.DatabaseException;
import com.campus.trade.exception.LoginFailedException;
import com.campus.trade.exception.NoPermissionException;
import com.campus.trade.exception.ProductNotFoundException;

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

        ProductDao productDao = new ProductDao();
        ProductManager productManager = new ProductManager(productDao);

        List<Product> productList = new ArrayList<>();

        //查库展示
        try {
            productList = productManager.findAll();
            System.out.println(productList);
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //查询
        try {
            List<Product> products = productManager.searchByName("米雪");
            System.out.println(products);
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //增加
        long keyid = 0;
        try {
            Product product = new Product("鸡腿", new BigDecimal("5.00"), 66, 1L);
            if (productManager.addProduct(product)) {
                System.out.println("商品增加成功！");
                keyid = product.getId();
            } else {
                System.out.println("商品增加失败！！");
            }
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        // 修改
        try {
            if (productManager.updateStock(keyid, 88, 1)) {   // ownerId 与插入时一致
                System.out.println("商品库存修改成功！");
            } else {
                System.out.println("商品库存修改失败！！");
            }
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        } catch (NoPermissionException e) {
            System.out.println(e.getMessage());
        }

        //删除
        try {
            if (productManager.deleteById(keyid, 100)) {
                System.out.println("商品删除成功！");
            } else {
                System.out.println("商品删除失败！！");
            }
        } catch (NoPermissionException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }
        //删掉前文垃圾商品
        productManager.deleteById(keyid, 1);

        //查库展示
        try {
            productList = productManager.findAll();
            System.out.println(productList);
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        System.out.println("-----------------------------------------------------");

        UserDao userDao = new UserDao();
        UserManager userManager = new UserManager(userDao);


        //登录演示
        try {
            User user1 = userManager.login("王林", "123");
            if (user1 != null) {
                System.out.println("登录成功!");
            }
        } catch (DatabaseException e) {
            System.out.println(e.getMessage());
        } catch (LoginFailedException e) {
            System.out.println(e.getMessage());
        }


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


        //演示更新库存为负
        try {
            if (productManager.updateStock(26, -666, 1)) {
                System.out.println("商品库存修改成功！");
            } else {
                System.out.println("商品并发冲突或已被删除，更新失败！");
            }
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        } catch (ProductNotFoundException e) {
            System.out.println(e.getMessage());
        } catch (NoPermissionException e) {
            System.out.println(e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        //演示商品不存在时更新库存
        try {
            if (productManager.updateStock(100, 666, 1)) {
                System.out.println("商品库存修改成功！");
            } else {
                System.out.println("商品并发冲突或已被删除，更新失败！");
            }
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        } catch (ProductNotFoundException e) {
            System.out.println(e.getMessage());
        } catch (NoPermissionException e) {
            System.out.println(e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        //演示查找商品详情
        try {
            System.out.println(productManager.findById(1));
            System.out.println(productManager.findById(9999));
        } catch (DatabaseException e) {
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        } catch (ProductNotFoundException e) {
            System.out.println(e.getMessage());
        }

        //演示分页查询及总数
        try {
            // 查第一页
            System.out.println("--- 第一页 ---");
            List<ProductDetail> productList_1 = productManager.findPage(0, 2);
            System.out.println(productList_1);
        } catch (DatabaseException e) {
            System.out.println("分页查询发生异常: " + e.getMessage() + " | 原因：" + e.getCause());
        }
        try{
            // 查第二页
            System.out.println("--- 第二页 ---");
            List<ProductDetail> productList_2 = productManager.findPage(2, 2);
            System.out.println(productList_2);
        } catch (DatabaseException e) {
            System.out.println("分页查询发生异常: " + e.getMessage() + " | 原因：" + e.getCause());
        }
        //查询总数
        try{
            long count = productManager.countAll();
            System.out.println("商品总数：" + count);
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }

        //演示查询商品详细信息（包括卖家）
        try{
            ProductDetail productDetail_1 = productManager.getDetail(26);
            System.out.println("商品细节：");
            System.out.println(productDetail_1);
        } catch (ProductNotFoundException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }
        try{
            ProductDetail productDetail_1 = productManager.getDetail(999);
            System.out.println("商品细节：");
            System.out.println(productDetail_1);
        } catch (ProductNotFoundException e){
            System.out.println(e.getMessage());
        } catch (DatabaseException e){
            System.out.println(e.getMessage() + " | 原因：" + e.getCause());
        }


    }
}

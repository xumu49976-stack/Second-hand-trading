package com.campus.trade;

import com.campus.trade.exception.DatabaseException;
import com.campus.trade.exception.NoPermissionException;
import com.campus.trade.exception.ProductNotFoundException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * 商品管理器（对应路线 V0.1 · 任务 2）
 *
 * ── 你要写的 ─────────────────────────────────────────────
 * 把「新增、展示、查询、删除」从 main 里搬到这里，
 * 让 Main 只负责组织流程，ProductManager 负责管理商品。
 *
 * ── 但这里有个路线里没写清的地方，得先定 ──────────────────
 * 「管理多个商品」必须先有个地方把它们存起来。ArrayList 要第 5–8 周才学。
 * 所以现在有两条路：
 *
 *   A. 先用数组顶着：Product[] + 一个 count 字段记录真实数量，
 *      学完集合之后把数组换成 ArrayList。你现在已经会数组了，这条路走得通。
 *
 *   B. 这一步先不存多个：ProductManager 只写「针对单个商品」的方法，
 *      等学完集合再补上「存多个商品」的能力。V0.1 的验收其实只要求
 *      在 main 里创建两个商品并展示，暂时不强制要管理器存一堆。
 *
 * 选 A 还是 B？告诉我理由，我们一起看哪个更适合你现在的水平。
 * 我不替你选，因为这两条路要练的东西不一样。
 */
public class ProductManager {

    // 1. 私有成员变量，不让外界直接碰
    private ProductDao productDao;

    // 2. 提供 public 构造器，让外部把 Dao 传进来
    public ProductManager(ProductDao productDao) {
        this.productDao = productDao;
    }


    //将商品添加入数据库
    public boolean addProduct(Product p) {
        try{
            return productDao.insert(p);
        }catch (SQLException e){
            throw new DatabaseException("添加商品时数据库异常，请稍后再试", e);
        }
    }
    //从数据库里拿到包含所有商品的List类
    public List<Product> findAll() {
        try{
            return productDao.findAll();
        }catch (SQLException e){
            throw new DatabaseException("数据库异常，请稍后再试", e);
        }
    }

    //根据ID更新库存
    public boolean updateStock(long id, int stock, long ownerId) {
        if(stock < 0){
            throw new IllegalArgumentException("库存不能为负：" + stock);
        }
        try{
            Product existing = productDao.findById(id);
            if (existing == null) {
                throw new ProductNotFoundException("此商品不存在！");
            }
            if (!Objects.equals(existing.getOwnerId(), ownerId)) {
                throw new NoPermissionException("无权修改不是自己的商品");
            }
        }catch (SQLException e){
            throw new DatabaseException("更新商品库存时数据库异常，请稍后再试", e);
        }
        try {
            return productDao.updateStock(id, stock);
        }catch (SQLException e){
            throw new DatabaseException("更新商品库存时数据库异常，请稍后再试", e);
        }
    }

    //根据ID删除商品（传发布之Id匹配权限）
    public boolean deleteById(long id, long ownerId) {
        try{
            Product existing = productDao.findById(id);
            if (existing == null) {
                throw new ProductNotFoundException("此商品不存在！");
            }
            if (!Objects.equals(existing.getOwnerId(), ownerId)) {
                throw new NoPermissionException("无权删除不是自己的商品");
            }
            return productDao.deleteById(id, ownerId);
        }catch (SQLException e){
            throw new DatabaseException("删除商品时数据库异常，请稍后再试", e);
        }
    }

    //按名称查看是否存在
    public boolean exists(String name) {
        try{
            return productDao.existsByName(name);
        }catch (SQLException e){
            throw new DatabaseException("数据库异常，请稍后再试", e);
        }
    }

    //通过名称返回 同名商品list
    public List<Product> searchByName(String name) {
        try{
            return productDao.findByName(name);
        }catch (SQLException e){
            throw new DatabaseException("数据库异常，请稍后再试", e);
        }
    }

    //发布商品
    public boolean publish(Long ownerId, Product p){
        if (ownerId == null || ownerId <= 0) {
            throw new IllegalArgumentException("发布者无效，不能发布商品");
        }
        if (p == null) {
            throw new IllegalArgumentException("商品不能为空");
        }
        if (p.getId() != 0) {
            throw new IllegalArgumentException("只能发布尚未入库的新商品");
        }

        Long owner = p.getOwnerId();
        if (owner != null && !owner.equals(ownerId)) {
            throw new NoPermissionException("不能以其他用户身份发布商品");
        }

        p.setOwnerId(ownerId);
        try{
            return productDao.insert(p);
        }catch (SQLException e){
            throw new DatabaseException("数据库异常，请稍后再试", e);
        }
    }

    //查找商品详情
    public Product findById(long id){
        try{
            Product product = productDao.findById(id);
            if(product == null){
                throw new ProductNotFoundException("此商品不存在！");
            }
            return product;
        } catch (SQLException e){
            throw new DatabaseException("数据库异常，请稍后再试", e);
        }
    }

    //查找商品详情（包括卖家）
    public ProductDetail getDetail(long id) {
        try{
            ProductDetail productDetail = productDao.getDetail(id);
            if(productDetail == null){
                throw new ProductNotFoundException("此商品不存在！");
            }
            return productDetail;
        } catch (SQLException e){
            throw new DatabaseException("数据库异常，请稍后再试", e);
        }
    }

    //根据偏移量(offset)和每页大小(size)进行分页查询
    public List<ProductDetail> findPage(int offset, int size) {
        try{
            List<ProductDetail> productList = productDao.findPage(offset, size);
            return productList;
        } catch (SQLException e){
            throw new DatabaseException("数据库异常，请稍后再试", e);
        }
    }

    //查商品总数
    public long countAll() {
        try{
            return productDao.countAll();
        } catch (SQLException e){
            throw new DatabaseException("数据库异常，请稍后再试", e);
        }
    }


}

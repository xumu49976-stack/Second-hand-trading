package com.campus.trade;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {
    DbUtil dbUtil = new DbUtil();

    //将数据库里所有商品封装到List里返回
    List<Product> findAll() throws SQLException {
        String sql = "select * from product";
        List<Product> productList = new ArrayList<>();

        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            try(ResultSet resultSet = preparedStatement.executeQuery()){
                while (resultSet.next()){
                    long id = resultSet.getLong("id");
                    String name = resultSet.getString("name");
                    BigDecimal price = resultSet.getBigDecimal("price");
                    int stock = resultSet.getInt("stock");
                    Long ownerId = resultSet.getObject("owner_id") != null ? resultSet.getLong("owner_id") : null;
                    Product product = new Product(id, name, price, stock, ownerId);
                    productList.add(product);
                }
            }
        }

        return productList;
    }

    //根据id返回数据库里对应商品对象
    Product findById(long productid) throws SQLException {
        String sql = "select * from product where id =?";
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            preparedStatement.setLong(1, productid);
            try(ResultSet resultSet = preparedStatement.executeQuery();)
            {
                if(resultSet.next()){
                    long id = resultSet.getLong("id");
                    String name = resultSet.getString("name");
                    BigDecimal price = resultSet.getBigDecimal("price");
                    int stock = resultSet.getInt("stock");
                    Long ownerId = resultSet.getObject("owner_id") != null ? resultSet.getLong("owner_id") : null;
                    Product product = new Product(id, name, price, stock, ownerId);
                    return product;
                }
            }
        }

        return null;
    }

    //根据商品名模糊匹配
    List<Product> findByName(String name) throws SQLException {
        List<Product> productList = new ArrayList<>();
        String sql = "select id, name, price, stock, owner_id from product where name like ? ESCAPE '\\\\' ";
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            // 先转义反斜杠，再转义 % 和 _（将用户输入的name里的\变成\\，%变成\%，_变成\_  保证不被MySql当作通配符）
            String escapedName = name
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");

            preparedStatement.setString(1,"%" + escapedName + "%");
            try(ResultSet resultSet = preparedStatement.executeQuery();)
            {
                Long ownerId = null;
                while (resultSet.next()){
                    ownerId = resultSet.getObject("owner_id") != null ? resultSet.getLong("owner_id") : null;
                    Product product = new Product(resultSet.getLong("id"), resultSet.getString("name"), resultSet.getBigDecimal("price"), resultSet.getInt("stock"), ownerId);
                    productList.add(product);
                }
            }
        }

        return productList;
    }

    //将传入的product插入到数据库里
    boolean insert(Product product) throws SQLException {
        String productNamename = product.getName();
        BigDecimal productPrice = product.getPrice();
        int productStock = product.getStock();
        int count = 0;
        Long ownerId = product.getOwnerId();
        if (ownerId == null) {
            throw new IllegalArgumentException("商品必须有归属（owner_id 不能为空）");
        }
        String sql = "insert into product (name, price, stock, owner_id) values (?, ?, ?, ?)";
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) )
        {
            preparedStatement.setString(1, productNamename);
            preparedStatement.setBigDecimal(2, productPrice);
            preparedStatement.setInt(3, productStock);
            preparedStatement.setLong(4, ownerId);
            count = preparedStatement.executeUpdate();
            try (ResultSet keys = preparedStatement.getGeneratedKeys()) {   // ← 它也是 ResultSet，要关
                if (keys.next()) {
                    product.setId(keys.getLong(1));          // ← 回填到传入的对象上
                }
            }
        }

        return count > 0;
    }

    //根据传入商品ID更新数据库商品库存
    boolean updateStock(long id, int stock) throws SQLException {
        String sql = "update product set stock = ? where id = ?";
        int count = 0;
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            preparedStatement.setLong(2, id);
            preparedStatement.setInt(1, stock);
            count = preparedStatement.executeUpdate();
        }

        return count > 0;
    }

    //查询商品否存在
    boolean existsByName(String name) throws SQLException {
        String sql = "select count(*) from product where name = ?";
        int count = 0;
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            preparedStatement.setString(1, name);
            try(ResultSet rs = preparedStatement.executeQuery();)
            {
                if(rs.next()){
                    count = rs.getInt(1);
                }
            }
        }

        return count > 0;
    }

    //根据发布者的ID删除数据库里对应id商品
    boolean deleteById(long id, long ownerId) throws SQLException {
        String sql = "delete from product where id = ? and owner_id = ?";
        int count = 0;
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            preparedStatement.setLong(1, id);
            preparedStatement.setLong(2, ownerId);
            count = preparedStatement.executeUpdate();
        }

        return count > 0;
    }

    //查找商品详情（包括卖家）
    ProductDetail getDetail(long id) throws SQLException{
        String sql = "select p.id, p.name, p.price, p.stock, u.nickname " +
                "from product p left join users u on p.owner_id = u.id " +
                "where p.id = ?";
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql))
        {
            preparedStatement.setLong(1, id);
            try(ResultSet resultSet = preparedStatement.executeQuery()) {
                if(resultSet.next()){
                    ProductDetail productDetail = new ProductDetail(resultSet.getLong("id"),
                            resultSet.getString("name"),
                            resultSet.getBigDecimal("price"),
                            resultSet.getInt("stock"),
                            resultSet.getString("nickname") );
                    return productDetail;
                }
            }
        }

        return null;
    }

    //通过商品的owner_id找到同一个用户的所有商品
    List<Product> findByOwner(long ownerId) throws SQLException {
        List<Product> productList = new ArrayList<>();
        String sql = "select * from product where owner_id = ?";
        try( Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            preparedStatement.setLong(1, ownerId);
            try(ResultSet resultSet = preparedStatement.executeQuery()) {
                Long productOwnerId = null;
                while (resultSet.next()){
                    productOwnerId = resultSet.getObject("owner_id") != null ? resultSet.getLong("owner_id") : null;
                    Product product = new Product(resultSet.getLong("id"),
                            resultSet.getString("name"),
                            resultSet.getBigDecimal("price"),
                            resultSet.getInt("stock"),
                            productOwnerId );
                    productList.add(product);
                }
            }
        }

        return productList;
    }

    //根据偏移量(offset)和每页大小(size)进行分页查询
    List<ProductDetail> findPage(int offset, int size) throws SQLException {
        if (offset < 0) {
            offset = 0;
        }
        if (size <= 0 || size > 100) { // 限制最大每页100条
            size = 10; // 默认值
        }
        List<ProductDetail> productList = new ArrayList<>();
        String sql = "select p.id, p.name, p.price, p.stock, u.nickname " +
                "from product p left join users u on p.owner_id = u.id " +
                "order by p.id ASC limit ?, ?";
        try( Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            preparedStatement.setInt(1, offset);
            preparedStatement.setInt(2, size);
            try(ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()){
                    ProductDetail productDetail = new ProductDetail(resultSet.getLong("id"),
                            resultSet.getString("name"),
                            resultSet.getBigDecimal("price"),
                            resultSet.getInt("stock"),
                            resultSet.getString("nickname") );
                    productList.add(productDetail);
                }
            }
        }

        return productList;
    }

    //求商品总数（前端算页数）
    long countAll() throws SQLException {
        long count = 0;
        String sql = "select count(*) from product";
        try ( Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql))
        {
            try ( ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    count = resultSet.getLong(1);
                }else {
                    return 0;
                }
            }
        }

        return count;
    }

}



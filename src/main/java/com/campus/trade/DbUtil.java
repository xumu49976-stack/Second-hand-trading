package com.campus.trade;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DbUtil {
    // 声明为 static，全类共享
    private static String url;
    private static String mysqlName;
    private static String mysqlPassword;

    // 静态代码块，在类加载时执行一次
    public DbUtil() {
        Properties props = new Properties();
        // 使用类加载器去 resources 目录下读取文件
        try (InputStream is = DbUtil.class.getClassLoader().getResourceAsStream("jdbc.properties")) {
            if (is == null) {
                throw new RuntimeException("严重错误：找不到 jdbc.properties 文件！");
            }
            props.load(is);

            // 赋值给静态变量
            url = props.getProperty("jdbc.url");
            mysqlName = props.getProperty("jdbc.username");
            mysqlPassword = props.getProperty("jdbc.password");

        } catch (IOException e) {
            throw new ExceptionInInitializerError("数据库配置读取失败，请检查文件格式。原因：" + e.getMessage());
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, mysqlName, mysqlPassword);
    }

}

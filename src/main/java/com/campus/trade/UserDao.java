package com.campus.trade;


import java.sql.*;

public class UserDao {

    DbUtil dbUtil = new DbUtil();

    //按用户名查找对应用户
    User findByUsername(String username) throws SQLException {
        String sql = "select * from users where username = ?";
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            preparedStatement.setString(1, username);
            try(ResultSet resultSet = preparedStatement.executeQuery();){
                if(resultSet.next()){
                    long id = resultSet.getLong("id");
                    String userName = resultSet.getString("username");
                    String password = resultSet.getString("password_hash");
                    String nickname = resultSet.getString("nickname");
                    User user = new User(id, userName, password, nickname);
                    return user;
                }
            }
        }

        return null;
    }


    //按用户名查看是否存在
    boolean existsByUsername(String username) throws SQLException {
        String sql = "select count(*) from users where username = ?";
        int count = 0;
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);)
        {
            preparedStatement.setString(1, username);
            try(ResultSet rs = preparedStatement.executeQuery();)
            {
                if(rs.next()){
                    count = rs.getInt(1);
                }
            }
        }

        return count > 0;
    }


    //注册
    boolean register(User user) throws SQLException {
        String username = user.getUsername();
        String nickname = user.getNickname();
        String password = user.getPasswordHash();


        String sql = "insert into users (username, password_hash, nickname) values (?, ?, ?)";
        try(Connection connection = dbUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
        {
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            preparedStatement.setString(3, nickname);

            int sum = preparedStatement.executeUpdate();
            try (ResultSet keys = preparedStatement.getGeneratedKeys()) {   // ← 它也是 ResultSet，要关
                if (keys.next()) {
                    user.setId(keys.getLong(1));          // ← 回填到传入的对象上
                }
            }
            return sum > 0;
        }
    }



}

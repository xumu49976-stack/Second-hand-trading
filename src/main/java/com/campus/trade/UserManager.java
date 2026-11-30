package com.campus.trade;

import com.campus.trade.exception.DatabaseException;
import com.campus.trade.exception.LoginFailedException;
import com.campus.trade.exception.UsernameAlreadyExistsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class UserManager {
    // 1. 私有成员变量，不让外界直接碰
    private UserDao userDao;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // 2. 提供 public 构造器，让外部把 Dao 传进来
    public UserManager(UserDao userDao) {
        this.userDao = userDao;
    }

    //注册
    public boolean register(String username, String plainPassword, String nickname) {
        try{
            //查库判断用户是否存在
            boolean exist = userDao.existsByUsername(username);
            if(exist){
                throw new UsernameAlreadyExistsException("注册失败：用户名 [" + username + "]已被占用，请换一个");
            }
        } catch (SQLException e){
            throw new DatabaseException("注册时数据库异常，请稍后再试", e);
        }

        //密码Hash加密
        String password_hash = encoder.encode(plainPassword);

        User user = new User(username, password_hash, nickname);
        try{
            return userDao.register(user);
        } catch (SQLIntegrityConstraintViolationException e){
            throw new UsernameAlreadyExistsException("注册失败：用户名 [" + username + "]已被占用，请换一个");
        } catch (SQLException e){
            throw new DatabaseException("注册时数据库异常，请稍后再试", e);
        }

    }

    //登录
    public User login(String username, String plainPassword) {
        try{
            //查库
            User user = userDao.findByUsername(username);
            //判断用户是否存在||校验密码
            if(user == null || !encoder.matches(plainPassword, user.getPasswordHash()) ){
                throw new LoginFailedException("用户名或密码错误");
            }else {
                return user;
            }
        }catch (SQLException e){
            throw new DatabaseException("登录时数据库异常，请稍后再试", e);
        }
    }


}

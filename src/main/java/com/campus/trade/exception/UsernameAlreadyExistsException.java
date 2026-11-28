package com.campus.trade.exception;

/**
 * 用户名已存在异常（属于业务异常）。
 */
public class UsernameAlreadyExistsException extends RuntimeException{
    public UsernameAlreadyExistsException(String message) {
        super(message);
    }
}

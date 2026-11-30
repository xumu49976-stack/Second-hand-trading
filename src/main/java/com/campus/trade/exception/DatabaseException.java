package com.campus.trade.exception;

/**
   message 异常信息
   cause   原始异常（保留堆栈信息）
 */

public class DatabaseException extends RuntimeException{
    //把原始异常通过 cause 参数保留
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}

package com.blog.common;

/**
 * @file 业务异常
 * @desc 携带响应码的业务异常，由全局异常处理器统一返回
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(ResultCode resultCode) {
        this(resultCode.getCode(), resultCode.getMessage());
    }

    public BusinessException(ResultCode resultCode, String message) {
        this(resultCode.getCode(), message);
    }

    public int getCode() {
        return code;
    }
}

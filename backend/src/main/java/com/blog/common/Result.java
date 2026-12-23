package com.blog.common;

import org.slf4j.MDC;

import java.io.Serializable;

/**
 * @file 统一响应封装
 * @desc 返回 {code,message,data,traceId}，前端按 code == 1 判断成功
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 * @param <T> 业务数据类型
 */
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 业务成功码，前端统一按 code == 1 判断 */
    public static final int SUCCESS_CODE = 1;

    private int code;
    private String message;
    private T data;
    private String traceId;

    public Result() {
    }

    public Result(int code, String message, T data, String traceId) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.traceId = traceId;
    }

    /**
     * 构造成功响应
     * @param data 业务数据
     * @param <T> 业务数据类型
     * @return 成功响应
     * @example Result.success(user)
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(SUCCESS_CODE, "success", data, MDC.get("traceId"));
    }

    /**
     * 构造失败响应
     * @param code 响应码
     * @param message 错误描述
     * @param <T> 业务数据类型
     * @return 失败响应
     * @example Result.fail(ResultCode.FORBIDDEN.getCode(), "无权限")
     */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null, MDC.get("traceId"));
    }

    /**
     * 按响应码枚举构造失败响应
     * @param resultCode 响应码枚举
     * @param <T> 业务数据类型
     * @return 失败响应
     */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return fail(resultCode.getCode(), resultCode.getMessage());
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }
}

package com.blog.common;

/**
 * @file 响应码枚举
 * @desc 统一前后端响应码，成功固定为 1
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
public enum ResultCode {

    /** 业务成功 */
    SUCCESS(1, "success"),
    /** 参数校验失败 */
    PARAM_ERROR(400, "参数错误"),
    /** 未登录 */
    UNAUTHORIZED(401, "未登录"),
    /** 无权限 */
    FORBIDDEN(403, "无权限"),
    /** 资源不存在 */
    NOT_FOUND(404, "资源不存在"),
    /** 业务异常 */
    BUSINESS_ERROR(1001, "业务处理失败"),
    /** 系统异常 */
    SYSTEM_ERROR(5000, "系统异常");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}

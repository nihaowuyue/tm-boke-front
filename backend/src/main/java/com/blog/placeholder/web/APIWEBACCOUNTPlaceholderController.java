package com.blog.placeholder.web;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file APIWEBACCOUNTPlaceholderController.java
 * @desc API-WEB-ACCOUNT 前台用户账号接口 - 注册登录、验证码、资料、实名认证、账号注销（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/placeholder/api-web-account")
public class APIWEBACCOUNTPlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "API-WEB-ACCOUNT";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/web/placeholder/api-web-account
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

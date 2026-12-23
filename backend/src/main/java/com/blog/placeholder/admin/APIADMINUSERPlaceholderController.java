package com.blog.placeholder.admin;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file APIADMINUSERPlaceholderController.java
 * @desc API-ADMIN-USER 后台用户与实名审核接口 - 用户列表、启停用、实名审核、图片鉴权获取（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin/placeholder/api-admin-user")
public class APIADMINUSERPlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "API-ADMIN-USER";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/admin/placeholder/api-admin-user
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

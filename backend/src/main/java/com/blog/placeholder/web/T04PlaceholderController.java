package com.blog.placeholder.web;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file T04PlaceholderController.java
 * @desc T-04 Spring Security + JWT - 无状态认证；RBAC 角色映射；URL + 方法级权限；区分前台 `/api/web`、后台 `/api/admin` 隔离（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/placeholder/t-04")
public class T04PlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "T-04";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/web/placeholder/t-04
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

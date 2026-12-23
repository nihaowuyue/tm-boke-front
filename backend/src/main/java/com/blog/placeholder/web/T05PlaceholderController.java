package com.blog.placeholder.web;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file T05PlaceholderController.java
 * @desc T-05 Token 刷新 + 黑名单 - accessToken 短期、refreshToken 长期；退出/禁用用户时 refreshToken 加入黑名单；刷新接口限流（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/placeholder/t-05")
public class T05PlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "T-05";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/web/placeholder/t-05
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

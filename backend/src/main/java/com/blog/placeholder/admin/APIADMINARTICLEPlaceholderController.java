package com.blog.placeholder.admin;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file APIADMINARTICLEPlaceholderController.java
 * @desc API-ADMIN-ARTICLE 后台文章管理接口 - 文章 CRUD、状态变更、草稿、版本、回收站、SEO（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin/placeholder/api-admin-article")
public class APIADMINARTICLEPlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "API-ADMIN-ARTICLE";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/admin/placeholder/api-admin-article
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

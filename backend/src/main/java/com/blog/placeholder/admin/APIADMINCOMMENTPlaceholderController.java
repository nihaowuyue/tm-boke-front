package com.blog.placeholder.admin;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file APIADMINCOMMENTPlaceholderController.java
 * @desc API-ADMIN-COMMENT 后台评论管理接口 - 评论列表、审核、管理员回复、敏感词库（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin/placeholder/api-admin-comment")
public class APIADMINCOMMENTPlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "API-ADMIN-COMMENT";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/admin/placeholder/api-admin-comment
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

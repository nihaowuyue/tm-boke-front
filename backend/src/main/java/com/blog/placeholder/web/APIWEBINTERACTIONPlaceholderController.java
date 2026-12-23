package com.blog.placeholder.web;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file APIWEBINTERACTIONPlaceholderController.java
 * @desc API-WEB-INTERACTION 前台互动接口 - 评论、回复、点赞、收藏、敏感词过滤校验（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/placeholder/api-web-interaction")
public class APIWEBINTERACTIONPlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "API-WEB-INTERACTION";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/web/placeholder/api-web-interaction
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

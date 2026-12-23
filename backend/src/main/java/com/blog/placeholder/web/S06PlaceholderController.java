package com.blog.placeholder.web;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file S06PlaceholderController.java
 * @desc S-06 传输加密 - 生产环境强制 HTTPS；证件相关接口禁止明文 HTTP（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/placeholder/s-06")
public class S06PlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "S-06";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/web/placeholder/s-06
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

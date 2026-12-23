package com.blog.placeholder.web;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file S05PlaceholderController.java
 * @desc S-05 OCR 流程约束 - OCR 结果不直接落库；用户确认后才提交；低置信度进入人工复核（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/placeholder/s-05")
public class S05PlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "S-05";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/web/placeholder/s-05
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

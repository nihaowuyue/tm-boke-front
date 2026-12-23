package com.blog.placeholder.web;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file TASK01PlaceholderController.java
 * @desc TASK-01 定时任务 - 定时发布文章、回收站自动清理、OCR 临时文件清理、日志清理（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/placeholder/task-01")
public class TASK01PlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "TASK-01";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/web/placeholder/task-01
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

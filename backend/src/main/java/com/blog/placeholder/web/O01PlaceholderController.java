package com.blog.placeholder.web;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file O01PlaceholderController.java
 * @desc O-01 图片上传校验 - 类型、大小、病毒风险基础校验，返回临时标识（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/placeholder/o-01")
public class O01PlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "O-01";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/web/placeholder/o-01
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

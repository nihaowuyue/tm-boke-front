package com.blog.placeholder.admin;

import com.blog.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file APIADMINCONFIGPlaceholderController.java
 * @desc API-ADMIN-CONFIG 后台站点配置与运营接口 - 看板统计、站点配置、邮件存储配置、公告友链、日志（接口占位，等待业务实现）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin/placeholder/api-admin-config")
public class APIADMINCONFIGPlaceholderController {

    /** 功能点编号，前后端对照使用 */
    private static final String FEATURE_ID = "API-ADMIN-CONFIG";

    /**
     * 返回功能点编号，验证接口连通性
     * @return 统一响应，data 为功能点编号
     * @example GET /api/admin/placeholder/api-admin-config
     */
    @GetMapping
    public Result<String> placeholder() {
        return Result.success(FEATURE_ID);
    }
}

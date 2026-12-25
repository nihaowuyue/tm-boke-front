package com.blog.controller.admin;

import com.blog.common.Result;
import com.blog.security.OverloadGuard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @file 过载熔断后台接口
 * @desc 查询熔断状态、手动恢复
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin/overload")
public class OverloadGuardController {

    @Autowired
    private OverloadGuard guard;

    /** 查询当前熔断状态与阈值配置 */
    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        return Result.success(guard.status());
    }

    /** 手动恢复，立即关闭熔断并清空窗口 */
    @PostMapping("/reset")
    public Result<Void> reset() {
        guard.reset();
        return Result.success(null);
    }
}

package com.ruoyi.blog.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.blog.service.BlogDashboardService;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * @file 博客数据看板接口
 * @desc 提供博客核心数据概览与近7日访问趋势
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/dashboard")
public class BlogDashboardController
{
    @Autowired
    private BlogDashboardService dashboardService;

    /**
     * 数据看板汇总
     * @return 汇总数据
     */
    @PreAuthorize("@ss.hasPermi('blog:dashboard:list')")
    @GetMapping("/summary")
    public AjaxResult summary()
    {
        return AjaxResult.success(dashboardService.summary());
    }
}

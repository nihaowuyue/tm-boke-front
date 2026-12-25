package com.ruoyi.blog.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.blog.service.BlogHotSearchService;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * @file 公开热搜榜单接口
 * @desc 返回缓存的各平台公开热搜前20排行与采集时间
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/hotSearch")
public class BlogHotSearchController
{
    @Autowired
    private BlogHotSearchService hotSearchService;

    /**
     * 查询全部平台热搜榜单与采集时间
     * @return data 含 items 与 fetchTimes
     */
    @PreAuthorize("@ss.hasPermi('blog:hotSearch:list')")
    @GetMapping("/list")
    public AjaxResult list()
    {
        return AjaxResult.success(hotSearchService.listData());
    }
}

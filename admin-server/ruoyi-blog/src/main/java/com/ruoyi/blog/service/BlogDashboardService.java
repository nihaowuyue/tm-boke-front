package com.ruoyi.blog.service;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.blog.mapper.BlogDashboardMapper;

/**
 * @file 博客看板统计 Service
 * @desc 汇总博客首页数据看板所需指标与访问趋势
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogDashboardService
{
    @Autowired
    private BlogDashboardMapper dashboardMapper;

    /**
     * 查询数据看板汇总数据
     * @return 含核心指标与 trend 趋势数组的 Map
     * @example blogDashboardService.summary()
     */
    public Map<String, Object> summary()
    {
        Map<String, Object> data = new HashMap<>();
        data.put("summary", dashboardMapper.selectSummary());
        data.put("trend", dashboardMapper.selectVisitTrend());
        return data;
    }
}

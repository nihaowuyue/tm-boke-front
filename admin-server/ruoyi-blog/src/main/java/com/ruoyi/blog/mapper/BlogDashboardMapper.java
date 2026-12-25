package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;

/**
 * @file 博客看板统计 Mapper
 * @desc 统计文章、评论、会员、实名审核、阅读量与近7日访问趋势
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogDashboardMapper
{
    /**
     * 汇总核心指标
     * @return 指标键值对
     */
    Map<String, Object> selectSummary();

    /**
     * 近7日每日访问量
     * @return day/count 列表（按日期升序）
     */
    List<Map<String, Object>> selectVisitTrend();
}

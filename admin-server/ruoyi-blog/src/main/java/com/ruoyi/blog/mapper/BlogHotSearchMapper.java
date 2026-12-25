package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 公开热搜榜单 Mapper
 * @desc 读写 hot_search 缓存表（博客库无前缀业务表）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogHotSearchMapper
{
    /**
     * 按平台与排名升序查询全部热搜条目
     * @return 热搜条目列表
     */
    List<Map<String, Object>> selectAll();

    /**
     * 写入或更新一条热搜条目（唯一键 platform + rank_no）
     * @param platform 平台标识
     * @param platformName 平台名称
     * @param rankNo 排名
     * @param title 标题
     * @param hotValue 热度
     * @param url 公开原链接
     * @param fetchTime 采集时间
     */
    void upsert(@Param("platform") String platform, @Param("platformName") String platformName,
                @Param("rankNo") int rankNo, @Param("title") String title,
                @Param("hotValue") String hotValue, @Param("url") String url,
                @Param("fetchTime") String fetchTime);
}

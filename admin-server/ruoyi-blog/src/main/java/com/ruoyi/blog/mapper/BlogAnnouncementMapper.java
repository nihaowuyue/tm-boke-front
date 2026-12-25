package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;

/**
 * @file 公告 Mapper
 * @desc 公告分页与增删改查
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogAnnouncementMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    int insert(Map<String, Object> data);

    int update(Map<String, Object> data);

    int deleteById(Long id);
}

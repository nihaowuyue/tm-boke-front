package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 独立页面 Mapper
 * @desc 独立页面分页与增删改
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogPageMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    Map<String, Object> selectById(Long id);

    int countBySlug(@Param("slug") String slug, @Param("excludeId") Long excludeId);

    int insert(Map<String, Object> data);

    int update(Map<String, Object> data);

    int deleteById(Long id);
}

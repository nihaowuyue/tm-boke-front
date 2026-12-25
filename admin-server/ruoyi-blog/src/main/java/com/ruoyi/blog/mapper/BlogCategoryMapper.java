package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 博客分类 Mapper
 * @desc 分类分页、下拉全量与增删改查
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogCategoryMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    List<Map<String, Object>> selectAll();

    Map<String, Object> selectById(Long id);

    int countBySlug(@Param("slug") String slug, @Param("excludeId") Long excludeId);

    int countArticles(Long id);

    int insert(Map<String, Object> data);

    int update(Map<String, Object> data);

    int deleteById(Long id);
}

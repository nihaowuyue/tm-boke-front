package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 博客标签 Mapper
 * @desc 标签分页、下拉全量、增删改与标签合并
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogTagMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    List<Map<String, Object>> selectAll();

    Map<String, Object> selectById(Long id);

    int countByName(@Param("name") String name, @Param("excludeId") Long excludeId);

    int insert(Map<String, Object> data);

    int update(Map<String, Object> data);

    int deleteArticleRelations(Long tagId);

    int deleteById(Long tagId);

    int mergeArticleTags(@Param("sourceId") Long sourceId, @Param("targetId") Long targetId);
}

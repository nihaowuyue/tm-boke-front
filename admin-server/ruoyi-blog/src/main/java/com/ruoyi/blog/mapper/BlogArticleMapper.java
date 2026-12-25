package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 博客文章 Mapper
 * @desc 文章分页、详情、标签关联、版本快照、回收站与导入导出 SQL 映射
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogArticleMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    Map<String, Object> selectById(Long id);

    List<String> selectTagNames(Long articleId);

    int insert(Map<String, Object> data);

    int update(Map<String, Object> data);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updateFlags(Map<String, Object> data);

    int deleteArticleTags(Long articleId);

    int insertTagIgnore(@Param("name") String name, @Param("slug") String slug);

    Long selectTagIdByName(String name);

    int insertArticleTag(@Param("articleId") Long articleId, @Param("tagId") Long tagId);

    int deleteVersionsByArticleId(Long articleId);

    int deleteCommentsByArticleId(Long articleId);

    int purge(Long id);

    List<Map<String, Object>> selectExportList();

    List<Map<String, Object>> selectVersions(Long articleId);

    int selectMaxVersion(Long articleId);

    int insertVersion(Map<String, Object> data);

    Map<String, Object> selectVersionById(Long versionId);

    int rollbackArticle(Map<String, Object> versionRow);
}

package com.blog.mapper;

import com.blog.dto.ArticleQuery;
import com.blog.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @file 文章 Mapper
 * @desc 列表、详情、归档、上一篇下一篇、增删改
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Mapper
public interface ArticleMapper {

    /** 按条件查询文章列表 */
    List<Article> selectArticleList(ArticleQuery query);

    /** 按 ID 查询文章 */
    Article selectById(@Param("id") Long id);

    /** 查询已发布文章归档 */
    List<Article> selectArchive();

    /** 同分类相关推荐 */
    List<Article> selectRelated(@Param("categoryId") Long categoryId, @Param("excludeId") Long excludeId);

    /** 上一篇 */
    Article selectPrev(@Param("id") Long id);

    /** 下一篇 */
    Article selectNext(@Param("id") Long id);

    /** 新增文章 */
    int insert(Article article);

    /** 更新文章 */
    int update(Article article);

    /** 删除文章 */
    int deleteById(@Param("id") Long id);

    /** 阅读数加一 */
    int increaseViewCount(@Param("id") Long id);
}

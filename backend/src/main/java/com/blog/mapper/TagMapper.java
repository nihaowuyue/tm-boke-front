package com.blog.mapper;

import com.blog.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @file 标签 Mapper
 * @desc 标签列表、文章标签关联维护
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Mapper
public interface TagMapper {

    /** 查询全部标签（带文章数） */
    List<Tag> selectAll();

    /** 按文章查询标签 */
    List<Tag> selectByArticleId(@Param("articleId") Long articleId);

    /** 按名称查询标签 */
    Tag selectByName(@Param("name") String name);

    /** 新增标签 */
    int insert(Tag tag);

    /** 清空文章标签 */
    int deleteArticleTags(@Param("articleId") Long articleId);

    /** 新增文章标签关联 */
    int insertArticleTag(@Param("articleId") Long articleId, @Param("tagId") Long tagId);
}

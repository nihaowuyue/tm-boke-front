package com.blog.mapper;

import com.blog.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @file 评论 Mapper
 * @desc 评论查询、新增、审核
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Mapper
public interface CommentMapper {

    /** 查询文章已通过评论 */
    List<Comment> selectApproved(@Param("articleId") Long articleId);

    /** 查询某用户在某文章下的全部评论 */
    List<Comment> selectByUserAndArticle(@Param("userId") Long userId, @Param("articleId") Long articleId);

    /** 后台查询全部评论 */
    List<Comment> selectAll();

    /** 新增评论 */
    int insert(Comment comment);

    /** 审核评论 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("reason") String reason);
}

package com.blog.mapper;

import com.blog.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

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

    /** 审核评论，仅审核中（status=0）可更新 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, @Param("reason") String reason);

    /** 撤回未审核成功的评论，仅本人可操作 */
    int withdraw(@Param("id") Long id, @Param("userId") Long userId);

    /** 标记已通过评论为已删除，仅本人可操作 */
    int markDeleted(@Param("id") Long id, @Param("userId") Long userId);

    /** 按 ID 查询评论 */
    Comment selectById(@Param("id") Long id);

    /** 写入评论操作历史 */
    int insertHistory(@Param("commentId") Long commentId, @Param("action") String action,
                      @Param("actionText") String actionText, @Param("operator") String operator,
                      @Param("detail") String detail);

    /** 查询评论操作历史，按时间升序 */
    List<Map<String, Object>> selectHistory(@Param("commentId") Long commentId);
}

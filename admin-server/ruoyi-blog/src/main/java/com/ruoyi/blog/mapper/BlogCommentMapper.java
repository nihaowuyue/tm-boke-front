package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 博客评论 Mapper
 * @desc 评论分页、状态流转、回复插入、历史与操作日志记录
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogCommentMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    Map<String, Object> selectById(Long id);

    int takedown(@Param("id") Long id, @Param("reason") String reason);

    int restore(Long id);

    int deleteByAdmin(Long id);

    int insertReply(Map<String, Object> data);

    int insertHistory(Map<String, Object> history);

    int insertOperationLog(Map<String, Object> logRow);

    List<Map<String, Object>> selectHistory(Long commentId);
}

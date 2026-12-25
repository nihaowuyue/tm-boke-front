package com.ruoyi.blog.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.blog.mapper.BlogCommentMapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;

/**
 * @file 博客评论 Service
 * @desc 评论下架/恢复/逻辑删除/管理员回复，保持与门户后端一致的 comment_history 与 operation_log 留痕
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogCommentService
{
    @Autowired
    private BlogCommentMapper commentMapper;

    /**
     * 分页查询评论（配合 startPage）
     * @param query 含 status、keyword、articleId
     * @return 评论列表
     * @example blogCommentService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return commentMapper.selectList(query);
    }

    /**
     * 下架展示中的评论
     * @param id 评论 ID
     * @param reason 下架原因（可为空）
     * @return 影响行数
     * @example blogCommentService.takedown(1L, "广告")
     */
    @Transactional(rollbackFor = Exception.class)
    public int takedown(Long id, String reason)
    {
        String finalReason = reason == null ? "" : reason.trim();
        int rows = commentMapper.takedown(id, finalReason);
        if (rows == 0)
        {
            throw new ServiceException("该评论当前不可下架，请刷新后重试");
        }
        recordAudit(id, "takedown", "下架评论", finalReason.isEmpty() ? "管理员下架，前台不再展示" : finalReason, "下架评论");
        return rows;
    }

    /**
     * 恢复已下架评论为展示状态
     * @param id 评论 ID
     * @return 影响行数
     * @example blogCommentService.restore(1L)
     */
    @Transactional(rollbackFor = Exception.class)
    public int restore(Long id)
    {
        int rows = commentMapper.restore(id);
        if (rows == 0)
        {
            throw new ServiceException("该评论当前不可恢复，请刷新后重试");
        }
        recordAudit(id, "restore", "恢复展示", "管理员恢复，前台重新展示", "恢复评论");
        return rows;
    }

    /**
     * 管理员逻辑删除评论（status=4），保留历史记录
     * @param id 评论 ID
     * @return 影响行数
     * @example blogCommentService.deleteByAdmin(1L)
     */
    @Transactional(rollbackFor = Exception.class)
    public int deleteByAdmin(Long id)
    {
        int rows = commentMapper.deleteByAdmin(id);
        if (rows == 0)
        {
            throw new ServiceException("该评论已删除或不存在，请刷新后重试");
        }
        recordAudit(id, "delete", "删除评论", "管理员删除，前台不再展示", "删除评论");
        return rows;
    }

    /**
     * 管理员回复评论：挂在父评论同一文章与楼层下，user_id 取同名博客账号或 0，避免记到被回复会员名下
     * @param id 被回复的评论 ID
     * @param content 回复内容
     * @return 新回复评论 ID
     * @example blogCommentService.reply(1L, "感谢支持")
     */
    @Transactional(rollbackFor = Exception.class)
    public Long reply(Long id, String content)
    {
        Map<String, Object> parent = commentMapper.selectById(id);
        if (parent == null)
        {
            throw new ServiceException("被回复的评论不存在");
        }
        String text = content == null ? "" : content.trim();
        if (text.isEmpty())
        {
            throw new ServiceException("回复内容不能为空");
        }
        String operator = SecurityUtils.getUsername();
        Map<String, Object> reply = new HashMap<>();
        reply.put("articleId", parent.get("articleId"));
        Long parentId = Long.valueOf(String.valueOf(parent.get("parentId")));
        reply.put("parentId", parentId == 0L ? id : parentId);
        reply.put("userId", 0L);
        reply.put("nickname", "管理员");
        reply.put("content", text);
        commentMapper.insertReply(reply);
        Long replyId = Long.valueOf(String.valueOf(reply.get("id")));
        recordHistory(replyId, "create", "管理员回复", operator, "回复评论 ID " + id);
        return replyId;
    }

    /**
     * 查询评论操作历史
     * @param commentId 评论 ID
     * @return 按时间升序的历史列表
     * @example blogCommentService.history(1L)
     */
    public List<Map<String, Object>> history(Long commentId)
    {
        return commentMapper.selectHistory(commentId);
    }

    private void recordAudit(Long id, String action, String actionText, String detail, String operation) {
        String operator = SecurityUtils.getUsername();
        recordHistory(id, action, actionText, operator, detail);
        Map<String, Object> logRow = new HashMap<>();
        logRow.put("operator", operator);
        logRow.put("operation", operation);
        logRow.put("detail", "评论 ID " + id);
        commentMapper.insertOperationLog(logRow);
    }

    private void recordHistory(Long commentId, String action, String actionText, String operator, String detail) {
        Map<String, Object> history = new HashMap<>();
        history.put("commentId", commentId);
        history.put("action", action);
        history.put("actionText", actionText);
        history.put("operator", operator);
        history.put("detail", detail);
        commentMapper.insertHistory(history);
    }
}

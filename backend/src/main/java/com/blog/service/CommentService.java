package com.blog.service;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.ResultCode;
import com.blog.dto.CommentSaveRequest;
import com.blog.entity.Article;
import com.blog.entity.Comment;
import com.blog.entity.User;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CommentMapper;
import com.blog.mapper.UserMapper;
import com.blog.security.CurrentUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @file 评论业务服务
 * @desc 评论提交默认审核中，审核通过后前台展示；本人删除按状态分流为撤回或删除，全程写操作历史
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class CommentService {

    /** 评论状态：0审核中 1通过 2不通过 3已撤回 4已删除 */
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_APPROVED = 1;
    private static final int STATUS_REJECTED = 2;

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private Db db;

    /**
     * 查询文章已通过评论
     * @param articleId 文章 ID
     * @return 评论列表
     */
    public List<Comment> getApproved(Long articleId) {
        return commentMapper.selectApproved(articleId);
    }

    /**
     * 查询当前用户在文章下的全部评论，用于展示审核状态
     * @param userId 用户 ID
     * @param articleId 文章 ID
     * @return 评论列表
     */
    public List<Comment> getMine(Long userId, Long articleId) {
        return commentMapper.selectByUserAndArticle(userId, articleId);
    }

    /**
     * 提交评论，默认审核中并写历史
     * @param userId 当前用户 ID
     * @param request 评论参数
     * @return 新评论 ID
     */
    public Long create(Long userId, CommentSaveRequest request) {
        Article article = articleMapper.selectById(request.getArticleId());
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        String operator = operatorName(userId);
        Comment comment = new Comment();
        comment.setArticleId(request.getArticleId());
        comment.setUserId(userId);
        comment.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        comment.setNickname(operator);
        comment.setContent(request.getContent().trim());
        comment.setStatus(STATUS_PENDING);
        commentMapper.insert(comment);
        recordHistory(comment.getId(), "create", "发表评论", operator, "提交评论，进入审核中");
        return comment.getId();
    }

    /**
     * 本人删除评论的统一入口：未审核成功（审核中/不通过）为撤回，已通过为真删除
     * @param userId 当前用户 ID
     * @param id 评论 ID
     * @return void
     */
    public void deleteByOwner(Long userId, Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null || !userId.equals(comment.getUserId())) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "评论不存在或无权删除");
        }
        int status = comment.getStatus() == null ? -1 : comment.getStatus();
        String operator = operatorName(userId);
        if (status == STATUS_APPROVED) {
            int rows = commentMapper.markDeleted(id, userId);
            if (rows == 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该评论状态已变化，请刷新后重试");
            }
            recordHistory(id, "delete", "删除评论", operator, "已通过评论，本人删除，前台不再展示");
            recordOperationLog(operator, "删除评论", id);
            return;
        }
        if (status == STATUS_PENDING || status == STATUS_REJECTED) {
            int rows = commentMapper.withdraw(id, userId);
            if (rows == 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该评论状态已变化，请刷新后重试");
            }
            recordHistory(id, "withdraw", "撤回评论", operator, "未审核成功，本人撤回");
            recordOperationLog(operator, "撤回评论", id);
            return;
        }
        throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该评论已撤回或已删除，无需重复操作");
    }

    /**
     * 后台查询全部评论
     * @return 评论列表
     */
    public List<Comment> getAdminList() {
        return commentMapper.selectAll();
    }

    /**
     * 审核评论，仅审核中可操作；通过或不通过后不可二次审核
     * @param id 评论 ID
     * @param status 目标状态：1通过 2不通过
     * @param reason 不通过原因
     * @return void
     */
    public void audit(Long id, Integer status, String reason) {
        if (status == null || (status != STATUS_APPROVED && status != STATUS_REJECTED)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "审核状态不合法，只能是通过或不通过");
        }
        String finalReason = status == STATUS_REJECTED ? (reason == null ? "" : reason.trim()) : "";
        if (status == STATUS_REJECTED && finalReason.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "不通过时需填写原因");
        }
        int rows = commentMapper.updateStatus(id, status, finalReason);
        if (rows == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该评论已审核，不能重复操作");
        }
        String operator = operatorName(CurrentUser.id());
        if (status == STATUS_APPROVED) {
            recordHistory(id, "approve", "审核通过", operator, "审核通过，前台展示");
        } else {
            recordHistory(id, "reject", "审核不通过", operator, finalReason);
        }
    }

    /**
     * 查询评论操作历史
     * @param commentId 评论 ID
     * @return 按时间升序的历史列表
     */
    public List<Map<String, Object>> getHistory(Long commentId) {
        return commentMapper.selectHistory(commentId);
    }

    /**
     * 写一条评论操作历史
     * @param commentId 评论 ID
     * @param action 动作标识
     * @param actionText 动作文案
     * @param operator 操作人用户名
     * @param detail 说明
     * @return void
     */
    private void recordHistory(Long commentId, String action, String actionText, String operator, String detail) {
        commentMapper.insertHistory(commentId, action, actionText, operator, detail == null ? "" : detail);
    }

    /**
     * 同步写后台操作日志，便于后台日志面板追溯删除/撤回
     * @param operator 操作人
     * @param action 动作文案
     * @param commentId 评论 ID
     * @return void
     */
    private void recordOperationLog(String operator, String action, Long commentId) {
        try {
            db.insert("INSERT INTO operation_log(operator, operation, module, detail) VALUES (?, ?, ?, ?)",
                    operator, action, "comment", "评论 ID " + commentId);
        } catch (Exception ignored) {
            // 操作日志写入失败不阻塞删除主流程
        }
    }

    /**
     * 按用户 ID 取真实用户名，查不到回退为「用户ID」
     * @param userId 用户 ID
     * @return 用户名
     */
    private String operatorName(Long userId) {
        User user = userId == null ? null : userMapper.selectById(userId);
        return user == null ? "用户" + userId : user.getUsername();
    }
}

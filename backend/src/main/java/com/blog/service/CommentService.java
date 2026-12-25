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
 * @desc 评论提交即敏感词替换后直接展示，管理员可下架或恢复；本人删除为逻辑删除，全程写操作历史
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 3.0.0
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class CommentService {

    /** 评论状态：1展示中 2已下架 3已撤回 4已删除 */
    private static final int STATUS_VISIBLE = 1;
    private static final int STATUS_TAKEDOWN = 2;
    private static final int STATUS_WITHDRAWN = 3;
    private static final int STATUS_DELETED = 4;

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SensitiveWordService sensitiveWordService;
    @Autowired
    private Db db;

    /**
     * 查询文章展示中评论
     * @param articleId 文章 ID
     * @return 评论列表
     */
    public List<Comment> getApproved(Long articleId) {
        return commentMapper.selectApproved(articleId);
    }

    /**
     * 查询当前用户在文章下的全部评论
     * @param userId 用户 ID
     * @param articleId 文章 ID
     * @return 评论列表
     */
    public List<Comment> getMine(Long userId, Long articleId) {
        return commentMapper.selectByUserAndArticle(userId, articleId);
    }

    /**
     * 提交评论，敏感词模糊替换后直接展示并写历史
     * @param userId 当前用户 ID
     * @param request 评论参数
     * @return 新评论 ID
     */
    public Long create(Long userId, CommentSaveRequest request) {
        Article article = articleMapper.selectById(request.getArticleId());
        if (article == null || !Integer.valueOf(1).equals(article.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在或未发布");
        }
        if (Boolean.FALSE.equals(article.getAllowComment())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "该文章已关闭评论");
        }
        Map<String, Object> switchConfig = db.one("SELECT config_value FROM site_config WHERE config_key = 'commentEnabled'");
        if (switchConfig != null && "false".equals(String.valueOf(switchConfig.get("configValue")))) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "评论功能已临时关闭");
        }
        String operator = operatorName(userId);
        String raw = request.getContent().trim();
        String content = sensitiveWordService.filter(raw);
        Comment comment = new Comment();
        comment.setArticleId(request.getArticleId());
        comment.setUserId(userId);
        comment.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        comment.setNickname(operator);
        comment.setContent(content);
        comment.setStatus(STATUS_VISIBLE);
        commentMapper.insert(comment);
        String detail = content.equals(raw) ? "发表评论，前台直接展示" : "命中敏感词已自动替换，前台直接展示";
        recordHistory(comment.getId(), "create", "发表评论", operator, detail);
        return comment.getId();
    }

    /**
     * 本人删除评论，展示中或已下架的评论均可逻辑删除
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
        if (status == STATUS_VISIBLE || status == STATUS_TAKEDOWN) {
            int rows = commentMapper.markDeleted(id, userId);
            if (rows == 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该评论状态已变化，请刷新后重试");
            }
            recordHistory(id, "delete", "删除评论", operator, "本人删除，前台不再展示");
            recordOperationLog(operator, "删除评论", id);
            return;
        }
        throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该评论已删除，无需重复操作");
    }

    /**
     * 后台查询全部评论
     * @return 评论列表
     */
    public List<Comment> getAdminList() {
        return commentMapper.selectAll();
    }

    /**
     * 下架评论，仅展示中可下架，下架后前台不可见
     * @param id 评论 ID
     * @param reason 下架原因（可选）
     * @return void
     */
    public void takedown(Long id, String reason) {
        String finalReason = reason == null ? "" : reason.trim();
        int rows = commentMapper.takedown(id, finalReason);
        if (rows == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该评论当前不可下架，请刷新后重试");
        }
        String operator = operatorName(CurrentUser.id());
        recordHistory(id, "takedown", "下架评论", operator, finalReason.isEmpty() ? "管理员下架，前台不再展示" : finalReason);
        recordOperationLog(operator, "下架评论", id);
    }

    /**
     * 恢复评论展示，仅已下架可恢复
     * @param id 评论 ID
     * @return void
     */
    public void restore(Long id) {
        int rows = commentMapper.restore(id);
        if (rows == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该评论当前不可恢复，请刷新后重试");
        }
        String operator = operatorName(CurrentUser.id());
        recordHistory(id, "restore", "恢复展示", operator, "管理员恢复，前台重新展示");
        recordOperationLog(operator, "恢复评论", id);
    }

    /**
     * 管理员删除评论，逻辑删除保留历史记录
     * @param id 评论 ID
     * @return void
     */
    public void deleteByAdmin(Long id) {
        int rows = commentMapper.deleteByAdmin(id);
        if (rows == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "该评论已删除，请刷新后重试");
        }
        String operator = operatorName(CurrentUser.id());
        recordHistory(id, "delete", "删除评论", operator, "管理员删除，前台不再展示");
        recordOperationLog(operator, "删除评论", id);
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

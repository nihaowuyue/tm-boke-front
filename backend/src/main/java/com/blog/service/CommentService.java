package com.blog.service;

import com.blog.common.BusinessException;
import com.blog.common.ResultCode;
import com.blog.dto.CommentSaveRequest;
import com.blog.entity.Article;
import com.blog.entity.Comment;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @file 评论业务服务
 * @desc 评论提交默认待审，审核通过后前台展示
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class CommentService {

    /** 评论初始状态：待审核 */
    private static final int STATUS_PENDING = 0;

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private ArticleMapper articleMapper;

    /**
     * 查询文章已通过评论
     * @param articleId 文章 ID
     * @return 评论列表
     */
    public List<Comment> getApproved(Long articleId) {
        return commentMapper.selectApproved(articleId);
    }

    /**
     * 查询当前用户在文章下的全部评论，用于展示待审状态
     * @param userId 用户 ID
     * @param articleId 文章 ID
     * @return 评论列表
     */
    public List<Comment> getMine(Long userId, Long articleId) {
        return commentMapper.selectByUserAndArticle(userId, articleId);
    }

    /**
     * 提交评论
     * @param userId 当前用户 ID
     * @param request 评论参数
     * @return 新评论 ID
     */
    public Long create(Long userId, CommentSaveRequest request) {
        Article article = articleMapper.selectById(request.getArticleId());
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        Comment comment = new Comment();
        comment.setArticleId(request.getArticleId());
        comment.setUserId(userId);
        comment.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        comment.setNickname("用户" + userId);
        comment.setContent(request.getContent().trim());
        comment.setStatus(STATUS_PENDING);
        commentMapper.insert(comment);
        return comment.getId();
    }

    /**
     * 后台查询全部评论
     * @return 评论列表
     */
    public List<Comment> getAdminList() {
        return commentMapper.selectAll();
    }

    /**
     * 审核评论
     * @param id 评论 ID
     * @param status 审核状态
     * @param reason 驳回原因
     * @return void
     */
    public void audit(Long id, Integer status, String reason) {
        if (status == null || status < STATUS_PENDING || status > 2) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "审核状态不合法");
        }
        commentMapper.updateStatus(id, status, reason);
    }
}

package com.blog.controller.web;

import com.blog.common.Result;
import com.blog.dto.CommentSaveRequest;
import com.blog.entity.Comment;
import com.blog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * @file 前台评论接口
 * @desc 已通过评论列表、本人评论状态、提交评论
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/comments")
@Validated
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 查询文章已通过评论
     * @param articleId 文章 ID
     * @return 评论列表
     */
    @GetMapping
    public Result<List<Comment>> list(@RequestParam Long articleId) {
        return Result.success(commentService.getApproved(articleId));
    }

    /**
     * 查询本人在文章下的评论，用于待审提示
     * @param articleId 文章 ID
     * @return 评论列表
     */
    @GetMapping("/mine")
    public Result<List<Comment>> mine(@RequestParam Long articleId) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(commentService.getMine(userId, articleId));
    }

    /**
     * 提交评论，默认待审
     * @param request 评论参数
     * @return 新评论 ID
     */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CommentSaveRequest request) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(commentService.create(userId, request));
    }
}

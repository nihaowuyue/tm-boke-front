package com.blog.controller.admin;

import com.blog.common.Result;
import com.blog.entity.Comment;
import com.blog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @file 后台评论接口
 * @desc 评论列表与审核（通过 / 不通过，仅审核中可操作）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin/comments")
public class CommentAdminController {

    @Autowired
    private CommentService commentService;

    /**
     * 后台评论列表
     * @return 全部评论
     */
    @GetMapping
    public Result<List<Comment>> list() {
        return Result.success(commentService.getAdminList());
    }

    /**
     * 审核评论
     * @param id 评论 ID
     * @param body 请求体，包含 status 与 reason
     * @return void
     */
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer status = body == null ? null : (Integer) body.get("status");
        Object reason = body == null ? null : body.get("reason");
        commentService.audit(id, status, reason == null ? "" : String.valueOf(reason));
        return Result.success(null);
    }

    /**
     * 查询评论操作历史
     * @param id 评论 ID
     * @return 按时间升序的历史列表
     */
    @GetMapping("/{id}/history")
    public Result<List<Map<String, Object>>> history(@PathVariable Long id) {
        return Result.success(commentService.getHistory(id));
    }
}

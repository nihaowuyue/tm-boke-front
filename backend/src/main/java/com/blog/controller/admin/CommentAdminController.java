package com.blog.controller.admin;

import com.blog.common.Result;
import com.blog.entity.Comment;
import com.blog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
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
 * @desc 评论列表与下架 / 恢复（评论提交即展示，管理员可下架）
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
     * 下架评论，下架后前台不可见
     * @param id 评论 ID
     * @param body 请求体，可选 reason 下架原因
     * @return void
     */
    @PutMapping("/{id}/takedown")
    public Result<Void> takedown(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        Object reason = body == null ? null : body.get("reason");
        commentService.takedown(id, reason == null ? "" : String.valueOf(reason));
        return Result.success(null);
    }

    /**
     * 恢复已下架评论的展示
     * @param id 评论 ID
     * @return void
     */
    @PutMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable Long id) {
        commentService.restore(id);
        return Result.success(null);
    }

    /**
     * 管理员删除评论
     * @param id 评论 ID
     * @return void
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.deleteByAdmin(id);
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

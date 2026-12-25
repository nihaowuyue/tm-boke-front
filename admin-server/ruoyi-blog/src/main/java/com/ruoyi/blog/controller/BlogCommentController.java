package com.ruoyi.blog.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.blog.service.BlogCommentService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 博客评论管理接口
 * @desc 评论分页筛选、下架、恢复、删除、回复与操作历史
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/comment")
public class BlogCommentController extends BaseController
{
    @Autowired
    private BlogCommentService commentService;

    /**
     * 分页查询评论列表
     * @param keyword 内容或昵称关键字
     * @param status 评论状态（1展示中 2已下架 3已撤回 4已删除）
     * @param articleId 文章 ID
     * @return 评论分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:comment:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Integer status,
                              @RequestParam(required = false) Long articleId)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        query.put("status", status);
        query.put("articleId", articleId);
        startPage();
        List<Map<String, Object>> list = commentService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 下架评论
     * @param id 评论 ID
     * @param body 含可选 reason
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:comment:audit')")
    @PutMapping("/{id}/takedown")
    public AjaxResult takedown(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body)
    {
        String reason = body == null || body.get("reason") == null ? "" : String.valueOf(body.get("reason"));
        return toAjax(commentService.takedown(id, reason));
    }

    /**
     * 恢复评论展示
     * @param id 评论 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:comment:audit')")
    @PutMapping("/{id}/restore")
    public AjaxResult restore(@PathVariable Long id)
    {
        return toAjax(commentService.restore(id));
    }

    /**
     * 删除评论（逻辑删除）
     * @param id 评论 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:comment:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(commentService.deleteByAdmin(id));
    }

    /**
     * 管理员回复评论
     * @param id 评论 ID
     * @param body 含 content
     * @return 新回复评论 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:comment:reply')")
    @PostMapping("/{id}/reply")
    public AjaxResult reply(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        String content = body == null || body.get("content") == null ? "" : String.valueOf(body.get("content"));
        return AjaxResult.success(commentService.reply(id, content));
    }

    /**
     * 评论操作历史
     * @param id 评论 ID
     * @return 历史记录列表
     */
    @PreAuthorize("@ss.hasPermi('blog:comment:query')")
    @GetMapping("/{id}/history")
    public AjaxResult history(@PathVariable Long id)
    {
        return AjaxResult.success(commentService.history(id));
    }
}

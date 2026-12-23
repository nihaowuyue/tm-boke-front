package com.blog.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @file 评论保存请求参数
 * @desc 文章 ID 与内容必填，parentId 为 0 表示顶层评论
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
public class CommentSaveRequest {

    @NotNull(message = "文章 ID 不能为空")
    private Long articleId;
    private Long parentId = 0L;
    @NotBlank(message = "评论内容不能为空")
    private String content;

    public Long getArticleId() { return articleId; }
    public void setArticleId(Long articleId) { this.articleId = articleId; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}

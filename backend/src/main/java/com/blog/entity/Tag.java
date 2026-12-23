package com.blog.entity;

/**
 * @file 标签实体
 * @desc 对应 tag 表，articleCount 为标签云热度字段
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
public class Tag {

    private Long id;
    private String name;
    private String slug;
    private Integer articleCount;
    private String createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public Integer getArticleCount() { return articleCount; }
    public void setArticleCount(Integer articleCount) { this.articleCount = articleCount; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}

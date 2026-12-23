package com.blog.entity;

/**
 * @file 分类实体
 * @desc 对应 category 表
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
public class Category {

    private Long id;
    private String name;
    private String slug;
    private String description;
    private Integer sort;
    private String createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}

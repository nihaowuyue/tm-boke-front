package com.blog.dto;

/**
 * @file 文章查询参数
 * @desc 前台筛选与后台列表共用，page/pageSize 由后端分页插件处理
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
public class ArticleQuery {

    /** 页码，从 1 开始 */
    private int page = 1;
    /** 每页条数，最大 50 */
    private int pageSize = 10;
    private Long categoryId;
    private Long tagId;
    private String keyword;
    /** 排序：latest / hot / recommend */
    private String sort = "latest";
    /** 状态：不传时前台只查已发布，后台可传 0/1/2 */
    private Integer status;

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}

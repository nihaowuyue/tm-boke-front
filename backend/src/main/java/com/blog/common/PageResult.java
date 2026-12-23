package com.blog.common;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * @file 统一分页响应
 * @desc 返回 {page,pageSize,total,list}，限制最大页码由后端分页插件处理
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 * @param <T> 列表元素类型
 */
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private int page;
    private int pageSize;
    private long total;
    private List<T> list;

    public PageResult() {
    }

    public PageResult(int page, int pageSize, long total, List<T> list) {
        this.page = page;
        this.pageSize = pageSize;
        this.total = total;
        this.list = list == null ? Collections.emptyList() : list;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }
}

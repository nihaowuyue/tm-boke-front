package com.blog.controller.web;

import com.blog.common.PageResult;
import com.blog.common.Result;
import com.blog.dto.ArticleQuery;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.Tag;
import com.blog.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @file 前台文章接口
 * @desc 列表、详情、相关推荐、归档、分类标签、搜索、上一篇下一篇
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 文章列表
     * @param query 筛选与分页参数
     * @return 分页文章
     */
    @GetMapping("/articles")
    public Result<PageResult<Article>> list(ArticleQuery query) {
        query.setStatus(1);
        return Result.success(articleService.getArticlePage(query));
    }

    /**
     * 文章详情
     * @param id 文章 ID
     * @return 文章详情
     */
    @GetMapping("/articles/{id}")
    public Result<Article> detail(@PathVariable Long id) {
        return Result.success(articleService.getPublicDetail(id));
    }

    /**
     * 上一篇下一篇
     * @param id 文章 ID
     * @return prev / next
     */
    @GetMapping("/articles/{id}/neighbors")
    public Result<Map<String, Object>> neighbors(@PathVariable Long id) {
        return Result.success(articleService.getNeighbors(id));
    }

    /**
     * 相关推荐
     * @param id 文章 ID
     * @return 推荐文章
     */
    @GetMapping("/articles/{id}/related")
    public Result<List<Article>> related(@PathVariable Long id) {
        return Result.success(articleService.getRelated(id));
    }

    /**
     * 搜索文章
     * @param keyword 关键词
     * @param page 页码
     * @param pageSize 每页条数
     * @return 分页文章
     */
    @GetMapping("/search")
    public Result<PageResult<Article>> search(@RequestParam String keyword,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int pageSize) {
        ArticleQuery query = new ArticleQuery();
        query.setKeyword(keyword);
        query.setPage(page);
        query.setPageSize(pageSize);
        query.setStatus(1);
        return Result.success(articleService.getArticlePage(query));
    }

    /**
     * 文章归档
     * @return 文章列表
     */
    @GetMapping("/archive")
    public Result<List<Article>> archive() {
        return Result.success(articleService.getArchive());
    }

    /**
     * 分类列表
     * @return 分类
     */
    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.success(articleService.getCategories());
    }

    /**
     * 标签列表
     * @return 标签
     */
    @GetMapping("/tags")
    public Result<List<Tag>> tags() {
        return Result.success(articleService.getTags());
    }
}

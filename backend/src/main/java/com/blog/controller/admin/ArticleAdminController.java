package com.blog.controller.admin;

import com.blog.common.PageResult;
import com.blog.common.Result;
import com.blog.dto.ArticleQuery;
import com.blog.dto.ArticleSaveRequest;
import com.blog.entity.Article;
import com.blog.service.ArticleService;
import com.blog.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

/**
 * @file 后台文章接口
 * @desc 文章分页列表、新建、编辑、删除、状态变更
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin/articles")
@Validated
public class ArticleAdminController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private EmailService emailService;

    /**
     * 后台文章列表
     * @param query 筛选与分页参数
     * @return 分页文章
     */
    @GetMapping
    public Result<PageResult<Article>> list(ArticleQuery query) {
        return Result.success(articleService.getArticlePage(query));
    }

    /**
     * 后台查询文章详情，不累加阅读数
     * @param id 文章 ID
     * @return 文章详情
     */
    @GetMapping("/{id}")
    public Result<Article> detail(@PathVariable Long id) {
        return Result.success(articleService.findById(id));
    }

    /**
     * 新建文章
     * @param request 文章参数
     * @return 新文章 ID
     */
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ArticleSaveRequest request, HttpServletRequest httpRequest) {
        Long id = articleService.create(request);
        if (request.getStatus() != null && request.getStatus() == 1) {
            notifyNewArticle(id, baseUrl(httpRequest));
        }
        return Result.success(id);
    }

    /**
     * 编辑文章
     * @param id 文章 ID
     * @param request 文章参数
     * @return void
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ArticleSaveRequest request, HttpServletRequest httpRequest) {
        Integer before = articleService.findById(id).getStatus();
        articleService.update(id, request);
        if (request.getStatus() != null && request.getStatus() == 1 && (before == null || before != 1)) {
            notifyNewArticle(id, baseUrl(httpRequest));
        }
        return Result.success(null);
    }

    /**
     * 删除文章
     * @param id 文章 ID
     * @return void
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return Result.success(null);
    }

    /**
     * 状态变更：草稿 / 发布 / 下线
     * @param id 文章 ID
     * @param body 请求体，包含 status
     * @return void
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body, HttpServletRequest httpRequest) {
        ArticleSaveRequest request = new ArticleSaveRequest();
        Article current = articleService.findById(id);
        Integer before = current.getStatus();
        request.setTitle(current.getTitle());
        request.setContent(current.getContent());
        request.setSummary(current.getSummary());
        request.setCover(current.getCover());
        request.setCategoryId(current.getCategoryId());
        request.setSlug(current.getSlug());
        request.setIsTop(current.getIsTop());
        request.setIsRecommend(current.getIsRecommend());
        request.setAllowComment(current.getAllowComment());
        request.setTagNames(current.getTagNames());
        request.setStatus(body == null ? null : body.get("status"));
        articleService.update(id, request);
        if (request.getStatus() != null && request.getStatus() == 1 && (before == null || before != 1)) {
            notifyNewArticle(id, baseUrl(httpRequest));
        }
        return Result.success(null);
    }

    /** 文章首次发布时异步群发邮件通知 */
    private void notifyNewArticle(Long id, String baseUrl) {
        Article article = articleService.findById(id);
        if (article != null) {
            emailService.notifyNewArticle(id, article.getTitle(), article.getSummary(), baseUrl);
        }
    }

    /** 从请求拼出站点根地址，兼容 Nginx 反代 */
    private String baseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String host = request.getServerName();
        int port = request.getServerPort();
        boolean defaultPort = ("http".equals(scheme) && port == 80)
                || ("https".equals(scheme) && port == 443);
        return scheme + "://" + host + (defaultPort ? "" : ":" + port);
    }
}

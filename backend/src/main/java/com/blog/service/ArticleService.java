package com.blog.service;

import com.blog.common.BusinessException;
import com.blog.common.PageResult;
import com.blog.common.ResultCode;
import com.blog.dto.ArticleQuery;
import com.blog.dto.ArticleSaveRequest;
import com.blog.entity.Article;
import com.blog.entity.Category;
import com.blog.entity.Tag;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CategoryMapper;
import com.blog.mapper.TagMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @file 文章业务服务
 * @desc 文章分页、详情、归档、相关推荐、新建编辑删除
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class ArticleService {

    /** 每页最大条数，防止深分页与大页查询 */
    private static final int MAX_PAGE_SIZE = 50;

    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private TagMapper tagMapper;

    /**
     * 分页查询文章，前台与后台共用
     * @param query 查询参数
     * @return 分页结果
     */
    public PageResult<Article> getArticlePage(ArticleQuery query) {
        int page = Math.max(query.getPage(), 1);
        int pageSize = Math.min(Math.max(query.getPageSize(), 1), MAX_PAGE_SIZE);
        query.setPage(page);
        query.setPageSize(pageSize);

        PageHelper.startPage(page, pageSize);
        List<Article> list = articleMapper.selectArticleList(query);
        PageInfo<Article> pageInfo = new PageInfo<>(list);
        fillMeta(list);
        return new PageResult<>(page, pageSize, pageInfo.getTotal(), list);
    }

    /**
     * 前台公开查询文章详情：仅允许已发布文章，阅读量由去重上报接口统一累加
     * @param id 文章 ID
     * @return 已发布文章详情
     */
    public Article getPublicDetail(Long id) {
        Article article = findById(id);
        if (!Integer.valueOf(1).equals(article.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在或未发布");
        }
        return article;
    }

    /**
     * 按 ID 查询文章，不累加阅读数
     * @param id 文章 ID
     * @return 文章详情
     */
    public Article findById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        fillMeta(Collections.singletonList(article));
        return article;
    }

    /**
     * 查询上一篇下一篇
     * @param id 当前文章 ID
     * @return prev / next
     */
    public Map<String, Object> getNeighbors(Long id) {
        Map<String, Object> neighbors = new HashMap<>();
        neighbors.put("prev", articleMapper.selectPrev(id));
        neighbors.put("next", articleMapper.selectNext(id));
        return neighbors;
    }

    /**
     * 查询文章归档
     * @return 文章列表，前端按年月分组
     */
    public List<Article> getArchive() {
        return articleMapper.selectArchive();
    }

    /**
     * 查询相关推荐
     * @param id 当前文章 ID
     * @return 推荐文章
     */
    public List<Article> getRelated(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            return Collections.emptyList();
        }
        List<Article> related = articleMapper.selectRelated(article.getCategoryId(), id);
        fillMeta(related);
        return related;
    }

    /**
     * 查询全部分类
     * @return 分类列表
     */
    public List<Category> getCategories() {
        return categoryMapper.selectAll();
    }

    /**
     * 查询全部标签
     * @return 标签列表
     */
    public List<Tag> getTags() {
        return tagMapper.selectAll();
    }

    /**
     * 新建文章
     * @param request 保存参数
     * @return 新文章 ID
     */
    public Long create(ArticleSaveRequest request) {
        Article article = new Article();
        copyToEntity(request, article);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCommentCount(0);
        articleMapper.insert(article);
        saveTags(article.getId(), request.getTagNames());
        return article.getId();
    }

    /**
     * 编辑文章
     * @param id 文章 ID
     * @param request 保存参数
     * @return void
     */
    public void update(Long id, ArticleSaveRequest request) {
        Article exists = articleMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        Article article = new Article();
        article.setId(id);
        // 保留原发布时间，避免编辑或状态变更时覆盖为当前时间
        article.setPublishedAt(exists.getPublishedAt());
        copyToEntity(request, article);
        articleMapper.update(article);
        tagMapper.deleteArticleTags(id);
        saveTags(id, request.getTagNames());
    }

    /**
     * 删除文章
     * @param id 文章 ID
     * @return void
     */
    public void delete(Long id) {
        articleMapper.deleteById(id);
        tagMapper.deleteArticleTags(id);
    }

    private void copyToEntity(ArticleSaveRequest request, Article article) {
        article.setTitle(request.getTitle());
        article.setSummary(request.getSummary());
        article.setContent(request.getContent());
        article.setCover(request.getCover());
        article.setCategoryId(request.getCategoryId());
        article.setSlug(request.getSlug());
        article.setStatus(request.getStatus() == null ? 0 : request.getStatus());
        article.setIsTop(request.getIsTop() != null && request.getIsTop());
        article.setIsRecommend(request.getIsRecommend() != null && request.getIsRecommend());
        article.setAllowComment(request.getAllowComment() == null || request.getAllowComment());
        if (article.getStatus() == 1 && article.getPublishedAt() == null) {
            article.setPublishedAt(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        }
    }

    private void saveTags(Long articleId, List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return;
        }
        for (String rawName : tagNames) {
            String name = rawName == null ? "" : rawName.trim();
            if (name.isEmpty()) {
                continue;
            }
            Tag tag = tagMapper.selectByName(name);
            if (tag == null) {
                tag = new Tag();
                tag.setName(name);
                tag.setSlug(name.toLowerCase().replaceAll("\\s+", "-"));
                tagMapper.insert(tag);
            }
            tagMapper.insertArticleTag(articleId, tag.getId());
        }
    }

    private void fillMeta(List<Article> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (Article article : list) {
            if (article.getCategoryId() != null) {
                Category category = categoryMapper.selectById(article.getCategoryId());
                article.setCategoryName(category == null ? "" : category.getName());
            }
            List<Tag> tags = tagMapper.selectByArticleId(article.getId());
            List<String> names = new ArrayList<>();
            for (Tag tag : tags) {
                names.add(tag.getName());
            }
            article.setTagNames(names);
        }
    }
}

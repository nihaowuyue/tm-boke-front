package com.ruoyi.blog.service;

import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.blog.mapper.BlogArticleMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 博客文章 Service
 * @desc 文章增删改查、状态流转、回收站、标签关联、导入导出与版本快照回滚
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogArticleService
{
    @Autowired
    private BlogArticleMapper articleMapper;

    /**
     * 分页查询文章（status 为空时只查草稿与已发布，不含回收站 status=2；配合 startPage）
     * @param query 查询条件（keyword、status、categoryId）
     * @return 文章列表
     * @example blogArticleService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return articleMapper.selectList(query);
    }

    /**
     * 查询文章详情并附带 tagNames 标签名数组
     * @param id 文章 ID
     * @return 文章详情
     * @example blogArticleService.detail(1L)
     */
    public Map<String, Object> detail(Long id)
    {
        Map<String, Object> article = articleMapper.selectById(id);
        if (article == null)
        {
            throw new ServiceException("文章不存在");
        }
        article.put("tagNames", articleMapper.selectTagNames(id));
        return article;
    }

    /**
     * 新建文章并保存标签关联
     * @param body 文章字段
     * @return 新文章 ID
     * @example blogArticleService.createArticle(body)
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createArticle(Map<String, Object> body)
    {
        normalizeForInsert(body, null);
        articleMapper.insert(body);
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        saveTags(id, body.get("tagNames"));
        return id;
    }

    /**
     * 修改文章并重建标签关联（保留原发布时间，首次发布补当前时间）
     * @param id 文章 ID
     * @param body 文章字段
     * @return 影响行数
     * @example blogArticleService.updateArticle(1L, body)
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateArticle(Long id, Map<String, Object> body)
    {
        Map<String, Object> exists = articleMapper.selectById(id);
        if (exists == null)
        {
            throw new ServiceException("文章不存在");
        }
        Object originalPublishedAt = exists.get("publishedAt");
        normalizeForInsert(body, originalPublishedAt);
        body.put("id", id);
        int rows = articleMapper.update(body);
        articleMapper.deleteArticleTags(id);
        saveTags(id, body.get("tagNames"));
        return rows;
    }

    /**
     * 修改文章状态（0草稿 1发布 2下线）
     * @param id 文章 ID
     * @param status 目标状态
     * @return 影响行数
     * @example blogArticleService.updateStatus(1L, 1)
     */
    public int updateStatus(Long id, Integer status)
    {
        if (status == null || (status != 0 && status != 1 && status != 2))
        {
            throw new ServiceException("非法的文章状态");
        }
        return articleMapper.updateStatus(id, status);
    }

    /**
     * 修改置顶、推荐、允许评论开关（值为 0 或 1）
     * @param id 文章 ID
     * @param body 含 isTop、isRecommend、allowComment
     * @return 影响行数
     * @example blogArticleService.updateFlags(1L, body)
     */
    public int updateFlags(Long id, Map<String, Object> body)
    {
        body.put("id", id);
        body.put("isTop", toInt01(body.get("isTop")));
        body.put("isRecommend", toInt01(body.get("isRecommend")));
        body.put("allowComment", body.get("allowComment") == null ? 1 : toInt01(body.get("allowComment")));
        return articleMapper.updateFlags(body);
    }

    /**
     * 彻底删除文章及其标签关联、版本、评论（回收站中执行）
     * @param id 文章 ID
     * @return 影响行数
     * @example blogArticleService.purge(1L)
     */
    @Transactional(rollbackFor = Exception.class)
    public int purge(Long id)
    {
        articleMapper.deleteArticleTags(id);
        articleMapper.deleteCommentsByArticleId(id);
        articleMapper.deleteVersionsByArticleId(id);
        return articleMapper.purge(id);
    }

    /**
     * 导出全部文章基础字段 JSON
     * @return 文章导出列表
     * @example blogArticleService.exportArticles()
     */
    public List<Map<String, Object>> exportArticles()
    {
        return articleMapper.selectExportList();
    }

    /**
     * 批量导入文章 JSON 数组
     * @param items 文章数组（含 title、content 等）
     * @return 成功导入条数
     * @example blogArticleService.importArticles(items)
     */
    @Transactional(rollbackFor = Exception.class)
    public int importArticles(List<Map<String, Object>> items)
    {
        if (items == null || items.isEmpty())
        {
            throw new ServiceException("导入文件内容为空");
        }
        int count = 0;
        for (Map<String, Object> item : items)
        {
            createArticle(new HashMap<>(item));
            count++;
        }
        return count;
    }

    /**
     * 查询文章版本历史
     * @param articleId 文章 ID
     * @return 版本列表
     * @example blogArticleService.versions(1L)
     */
    public List<Map<String, Object>> versions(Long articleId)
    {
        return articleMapper.selectVersions(articleId);
    }

    /**
     * 以数据库当前文章内容保存一份新版本快照
     * @param articleId 文章 ID
     * @return 新版本记录 ID
     * @example blogArticleService.saveVersion(1L)
     */
    public Long saveVersion(Long articleId)
    {
        Map<String, Object> article = articleMapper.selectById(articleId);
        if (article == null)
        {
            throw new ServiceException("文章不存在");
        }
        Map<String, Object> versionRow = new HashMap<>();
        versionRow.put("articleId", articleId);
        versionRow.put("version", articleMapper.selectMaxVersion(articleId) + 1);
        versionRow.put("title", article.get("title"));
        versionRow.put("summary", article.get("summary"));
        versionRow.put("content", article.get("content"));
        articleMapper.insertVersion(versionRow);
        return Long.valueOf(String.valueOf(versionRow.get("id")));
    }

    /**
     * 回滚文章标题、摘要、正文到指定版本快照
     * @param versionId 版本记录 ID
     * @return 影响行数
     * @example blogArticleService.rollback(10L)
     */
    @Transactional(rollbackFor = Exception.class)
    public int rollback(Long versionId)
    {
        Map<String, Object> versionRow = articleMapper.selectVersionById(versionId);
        if (versionRow == null)
        {
            throw new ServiceException("版本记录不存在");
        }
        return articleMapper.rollbackArticle(versionRow);
    }

    /**
     * 规范化插入/更新参数，保证 NOT NULL 列都有明确值
     * @param body 原始参数
     * @param originalPublishedAt 原文章发布时间（新建传 null）
     * @return void
     */
    private void normalizeForInsert(Map<String, Object> body, Object originalPublishedAt)
    {
        String title = body.get("title") == null ? "" : String.valueOf(body.get("title")).trim();
        String content = body.get("content") == null ? "" : String.valueOf(body.get("content"));
        if (title.isEmpty() || content.trim().isEmpty())
        {
            throw new ServiceException("文章标题与正文不能为空");
        }
        int status = body.get("status") == null ? 0 : Integer.parseInt(String.valueOf(body.get("status")));
        body.put("title", title);
        body.put("summary", body.get("summary") == null ? "" : String.valueOf(body.get("summary")));
        body.put("content", content);
        body.put("cover", body.get("cover") == null ? "" : String.valueOf(body.get("cover")));
        Object categoryId = body.get("categoryId");
        body.put("categoryId", categoryId == null || String.valueOf(categoryId).isEmpty() ? null : Long.valueOf(String.valueOf(categoryId)));
        body.put("slug", body.get("slug") == null ? "" : String.valueOf(body.get("slug")).trim());
        body.put("status", status);
        body.put("isTop", toInt01(body.get("isTop")));
        body.put("isRecommend", toInt01(body.get("isRecommend")));
        body.put("allowComment", body.get("allowComment") == null ? 1 : toInt01(body.get("allowComment")));
        Date publishedAt = null;
        if (status == 1)
        {
            publishedAt = originalPublishedAt instanceof Date ? (Date) originalPublishedAt : new Date();
        }
        body.put("publishedAt", publishedAt);
    }

    /**
     * 保存文章标签：按名称复用已有标签或自动创建新标签
     * @param articleId 文章 ID
     * @param tagNamesObj 标签名列表（List<String> 或逗号分隔字符串）
     * @return void
     */
    private void saveTags(Long articleId, Object tagNamesObj)
    {
        Set<String> names = new LinkedHashSet<>();
        if (tagNamesObj instanceof List)
        {
            for (Object item : (List<?>) tagNamesObj)
            {
                if (item != null && !String.valueOf(item).trim().isEmpty())
                {
                    names.add(String.valueOf(item).trim());
                }
            }
        }
        else if (tagNamesObj != null)
        {
            for (String part : String.valueOf(tagNamesObj).split("[,，]"))
            {
                if (!part.trim().isEmpty())
                {
                    names.add(part.trim());
                }
            }
        }
        for (String name : names)
        {
            String slug = name.toLowerCase().replaceAll("\\s+", "-");
            articleMapper.insertTagIgnore(name, slug);
            Long tagId = articleMapper.selectTagIdByName(name);
            if (tagId != null)
            {
                articleMapper.insertArticleTag(articleId, tagId);
            }
        }
    }

    private int toInt01(Object value)
    {
        if (value == null)
        {
            return 0;
        }
        if (value instanceof Boolean)
        {
            return (Boolean) value ? 1 : 0;
        }
        String text = String.valueOf(value).trim();
        return ("1".equals(text) || "true".equalsIgnoreCase(text)) ? 1 : 0;
    }
}

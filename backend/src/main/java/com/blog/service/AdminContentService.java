package com.blog.service;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @file 后台内容管理服务
 * @desc 分类、标签、独立页面、文章版本、回收站、文章标记、导入导出与展示型内容管理，多步写入统一事务
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class AdminContentService {

    @Autowired
    private Db db;

    /**
     * 查询全部分类
     * @return 分类列表
     * @example adminContentService.listCategories()
     */
    public List<Map<String, Object>> listCategories() {
        return db.list("SELECT * FROM category ORDER BY sort ASC, id ASC");
    }

    /**
     * 新增分类
     * @param body 分类字段（name/slug/description/sort）
     * @return 新分类 ID
     * @example adminContentService.addCategory(body)
     */
    public Long addCategory(Map<String, Object> body) {
        String name = text(body, "name");
        String slug = text(body, "slug");
        if (name.isEmpty() || slug.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分类名称与标识不能为空");
        }
        return db.insert("INSERT INTO category(name, slug, description, sort) VALUES (?, ?, ?, ?)",
                name, slug, text(body, "description"), intVal(body, "sort"));
    }

    /**
     * 更新分类
     * @param id 分类 ID
     * @param body 分类字段
     * @example adminContentService.updateCategory(1L, body)
     */
    public void updateCategory(Long id, Map<String, Object> body) {
        db.update("UPDATE category SET name = ?, slug = ?, description = ?, sort = ? WHERE id = ?",
                text(body, "name"), text(body, "slug"), text(body, "description"), intVal(body, "sort"), id);
    }

    /**
     * 删除分类并将原属文章归为未分类
     * @param id 分类 ID
     * @example adminContentService.deleteCategory(1L)
     */
    public void deleteCategory(Long id) {
        db.update("UPDATE article SET category_id = NULL WHERE category_id = ?", id);
        db.update("DELETE FROM category WHERE id = ?", id);
    }

    /**
     * 查询全部标签
     * @return 标签列表
     * @example adminContentService.listTags()
     */
    public List<Map<String, Object>> listTags() {
        return db.list("SELECT * FROM tag ORDER BY id ASC");
    }

    /**
     * 新增标签
     * @param body 标签字段（name/slug）
     * @return 新标签 ID
     * @example adminContentService.addTag(body)
     */
    public Long addTag(Map<String, Object> body) {
        String name = text(body, "name");
        String slug = text(body, "slug");
        if (name.isEmpty() || slug.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "标签名称与标识不能为空");
        }
        return db.insert("INSERT INTO tag(name, slug) VALUES (?, ?)", name, slug);
    }

    /**
     * 更新标签
     * @param id 标签 ID
     * @param body 标签字段
     * @example adminContentService.updateTag(1L, body)
     */
    public void updateTag(Long id, Map<String, Object> body) {
        db.update("UPDATE tag SET name = ?, slug = ? WHERE id = ?", text(body, "name"), text(body, "slug"), id);
    }

    /**
     * 删除标签并清理文章关联
     * @param id 标签 ID
     * @example adminContentService.deleteTag(1L)
     */
    public void deleteTag(Long id) {
        db.update("DELETE FROM article_tag WHERE tag_id = ?", id);
        db.update("DELETE FROM tag WHERE id = ?", id);
    }

    /**
     * 合并标签：将 sourceId 的关联迁移到 targetId 后删除 sourceId
     * @param body 含 sourceId、targetId
     * @example adminContentService.mergeTag(body)
     */
    public void mergeTag(Map<String, Object> body) {
        Long sourceId = longVal(body, "sourceId");
        Long targetId = longVal(body, "targetId");
        if (sourceId == null || targetId == null || sourceId.equals(targetId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择两个不同的标签");
        }
        db.update("INSERT IGNORE INTO article_tag(article_id, tag_id) SELECT article_id, ? FROM article_tag WHERE tag_id = ?",
                targetId, sourceId);
        db.update("DELETE FROM article_tag WHERE tag_id = ?", sourceId);
        db.update("DELETE FROM tag WHERE id = ?", sourceId);
    }

    /**
     * 查询独立页面列表
     * @return 独立页面列表
     * @example adminContentService.listPages()
     */
    public List<Map<String, Object>> listPages() {
        return db.list("SELECT * FROM page ORDER BY id ASC");
    }

    /**
     * 新增独立页面
     * @param body 页面字段（slug/title/content/status）
     * @return 新页面 ID
     * @example adminContentService.addPage(body)
     */
    public Long addPage(Map<String, Object> body) {
        String slug = text(body, "slug");
        String title = text(body, "title");
        if (slug.isEmpty() || title.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "页面标识与标题不能为空");
        }
        int status = body == null || body.get("status") == null ? 1 : intVal(body, "status");
        return db.insert("INSERT INTO page(slug, title, content, status) VALUES (?, ?, ?, ?)",
                slug, title, text(body, "content"), status);
    }

    /**
     * 更新独立页面
     * @param id 页面 ID
     * @param body 页面字段
     * @example adminContentService.updatePage(1L, body)
     */
    public void updatePage(Long id, Map<String, Object> body) {
        db.update("UPDATE page SET slug = ?, title = ?, content = ?, status = ? WHERE id = ?",
                text(body, "slug"), text(body, "title"), text(body, "content"), intVal(body, "status"), id);
    }

    /**
     * 删除独立页面
     * @param id 页面 ID
     * @example adminContentService.deletePage(1L)
     */
    public void deletePage(Long id) {
        db.update("DELETE FROM page WHERE id = ?", id);
    }

    /**
     * 查询文章版本历史
     * @param articleId 文章 ID
     * @return 版本列表
     * @example adminContentService.versions(1L)
     */
    public List<Map<String, Object>> versions(Long articleId) {
        return db.list("SELECT * FROM article_version WHERE article_id = ? ORDER BY version DESC", articleId);
    }

    /**
     * 保存文章版本快照
     * @param articleId 文章 ID
     * @return 新版本记录 ID
     * @example adminContentService.saveVersion(1L)
     */
    public Long saveVersion(Long articleId) {
        Map<String, Object> article = db.one("SELECT * FROM article WHERE id = ?", articleId);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在");
        }
        Integer max = db.scalar("SELECT COALESCE(MAX(version), 0) FROM article_version WHERE article_id = ?",
                Integer.class, articleId);
        int next = (max == null ? 0 : max) + 1;
        return db.insert("INSERT INTO article_version(article_id, version, title, summary, content) "
                        + "VALUES (?, ?, ?, ?, ?)", articleId, next,
                article.get("title"), article.get("summary"), article.get("content"));
    }

    /**
     * 回滚文章到指定版本快照
     * @param body 含 versionId
     * @example adminContentService.rollback(body)
     */
    public void rollback(Map<String, Object> body) {
        Long versionId = longVal(body, "versionId");
        Map<String, Object> version = db.one("SELECT * FROM article_version WHERE id = ?", versionId);
        if (version == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "版本不存在");
        }
        db.update("UPDATE article SET title = ?, summary = ?, content = ? WHERE id = ?",
                version.get("title"), version.get("summary"), version.get("content"), version.get("articleId"));
    }

    /**
     * 查询回收站（status=2 下线文章）
     * @return 下线文章列表
     * @example adminContentService.trash()
     */
    public List<Map<String, Object>> trash() {
        return db.list("SELECT * FROM article WHERE status = 2 ORDER BY update_time DESC LIMIT 200");
    }

    /**
     * 从回收站恢复文章发布
     * @param id 文章 ID
     * @example adminContentService.restore(1L)
     */
    public void restore(Long id) {
        db.update("UPDATE article SET status = 1 WHERE id = ?", id);
    }

    /**
     * 彻底删除文章及其标签、版本与评论关联
     * @param id 文章 ID
     * @example adminContentService.purge(1L)
     */
    public void purge(Long id) {
        db.update("DELETE FROM article_tag WHERE article_id = ?", id);
        db.update("DELETE FROM article_version WHERE article_id = ?", id);
        db.update("DELETE FROM comment WHERE article_id = ?", id);
        db.update("DELETE FROM article WHERE id = ?", id);
    }

    /**
     * 置顶/推荐/评论开关设置
     * @param id 文章 ID
     * @param body 含 isTop、isRecommend、allowComment
     * @example adminContentService.updateFlags(1L, body)
     */
    public void updateFlags(Long id, Map<String, Object> body) {
        db.update("UPDATE article SET is_top = ?, is_recommend = ?, allow_comment = ? WHERE id = ?",
                boolVal(body, "isTop"), boolVal(body, "isRecommend"), boolVal(body, "allowComment"), id);
    }

    /**
     * 导出全部文章为 JSON 数组
     * @return 文章导出列表
     * @example adminContentService.exportArticles()
     */
    public List<Map<String, Object>> exportArticles() {
        return db.list("SELECT title, summary, content, cover, slug, status FROM article ORDER BY id ASC");
    }

    /**
     * 批量导入文章
     * @param items 文章列表
     * @return 成功导入条数
     * @example adminContentService.importArticles(items)
     */
    public Integer importArticles(List<Map<String, Object>> items) {
        int count = 0;
        if (items != null) {
            for (Map<String, Object> item : items) {
                String title = text(item, "title");
                if (title.isEmpty()) {
                    continue;
                }
                db.insert("INSERT INTO article(title, summary, content, cover, slug, status) VALUES (?, ?, ?, ?, ?, ?)",
                        title, text(item, "summary"), text(item, "content"), text(item, "cover"),
                        text(item, "slug"), intVal(item, "status"));
                count++;
            }
        }
        return count;
    }

    /**
     * 展示型内容管理列表（说说/相册/专栏/项目）
     * @param type 类型，空则查全部
     * @return 内容列表
     * @example adminContentService.contentList("moment")
     */
    public List<Map<String, Object>> contentList(String type) {
        if (type == null || type.isEmpty()) {
            return db.list("SELECT * FROM content_item ORDER BY type, sort ASC, id DESC");
        }
        return db.list("SELECT * FROM content_item WHERE type = ? ORDER BY sort ASC, id DESC", type);
    }

    /**
     * 新增展示型内容
     * @param body 内容字段
     * @return 新内容 ID
     * @example adminContentService.addContent(body)
     */
    public Long addContent(Map<String, Object> body) {
        return db.insert("INSERT INTO content_item(type, title, content, image_url, link_url, extra_json, sort, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                text(body, "type"), text(body, "title"), text(body, "content"), text(body, "imageUrl"),
                text(body, "linkUrl"), text(body, "extraJson"), intVal(body, "sort"), intVal(body, "status"));
    }

    /**
     * 更新展示型内容
     * @param id 内容 ID
     * @param body 内容字段
     * @example adminContentService.updateContent(1L, body)
     */
    public void updateContent(Long id, Map<String, Object> body) {
        db.update("UPDATE content_item SET type = ?, title = ?, content = ?, image_url = ?, link_url = ?, "
                        + "extra_json = ?, sort = ?, status = ? WHERE id = ?",
                text(body, "type"), text(body, "title"), text(body, "content"), text(body, "imageUrl"),
                text(body, "linkUrl"), text(body, "extraJson"), intVal(body, "sort"), intVal(body, "status"), id);
    }

    /**
     * 删除展示型内容
     * @param id 内容 ID
     * @example adminContentService.deleteContent(1L)
     */
    public void deleteContent(Long id) {
        db.update("DELETE FROM content_item WHERE id = ?", id);
    }

    /** 读取字符串字段 */
    private String text(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }

    /** 读取整数字段，默认 0 */
    private int intVal(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        if (value == null || String.valueOf(value).isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** 读取长整数字段 */
    private Long longVal(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        if (value == null || String.valueOf(value).isEmpty()) {
            return null;
        }
        return Long.valueOf(String.valueOf(value));
    }

    /** 读取布尔字段并转为 0/1 */
    private int boolVal(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return Boolean.TRUE.equals(value) || "true".equals(String.valueOf(value)) || "1".equals(String.valueOf(value)) ? 1 : 0;
    }
}

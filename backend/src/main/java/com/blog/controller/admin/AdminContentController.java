package com.blog.controller.admin;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.Result;
import com.blog.common.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @file 后台内容管理接口
 * @desc 分类、标签、独立页面、文章版本、回收站、文章标记、导入导出、展示型内容
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin")
public class AdminContentController {

    @Autowired
    private Db db;

    /** 查询全部分类 */
    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> categories() {
        return Result.success(db.list("SELECT * FROM category ORDER BY sort ASC, id ASC"));
    }

    /** 新增分类 */
    @PostMapping("/categories")
    public Result<Long> addCategory(@RequestBody Map<String, Object> body) {
        String name = text(body, "name");
        String slug = text(body, "slug");
        if (name.isEmpty() || slug.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分类名称与标识不能为空");
        }
        return Result.success(db.insert("INSERT INTO category(name, slug, description, sort) VALUES (?, ?, ?, ?)",
                name, slug, text(body, "description"), intVal(body, "sort")));
    }

    /** 编辑分类 */
    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        db.update("UPDATE category SET name = ?, slug = ?, description = ?, sort = ? WHERE id = ?",
                text(body, "name"), text(body, "slug"), text(body, "description"), intVal(body, "sort"), id);
        return Result.success(null);
    }

    /** 删除分类 */
    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        db.update("UPDATE article SET category_id = NULL WHERE category_id = ?", id);
        db.update("DELETE FROM category WHERE id = ?", id);
        return Result.success(null);
    }

    /** 查询全部标签 */
    @GetMapping("/tags")
    public Result<List<Map<String, Object>>> tags() {
        return Result.success(db.list("SELECT * FROM tag ORDER BY id ASC"));
    }

    /** 新增标签 */
    @PostMapping("/tags")
    public Result<Long> addTag(@RequestBody Map<String, Object> body) {
        String name = text(body, "name");
        String slug = text(body, "slug");
        if (name.isEmpty() || slug.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "标签名称与标识不能为空");
        }
        return Result.success(db.insert("INSERT INTO tag(name, slug) VALUES (?, ?)", name, slug));
    }

    /** 编辑标签 */
    @PutMapping("/tags/{id}")
    public Result<Void> updateTag(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        db.update("UPDATE tag SET name = ?, slug = ? WHERE id = ?", text(body, "name"), text(body, "slug"), id);
        return Result.success(null);
    }

    /** 删除标签 */
    @DeleteMapping("/tags/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        db.update("DELETE FROM article_tag WHERE tag_id = ?", id);
        db.update("DELETE FROM tag WHERE id = ?", id);
        return Result.success(null);
    }

    /** 合并标签：将 sourceId 的关联迁移到 targetId 后删除 sourceId */
    @PostMapping("/tags/merge")
    public Result<Void> mergeTag(@RequestBody Map<String, Object> body) {
        Long sourceId = longVal(body, "sourceId");
        Long targetId = longVal(body, "targetId");
        if (sourceId == null || targetId == null || sourceId.equals(targetId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择两个不同的标签");
        }
        db.update("INSERT IGNORE INTO article_tag(article_id, tag_id) SELECT article_id, ? FROM article_tag WHERE tag_id = ?",
                targetId, sourceId);
        db.update("DELETE FROM article_tag WHERE tag_id = ?", sourceId);
        db.update("DELETE FROM tag WHERE id = ?", sourceId);
        return Result.success(null);
    }

    /** 查询独立页面 */
    @GetMapping("/pages")
    public Result<List<Map<String, Object>>> pages() {
        return Result.success(db.list("SELECT * FROM page ORDER BY id ASC"));
    }

    /** 新增独立页面 */
    @PostMapping("/pages")
    public Result<Long> addPage(@RequestBody Map<String, Object> body) {
        String slug = text(body, "slug");
        String title = text(body, "title");
        if (slug.isEmpty() || title.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "页面标识与标题不能为空");
        }
        int status = body == null || body.get("status") == null ? 1 : intVal(body, "status");
        return Result.success(db.insert("INSERT INTO page(slug, title, content, status) VALUES (?, ?, ?, ?)",
                slug, title, text(body, "content"), status));
    }

    /** 编辑独立页面 */
    @PutMapping("/pages/{id}")
    public Result<Void> updatePage(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        db.update("UPDATE page SET slug = ?, title = ?, content = ?, status = ? WHERE id = ?",
                text(body, "slug"), text(body, "title"), text(body, "content"), intVal(body, "status"), id);
        return Result.success(null);
    }

    /** 删除独立页面 */
    @DeleteMapping("/pages/{id}")
    public Result<Void> deletePage(@PathVariable Long id) {
        db.update("DELETE FROM page WHERE id = ?", id);
        return Result.success(null);
    }

    /** 查询文章版本历史 */
    @GetMapping("/article-versions/{articleId}")
    public Result<List<Map<String, Object>>> versions(@PathVariable Long articleId) {
        return Result.success(db.list("SELECT * FROM article_version WHERE article_id = ? ORDER BY version DESC", articleId));
    }

    /** 保存文章版本快照 */
    @PostMapping("/article-versions/{articleId}")
    public Result<Long> saveVersion(@PathVariable Long articleId) {
        Map<String, Object> article = db.one("SELECT * FROM article WHERE id = ?", articleId);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在");
        }
        Integer max = db.scalar("SELECT COALESCE(MAX(version), 0) FROM article_version WHERE article_id = ?",
                Integer.class, articleId);
        int next = (max == null ? 0 : max) + 1;
        return Result.success(db.insert("INSERT INTO article_version(article_id, version, title, summary, content) "
                        + "VALUES (?, ?, ?, ?, ?)", articleId, next,
                article.get("title"), article.get("summary"), article.get("content")));
    }

    /** 回滚文章到指定版本 */
    @PostMapping("/article-versions/rollback")
    public Result<Void> rollback(@RequestBody Map<String, Object> body) {
        Long versionId = longVal(body, "versionId");
        Map<String, Object> version = db.one("SELECT * FROM article_version WHERE id = ?", versionId);
        if (version == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "版本不存在");
        }
        db.update("UPDATE article SET title = ?, summary = ?, content = ? WHERE id = ?",
                version.get("title"), version.get("summary"), version.get("content"), version.get("articleId"));
        return Result.success(null);
    }

    /** 查询回收站（status=2 下线文章） */
    @GetMapping("/article-trash")
    public Result<List<Map<String, Object>>> trash() {
        return Result.success(db.list("SELECT * FROM article WHERE status = 2 ORDER BY update_time DESC LIMIT 200"));
    }

    /** 从回收站恢复文章 */
    @PutMapping("/article-trash/{id}/restore")
    public Result<Void> restore(@PathVariable Long id) {
        db.update("UPDATE article SET status = 1 WHERE id = ?", id);
        return Result.success(null);
    }

    /** 彻底删除文章 */
    @DeleteMapping("/article-trash/{id}")
    public Result<Void> purge(@PathVariable Long id) {
        db.update("DELETE FROM article_tag WHERE article_id = ?", id);
        db.update("DELETE FROM article_version WHERE article_id = ?", id);
        db.update("DELETE FROM comment WHERE article_id = ?", id);
        db.update("DELETE FROM article WHERE id = ?", id);
        return Result.success(null);
    }

    /** 置顶/推荐/评论开关设置 */
    @PutMapping("/article-flags/{id}")
    public Result<Void> updateFlags(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        db.update("UPDATE article SET is_top = ?, is_recommend = ?, allow_comment = ? WHERE id = ?",
                boolVal(body, "isTop"), boolVal(body, "isRecommend"), boolVal(body, "allowComment"), id);
        return Result.success(null);
    }

    /** 导出全部文章为 JSON 数组 */
    @GetMapping("/article-export")
    public Result<List<Map<String, Object>>> exportArticles() {
        return Result.success(db.list("SELECT title, summary, content, cover, slug, status FROM article ORDER BY id ASC"));
    }

    /** 批量导入 Markdown 文章 */
    @PostMapping("/article-import")
    public Result<Integer> importArticles(@RequestBody List<Map<String, Object>> items) {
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
        return Result.success(count);
    }

    /** 展示型内容管理列表（说说/相册/专栏/项目） */
    @GetMapping("/content")
    public Result<List<Map<String, Object>>> contentList(@RequestParam(required = false) String type) {
        if (type == null || type.isEmpty()) {
            return Result.success(db.list("SELECT * FROM content_item ORDER BY type, sort ASC, id DESC"));
        }
        return Result.success(db.list("SELECT * FROM content_item WHERE type = ? ORDER BY sort ASC, id DESC", type));
    }

    /** 新增展示型内容 */
    @PostMapping("/content")
    public Result<Long> addContent(@RequestBody Map<String, Object> body) {
        return Result.success(db.insert("INSERT INTO content_item(type, title, content, image_url, link_url, extra_json, sort, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                text(body, "type"), text(body, "title"), text(body, "content"), text(body, "imageUrl"),
                text(body, "linkUrl"), text(body, "extraJson"), intVal(body, "sort"), intVal(body, "status")));
    }

    /** 编辑展示型内容 */
    @PutMapping("/content/{id}")
    public Result<Void> updateContent(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        db.update("UPDATE content_item SET type = ?, title = ?, content = ?, image_url = ?, link_url = ?, "
                        + "extra_json = ?, sort = ?, status = ? WHERE id = ?",
                text(body, "type"), text(body, "title"), text(body, "content"), text(body, "imageUrl"),
                text(body, "linkUrl"), text(body, "extraJson"), intVal(body, "sort"), intVal(body, "status"), id);
        return Result.success(null);
    }

    /** 删除展示型内容 */
    @DeleteMapping("/content/{id}")
    public Result<Void> deleteContent(@PathVariable Long id) {
        db.update("DELETE FROM content_item WHERE id = ?", id);
        return Result.success(null);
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

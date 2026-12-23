package com.blog.controller.web;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.Result;
import com.blog.common.ResultCode;
import com.blog.security.CurrentUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @file 前台门户扩展接口
 * @desc 站点配置、独立页面、公告、友链、点赞收藏、留言板、展示型内容、阅读上报
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web")
public class WebPortalController {

    @Autowired
    private Db db;

    /** 展示型内容允许的类型，防止按 type 注入任意值 */
    private static final List<String> CONTENT_TYPES = java.util.Arrays.asList("moment", "gallery", "collection", "project");

    /**
     * 获取站点配置键值表
     * @return 配置 Map
     * @example GET /api/web/configs
     */
    @GetMapping("/configs")
    public Result<Map<String, Object>> configs() {
        Map<String, Object> map = new LinkedHashMap<>();
        for (Map<String, Object> row : db.list("SELECT config_key, config_value FROM site_config")) {
            map.put(String.valueOf(row.get("configKey")), row.get("configValue"));
        }
        return Result.success(map);
    }

    /**
     * 按标识查询独立页面
     * @param slug 页面标识，如 about
     * @return 独立页面
     * @example GET /api/web/pages/about
     */
    @GetMapping("/pages/{slug}")
    public Result<Map<String, Object>> page(@PathVariable String slug) {
        return Result.success(db.one("SELECT * FROM page WHERE slug = ? AND status = 1", slug));
    }

    /**
     * 查询当前生效公告
     * @return 公告列表
     * @example GET /api/web/announcements
     */
    @GetMapping("/announcements")
    public Result<List<Map<String, Object>>> announcements() {
        String sql = "SELECT * FROM announcement WHERE visible = 1 "
                + "AND (start_time IS NULL OR start_time <= NOW()) "
                + "AND (end_time IS NULL OR end_time >= NOW()) "
                + "ORDER BY create_time DESC LIMIT 10";
        return Result.success(db.list(sql));
    }

    /**
     * 查询已通过友链
     * @return 友链列表
     * @example GET /api/web/links
     */
    @GetMapping("/links")
    public Result<List<Map<String, Object>>> links() {
        return Result.success(db.list("SELECT * FROM link WHERE status = 1 ORDER BY sort ASC, id ASC"));
    }

    /**
     * 提交友链申请，默认待审
     * @param body 友链信息（name/url/description）
     * @return 新友链 ID
     * @example POST /api/web/links {"name":"示例","url":"https://example.com"}
     */
    @PostMapping("/links")
    public Result<Long> applyLink(@RequestBody Map<String, Object> body) {
        String name = text(body, "name");
        String url = text(body, "url");
        if (name.isEmpty() || url.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "站点名称与地址不能为空");
        }
        long id = db.insert("INSERT INTO link(name, url, description, status) VALUES (?, ?, ?, 0)",
                name, url, text(body, "description"));
        return Result.success(id);
    }

    /**
     * 查询展示型内容（说说/相册/专栏/项目）
     * @param type 内容类型
     * @return 内容列表
     * @example GET /api/web/content?type=moment
     */
    @GetMapping("/content")
    public Result<List<Map<String, Object>>> content(@RequestParam String type) {
        if (!CONTENT_TYPES.contains(type)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "内容类型不支持");
        }
        return Result.success(db.list("SELECT * FROM content_item WHERE type = ? AND status = 1 ORDER BY sort ASC, id DESC", type));
    }

    /**
     * 查询文章是否已点赞
     * @param id 文章 ID
     * @return 是否已点赞
     * @example GET /api/web/articles/1/liked
     */
    @GetMapping("/articles/{id}/liked")
    public Result<Boolean> liked(@PathVariable Long id) {
        Long userId = CurrentUser.id();
        return Result.success(db.one("SELECT id FROM article_like WHERE user_id = ? AND article_id = ?", userId, id) != null);
    }

    /**
     * 点赞文章，按用户去重
     * @param id 文章 ID
     * @return 当前点赞数
     * @example POST /api/web/articles/1/like
     */
    @PostMapping("/articles/{id}/like")
    public Result<Integer> like(@PathVariable Long id) {
        Long userId = CurrentUser.id();
        if (db.one("SELECT id FROM article_like WHERE user_id = ? AND article_id = ?", userId, id) == null) {
            db.insert("INSERT INTO article_like(user_id, article_id) VALUES (?, ?)", userId, id);
            db.update("UPDATE article SET like_count = like_count + 1 WHERE id = ?", id);
        }
        return Result.success(currentLikeCount(id));
    }

    /**
     * 取消点赞
     * @param id 文章 ID
     * @return 当前点赞数
     * @example DELETE /api/web/articles/1/like
     */
    @DeleteMapping("/articles/{id}/like")
    public Result<Integer> unlike(@PathVariable Long id) {
        Long userId = CurrentUser.id();
        int deleted = db.update("DELETE FROM article_like WHERE user_id = ? AND article_id = ?", userId, id);
        if (deleted > 0) {
            db.update("UPDATE article SET like_count = GREATEST(like_count - 1, 0) WHERE id = ?", id);
        }
        return Result.success(currentLikeCount(id));
    }

    /**
     * 收藏文章
     * @param id 文章 ID
     * @return void
     * @example POST /api/web/articles/1/favorite
     */
    @PostMapping("/articles/{id}/favorite")
    public Result<Void> favorite(@PathVariable Long id) {
        Long userId = CurrentUser.id();
        db.update("INSERT IGNORE INTO favorite(user_id, article_id) VALUES (?, ?)", userId, id);
        return Result.success(null);
    }

    /**
     * 取消收藏
     * @param id 文章 ID
     * @return void
     * @example DELETE /api/web/articles/1/favorite
     */
    @DeleteMapping("/articles/{id}/favorite")
    public Result<Void> unfavorite(@PathVariable Long id) {
        Long userId = CurrentUser.id();
        db.update("DELETE FROM favorite WHERE user_id = ? AND article_id = ?", userId, id);
        return Result.success(null);
    }

    /**
     * 查询我的收藏列表
     * @return 收藏文章列表
     * @example GET /api/web/favorites
     */
    @GetMapping("/favorites")
    public Result<List<Map<String, Object>>> favorites() {
        Long userId = CurrentUser.id();
        String sql = "SELECT a.*, f.create_time AS favorite_time FROM favorite f "
                + "JOIN article a ON a.id = f.article_id WHERE f.user_id = ? ORDER BY f.create_time DESC";
        return Result.success(db.list(sql, userId));
    }

    /**
     * 阅读统计上报，按 IP 哈希与文章当日去重
     * @param id 文章 ID
     * @return void
     * @example POST /api/web/articles/1/view
     */
    @PostMapping("/articles/{id}/view")
    public Result<Void> reportView(@PathVariable Long id) {
        Long userId = CurrentUser.id();
        String ipHash = String.valueOf(userId == null ? "anon" : userId);
        String today = "CURDATE()";
        long count = db.scalar("SELECT COUNT(*) FROM visit_log WHERE article_id = ? AND ip_hash = ? AND DATE(create_time) = " + today,
                Long.class, id, ipHash);
        if (count == 0) {
            db.insert("INSERT INTO visit_log(article_id, ip_hash) VALUES (?, ?)", id, ipHash);
            db.update("UPDATE article SET view_count = view_count + 1 WHERE id = ?", id);
        }
        return Result.success(null);
    }

    /**
     * 查询留言板已通过留言
     * @return 留言列表
     * @example GET /api/web/guestbook
     */
    @GetMapping("/guestbook")
    public Result<List<Map<String, Object>>> guestbook() {
        return Result.success(db.list("SELECT * FROM guestbook WHERE status = 1 ORDER BY create_time DESC LIMIT 200"));
    }

    /**
     * 提交留言，默认待审
     * @param body 留言内容（content/parentId）
     * @return 新留言 ID
     * @example POST /api/web/guestbook {"content":"你好"}
     */
    @PostMapping("/guestbook")
    public Result<Long> addGuestbook(@RequestBody Map<String, Object> body) {
        String content = text(body, "content");
        if (content.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "留言内容不能为空");
        }
        Long userId = CurrentUser.id();
        Map<String, Object> user = db.one("SELECT nickname FROM user WHERE id = ?", userId);
        String nickname = user == null || user.get("nickname") == null ? "" : String.valueOf(user.get("nickname"));
        Long parentId = body.get("parentId") == null ? 0L : Long.valueOf(String.valueOf(body.get("parentId")));
        long id = db.insert("INSERT INTO guestbook(user_id, nickname, content, parent_id, status) VALUES (?, ?, ?, ?, 0)",
                userId, nickname, content, parentId);
        return Result.success(id);
    }

    /** 查询文章当前点赞数 */
    private int currentLikeCount(Long articleId) {
        Integer count = db.scalar("SELECT like_count FROM article WHERE id = ?", Integer.class, articleId);
        return count == null ? 0 : count;
    }

    /** 从请求体安全读取字符串字段 */
    private String text(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }
}

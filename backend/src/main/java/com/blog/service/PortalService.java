package com.blog.service;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @file 前台门户业务服务
 * @desc 站点公开配置、独立页面、公告友链、点赞收藏、阅读去重上报、留言与展示型内容
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.1.0
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class PortalService {

    /** 允许未登录公开读取的站点配置键，防止 smtpPassword 等敏感配置外泄 */
    private static final List<String> PUBLIC_CONFIG_KEYS = Arrays.asList(
            "name", "logo", "icp", "description", "keywords", "rss", "privacy", "navigation",
            "commentEnabled", "registerEnabled", "ocrEnabled", "maintenance");

    /** 展示型内容允许的类型，防止按 type 查询任意内容 */
    private static final List<String> CONTENT_TYPES = Arrays.asList("moment", "gallery", "collection", "project");

    @Autowired
    private Db db;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    /**
     * 获取允许公开访问的站点配置键值表
     * @return 公开配置 Map
     * @example portalService.getPublicConfigs()
     */
    public Map<String, Object> getPublicConfigs() {
        Map<String, Object> map = new LinkedHashMap<>();
        for (Map<String, Object> row : db.list("SELECT config_key, config_value FROM site_config")) {
            String key = String.valueOf(row.get("configKey"));
            if (PUBLIC_CONFIG_KEYS.contains(key)) {
                map.put(key, row.get("configValue"));
            }
        }
        return map;
    }

    /**
     * 查询公开热搜榜单缓存（由若依后台每3小时低频采集写入）
     * @return 热搜条目列表，按平台与排名升序
     * @example portalService.getHotSearch()
     */
    public List<Map<String, Object>> getHotSearch() {
        return db.list("SELECT platform, platform_name, rank_no, title, hot_value, url, fetch_time "
                + "FROM hot_search WHERE rank_no <= 20 ORDER BY platform ASC, rank_no ASC");
    }

    /**
     * 按标识查询启用中的独立页面
     * @param slug 页面标识，如 about
     * @return 独立页面，不存在返回 null
     * @example portalService.getPage("about")
     */
    public Map<String, Object> getPage(String slug) {
        return db.one("SELECT * FROM page WHERE slug = ? AND status = 1", slug);
    }

    /**
     * 查询当前生效公告
     * @return 公告列表
     * @example portalService.getAnnouncements()
     */
    public List<Map<String, Object>> getAnnouncements() {
        String sql = "SELECT * FROM announcement WHERE visible = 1 "
                + "AND (start_time IS NULL OR start_time <= NOW()) "
                + "AND (end_time IS NULL OR end_time >= NOW()) "
                + "ORDER BY create_time DESC LIMIT 10";
        return db.list(sql);
    }

    /**
     * 查询已通过友链
     * @return 友链列表
     * @example portalService.getLinks()
     */
    public List<Map<String, Object>> getLinks() {
        return db.list("SELECT * FROM link WHERE status = 1 ORDER BY sort ASC, id ASC");
    }

    /**
     * 提交友链申请，默认待审
     * @param body 友链信息（name/url/description）
     * @return 新友链 ID
     * @example portalService.applyLink(body)
     */
    public Long applyLink(Map<String, Object> body) {
        String name = text(body, "name");
        String url = text(body, "url");
        if (name.isEmpty() || url.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "站点名称与地址不能为空");
        }
        return db.insert("INSERT INTO link(name, url, description, status) VALUES (?, ?, ?, 0)",
                name, url, text(body, "description"));
    }

    /**
     * 查询展示型内容（说说/相册/专栏/项目）
     * @param type 内容类型
     * @return 内容列表
     * @example portalService.getContent("moment")
     */
    public List<Map<String, Object>> getContent(String type) {
        if (!CONTENT_TYPES.contains(type)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "内容类型不支持");
        }
        return db.list("SELECT * FROM content_item WHERE type = ? AND status = 1 ORDER BY sort ASC, id DESC", type);
    }

    /**
     * 查询文章是否已被当前用户点赞，未登录固定返回 false
     * @param userId 用户 ID，未登录为 null
     * @param articleId 文章 ID
     * @return 是否已点赞
     * @example portalService.liked(null, 1L)
     */
    public Boolean liked(Long userId, Long articleId) {
        if (userId == null) {
            return false;
        }
        return db.one("SELECT id FROM article_like WHERE user_id = ? AND article_id = ?", userId, articleId) != null;
    }

    /**
     * 点赞文章，依赖唯一键 INSERT IGNORE 原子去重，只在首次插入时累加点赞数
     * @param userId 用户 ID
     * @param articleId 文章 ID
     * @return 最新点赞数
     * @example portalService.like(1L, 2L)
     */
    public Integer like(Long userId, Long articleId) {
        int inserted = db.update("INSERT IGNORE INTO article_like(user_id, article_id) VALUES (?, ?)", userId, articleId);
        if (inserted > 0) {
            db.update("UPDATE article SET like_count = like_count + 1 WHERE id = ?", articleId);
        }
        return currentLikeCount(articleId);
    }

    /**
     * 取消点赞，只在真实删除记录时扣减点赞数
     * @param userId 用户 ID
     * @param articleId 文章 ID
     * @return 最新点赞数
     * @example portalService.unlike(1L, 2L)
     */
    public Integer unlike(Long userId, Long articleId) {
        int deleted = db.update("DELETE FROM article_like WHERE user_id = ? AND article_id = ?", userId, articleId);
        if (deleted > 0) {
            db.update("UPDATE article SET like_count = GREATEST(like_count - 1, 0) WHERE id = ?", articleId);
        }
        return currentLikeCount(articleId);
    }

    /**
     * 收藏文章
     * @param userId 用户 ID
     * @param articleId 文章 ID
     * @example portalService.favorite(1L, 2L)
     */
    public void favorite(Long userId, Long articleId) {
        db.update("INSERT IGNORE INTO favorite(user_id, article_id) VALUES (?, ?)", userId, articleId);
    }

    /**
     * 取消收藏
     * @param userId 用户 ID
     * @param articleId 文章 ID
     * @example portalService.unfavorite(1L, 2L)
     */
    public void unfavorite(Long userId, Long articleId) {
        db.update("DELETE FROM favorite WHERE user_id = ? AND article_id = ?", userId, articleId);
    }

    /**
     * 查询我的收藏列表
     * @param userId 用户 ID
     * @return 收藏文章列表
     * @example portalService.favorites(1L)
     */
    public List<Map<String, Object>> favorites(Long userId) {
        String sql = "SELECT a.*, f.create_time AS favorite_time FROM favorite f "
                + "JOIN article a ON a.id = f.article_id WHERE f.user_id = ? ORDER BY f.create_time DESC";
        return db.list(sql, userId);
    }

    /**
     * 阅读统计上报：按客户端真实 IP 哈希对同一文章当日去重，仅对已发布文章累加阅读量
     * @param articleId 文章 ID
     * @param request HTTP 请求，用于提取客户端 IP
     * @example portalService.reportView(1L, request)
     */
    public void reportView(Long articleId, HttpServletRequest request) {
        if (db.one("SELECT id FROM article WHERE id = ? AND status = 1", articleId) == null) {
            return;
        }
        String ipHash = sha256Hex(clientIp(request));
        long count = db.scalar("SELECT COUNT(*) FROM visit_log WHERE article_id = ? AND ip_hash = ? "
                        + "AND DATE(create_time) = CURDATE()", Long.class, articleId, ipHash);
        if (count > 0) {
            return;
        }
        db.insert("INSERT INTO visit_log(article_id, ip_hash) VALUES (?, ?)", articleId, ipHash);
        db.update("UPDATE article SET view_count = view_count + 1 WHERE id = ? AND status = 1", articleId);
    }

    /**
     * 查询留言板展示留言，回显时静默过滤敏感词，后台下架的留言不展示
     * @return 留言列表
     * @example portalService.getGuestbook()
     */
    public List<Map<String, Object>> getGuestbook() {
        List<Map<String, Object>> list = db.list("SELECT * FROM guestbook WHERE status IN (0, 1) ORDER BY create_time DESC LIMIT 200");
        for (Map<String, Object> row : list) {
            Object raw = row.get("content");
            if (raw != null) {
                row.put("content", sensitiveWordService.filter(String.valueOf(raw)));
            }
        }
        return list;
    }

    /**
     * 提交留言，敏感词静默打码后直接展示，无需人工审核
     * @param userId 登录用户 ID
     * @param body 留言内容（content/parentId）
     * @return 新留言 ID
     * @example portalService.addGuestbook(1L, body)
     */
    public Long addGuestbook(Long userId, Map<String, Object> body) {
        String content = sensitiveWordService.filter(text(body, "content"));
        if (content.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "留言内容不能为空");
        }
        Map<String, Object> user = db.one("SELECT nickname FROM user WHERE id = ?", userId);
        String nickname = user == null || user.get("nickname") == null ? "" : String.valueOf(user.get("nickname"));
        Long parentId = body.get("parentId") == null ? 0L : Long.valueOf(String.valueOf(body.get("parentId")));
        return db.insert("INSERT INTO guestbook(user_id, nickname, content, parent_id, status) VALUES (?, ?, ?, ?, 1)",
                userId, nickname, content, parentId);
    }

    /** 查询文章当前点赞数 */
    private Integer currentLikeCount(Long articleId) {
        Integer count = db.scalar("SELECT like_count FROM article WHERE id = ?", Integer.class, articleId);
        return count == null ? 0 : count;
    }

    /** 获取客户端 IP，兼容 Nginx 反向代理 */
    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.trim().isEmpty()) {
            return realIp.trim();
        }
        return request.getRemoteAddr() == null ? "" : request.getRemoteAddr();
    }

    /** 计算 SHA-256 十六进制摘要，避免明文 IP 落库 */
    private String sha256Hex(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
        }
    }

    /** 从请求体安全读取字符串字段 */
    private String text(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }
}

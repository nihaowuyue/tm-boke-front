package com.blog.controller.admin;

import com.blog.common.Db;
import com.blog.common.Result;
import com.blog.security.OverloadGuard;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @file 后台系统管理接口
 * @desc 站点配置、功能开关、公告、友链、日志、数据看板、健康检查
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin")
public class AdminSystemController {

    @Autowired
    private Db db;

    @Autowired
    private OverloadGuard overloadGuard;

    /** 查询全部站点配置 */
    @GetMapping("/configs")
    public Result<Map<String, Object>> configs() {
        Map<String, Object> map = new LinkedHashMap<>();
        for (Map<String, Object> row : db.list("SELECT config_key, config_value FROM site_config")) {
            map.put(String.valueOf(row.get("configKey")), row.get("configValue"));
        }
        return Result.success(map);
    }

    /** 批量保存站点配置（按 key 覆盖插入） */
    @PutMapping("/configs")
    public Result<Void> saveConfigs(@RequestBody Map<String, Object> body) {
        if (body != null) {
            for (Map.Entry<String, Object> entry : body.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue() == null ? "" : String.valueOf(entry.getValue());
                db.update("INSERT INTO site_config(config_key, config_value) VALUES (?, ?) "
                        + "ON DUPLICATE KEY UPDATE config_value = ?", key, value, value);
            }
        }
        overloadGuard.refresh();
        return Result.success(null);
    }

    /** 查询公告列表 */
    @GetMapping("/announcements")
    public Result<List<Map<String, Object>>> announcements() {
        return Result.success(db.list("SELECT * FROM announcement ORDER BY create_time DESC"));
    }

    /** 新增公告 */
    @PostMapping("/announcements")
    public Result<Long> addAnnouncement(@RequestBody Map<String, Object> body) {
        return Result.success(db.insert("INSERT INTO announcement(title, content, start_time, end_time, visible) "
                        + "VALUES (?, ?, ?, ?, ?)",
                text(body, "title"), text(body, "content"), nullable(body, "startTime"),
                nullable(body, "endTime"), body.get("visible") == null ? 1 : Integer.parseInt(String.valueOf(body.get("visible")))));
    }

    /** 编辑公告 */
    @PutMapping("/announcements/{id}")
    public Result<Void> updateAnnouncement(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        db.update("UPDATE announcement SET title = ?, content = ?, start_time = ?, end_time = ?, visible = ? WHERE id = ?",
                text(body, "title"), text(body, "content"), nullable(body, "startTime"),
                nullable(body, "endTime"), body.get("visible") == null ? 1 : Integer.parseInt(String.valueOf(body.get("visible"))), id);
        return Result.success(null);
    }

    /** 删除公告 */
    @DeleteMapping("/announcements/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        db.update("DELETE FROM announcement WHERE id = ?", id);
        return Result.success(null);
    }

    /** 查询友链列表（含待审） */
    @GetMapping("/links")
    public Result<List<Map<String, Object>>> links() {
        return Result.success(db.list("SELECT * FROM link ORDER BY sort ASC, id ASC"));
    }

    /** 新增友链 */
    @PostMapping("/links")
    public Result<Long> addLink(@RequestBody Map<String, Object> body) {
        return Result.success(db.insert("INSERT INTO link(name, url, logo, description, sort, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                text(body, "name"), text(body, "url"), text(body, "logo"), text(body, "description"),
                intVal(body, "sort"), intVal(body, "status")));
    }

    /** 编辑友链 */
    @PutMapping("/links/{id}")
    public Result<Void> updateLink(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        db.update("UPDATE link SET name = ?, url = ?, logo = ?, description = ?, sort = ?, status = ? WHERE id = ?",
                text(body, "name"), text(body, "url"), text(body, "logo"), text(body, "description"),
                intVal(body, "sort"), intVal(body, "status"), id);
        return Result.success(null);
    }

    /** 删除友链 */
    @DeleteMapping("/links/{id}")
    public Result<Void> deleteLink(@PathVariable Long id) {
        db.update("DELETE FROM link WHERE id = ?", id);
        return Result.success(null);
    }

    /** 查询日志：login / operation / visit */
    @GetMapping("/logs")
    public Result<List<Map<String, Object>>> logs(@RequestParam(defaultValue = "login") String type) {
        if ("operation".equals(type)) {
            return Result.success(db.list("SELECT * FROM operation_log ORDER BY create_time DESC LIMIT 100"));
        }
        if ("visit".equals(type)) {
            return Result.success(db.list("SELECT * FROM visit_log ORDER BY create_time DESC LIMIT 100"));
        }
        return Result.success(db.list("SELECT * FROM login_log ORDER BY create_time DESC LIMIT 100"));
    }

    /** 数据看板统计 */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("articleCount", db.scalar("SELECT COUNT(*) FROM article", Long.class));
        data.put("publishedCount", db.scalar("SELECT COUNT(*) FROM article WHERE status = 1", Long.class));
        data.put("commentCount", db.scalar("SELECT COUNT(*) FROM comment", Long.class));
        data.put("pendingCommentCount", db.scalar("SELECT COUNT(*) FROM comment WHERE status = 2", Long.class));
        data.put("userCount", db.scalar("SELECT COUNT(*) FROM user", Long.class));
        data.put("pendingIdentityCount", db.scalar("SELECT COUNT(*) FROM user_identity WHERE status = 0", Long.class));
        data.put("totalViews", db.scalar("SELECT COALESCE(SUM(view_count), 0) FROM article", Long.class));
        data.put("trend", db.list("SELECT DATE(create_time) AS day, COUNT(*) AS count FROM visit_log "
                + "GROUP BY DATE(create_time) ORDER BY day DESC LIMIT 7"));
        return Result.success(data);
    }

    /** 健康检查与系统信息 */
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("db", "UP");
        data.put("tables", db.scalar("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE()", Long.class));
        data.put("time", new java.util.Date());
        return Result.success(data);
    }

    /** 生成数据库表清单作为简易备份信息 */
    @GetMapping("/backup-info")
    public Result<List<Map<String, Object>>> backupInfo() {
        return Result.success(db.list("SELECT table_name AS tableName, table_rows AS tableRows "
                + "FROM information_schema.tables WHERE table_schema = DATABASE() ORDER BY table_name"));
    }

    /** 读取字符串字段 */
    private String text(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }

    /** 读取可空日期字段 */
    private Object nullable(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null || String.valueOf(value).trim().isEmpty() ? null : String.valueOf(value).trim();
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
}

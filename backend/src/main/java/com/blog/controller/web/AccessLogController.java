package com.blog.controller.web;

import com.blog.common.Db;
import com.blog.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.security.MessageDigest;
import java.util.Map;

/**
 * @file 页面访问上报接口
 * @desc 前端路由切换时上报访问路径，写入 access_log 供后台流量监控统计
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web")
public class AccessLogController {

    /** 访客路径与设备摘要最大长度 */
    private static final int MAX_PATH_LENGTH = 255;
    private static final int MAX_UA_LENGTH = 500;

    @Autowired
    private Db db;

    /**
     * 上报一次页面访问，访客信息做哈希脱敏，不记录明文 IP
     * @param body path 页面路径
     * @param request HTTP 请求，用于提取 IP 与设备摘要
     * @return void
     * @example POST /api/web/visit {"path":"/article/1"}
     */
    @PostMapping("/visit")
    public Result<Void> visit(@RequestBody(required = false) Map<String, Object> body, HttpServletRequest request) {
        String path = body == null || body.get("path") == null ? "" : String.valueOf(body.get("path")).trim();
        if (path.length() > MAX_PATH_LENGTH) {
            path = path.substring(0, MAX_PATH_LENGTH);
        }
        String userAgent = ua(request);
        if (userAgent.length() > MAX_UA_LENGTH) {
            userAgent = userAgent.substring(0, MAX_UA_LENGTH);
        }
        String ipHash = hash(clientIp(request) + "|" + userAgent);
        db.insert("INSERT INTO access_log(path, ip_hash, ua) VALUES (?, ?, ?)", path, ipHash, userAgent);
        return Result.success(null);
    }

    /**
     * 兼容 Nginx 代理提取客户端 IP
     * @param request HTTP 请求
     * @return 客户端 IP
     */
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

    /**
     * 读取 User-Agent
     * @param request HTTP 请求
     * @return User-Agent，空值返回空串
     */
    private String ua(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        return ua == null ? "" : ua;
    }

    /**
     * 对访客标识做 MD5 哈希脱敏，取前 16 位
     * @param value 原始标识
     * @return 脱敏哈希
     */
    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("MD5").digest(value.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                sb.append(String.format("%02x", digest[i] & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}

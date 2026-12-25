package com.blog.security;

import com.blog.common.Db;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * @file 过载熔断保护器
 * @desc 滑动窗口统计前台 QPS，超过阈值时自动熔断并返回保护状态，冷却到期自动恢复；后台与登录入口不受影响
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
@Component
public class OverloadGuard {

    @Autowired
    private Db db;

    /** 配置键：是否启用 */
    private static final String KEY_ENABLED = "overload_enabled";
    /** 配置键：窗口内最大请求数 */
    private static final String KEY_THRESHOLD = "overload_threshold";
    /** 配置键：统计窗口毫秒 */
    private static final String KEY_WINDOW_MS = "overload_window_ms";
    /** 配置键：熔断持续毫秒 */
    private static final String KEY_COOLDOWN_MS = "overload_cooldown_ms";

    /** 默认值 */
    private static final boolean DEFAULT_ENABLED = false;
    private static final int DEFAULT_THRESHOLD = 120;
    private static final long DEFAULT_WINDOW_MS = 1000L;
    private static final long DEFAULT_COOLDOWN_MS = 30000L;

    /** 请求时间戳队列，构成滑动窗口 */
    private final ConcurrentLinkedQueue<Long> hits = new ConcurrentLinkedQueue<>();

    private volatile boolean enabled = DEFAULT_ENABLED;
    private volatile int threshold = DEFAULT_THRESHOLD;
    private volatile long windowMs = DEFAULT_WINDOW_MS;
    private volatile long cooldownMs = DEFAULT_COOLDOWN_MS;
    /** 熔断打开截止时间，0 表示当前未熔断 */
    private volatile long openUntil = 0L;

    /** 启动时加载一次配置 */
    @PostConstruct
    public void init() {
        refresh();
    }

    /**
     * 从 site_config 重新加载配置，后台保存配置后调用即时生效
     * @return void
     */
    public synchronized void refresh() {
        enabled = readBool(KEY_ENABLED, DEFAULT_ENABLED);
        threshold = readInt(KEY_THRESHOLD, DEFAULT_THRESHOLD);
        windowMs = readLong(KEY_WINDOW_MS, DEFAULT_WINDOW_MS);
        cooldownMs = readLong(KEY_COOLDOWN_MS, DEFAULT_COOLDOWN_MS);
        if (!enabled) {
            openUntil = 0L;
            hits.clear();
        }
    }

    /**
     * 判断当前请求是否放行；先检查熔断态，再计入滑动窗口并判断是否触发熔断
     * @return true 放行，false 触发熔断应拒绝
     */
    public synchronized boolean allow() {
        long now = System.currentTimeMillis();
        if (!enabled) {
            return true;
        }
        if (openUntil > 0) {
            if (now < openUntil) {
                return false;
            }
            // 冷却结束，自动恢复
            openUntil = 0L;
            hits.clear();
        }
        // 清理窗口外的时间戳
        long cutoff = now - windowMs;
        while (!hits.isEmpty() && hits.peek() < cutoff) {
            hits.poll();
        }
        hits.offer(now);
        if (hits.size() > threshold) {
            openUntil = now + cooldownMs;
            return false;
        }
        return true;
    }

    /**
     * 手动恢复：关闭熔断并清空窗口
     * @return void
     */
    public synchronized void reset() {
        openUntil = 0L;
        hits.clear();
    }

    /**
     * 返回当前状态与配置，供后台展示
     * @return 含 enabled、tripped、currentQps、threshold、windowMs、cooldownMs、retryAfterSec 的映射
     */
    public Map<String, Object> status() {
        long now = System.currentTimeMillis();
        long cutoff = now - windowMs;
        while (!hits.isEmpty() && hits.peek() < cutoff) {
            hits.poll();
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("enabled", enabled);
        map.put("tripped", openUntil > now);
        map.put("currentQps", hits.size());
        map.put("threshold", threshold);
        map.put("windowMs", windowMs);
        map.put("cooldownMs", cooldownMs);
        map.put("retryAfterSec", openUntil > now ? (openUntil - now + 999) / 1000 : 0);
        return map;
    }

    private String readConfig(String key) {
        Map<String, Object> row = db.one("SELECT config_value FROM site_config WHERE config_key = ?", key);
        return row == null || row.get("configValue") == null ? "" : String.valueOf(row.get("configValue")).trim();
    }

    private boolean readBool(String key, boolean fallback) {
        String value = readConfig(key);
        return value.isEmpty() ? fallback : "1".equals(value) || "true".equalsIgnoreCase(value);
    }

    private int readInt(String key, int fallback) {
        try {
            String value = readConfig(key);
            return value.isEmpty() ? fallback : Math.max(1, Integer.parseInt(value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private long readLong(String key, long fallback) {
        try {
            String value = readConfig(key);
            return value.isEmpty() ? fallback : Math.max(100L, Long.parseLong(value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}

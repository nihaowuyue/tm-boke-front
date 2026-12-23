package com.blog.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @file 内存版令牌黑名单
 * @desc 单机骨架实现，集群部署时替换为 Redis 实现
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Component
public class InMemoryTokenBlacklist implements TokenBlacklist {

    private final Map<String, Long> tokenExpireMap = new ConcurrentHashMap<>();

    @Override
    public void add(String token, long expireSeconds) {
        long expireAt = System.currentTimeMillis() + expireSeconds * 1000;
        tokenExpireMap.put(token, expireAt);
    }

    @Override
    public boolean contains(String token) {
        Long expireAt = tokenExpireMap.get(token);
        if (expireAt == null) {
            return false;
        }
        if (expireAt < System.currentTimeMillis()) {
            tokenExpireMap.remove(token);
            return false;
        }
        return true;
    }
}

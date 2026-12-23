package com.blog.security;

/**
 * @file 令牌黑名单接口
 * @desc 退出登录或禁用用户时登记 refreshToken，生产环境可替换为 Redis 实现
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
public interface TokenBlacklist {

    /**
     * 加入黑名单
     * @param token 刷新令牌
     * @param expireSeconds 过期秒数
     * @return void
     */
    void add(String token, long expireSeconds);

    /**
     * 判断是否已拉黑
     * @param token 刷新令牌
     * @return 是否已拉黑
     */
    boolean contains(String token);
}

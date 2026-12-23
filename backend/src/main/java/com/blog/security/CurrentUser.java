package com.blog.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * @file 当前登录用户工具
 * @desc 从 Spring Security 上下文读取当前登录用户 ID
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    /**
     * 获取当前登录用户 ID
     * @return 用户 ID，未登录返回 null
     * @example Long userId = CurrentUser.id()
     */
    public static Long id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Long)) {
            return null;
        }
        return (Long) auth.getPrincipal();
    }

    /**
     * 获取当前登录用户名
     * @return 用户名，未登录返回空串
     */
    public static String name() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? "" : String.valueOf(auth.getName());
    }
}

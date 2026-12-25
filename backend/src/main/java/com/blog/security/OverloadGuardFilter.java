package com.blog.security;

import com.blog.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @file 过载熔断过滤器
 * @desc 前置拦截前台流量，超过配置阈值时返回 503 保护后端；后台接口与登录入口始终放行
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class OverloadGuardFilter implements Filter {

    @Autowired
    private OverloadGuard guard;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        String path = req.getRequestURI();
        if (needGuard(path) && !guard.allow()) {
            HttpServletResponse resp = (HttpServletResponse) response;
            resp.setStatus(503);
            resp.setHeader("Retry-After", "30");
            resp.setContentType("application/json;charset=UTF-8");
            objectMapper.writeValue(resp.getWriter(), Result.fail(503, "访问量骤增，服务已自动保护，请稍后再试"));
            return;
        }
        chain.doFilter(request, response);
    }

    /**
     * 仅保护前台业务接口，后台接口与登录/公钥入口放行，避免管理员被反锁
     * @param path 请求路径
     * @return true 需要计入熔断判定
     */
    private boolean needGuard(String path) {
        if (!path.startsWith("/api/web/")) {
            return false;
        }
        return !path.startsWith("/api/web/auth/")
                && !path.equals("/api/web/forgot-password")
                && !path.equals("/api/web/visit");
    }
}

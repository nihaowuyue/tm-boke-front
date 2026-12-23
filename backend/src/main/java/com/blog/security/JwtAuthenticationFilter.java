package com.blog.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @file JWT 认证过滤器
 * @desc 从 Authorization 头解析 Bearer 令牌并设置 SecurityContext
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Bearer 头前缀 */
    private static final String BEARER_PREFIX = "Bearer ";
    /** 请求属性：携带了无效或过期令牌，供认证入口返回友好提示 */
    public static final String ATTR_TOKEN_EXPIRED = "TOKEN_EXPIRED";
    /** 鉴权监测日志 */
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtTokenProvider tokenProvider;
    private final TokenBlacklist tokenBlacklist;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, TokenBlacklist tokenBlacklist) {
        this.tokenProvider = tokenProvider;
        this.tokenBlacklist = tokenBlacklist;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        String uri = request.getRequestURI();
        boolean hasToken = header != null && header.startsWith(BEARER_PREFIX);
        if (hasToken) {
            String token = header.substring(BEARER_PREFIX.length());
            if (tokenProvider.isValid(token) && !tokenBlacklist.contains(token)) {
                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    Long userId = tokenProvider.getUserId(token);
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userId, token, tokenProvider.getAuthorities(token));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
                log.debug("接口鉴权通过 {} {}", request.getMethod(), uri);
            } else {
                request.setAttribute(ATTR_TOKEN_EXPIRED, true);
                log.warn("接口监测：携带无效或过期校验标识 {} {}", request.getMethod(), uri);
            }
        } else {
            log.debug("接口监测：未携带校验标识 {} {}", request.getMethod(), uri);
        }
        chain.doFilter(request, response);
    }
}

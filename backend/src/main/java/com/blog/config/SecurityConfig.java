package com.blog.config;

import com.blog.common.Result;
import com.blog.security.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @file Spring Security 配置
 * @desc 无状态 JWT 认证，前台 /api/web 与后台 /api/admin 权限隔离
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, ObjectMapper objectMapper) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
    }

    /**
     * 构造安全过滤链
     * @param http HttpSecurity
     * @return 安全过滤链
     * @throws Exception 配置异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .cors().and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .exceptionHandling()
                .authenticationEntryPoint((request, response, exception) -> {
                    boolean expired = Boolean.TRUE.equals(request.getAttribute(JwtAuthenticationFilter.ATTR_TOKEN_EXPIRED));
                    writeError(response, 401, expired ? "登录已过期，请重新登录" : "请先登录后再操作");
                })
                .accessDeniedHandler((request, response, exception) -> writeError(response, 403, "无权限"))
                .and()
                .authorizeRequests()
                .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 认证入口与基础设施公开
                .antMatchers("/api/web/auth/public-key", "/api/web/auth/login", "/api/web/auth/captcha",
                        "/api/web/auth/unlock-request", "/api/web/auth/register", "/api/web/auth/refresh", "/api/web/auth/logout",
                        "/api/web/forgot-password", "/api/web/visit",
                        "/api/web/subscribe", "/api/web/unsubscribe",
                        "/error", "/favicon.ico", "/sitemap.xml", "/robots.txt",
                        "/api/web/sitemap.xml", "/api/web/robots.txt").permitAll()
                // 门户浏览公开 GET：文章、搜索、归档、分类标签、页面、公告、友链、评论列表与图片
                .antMatchers(HttpMethod.GET, "/api/web/articles", "/api/web/articles/*",
                        "/api/web/articles/*/neighbors", "/api/web/articles/*/related", "/api/web/articles/*/liked",
                        "/api/web/search", "/api/web/archive", "/api/web/categories", "/api/web/tags",
                        "/api/web/rss", "/api/web/configs", "/api/web/pages/*", "/api/web/announcements",
                        "/api/web/links", "/api/web/content", "/api/web/guestbook", "/api/web/comments",
                        "/api/web/hot-search", "/api/web/uploads/**").permitAll()
                // 匿名访客阅读量上报公开，互动写入与后台接口仍需登录
                .antMatchers(HttpMethod.POST, "/api/web/articles/*/view").permitAll()
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
                .and()
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), Result.fail(status, message));
    }

    /**
     * 密码加密器，用于注册加密与登录校验
     * @return BCrypt 加密器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器，供登录接口调用
     * @param configuration 认证配置
     * @return 认证管理器
     * @throws Exception 配置异常
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}

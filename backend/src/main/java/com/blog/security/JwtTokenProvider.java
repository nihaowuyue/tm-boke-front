package com.blog.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @file JWT 签发与解析
 * @desc 签发短期 accessToken 与长期 refreshToken，解析用户 ID 与角色
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Component
public class JwtTokenProvider {

    @Value("${blog.jwt.secret}")
    private String secret;

    @Value("${blog.jwt.access-expire-seconds}")
    private long accessExpireSeconds;

    @Value("${blog.jwt.refresh-expire-seconds}")
    private long refreshExpireSeconds;

    /**
     * 签发访问令牌
     * @param userId 用户 ID
     * @param roles 角色列表，如 ADMIN
     * @return 访问令牌
     * @example jwtTokenProvider.createAccessToken(1L, Collections.singletonList("ADMIN"))
     */
    public String createAccessToken(Long userId, List<String> roles) {
        return createToken(userId, roles, accessExpireSeconds * 1000);
    }

    /**
     * 签发刷新令牌
     * @param userId 用户 ID
     * @return 刷新令牌
     */
    public String createRefreshToken(Long userId) {
        return createToken(userId, Collections.<String>emptyList(), refreshExpireSeconds * 1000);
    }

    private String createToken(Long userId, List<String> roles, long expireMillis) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("roles", roles)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expireMillis))
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    /**
     * 解析令牌声明
     * @param token JWT 字符串
     * @return Claims
     */
    public Claims parse(String token) {
        return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
    }

    /**
     * 获取令牌中的用户 ID
     * @param token JWT 字符串
     * @return 用户 ID
     */
    public Long getUserId(String token) {
        return Long.valueOf(parse(token).getSubject());
    }

    /**
     * 获取令牌中的角色权限，自动补齐 ROLE_ 前缀
     * @param token JWT 字符串
     * @return Spring Security 权限列表
     */
    public List<SimpleGrantedAuthority> getAuthorities(String token) {
        Object roles = parse(token).get("roles");
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (roles instanceof List) {
            for (Object role : (List<?>) roles) {
                String name = String.valueOf(role);
                if (!name.startsWith("ROLE_")) {
                    name = "ROLE_" + name;
                }
                authorities.add(new SimpleGrantedAuthority(name));
            }
        }
        return authorities;
    }

    /**
     * 校验令牌是否有效
     * @param token JWT 字符串
     * @return 是否有效
     */
    public boolean isValid(String token) {
        try {
            parse(token);
            return true;
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }
}

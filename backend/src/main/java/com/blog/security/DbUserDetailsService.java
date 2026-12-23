package com.blog.security;

import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * @file 数据库用户详情服务
 * @desc 从 user 表加载账号，供 Spring Security 认证，支持用户名或邮箱登录
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@Service
public class DbUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    public DbUserDetailsService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 按用户名或邮箱加载用户
     * @param username 用户名或邮箱
     * @return Spring Security 用户详情
     * @throws UsernameNotFoundException 用户不存在时抛出
     * @example dbUserDetailsService.loadUserByUsername("admin")
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectByUsername(username);
        if (user == null && username.contains("@")) {
            user = userMapper.selectByEmail(username);
        }
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        String role = "ADMIN".equals(user.getRole()) ? "ROLE_ADMIN" : "ROLE_USER";
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                !Integer.valueOf(0).equals(user.getStatus()),
                true, true, true,
                Collections.singletonList(new SimpleGrantedAuthority(role)));
    }
}

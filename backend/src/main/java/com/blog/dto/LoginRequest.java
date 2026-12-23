package com.blog.dto;

import javax.validation.constraints.NotBlank;

/**
 * @file 登录请求参数
 * @desc 用户名与密码必填校验，前后端双重校验
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

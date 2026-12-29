package com.blog.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * @file 注册请求参数
 * @desc 用户名、邮箱、密文密码必填校验；可选携带身份证实名信息，提交后进入待审核队列
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.1.0
 */
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 32, message = "用户名长度需为 3-32 位")
    private String username;

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "密码不能为空")
    private String password;

    @Size(max = 32, message = "昵称最长 32 位")
    private String nickname;

    @Size(max = 64, message = "真实姓名过长")
    private String realName;

    @Size(max = 32, message = "身份证号过长")
    private String idCard;

    @Size(max = 255, message = "身份证正面地址过长")
    private String frontImage;

    @Size(max = 255, message = "身份证反面地址过长")
    private String backImage;

    private Double confidence;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public String getFrontImage() { return frontImage; }
    public void setFrontImage(String frontImage) { this.frontImage = frontImage; }
    public String getBackImage() { return backImage; }
    public void setBackImage(String backImage) { this.backImage = backImage; }
    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }
}

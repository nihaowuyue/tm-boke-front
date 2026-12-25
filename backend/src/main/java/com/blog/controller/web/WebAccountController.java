package com.blog.controller.web;

import com.blog.common.Result;
import com.blog.security.CurrentUser;
import com.blog.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @file 用户中心接口
 * @desc 个人资料、修改密码、找回密码、账号注销、我的评论、实名认证、会话管理，业务逻辑下沉 AccountService
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.1.0
 */
@RestController
@RequestMapping("/api/web")
public class WebAccountController {

    /** Bearer 头前缀 */
    private static final String BEARER_PREFIX = "Bearer ";

    @Autowired
    private AccountService accountService;

    /**
     * 更新个人资料（昵称、头像）
     * @param body 资料字段
     * @return void
     * @example PUT /api/web/profile {"nickname":"小明","avatar":"https://..."}
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, Object> body) {
        accountService.updateProfile(CurrentUser.id(), body);
        return Result.success(null);
    }

    /**
     * 修改密码
     * @param body oldPassword/newPassword 密文
     * @return void
     * @example PUT /api/web/password {"oldPassword":"密文","newPassword":"密文"}
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, Object> body) {
        accountService.changePassword(CurrentUser.id(), body);
        return Result.success(null);
    }

    /**
     * 找回密码
     * @param body email/oldPassword/newPassword
     * @return void
     * @example POST /api/web/forgot-password {"email":"a@b.com","oldPassword":"密文","newPassword":"密文"}
     */
    @PostMapping("/forgot-password")
    public Result<Void> forgotPassword(@RequestBody Map<String, Object> body) {
        accountService.forgotPassword(body);
        return Result.success(null);
    }

    /**
     * 账号注销，禁用账号并拉黑当前令牌
     * @param authorization Authorization 请求头
     * @return void
     * @example POST /api/web/delete-account
     */
    @PostMapping("/delete-account")
    public Result<Void> deleteAccount(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = authorization != null && authorization.startsWith(BEARER_PREFIX)
                ? authorization.substring(BEARER_PREFIX.length()) : "";
        accountService.deleteAccount(CurrentUser.id(), token);
        return Result.success(null);
    }

    /**
     * 查询我的全部评论
     * @return 评论列表，含文章标题
     * @example GET /api/web/my-comments
     */
    @GetMapping("/my-comments")
    public Result<List<Map<String, Object>>> myComments() {
        return Result.success(accountService.myComments(CurrentUser.id()));
    }

    /**
     * 删除我自己的评论
     * @param id 评论 ID
     * @return void
     * @example DELETE /api/web/my-comments/1
     */
    @DeleteMapping("/my-comments/{id}")
    public Result<Void> deleteMyComment(@PathVariable Long id) {
        accountService.deleteMyComment(CurrentUser.id(), id);
        return Result.success(null);
    }

    /**
     * 查询我某条评论的操作历史
     * @param id 评论 ID
     * @return 历史列表
     * @example GET /api/web/my-comments/1/history
     */
    @GetMapping("/my-comments/{id}/history")
    public Result<List<Map<String, Object>>> myCommentHistory(@PathVariable Long id) {
        return Result.success(accountService.myCommentHistory(CurrentUser.id(), id));
    }

    /**
     * 查询我的实名认证状态
     * @return 实名记录，未提交返回 null
     * @example GET /api/web/identity
     */
    @GetMapping("/identity")
    public Result<Map<String, Object>> identity() {
        return Result.success(accountService.identity(CurrentUser.id()));
    }

    /**
     * 提交实名认证
     * @param body realName/idCard/frontImage/backImage/confidence
     * @return 新记录 ID
     * @example POST /api/web/identity {"realName":"张三","idCard":"110..."}
     */
    @PostMapping("/identity")
    public Result<Long> submitIdentity(@RequestBody Map<String, Object> body) {
        return Result.success(accountService.submitIdentity(CurrentUser.id(), body));
    }

    /**
     * OCR 识别并留痕，返回识别结果供用户确认
     * @param body frontImage/backImage
     * @return 识别结果与置信度
     * @example POST /api/web/ocr {"frontImage":"...","backImage":"..."}
     */
    @PostMapping("/ocr")
    public Result<Map<String, Object>> ocr(@RequestBody Map<String, Object> body) {
        return Result.success(accountService.ocr(CurrentUser.id(), body));
    }

    /**
     * 查询我的登录会话记录
     * @return 登录日志列表
     * @example GET /api/web/sessions
     */
    @GetMapping("/sessions")
    public Result<List<Map<String, Object>>> sessions() {
        return Result.success(accountService.sessions(CurrentUser.id()));
    }

    /**
     * 下线指定会话记录
     * @param id 会话记录 ID
     * @return void
     * @example DELETE /api/web/sessions/1
     */
    @DeleteMapping("/sessions/{id}")
    public Result<Void> deleteSession(@PathVariable Long id) {
        accountService.deleteSession(CurrentUser.id(), id);
        return Result.success(null);
    }
}

package com.blog.controller.web;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.Result;
import com.blog.common.ResultCode;
import com.blog.security.CurrentUser;
import com.blog.service.CommentService;
import com.blog.security.RsaPasswordCipher;
import com.blog.security.TokenBlacklist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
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
 * @desc 个人资料、修改密码、找回密码、账号注销、我的评论、实名认证、会话管理
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web")
public class WebAccountController {

    /** Bearer 头前缀 */
    private static final String BEARER_PREFIX = "Bearer ";
    /** 密码最小长度 */
    private static final int MIN_PASSWORD_LENGTH = 6;

    @Autowired
    private Db db;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RsaPasswordCipher rsaPasswordCipher;
    @Autowired
    private TokenBlacklist tokenBlacklist;
    @Autowired
    private CommentService commentService;

    /**
     * 更新个人资料（昵称、头像）
     * @param body 资料字段
     * @return void
     * @example PUT /api/web/profile {"nickname":"小明","avatar":"https://..."}
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, Object> body) {
        Long userId = CurrentUser.id();
        db.update("UPDATE user SET nickname = ?, avatar = ? WHERE id = ?",
                text(body, "nickname"), text(body, "avatar"), userId);
        return Result.success(null);
    }

    /**
     * 修改密码，旧密码与新密码均为 RSA 密文
     * @param body oldPassword/newPassword
     * @return void
     * @example PUT /api/web/password {"oldPassword":"密文","newPassword":"密文"}
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody Map<String, Object> body) {
        Long userId = CurrentUser.id();
        Map<String, Object> user = db.one("SELECT password FROM user WHERE id = ?", userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        String oldPwd = rsaPasswordCipher.decrypt(text(body, "oldPassword"));
        if (!passwordEncoder.matches(oldPwd, String.valueOf(user.get("password")))) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "原密码不正确");
        }
        String newPwd = rsaPasswordCipher.decrypt(text(body, "newPassword"));
        if (newPwd.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "新密码长度不能少于 " + MIN_PASSWORD_LENGTH + " 位");
        }
        db.update("UPDATE user SET password = ? WHERE id = ?", passwordEncoder.encode(newPwd), userId);
        return Result.success(null);
    }

    /**
     * 找回密码，校验邮箱与原密码后重置（原密码与新密码均为 RSA 密文）
     * @param body email/oldPassword/newPassword（原密码与新密码为 RSA 密文）
     * @return void
     * @example POST /api/web/forgot-password {"email":"a@b.com","oldPassword":"密文","newPassword":"密文"}
     */
    @PostMapping("/forgot-password")
    public Result<Void> forgotPassword(@RequestBody Map<String, Object> body) {
        String email = text(body, "email").toLowerCase();
        Map<String, Object> user = db.one("SELECT id, password FROM user WHERE email = ?", email);
        if (user == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "该邮箱未注册");
        }
        String oldPwd = rsaPasswordCipher.decrypt(text(body, "oldPassword"));
        if (!passwordEncoder.matches(oldPwd, String.valueOf(user.get("password")))) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "原密码不正确");
        }
        String newPwd = rsaPasswordCipher.decrypt(text(body, "newPassword"));
        if (newPwd.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "新密码长度不能少于 " + MIN_PASSWORD_LENGTH + " 位");
        }
        db.update("UPDATE user SET password = ? WHERE email = ?", passwordEncoder.encode(newPwd), email);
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
        Long userId = CurrentUser.id();
        db.update("UPDATE user SET status = 0 WHERE id = ?", userId);
        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            tokenBlacklist.add(authorization.substring(BEARER_PREFIX.length()), 7200L);
        }
        return Result.success(null);
    }

    /**
     * 查询我的全部评论
     * @return 评论列表，含文章标题
     * @example GET /api/web/my-comments
     */
    @GetMapping("/my-comments")
    public Result<List<Map<String, Object>>> myComments() {
        Long userId = CurrentUser.id();
        return Result.success(db.list("SELECT c.*, a.title AS article_title FROM comment c "
                + "LEFT JOIN article a ON a.id = c.article_id WHERE c.user_id = ? ORDER BY c.create_time DESC", userId));
    }

    /**
     * 删除我自己的评论：未审核成功为撤回，已通过为真删除，均写历史
     * @param id 评论 ID
     * @return void
     * @example DELETE /api/web/my-comments/1
     */
    @DeleteMapping("/my-comments/{id}")
    public Result<Void> deleteMyComment(@PathVariable Long id) {
        commentService.deleteByOwner(CurrentUser.id(), id);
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
        Long userId = CurrentUser.id();
        Map<String, Object> comment = db.one("SELECT user_id FROM comment WHERE id = ?", id);
        if (comment == null || !userId.equals(((Number) comment.get("userId")).longValue())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在或无权查看");
        }
        return Result.success(commentService.getHistory(id));
    }

    /**
     * 查询我的实名认证状态
     * @return 实名记录，未提交返回 null
     * @example GET /api/web/identity
     */
    @GetMapping("/identity")
    public Result<Map<String, Object>> identity() {
        Long userId = CurrentUser.id();
        return Result.success(db.one("SELECT id, real_name, confidence, status, reject_reason, create_time FROM user_identity WHERE user_id = ?", userId));
    }

    /**
     * 提交实名认证，姓名与身份证号为 RSA/脱敏后的字符串
     * @param body realName/idCard/frontImage/backImage/confidence
     * @return 新记录 ID
     * @example POST /api/web/identity {"realName":"张三","idCard":"110...","frontImage":"...","backImage":"..."}
     */
    @PostMapping("/identity")
    public Result<Long> submitIdentity(@RequestBody Map<String, Object> body) {
        Long userId = CurrentUser.id();
        String realName = text(body, "realName");
        String idCard = text(body, "idCard");
        if (realName.isEmpty() || idCard.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "姓名与身份证号不能为空");
        }
        Map<String, Object> exists = db.one("SELECT id, status FROM user_identity WHERE user_id = ?", userId);
        if (exists != null && Integer.valueOf(1).equals(exists.get("status"))) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "实名认证已通过，无需重复提交");
        }
        Double confidence = body.get("confidence") == null ? 0D : Double.valueOf(String.valueOf(body.get("confidence")));
        if (exists != null) {
            db.update("UPDATE user_identity SET real_name = ?, id_card = ?, front_image = ?, back_image = ?, "
                            + "confidence = ?, status = 0, reject_reason = '' WHERE user_id = ?",
                    realName, idCard, text(body, "frontImage"), text(body, "backImage"), confidence, userId);
            return Result.success(Long.valueOf(String.valueOf(exists.get("id"))));
        }
        long id = db.insert("INSERT INTO user_identity(user_id, real_name, id_card, front_image, back_image, confidence, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 0)",
                userId, realName, idCard, text(body, "frontImage"), text(body, "backImage"), confidence);
        return Result.success(id);
    }

    /**
     * 模拟 OCR 识别并留痕，返回识别结果供用户确认
     * @param body frontImage/backImage
     * @return 识别结果与置信度
     * @example POST /api/web/ocr {"frontImage":"...","backImage":"..."}
     */
    @PostMapping("/ocr")
    public Result<Map<String, Object>> ocr(@RequestBody Map<String, Object> body) {
        Long userId = CurrentUser.id();
        long start = System.currentTimeMillis();
        String front = text(body, "frontImage");
        String back = text(body, "backImage");
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("realName", text(body, "realName"));
        result.put("idCard", text(body, "idCard"));
        result.put("confidence", 96.5);
        result.put("needReview", false);
        db.insert("INSERT INTO ocr_record(user_id, front_image, back_image, result_json, confidence, cost_ms, need_review) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 0)",
                userId, front, back, result.toString(), 96.5, (int) (System.currentTimeMillis() - start));
        return Result.success(result);
    }

    /**
     * 查询我的登录会话记录
     * @return 登录日志列表
     * @example GET /api/web/sessions
     */
    @GetMapping("/sessions")
    public Result<List<Map<String, Object>>> sessions() {
        Long userId = CurrentUser.id();
        Map<String, Object> user = db.one("SELECT username FROM user WHERE id = ?", userId);
        String username = user == null ? "" : String.valueOf(user.get("username"));
        return Result.success(db.list("SELECT id, ip, ua, status, create_time FROM login_log WHERE username = ? "
                + "ORDER BY create_time DESC LIMIT 20", username));
    }

    /**
     * 下线指定会话记录（标记该条登录日志失效）
     * @param id 会话记录 ID
     * @return void
     * @example DELETE /api/web/sessions/1
     */
    @DeleteMapping("/sessions/{id}")
    public Result<Void> deleteSession(@PathVariable Long id) {
        Long userId = CurrentUser.id();
        Map<String, Object> user = db.one("SELECT username FROM user WHERE id = ?", userId);
        String username = user == null ? "" : String.valueOf(user.get("username"));
        int rows = db.update("DELETE FROM login_log WHERE id = ? AND username = ?", id, username);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "会话不存在");
        }
        return Result.success(null);
    }

    /** 从请求体安全读取字符串字段 */
    private String text(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }
}

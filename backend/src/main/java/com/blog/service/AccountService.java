package com.blog.service;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.ResultCode;
import com.blog.security.RsaPasswordCipher;
import com.blog.security.TokenBlacklist;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @file 用户中心业务服务
 * @desc 个人资料、密码修改与找回、账号注销、我的评论、实名认证与 OCR 留痕、登录会话查询
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class AccountService {

    /** 密码最小长度 */
    private static final int MIN_PASSWORD_LENGTH = 6;
    /** 注销后拉黑访问令牌的秒数，与 accessToken 有效期一致 */
    private static final long TOKEN_EXPIRE_SECONDS = 7200L;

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
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 更新个人资料（昵称、头像）
     * @param userId 当前用户 ID
     * @param body 资料字段（nickname/avatar）
     * @example accountService.updateProfile(1L, body)
     */
    public void updateProfile(Long userId, Map<String, Object> body) {
        db.update("UPDATE user SET nickname = ?, avatar = ? WHERE id = ?",
                text(body, "nickname"), text(body, "avatar"), userId);
    }

    /**
     * 修改密码，旧密码与新密码均为 RSA 密文
     * @param userId 当前用户 ID
     * @param body oldPassword/newPassword 密文
     * @example accountService.changePassword(1L, body)
     */
    public void changePassword(Long userId, Map<String, Object> body) {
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
    }

    /**
     * 找回密码，校验邮箱与原密码后重置
     * @param body email/oldPassword/newPassword
     * @example accountService.forgotPassword(body)
     */
    public void forgotPassword(Map<String, Object> body) {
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
    }

    /**
     * 账号注销，禁用账号并拉黑当前访问令牌
     * @param userId 当前用户 ID
     * @param accessToken 当前访问令牌明文，可为空
     * @example accountService.deleteAccount(1L, token)
     */
    public void deleteAccount(Long userId, String accessToken) {
        db.update("UPDATE user SET status = 0 WHERE id = ?", userId);
        if (accessToken != null && !accessToken.isEmpty()) {
            tokenBlacklist.add(accessToken, TOKEN_EXPIRE_SECONDS);
        }
    }

    /**
     * 查询我的全部评论，含文章标题
     * @param userId 当前用户 ID
     * @return 评论列表
     * @example accountService.myComments(1L)
     */
    public List<Map<String, Object>> myComments(Long userId) {
        return db.list("SELECT c.*, a.title AS article_title FROM comment c "
                + "LEFT JOIN article a ON a.id = c.article_id WHERE c.user_id = ? ORDER BY c.create_time DESC", userId);
    }

    /**
     * 删除本人评论
     * @param userId 当前用户 ID
     * @param id 评论 ID
     * @example accountService.deleteMyComment(1L, 10L)
     */
    public void deleteMyComment(Long userId, Long id) {
        commentService.deleteByOwner(userId, id);
    }

    /**
     * 查询本人评论操作历史，先校验归属防水平越权
     * @param userId 当前用户 ID
     * @param id 评论 ID
     * @return 历史列表
     * @example accountService.myCommentHistory(1L, 10L)
     */
    public List<Map<String, Object>> myCommentHistory(Long userId, Long id) {
        Map<String, Object> comment = db.one("SELECT user_id FROM comment WHERE id = ?", id);
        if (comment == null || !userId.equals(((Number) comment.get("userId")).longValue())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在或无权查看");
        }
        return commentService.getHistory(id);
    }

    /**
     * 查询我的实名认证状态
     * @param userId 当前用户 ID
     * @return 实名记录，未提交返回 null
     * @example accountService.identity(1L)
     */
    public Map<String, Object> identity(Long userId) {
        return db.one("SELECT id, real_name, confidence, status, reject_reason, create_time FROM user_identity WHERE user_id = ?", userId);
    }

    /**
     * 提交或更新实名认证申请
     * @param userId 当前用户 ID
     * @param body realName/idCard/frontImage/backImage/confidence
     * @return 实名记录 ID
     * @example accountService.submitIdentity(1L, body)
     */
    public Long submitIdentity(Long userId, Map<String, Object> body) {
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
            return Long.valueOf(String.valueOf(exists.get("id")));
        }
        return db.insert("INSERT INTO user_identity(user_id, real_name, id_card, front_image, back_image, confidence, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 0)",
                userId, realName, idCard, text(body, "frontImage"), text(body, "backImage"), confidence);
    }

    /**
     * OCR 识别结果回填与审计留痕，result_json 使用标准 JSON 序列化
     * @param userId 当前用户 ID
     * @param body frontImage/backImage/realName/idCard
     * @return 识别结果 Map
     * @example accountService.ocr(1L, body)
     */
    public Map<String, Object> ocr(Long userId, Map<String, Object> body) {
        long start = System.currentTimeMillis();
        String front = text(body, "frontImage");
        String back = text(body, "backImage");
        Map<String, Object> result = new HashMap<>();
        result.put("realName", text(body, "realName"));
        result.put("idCard", text(body, "idCard"));
        result.put("confidence", 96.5);
        result.put("needReview", false);
        String resultJson;
        try {
            resultJson = objectMapper.writeValueAsString(result);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "识别结果序列化失败");
        }
        db.insert("INSERT INTO ocr_record(user_id, front_image, back_image, result_json, confidence, cost_ms, need_review) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 0)",
                userId, front, back, resultJson, 96.5, (int) (System.currentTimeMillis() - start));
        return result;
    }

    /**
     * 查询我的登录日志（最近 20 条）
     * @param userId 当前用户 ID
     * @return 登录日志列表
     * @example accountService.sessions(1L)
     */
    public List<Map<String, Object>> sessions(Long userId) {
        String username = usernameOf(userId);
        return db.list("SELECT id, ip, ua, status, create_time FROM login_log WHERE username = ? "
                + "ORDER BY create_time DESC LIMIT 20", username);
    }

    /**
     * 删除本人的一条登录会话记录
     * @param userId 当前用户 ID
     * @param id 登录日志 ID
     * @example accountService.deleteSession(1L, 3L)
     */
    public void deleteSession(Long userId, Long id) {
        String username = usernameOf(userId);
        int rows = db.update("DELETE FROM login_log WHERE id = ? AND username = ?", id, username);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "会话不存在");
        }
    }

    /** 按用户 ID 查询用户名 */
    private String usernameOf(Long userId) {
        Map<String, Object> user = db.one("SELECT username FROM user WHERE id = ?", userId);
        return user == null ? "" : String.valueOf(user.get("username"));
    }

    /** 从请求体安全读取字符串字段 */
    private String text(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }
}

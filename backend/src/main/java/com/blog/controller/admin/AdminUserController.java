package com.blog.controller.admin;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.Result;
import com.blog.common.ResultCode;
import com.blog.security.RsaPasswordCipher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @file 后台用户与审核接口
 * @desc 用户列表启停/重置密码、实名审核、评论回复、敏感词、留言审核
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    @Autowired
    private Db db;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RsaPasswordCipher rsaPasswordCipher;

    /** 查询用户列表（后端分页） */
    @GetMapping("/users")
    public Result<Map<String, Object>> users(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Integer status) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 50);
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            where.append(" AND (username LIKE ? OR email LIKE ? OR nickname LIKE ?)");
            args.add(kw);
            args.add(kw);
            args.add(kw);
        }
        if (status != null) {
            where.append(" AND status = ?");
            args.add(status);
        }
        long total = db.scalar("SELECT COUNT(*) FROM user" + where, Long.class, args.toArray());
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add((safePage - 1) * safeSize);
        pageArgs.add(safeSize);
        List<Map<String, Object>> list = db.list("SELECT id, username, email, nickname, avatar, role, status, create_time FROM user"
                + where + " ORDER BY id ASC LIMIT ?, ?", pageArgs.toArray());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("page", safePage);
        data.put("pageSize", safeSize);
        data.put("total", total);
        data.put("list", list);
        return Result.success(data);
    }

    /** 启用或禁用用户 */
    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        int status = Integer.parseInt(String.valueOf(body.get("status")));
        db.update("UPDATE user SET status = ? WHERE id = ?", status, id);
        return Result.success(null);
    }

    /** 重置用户密码，新密码为 RSA 密文 */
    @PutMapping("/users/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String raw = rsaPasswordCipher.decrypt(String.valueOf(body.get("password")));
        if (raw.length() < 6) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "密码长度不能少于 6 位");
        }
        db.update("UPDATE user SET password = ? WHERE id = ?", passwordEncoder.encode(raw), id);
        return Result.success(null);
    }

    /** 查询实名认证审核列表 */
    @GetMapping("/identity-audits")
    public Result<List<Map<String, Object>>> identityAudits() {
        return Result.success(db.list("SELECT u.username, u.email, i.* FROM user_identity i "
                + "JOIN user u ON u.id = i.user_id ORDER BY i.create_time DESC"));
    }

    /** 单条实名审核：通过或驳回 */
    @PutMapping("/identity-audits/{id}")
    public Result<Void> auditIdentity(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        int status = Integer.parseInt(String.valueOf(body.get("status")));
        String reason = body.get("reason") == null ? "" : String.valueOf(body.get("reason"));
        db.update("UPDATE user_identity SET status = ?, reject_reason = ? WHERE id = ?", status, reason, id);
        return Result.success(null);
    }

    /** 查询实名图片与审核记录 */
    @GetMapping("/identity-audits/{id}/detail")
    public Result<Map<String, Object>> identityDetail(@PathVariable Long id) {
        Map<String, Object> identity = db.one("SELECT * FROM user_identity WHERE id = ?", id);
        if (identity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "实名记录不存在");
        }
        List<Map<String, Object>> ocrRecords = db.list("SELECT id, confidence, cost_ms, need_review, create_time "
                + "FROM ocr_record WHERE user_id = ? ORDER BY create_time DESC LIMIT 10", identity.get("userId"));
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("identity", identity);
        result.put("ocrRecords", ocrRecords);
        return Result.success(result);
    }

    /** 后台回复评论 */
    @PostMapping("/comments/{id}/reply")
    public Result<Long> replyComment(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Map<String, Object> parent = db.one("SELECT * FROM comment WHERE id = ?", id);
        if (parent == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在");
        }
        String content = body.get("content") == null ? "" : String.valueOf(body.get("content")).trim();
        if (content.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "回复内容不能为空");
        }
        return Result.success(db.insert("INSERT INTO comment(article_id, user_id, parent_id, nickname, content, status) "
                        + "VALUES (?, ?, ?, ?, ?, 1)",
                parent.get("articleId"), parent.get("userId"), id, "管理员", content));
    }

    /** 查询敏感词列表 */
    @GetMapping("/sensitive-words")
    public Result<List<Map<String, Object>>> sensitiveWords() {
        return Result.success(db.list("SELECT * FROM sensitive_word ORDER BY id DESC"));
    }

    /** 新增敏感词 */
    @PostMapping("/sensitive-words")
    public Result<Long> addSensitiveWord(@RequestBody Map<String, Object> body) {
        String word = body.get("word") == null ? "" : String.valueOf(body.get("word")).trim();
        if (word.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "敏感词不能为空");
        }
        int level = body.get("level") == null ? 1 : Integer.parseInt(String.valueOf(body.get("level")));
        return Result.success(db.insert("INSERT INTO sensitive_word(word, level) VALUES (?, ?)", word, level));
    }

    /** 批量导入敏感词，按换行或逗号分隔 */
    @PostMapping("/sensitive-words/import")
    public Result<Integer> importSensitiveWords(@RequestBody Map<String, Object> body) {
        String text = body.get("text") == null ? "" : String.valueOf(body.get("text"));
        int count = 0;
        for (String part : text.split("[\n,，]+")) {
            String word = part.trim();
            if (!word.isEmpty()) {
                db.update("INSERT IGNORE INTO sensitive_word(word, level) VALUES (?, 2)", word);
                count++;
            }
        }
        return Result.success(count);
    }

    /** 删除敏感词 */
    @DeleteMapping("/sensitive-words/{id}")
    public Result<Void> deleteSensitiveWord(@PathVariable Long id) {
        db.update("DELETE FROM sensitive_word WHERE id = ?", id);
        return Result.success(null);
    }

    /** 查询留言板列表（含待审） */
    @GetMapping("/guestbook")
    public Result<List<Map<String, Object>>> guestbookList() {
        return Result.success(db.list("SELECT * FROM guestbook ORDER BY create_time DESC LIMIT 200"));
    }

    /** 审核留言 */
    @PutMapping("/guestbook/{id}/audit")
    public Result<Void> auditGuestbook(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        int status = Integer.parseInt(String.valueOf(body.get("status")));
        db.update("UPDATE guestbook SET status = ? WHERE id = ?", status, id);
        return Result.success(null);
    }

    /** 查询账号解锁申请列表 */
    @GetMapping("/unlock-requests")
    public Result<List<Map<String, Object>>> unlockRequests() {
        return Result.success(db.list("SELECT r.*, u.locked FROM unlock_request r "
                + "LEFT JOIN user u ON r.username = u.username ORDER BY r.create_time DESC LIMIT 200"));
    }

    /** 解封账号：清零失败次数、解除锁定，并标记相关申请已处理 */
    @PutMapping("/users/{id}/unlock")
    public Result<Void> unlockUser(@PathVariable Long id) {
        Map<String, Object> user = db.one("SELECT username FROM user WHERE id = ?", id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "账号不存在");
        }
        db.update("UPDATE user SET locked = 0, fail_count = 0, lock_time = NULL WHERE id = ?", id);
        db.update("UPDATE unlock_request SET status = 1 WHERE username = ?", String.valueOf(user.get("username")));
        return Result.success(null);
    }
}

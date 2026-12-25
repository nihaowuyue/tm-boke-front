package com.blog.service;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.internet.MimeMessage;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/**
 * @file 邮件订阅服务
 * @desc 订阅/退订邮箱、文章发布群发通知、账号解锁申请通知管理员
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
@Service
public class EmailService {

    @Autowired
    private Db db;

    /** 邮箱格式正则 */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    /** 订阅邮箱最大长度 */
    private static final int MAX_EMAIL_LENGTH = 128;
    /** 单线程异步发送，避免阻塞文章发布 */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /**
     * 订阅新文通知，重复订阅幂等
     * @param rawEmail 订阅邮箱
     * @return void
     * @example POST /api/web/subscribe {"email":"tom@example.com"}
     */
    public void subscribe(String rawEmail) {
        String email = rawEmail == null ? "" : rawEmail.trim().toLowerCase();
        if (email.length() > MAX_EMAIL_LENGTH || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "邮箱格式不正确");
        }
        db.update("INSERT IGNORE INTO subscriber(email, status) VALUES (?, 1)", email);
    }

    /**
     * 退订新文通知
     * @param rawEmail 退订邮箱
     * @return void
     * @example POST /api/web/unsubscribe {"email":"tom@example.com"}
     */
    public void unsubscribe(String rawEmail) {
        String email = rawEmail == null ? "" : rawEmail.trim().toLowerCase();
        db.update("UPDATE subscriber SET status = 0 WHERE email = ?", email);
    }

    /**
     * 文章首次发布时异步群发新文通知；未配置 SMTP 时静默跳过
     * @param articleId 文章 ID
     * @param title 文章标题
     * @param summary 文章摘要
     * @param baseUrl 站点根地址
     * @return void
     */
    public void notifyNewArticle(Long articleId, String title, String summary, String baseUrl) {
        executor.submit(() -> sendNewArticleMail(articleId, title, summary, baseUrl));
    }

    /** 读取 SMTP 配置并群发，异常仅记录不影响发布流程 */
    private void sendNewArticleMail(Long articleId, String title, String summary, String baseUrl) {
        try {
            String host = config("smtpHost");
            String port = config("smtpPort");
            String user = config("smtpUser");
            String password = config("smtpPassword");
            if (host.isEmpty() || user.isEmpty() || password.isEmpty()) {
                return;
            }
            List<Map<String, Object>> subscribers = db.list(
                    "SELECT email FROM subscriber WHERE status = 1 AND email <> ''");
            if (subscribers.isEmpty()) {
                return;
            }

            JavaMailSenderImpl sender = new JavaMailSenderImpl();
            sender.setHost(host);
            sender.setPort(port.isEmpty() ? 465 : Integer.parseInt(port));
            sender.setUsername(user);
            sender.setPassword(password);
            sender.setDefaultEncoding("UTF-8");
            Properties props = sender.getJavaMailProperties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.connectiontimeout", "5000");
            props.put("mail.smtp.timeout", "5000");
            props.put("mail.smtp.writetimeout", "5000");

            String link = baseUrl + "/#/article/" + articleId;
            String content = "<div style=\"font-family:sans-serif;line-height:1.8;color:#1b1d29\">"
                    + "<h2>" + escape(title) + "</h2>"
                    + "<p>" + escape(summary) + "</p>"
                    + "<p><a href=\"" + escape(link) + "\">阅读全文 →</a></p>"
                    + "<hr/><p style=\"font-size:12px;color:#969bad\">您收到此邮件是因为订阅了博客新文通知。</p>"
                    + "</div>";

            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(user);
            helper.setSubject("新文章：" + title);
            helper.setText(content, true);
            String[] to = subscribers.stream()
                    .map(row -> String.valueOf(row.get("email")))
                    .toArray(String[]::new);
            // 密送，避免暴露其他订阅者邮箱
            helper.setBcc(to);
            sender.send(message);
        } catch (Exception ignored) {
            // 邮件发送失败不影响文章发布，后台邮件配置或 SMTP 恢复后可正常发送
        }
    }

    /**
     * 账号解锁申请通知管理员，异步发送；未配置 SMTP 时静默跳过（申请已落库，后台可见）
     * @param username 被锁定账号
     * @param contactEmail 申请人留的邮箱，可为空
     * @param ip 申请 IP
     * @param ua 设备摘要
     * @param adminEmail 管理员收件邮箱
     * @return void
     */
    public void notifyAdminUnlock(String username, String contactEmail, String ip, String ua, String adminEmail) {
        executor.submit(() -> sendUnlockMail(username, contactEmail, ip, ua, adminEmail));
    }

    /** 组装解锁申请邮件并发送 */
    private void sendUnlockMail(String username, String contactEmail, String ip, String ua, String adminEmail) {
        try {
            String host = config("smtpHost");
            String port = config("smtpPort");
            String user = config("smtpUser");
            String password = config("smtpPassword");
            if (host.isEmpty() || user.isEmpty() || password.isEmpty()) {
                return;
            }
            JavaMailSenderImpl sender = new JavaMailSenderImpl();
            sender.setHost(host);
            sender.setPort(port.isEmpty() ? 465 : Integer.parseInt(port));
            sender.setUsername(user);
            sender.setPassword(password);
            sender.setDefaultEncoding("UTF-8");
            Properties props = sender.getJavaMailProperties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.connectiontimeout", "5000");
            props.put("mail.smtp.timeout", "5000");
            props.put("mail.smtp.writetimeout", "5000");

            String content = "<div style=\"font-family:sans-serif;line-height:1.9;color:#1b1d29\">"
                    + "<h2>账号解锁申请</h2>"
                    + "<p>有账号因密码连续错误被锁定，申请解封：</p>"
                    + "<ul>"
                    + "<li>账号：" + escape(username) + "</li>"
                    + "<li>联系邮箱：" + escape(contactEmail.isEmpty() ? "未填写" : contactEmail) + "</li>"
                    + "<li>申请 IP：" + escape(ip) + "</li>"
                    + "<li>设备：" + escape(ua) + "</li>"
                    + "</ul>"
                    + "<p>请登录后台「账号解锁申请」页面审核并解封。</p>"
                    + "</div>";

            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(user);
            helper.setTo(adminEmail);
            helper.setSubject("【博客】账号解锁申请：" + username);
            helper.setText(content, true);
            sender.send(message);
        } catch (Exception ignored) {
            // 邮件失败不影响申请落库，管理员仍可在后台处理
        }
    }

    /** 读取站点配置值 */
    private String config(String key) {
        Map<String, Object> row = db.one("SELECT config_value FROM site_config WHERE config_key = ?", key);
        String value = row == null ? null : row.get("configValue") == null ? "" : String.valueOf(row.get("configValue"));
        return value.trim();
    }

    /** HTML 文本转义 */
    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}

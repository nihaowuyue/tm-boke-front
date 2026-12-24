package com.blog.controller.web;

import com.blog.common.Result;
import com.blog.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @file 邮件订阅接口
 * @desc 访客留邮箱订阅或退订新文通知
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web")
public class SubscriberController {

    @Autowired
    private EmailService emailService;

    /**
     * 订阅新文通知
     * @param body 请求体，包含 email
     * @return void
     * @example POST /api/web/subscribe {"email":"tom@example.com"}
     */
    @PostMapping("/subscribe")
    public Result<Void> subscribe(@RequestBody Map<String, Object> body) {
        emailService.subscribe(body == null ? null : String.valueOf(body.get("email") == null ? "" : body.get("email")));
        return Result.success(null);
    }

    /**
     * 退订新文通知
     * @param body 请求体，包含 email
     * @return void
     * @example POST /api/web/unsubscribe {"email":"tom@example.com"}
     */
    @PostMapping("/unsubscribe")
    public Result<Void> unsubscribe(@RequestBody Map<String, Object> body) {
        emailService.unsubscribe(body == null ? null : String.valueOf(body.get("email") == null ? "" : body.get("email")));
        return Result.success(null);
    }
}

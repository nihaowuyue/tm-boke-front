package com.ruoyi.blog.handler;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * @file 博客上传异常处理
 * @desc 单独处理博客上传文件超限异常，返回明确的大小限制文案
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestControllerAdvice(basePackages = "com.ruoyi.blog.controller")
public class BlogUploadExceptionHandler
{
    /**
     * 处理超过 multipart 限制的请求
     * @param e 文件超限异常
     * @return 统一错误响应
     * @example POST /blog/upload/image
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public AjaxResult handleMaxUploadSizeExceeded(MaxUploadSizeExceededException e)
    {
        return AjaxResult.error("图片大小超出限制，单张最大 5MB");
    }
}

package com.ruoyi.blog.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.blog.service.BlogFileStorageService;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * @file 博客图片上传接口
 * @desc 上传图片到门户后端同一上传目录，返回 /api/web/uploads/... 访问地址
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/upload")
public class BlogUploadController
{
    @Autowired
    private BlogFileStorageService fileStorageService;

    /**
     * 上传单张图片
     * @param file 图片文件（表单字段名 file）
     * @return 含 url、fileName、size 的结果，业务数据在 data 字段
     */
    @PreAuthorize("@ss.hasPermi('blog:upload:image')")
    @PostMapping("/image")
    public AjaxResult uploadImage(@RequestParam("file") MultipartFile file)
    {
        Map<String, Object> result = fileStorageService.storeImage(file);
        return AjaxResult.success(result);
    }
}

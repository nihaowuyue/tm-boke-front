package com.blog.controller.web;

import com.blog.common.Result;
import com.blog.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * @file 图片上传接口
 * @desc 登录用户上传文章插图、封面与头像，返回 /api/web/uploads/ 开头的可访问 URL
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/web/upload")
public class UploadController {

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * 上传单张图片
     * @param file 图片文件
     * @return 含 url、name、size 的响应
     * @example POST /api/web/upload/image (multipart/form-data, field=file)
     */
    @PostMapping("/image")
    public Result<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        return Result.success(fileStorageService.storeImage(file));
    }
}

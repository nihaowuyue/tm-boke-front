package com.ruoyi.blog.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 博客图片本地存储 Service
 * @desc 与门户后端共用上传目录：扩展名白名单、5MB 限制、真实图片内容校验、UUID 重命名、防路径穿越
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogFileStorageService
{
    /** 单张图片最大字节数：5MB */
    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;

    /** 允许的扩展名白名单 */
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "gif", "webp"));

    /** 图片公开访问 URL 前缀（由门户后端静态资源映射提供访问） */
    private static final String PUBLIC_URL_PREFIX = "/api/web/uploads/";

    @Value("${blog.upload.dir:./uploads}")
    private String uploadDir;

    /**
     * 校验并保存图片到本地磁盘，返回可直接写入文章正文或封面的相对 URL
     * @param file 上传的图片文件
     * @return 含 url、name、size 的 Map
     * @example blogFileStorageService.storeImage(file)
     */
    public Map<String, Object> storeImage(MultipartFile file)
    {
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("请选择要上传的图片");
        }
        if (file.getSize() > MAX_IMAGE_SIZE)
        {
            throw new ServiceException("图片大小不能超过 5MB");
        }
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension))
        {
            throw new ServiceException("仅支持 jpg、jpeg、png、gif、webp 格式图片");
        }
        verifyImageContent(file, extension);

        String subDir = new SimpleDateFormat("yyyy/MM").format(new Date());
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path targetDir = rootDir.resolve(subDir).normalize();
        Path targetFile = targetDir.resolve(fileName).normalize();
        if (!targetFile.startsWith(rootDir))
        {
            throw new ServiceException("非法文件路径");
        }

        try (InputStream inputStream = file.getInputStream())
        {
            Files.createDirectories(targetDir);
            Files.copy(inputStream, targetFile);
        }
        catch (IOException e)
        {
            throw new ServiceException("图片保存失败，请检查上传目录权限");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("url", PUBLIC_URL_PREFIX + subDir + "/" + fileName);
        result.put("fileName", originalName);
        result.put("size", file.getSize());
        return result;
    }

    private String extractExtension(String originalName)
    {
        if (originalName.contains("/") || originalName.contains("\\"))
        {
            return "";
        }
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == originalName.length() - 1)
        {
            return "";
        }
        return originalName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * 二次校验真实图片内容：webp 校验 RIFF/WEBP 魔数（JDK8 ImageIO 不解码 webp），其他用 ImageIO 解码
     */
    private void verifyImageContent(MultipartFile file, String extension)
    {
        try (InputStream inputStream = file.getInputStream())
        {
            if ("webp".equals(extension))
            {
                byte[] header = new byte[12];
                int read = inputStream.read(header);
                if (read < 12 || header[0] != 'R' || header[1] != 'I' || header[2] != 'F' || header[3] != 'F'
                        || header[8] != 'W' || header[9] != 'E' || header[10] != 'B' || header[11] != 'P')
                {
                    throw new ServiceException("图片文件内容无效");
                }
                return;
            }
            if (ImageIO.read(inputStream) == null)
            {
                throw new ServiceException("图片文件内容无效");
            }
        }
        catch (IOException e)
        {
            throw new ServiceException("图片读取失败，请重新选择文件");
        }
    }
}

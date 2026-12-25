package com.blog.service;

import com.blog.common.BusinessException;
import com.blog.common.ResultCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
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

/**
 * @file 本地图片存储服务
 * @desc 图片类型与大小白名单、真实图片内容二次校验、UUID 随机重命名与 yyyy/MM 分目录落盘
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class FileStorageService {

    /** 单张图片最大字节数：5MB，与 spring.servlet.multipart.max-file-size 保持一致 */
    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;

    /** 允许的扩展名白名单 */
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "gif", "webp"));

    /** 对外访问 URL 前缀，与 WebMvcConfig 资源映射一致 */
    private static final String PUBLIC_URL_PREFIX = "/api/web/uploads/";

    @Value("${blog.upload.dir:./uploads}")
    private String uploadDir;

    /**
     * 校验并保存图片到本地，返回可公开访问的相对 URL
     * @param file 上传文件
     * @return 含 url、name、size 的 Map
     * @example fileStorageService.storeImage(file)
     */
    public Map<String, Object> storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请选择要上传的图片");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "图片大小不能超过 5MB");
        }
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "仅支持 jpg、jpeg、png、gif、webp 格式图片");
        }
        verifyImageContent(file, extension);

        String subDir = new SimpleDateFormat("yyyy/MM").format(new Date());
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path rootDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path targetDir = rootDir.resolve(subDir).normalize();
        Path targetFile = targetDir.resolve(fileName).normalize();
        if (!targetFile.startsWith(rootDir)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "非法文件路径");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.createDirectories(targetDir);
            Files.copy(inputStream, targetFile);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "图片保存失败，请稍后重试");
        }

        String url = PUBLIC_URL_PREFIX + subDir + "/" + fileName;
        Map<String, Object> result = new HashMap<>();
        result.put("url", url);
        result.put("name", originalName);
        result.put("size", file.getSize());
        return result;
    }

    /** 提取纯小写扩展名，拒绝带路径分隔符的文件名 */
    private String extractExtension(String originalName) {
        if (originalName.contains("/") || originalName.contains("\\")) {
            return "";
        }
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == originalName.length() - 1) {
            return "";
        }
        return originalName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * 二次校验文件真实内容，防止伪装后缀的脚本文件上传：
     * webp 校验 RIFF/WEBP 魔数（JDK8 ImageIO 默认不解码 webp），其余格式用 ImageIO 实际解码
     */
    private void verifyImageContent(MultipartFile file, String extension) {
        try (InputStream inputStream = file.getInputStream()) {
            if ("webp".equals(extension)) {
                byte[] header = new byte[12];
                int read = inputStream.read(header);
                if (read < 12 || header[0] != 'R' || header[1] != 'I' || header[2] != 'F' || header[3] != 'F'
                        || header[8] != 'W' || header[9] != 'E' || header[10] != 'B' || header[11] != 'P') {
                    throw new BusinessException(ResultCode.PARAM_ERROR, "图片文件内容无效");
                }
                return;
            }
            if (ImageIO.read(inputStream) == null) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "图片文件内容无效");
            }
        } catch (IOException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "图片读取失败，请重新选择文件");
        }
    }
}

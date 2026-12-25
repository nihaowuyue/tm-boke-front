package com.ruoyi.blog.service;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.blog.mapper.BlogConfigMapper;

/**
 * @file 博客站点配置 Service
 * @desc 读取与批量保存博客 site_config 键值对
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogConfigService
{
    /** 站点设置页可编辑的常用配置说明（未列出的已有键也会一并回显并保留） */
    private static final Map<String, String> KNOWN_DESCRIPTIONS = new LinkedHashMap<>();

    static
    {
        KNOWN_DESCRIPTIONS.put("name", "站点名称");
        KNOWN_DESCRIPTIONS.put("logo", "站点 Logo 地址");
        KNOWN_DESCRIPTIONS.put("description", "站点描述");
        KNOWN_DESCRIPTIONS.put("keywords", "SEO 关键词（英文逗号分隔）");
        KNOWN_DESCRIPTIONS.put("icp", "ICP 备案号");
        KNOWN_DESCRIPTIONS.put("rss", "是否开启 RSS（true/false）");
        KNOWN_DESCRIPTIONS.put("commentEnabled", "是否开启评论（true/false）");
        KNOWN_DESCRIPTIONS.put("registerEnabled", "是否开放注册（true/false）");
        KNOWN_DESCRIPTIONS.put("privacy", "隐私政策说明");
        KNOWN_DESCRIPTIONS.put("maintenance", "是否开启维护模式（true/false）");
        KNOWN_DESCRIPTIONS.put("smtpHost", "SMTP 服务器地址");
        KNOWN_DESCRIPTIONS.put("smtpPort", "SMTP 端口");
        KNOWN_DESCRIPTIONS.put("smtpUsername", "SMTP 发件账号");
        KNOWN_DESCRIPTIONS.put("smtpPassword", "SMTP 授权码/密码");
        KNOWN_DESCRIPTIONS.put("sensitive_replacement", "敏感词替换字符（默认 ***）");
        KNOWN_DESCRIPTIONS.put("overload_enabled", "过载保护开关（1/0，修改后需重启门户后端生效）");
        KNOWN_DESCRIPTIONS.put("overload_threshold", "过载阈值（窗口内最大请求数，需重启门户生效）");
        KNOWN_DESCRIPTIONS.put("overload_window_ms", "过载统计窗口毫秒（需重启门户生效）");
        KNOWN_DESCRIPTIONS.put("overload_cooldown_ms", "过载冷却毫秒（需重启门户生效）");
    }

    @Autowired
    private BlogConfigMapper configMapper;

    /**
     * 查询全部站点配置，返回有序 KV Map（键为配置键）
     * @return 配置键值对 Map
     * @example blogConfigService.getAllConfigs()
     */
    public Map<String, String> getAllConfigs()
    {
        Map<String, String> map = new LinkedHashMap<>();
        for (Map<String, Object> row : configMapper.selectAll())
        {
            Object value = row.get("configValue");
            map.put(String.valueOf(row.get("configKey")), value == null ? "" : String.valueOf(value));
        }
        return map;
    }

    /**
     * 查询站点配置说明映射，供前端表单 label 使用
     * @return 配置键 -> 中文说明
     * @example blogConfigService.getDescriptions()
     */
    public Map<String, String> getDescriptions()
    {
        return KNOWN_DESCRIPTIONS;
    }

    /**
     * 批量保存站点配置
     * @param body 配置键值对
     * @return 是否包含门户内存缓存的过载参数（true 表示保存后需重启门户后端才能生效过载变更）
     * @example blogConfigService.saveConfigs(map)
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean saveConfigs(Map<String, Object> body)
    {
        boolean containsOverloadKey = false;
        if (body == null)
        {
            return false;
        }
        for (Map.Entry<String, Object> entry : body.entrySet())
        {
            String key = entry.getKey() == null ? "" : entry.getKey().trim();
            if (key.isEmpty())
            {
                continue;
            }
            String value = entry.getValue() == null ? "" : String.valueOf(entry.getValue());
            String description = KNOWN_DESCRIPTIONS.getOrDefault(key, key);
            configMapper.upsert(key, value, description);
            if (key.startsWith("overload_"))
            {
                containsOverloadKey = true;
            }
        }
        return containsOverloadKey;
    }
}

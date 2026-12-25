package com.ruoyi.blog.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.alibaba.fastjson2.JSON;
import com.ruoyi.blog.service.BlogConfigService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;

/**
 * @file 博客站点配置接口
 * @desc 读写 blog 库 site_config（博客自身站点设置，区别于若依参数设置），含前台导航菜单
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/config")
public class BlogConfigController
{
    /** 前台导航默认项，site_config.navigation 为空时使用 */
    private static final String DEFAULT_NAVIGATION = "["
            + "{\"title\":\"首页\",\"path\":\"/\",\"visible\":true},"
            + "{\"title\":\"文章\",\"path\":\"/articles\",\"visible\":true},"
            + "{\"title\":\"分类\",\"path\":\"/categories\",\"visible\":true},"
            + "{\"title\":\"归档\",\"path\":\"/archive\",\"visible\":true},"
            + "{\"title\":\"搜索\",\"path\":\"/search\",\"visible\":true},"
            + "{\"title\":\"关于\",\"path\":\"/about\",\"visible\":true}]";

    @Autowired
    private BlogConfigService configService;

    /**
     * 查询站点配置与字段说明
     * @return 含 configs 与 descriptions 的对象
     */
    @PreAuthorize("@ss.hasPermi('blog:config:list')")
    @GetMapping("/list")
    public AjaxResult list()
    {
        return AjaxResult.success(configService.getAllConfigs());
    }

    /**
     * 批量保存站点配置
     * @param body 配置键值对
     * @return 保存结果（若包含过载保护键则附加生效说明）
     */
    @PreAuthorize("@ss.hasPermi('blog:config:edit')")
    @PutMapping
    public AjaxResult save(@RequestBody Map<String, Object> body)
    {
        boolean hasOverloadKey = configService.saveConfigs(body);
        if (hasOverloadKey)
        {
            return AjaxResult.success("保存成功；过载保护（overload_*）参数在门户后端有内存缓存，需重启门户后端后生效");
        }
        return AjaxResult.success("保存成功，站点配置即时生效");
    }

    /**
     * 查询博客门户前台导航菜单，兼容旧版「标题=路径」文本配置
     * @return 导航项数组（title、path、visible）
     */
    @PreAuthorize("@ss.hasPermi('blog:navigation:list')")
    @GetMapping("/navigation")
    public AjaxResult getNavigation()
    {
        String raw = configService.getAllConfigs().get("navigation");
        if (StringUtils.isEmpty(raw))
        {
            return AjaxResult.success(JSON.parseArray(DEFAULT_NAVIGATION));
        }
        try
        {
            return AjaxResult.success(JSON.parseArray(raw));
        }
        catch (Exception e)
        {
            List<Map<String, Object>> items = new ArrayList<>();
            for (String line : raw.split("\\r?\\n"))
            {
                String text = line.trim();
                int idx = text.indexOf('=');
                if (idx <= 0 || idx == text.length() - 1)
                {
                    continue;
                }
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("title", text.substring(0, idx).trim());
                item.put("path", text.substring(idx + 1).trim());
                item.put("visible", true);
                items.add(item);
            }
            return AjaxResult.success(items);
        }
    }

    /**
     * 保存博客门户前台导航菜单，写入 site_config.navigation（JSON 数组）
     * @param items 导航项数组（title、path、visible）
     * @return 保存结果
     */
    @PreAuthorize("@ss.hasPermi('blog:navigation:edit')")
    @PutMapping("/navigation")
    public AjaxResult saveNavigation(@RequestBody List<Map<String, Object>> items)
    {
        if (items == null)
        {
            return AjaxResult.error("导航数据不能为空");
        }
        for (Map<String, Object> item : items)
        {
            String title = item.get("title") == null ? "" : String.valueOf(item.get("title")).trim();
            String path = item.get("path") == null ? "" : String.valueOf(item.get("path")).trim();
            if (title.isEmpty() || path.isEmpty())
            {
                return AjaxResult.error("导航项的标题和路径不能为空");
            }
            Object visible = item.get("visible");
            item.put("title", title);
            item.put("path", path);
            item.put("visible", visible == null || !"false".equals(String.valueOf(visible)));
        }
        configService.saveConfigs(Collections.singletonMap("navigation", JSON.toJSONString(items)));
        return AjaxResult.success("导航菜单已保存，门户前台即时生效");
    }
}

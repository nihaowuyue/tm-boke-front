package com.ruoyi.blog.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.blog.service.BlogConfigService;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * @file 博客站点配置接口
 * @desc 读写 blog 库 site_config（博客自身站点设置，区别于若依参数设置）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/config")
public class BlogConfigController
{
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
}

package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 博客站点配置 Mapper
 * @desc 读写 blog 库 site_config 表（与若依 sys_config 参数表区分）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogConfigMapper
{
    List<Map<String, Object>> selectAll();

    int upsert(@Param("key") String key, @Param("value") String value, @Param("description") String description);
}

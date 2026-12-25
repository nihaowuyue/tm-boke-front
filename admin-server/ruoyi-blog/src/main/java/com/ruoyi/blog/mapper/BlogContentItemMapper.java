package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;

/**
 * @file 展示型内容 Mapper
 * @desc 说说/相册/专栏/项目（content_item 表）分页与增删改
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogContentItemMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    int insert(Map<String, Object> data);

    int update(Map<String, Object> data);

    int deleteById(Long id);
}

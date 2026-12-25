package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;

/**
 * @file 敏感词 Mapper
 * @desc 敏感词分页、新增、批量导入与删除
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogSensitiveWordMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    int insert(Map<String, Object> data);

    int deleteById(Long id);
}

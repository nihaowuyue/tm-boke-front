package com.ruoyi.blog.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.blog.mapper.BlogContentItemMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 展示型内容 Service
 * @desc 说说、相册、专栏、项目四类展示内容的增删改查
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogContentItemService
{
    /** 允许的展示内容类型 */
    private static final List<String> ALLOWED_TYPES = Arrays.asList("moment", "gallery", "collection", "project");

    @Autowired
    private BlogContentItemMapper contentItemMapper;

    /**
     * 分页查询展示内容（配合 startPage）
     * @param query 含 type、keyword
     * @return 内容列表
     * @example blogContentItemService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return contentItemMapper.selectList(query);
    }

    /**
     * 新增展示内容
     * @param body 内容字段
     * @return 新记录 ID
     * @example blogContentItemService.add(body)
     */
    public Long add(Map<String, Object> body)
    {
        normalize(body);
        contentItemMapper.insert(body);
        return Long.valueOf(String.valueOf(body.get("id")));
    }

    /**
     * 修改展示内容
     * @param id 记录 ID
     * @param body 内容字段
     * @return 影响行数
     * @example blogContentItemService.update(1L, body)
     */
    public int update(Long id, Map<String, Object> body)
    {
        body.put("id", id);
        normalize(body);
        return contentItemMapper.update(body);
    }

    /**
     * 删除展示内容
     * @param id 记录 ID
     * @return 影响行数
     * @example blogContentItemService.delete(1L)
     */
    public int delete(Long id)
    {
        return contentItemMapper.deleteById(id);
    }

    private void normalize(Map<String, Object> body)
    {
        String type = body.get("type") == null ? "" : String.valueOf(body.get("type")).trim();
        if (!ALLOWED_TYPES.contains(type))
        {
            throw new ServiceException("内容类型只能是 moment、gallery、collection 或 project");
        }
        body.put("type", type);
        body.put("title", body.get("title") == null ? "" : String.valueOf(body.get("title")));
        body.put("content", body.get("content") == null ? "" : String.valueOf(body.get("content")));
        body.put("imageUrl", body.get("imageUrl") == null ? "" : String.valueOf(body.get("imageUrl")));
        body.put("linkUrl", body.get("linkUrl") == null ? "" : String.valueOf(body.get("linkUrl")));
        body.put("extraJson", body.get("extraJson") == null ? "" : String.valueOf(body.get("extraJson")));
        body.put("sort", body.get("sort") == null || String.valueOf(body.get("sort")).isEmpty() ? 0 : Integer.parseInt(String.valueOf(body.get("sort"))));
        body.put("status", body.get("status") == null ? 1 : Integer.parseInt(String.valueOf(body.get("status"))));
    }
}

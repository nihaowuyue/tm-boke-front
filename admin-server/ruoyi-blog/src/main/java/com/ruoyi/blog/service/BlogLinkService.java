package com.ruoyi.blog.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.blog.mapper.BlogLinkMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 友链 Service
 * @desc 友情链接增删改与审核状态维护
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogLinkService
{
    @Autowired
    private BlogLinkMapper linkMapper;

    /**
     * 分页查询友链（配合 startPage）
     * @param query 含 keyword、status
     * @return 友链列表
     * @example blogLinkService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return linkMapper.selectList(query);
    }

    /**
     * 新增友链
     * @param body 友链字段
     * @return 新友链 ID
     * @example blogLinkService.add(body)
     */
    public Long add(Map<String, Object> body)
    {
        normalize(body);
        linkMapper.insert(body);
        return Long.valueOf(String.valueOf(body.get("id")));
    }

    /**
     * 修改友链
     * @param id 友链 ID
     * @param body 友链字段
     * @return 影响行数
     * @example blogLinkService.update(1L, body)
     */
    public int update(Long id, Map<String, Object> body)
    {
        body.put("id", id);
        normalize(body);
        return linkMapper.update(body);
    }

    /**
     * 删除友链
     * @param id 友链 ID
     * @return 影响行数
     * @example blogLinkService.delete(1L)
     */
    public int delete(Long id)
    {
        return linkMapper.deleteById(id);
    }

    private void normalize(Map<String, Object> body)
    {
        String name = body.get("name") == null ? "" : String.valueOf(body.get("name")).trim();
        String url = body.get("url") == null ? "" : String.valueOf(body.get("url")).trim();
        if (name.isEmpty() || url.isEmpty())
        {
            throw new ServiceException("友链名称与地址不能为空");
        }
        body.put("name", name);
        body.put("url", url);
        body.put("logo", body.get("logo") == null ? "" : String.valueOf(body.get("logo")));
        body.put("description", body.get("description") == null ? "" : String.valueOf(body.get("description")));
        body.put("sort", body.get("sort") == null || String.valueOf(body.get("sort")).isEmpty() ? 0 : Integer.parseInt(String.valueOf(body.get("sort"))));
        body.put("status", body.get("status") == null ? 1 : Integer.parseInt(String.valueOf(body.get("status"))));
    }
}

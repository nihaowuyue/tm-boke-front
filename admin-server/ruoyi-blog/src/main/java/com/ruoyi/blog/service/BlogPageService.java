package com.ruoyi.blog.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.blog.mapper.BlogPageMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 独立页面 Service
 * @desc 独立页面（如关于页）增删改查
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogPageService
{
    @Autowired
    private BlogPageMapper pageMapper;

    /**
     * 分页查询独立页面（配合 startPage）
     * @param query 查询条件（keyword）
     * @return 页面列表
     * @example blogPageService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return pageMapper.selectList(query);
    }

    /**
     * 查询独立页面详情
     * @param id 页面 ID
     * @return 页面详情
     * @example blogPageService.detail(1L)
     */
    public Map<String, Object> detail(Long id)
    {
        Map<String, Object> page = pageMapper.selectById(id);
        if (page == null)
        {
            throw new ServiceException("页面不存在");
        }
        return page;
    }

    /**
     * 新增独立页面
     * @param body 含 slug、title、content、status
     * @return 新页面 ID
     * @example blogPageService.addPage(body)
     */
    public Long addPage(Map<String, Object> body)
    {
        normalize(body, null);
        pageMapper.insert(body);
        return Long.valueOf(String.valueOf(body.get("id")));
    }

    /**
     * 修改独立页面
     * @param id 页面 ID
     * @param body 含 slug、title、content、status
     * @return 影响行数
     * @example blogPageService.updatePage(1L, body)
     */
    public int updatePage(Long id, Map<String, Object> body)
    {
        body.put("id", id);
        normalize(body, id);
        return pageMapper.update(body);
    }

    /**
     * 删除独立页面
     * @param id 页面 ID
     * @return 影响行数
     * @example blogPageService.deletePage(1L)
     */
    public int deletePage(Long id)
    {
        return pageMapper.deleteById(id);
    }

    private void normalize(Map<String, Object> body, Long excludeId)
    {
        String slug = body.get("slug") == null ? "" : String.valueOf(body.get("slug")).trim();
        String title = body.get("title") == null ? "" : String.valueOf(body.get("title")).trim();
        if (slug.isEmpty() || title.isEmpty())
        {
            throw new ServiceException("页面标识与标题不能为空");
        }
        if (pageMapper.countBySlug(slug, excludeId) > 0)
        {
            throw new ServiceException("页面标识 slug 已存在");
        }
        body.put("slug", slug);
        body.put("title", title);
        body.put("content", body.get("content") == null ? "" : String.valueOf(body.get("content")));
        body.put("status", body.get("status") == null ? 1 : Integer.parseInt(String.valueOf(body.get("status"))));
    }
}

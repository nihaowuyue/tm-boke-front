package com.ruoyi.blog.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.blog.mapper.BlogAnnouncementMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 公告 Service
 * @desc 站点公告增删改查
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogAnnouncementService
{
    @Autowired
    private BlogAnnouncementMapper announcementMapper;

    /**
     * 分页查询公告（配合 startPage）
     * @param query 含 keyword
     * @return 公告列表
     * @example blogAnnouncementService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return announcementMapper.selectList(query);
    }

    /**
     * 新增公告
     * @param body 公告字段
     * @return 新公告 ID
     * @example blogAnnouncementService.add(body)
     */
    public Long add(Map<String, Object> body)
    {
        normalize(body);
        announcementMapper.insert(body);
        return Long.valueOf(String.valueOf(body.get("id")));
    }

    /**
     * 修改公告
     * @param id 公告 ID
     * @param body 公告字段
     * @return 影响行数
     * @example blogAnnouncementService.update(1L, body)
     */
    public int update(Long id, Map<String, Object> body)
    {
        body.put("id", id);
        normalize(body);
        return announcementMapper.update(body);
    }

    /**
     * 删除公告
     * @param id 公告 ID
     * @return 影响行数
     * @example blogAnnouncementService.delete(1L)
     */
    public int delete(Long id)
    {
        return announcementMapper.deleteById(id);
    }

    private void normalize(Map<String, Object> body)
    {
        String title = body.get("title") == null ? "" : String.valueOf(body.get("title")).trim();
        if (title.isEmpty())
        {
            throw new ServiceException("公告标题不能为空");
        }
        body.put("title", title);
        body.put("content", body.get("content") == null ? "" : String.valueOf(body.get("content")));
        body.put("startTime", emptyToNull(body.get("startTime")));
        body.put("endTime", emptyToNull(body.get("endTime")));
        body.put("visible", body.get("visible") == null ? 1 : Integer.parseInt(String.valueOf(body.get("visible"))));
    }

    private Object emptyToNull(Object value)
    {
        return value == null || String.valueOf(value).trim().isEmpty() ? null : value;
    }
}

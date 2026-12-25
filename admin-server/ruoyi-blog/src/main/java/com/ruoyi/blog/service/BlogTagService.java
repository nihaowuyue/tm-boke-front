package com.ruoyi.blog.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.blog.mapper.BlogTagMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 博客标签 Service
 * @desc 标签增删改查与合并（合并时迁移文章关联后删除源标签）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogTagService
{
    @Autowired
    private BlogTagMapper tagMapper;

    /**
     * 分页查询标签（配合 startPage）
     * @param query 查询条件（keyword）
     * @return 标签列表
     * @example blogTagService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return tagMapper.selectList(query);
    }

    /**
     * 查询全部标签（供标签多选下拉使用）
     * @return 标签 id/name 列表
     * @example blogTagService.selectAll()
     */
    public List<Map<String, Object>> selectAll()
    {
        return tagMapper.selectAll();
    }

    /**
     * 新增标签
     * @param body 含 name、slug
     * @return 新标签 ID
     * @example blogTagService.addTag(body)
     */
    public Long addTag(Map<String, Object> body)
    {
        normalize(body, null);
        tagMapper.insert(body);
        return Long.valueOf(String.valueOf(body.get("id")));
    }

    /**
     * 修改标签
     * @param id 标签 ID
     * @param body 含 name、slug
     * @return 影响行数
     * @example blogTagService.updateTag(1L, body)
     */
    public int updateTag(Long id, Map<String, Object> body)
    {
        body.put("id", id);
        normalize(body, id);
        return tagMapper.update(body);
    }

    /**
     * 删除标签并清理文章标签关联
     * @param id 标签 ID
     * @return 影响行数
     * @example blogTagService.deleteTag(1L)
     */
    @Transactional(rollbackFor = Exception.class)
    public int deleteTag(Long id)
    {
        tagMapper.deleteArticleRelations(id);
        return tagMapper.deleteById(id);
    }

    /**
     * 合并标签：将 sourceId 的文章关联迁移到 targetId 后删除 sourceId
     * @param body 含 sourceId、targetId
     * @return void
     * @example blogTagService.mergeTag(body)
     */
    @Transactional(rollbackFor = Exception.class)
    public void mergeTag(Map<String, Object> body)
    {
        Long sourceId = toLong(body.get("sourceId"));
        Long targetId = toLong(body.get("targetId"));
        if (sourceId == null || targetId == null || sourceId.equals(targetId))
        {
            throw new ServiceException("请选择两个不同的标签进行合并");
        }
        tagMapper.mergeArticleTags(sourceId, targetId);
        tagMapper.deleteArticleRelations(sourceId);
        tagMapper.deleteById(sourceId);
    }

    /**
     * 校验并补全标签字段
     * @param body 标签参数
     * @param excludeId 修改时排除的自身 ID
     * @return void
     */
    private void normalize(Map<String, Object> body, Long excludeId)
    {
        String name = body.get("name") == null ? "" : String.valueOf(body.get("name")).trim();
        String slug = body.get("slug") == null ? "" : String.valueOf(body.get("slug")).trim();
        if (name.isEmpty())
        {
            throw new ServiceException("标签名称不能为空");
        }
        if (tagMapper.countByName(name, excludeId) > 0)
        {
            throw new ServiceException("标签名称已存在");
        }
        if (slug.isEmpty())
        {
            slug = name.toLowerCase().replaceAll("\\s+", "-");
        }
        body.put("name", name);
        body.put("slug", slug);
    }

    private Long toLong(Object value)
    {
        if (value == null || String.valueOf(value).isEmpty())
        {
            return null;
        }
        return Long.valueOf(String.valueOf(value));
    }
}

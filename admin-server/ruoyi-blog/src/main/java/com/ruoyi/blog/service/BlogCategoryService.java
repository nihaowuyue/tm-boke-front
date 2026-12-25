package com.ruoyi.blog.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.blog.mapper.BlogCategoryMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 博客分类 Service
 * @desc 分类增删改查与 slug 唯一性、引用保护校验
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogCategoryService
{
    @Autowired
    private BlogCategoryMapper categoryMapper;

    /**
     * 分页查询分类（供分类表格使用，配合 startPage）
     * @param query 查询条件（keyword）
     * @return 分类列表
     * @example blogCategoryService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return categoryMapper.selectList(query);
    }

    /**
     * 查询全部分类（供文章编辑下拉框使用，不分页）
     * @return 分类 id/name/slug 列表
     * @example blogCategoryService.selectAll()
     */
    public List<Map<String, Object>> selectAll()
    {
        return categoryMapper.selectAll();
    }

    /**
     * 新增分类
     * @param body 含 name、slug、description、sort
     * @return 分类 ID
     * @example blogCategoryService.addCategory(body)
     */
    public Long addCategory(Map<String, Object> body)
    {
        normalize(body, null);
        categoryMapper.insert(body);
        return Long.valueOf(String.valueOf(body.get("id")));
    }

    /**
     * 修改分类
     * @param id 分类 ID
     * @param body 含 name、slug、description、sort
     * @return 影响行数
     * @example blogCategoryService.updateCategory(1L, body)
     */
    public int updateCategory(Long id, Map<String, Object> body)
    {
        body.put("id", id);
        normalize(body, id);
        return categoryMapper.update(body);
    }

    /**
     * 删除分类，分类下存在文章时拒绝删除
     * @param id 分类 ID
     * @return 影响行数
     * @example blogCategoryService.deleteCategory(1L)
     */
    public int deleteCategory(Long id)
    {
        if (categoryMapper.countArticles(id) > 0)
        {
            throw new ServiceException("该分类下还有文章，请先调整文章所属分类");
        }
        return categoryMapper.deleteById(id);
    }

    /**
     * 校验并补全分类字段
     * @param body 分类参数
     * @param excludeId 修改时排除的自身 ID
     * @return void
     */
    private void normalize(Map<String, Object> body, Long excludeId)
    {
        String name = body.get("name") == null ? "" : String.valueOf(body.get("name")).trim();
        String slug = body.get("slug") == null ? "" : String.valueOf(body.get("slug")).trim();
        if (name.isEmpty() || slug.isEmpty())
        {
            throw new ServiceException("分类名称与标识 slug 不能为空");
        }
        if (categoryMapper.countBySlug(slug, excludeId) > 0)
        {
            throw new ServiceException("分类标识 slug 已存在");
        }
        body.put("name", name);
        body.put("slug", slug);
        body.put("description", body.get("description") == null ? "" : String.valueOf(body.get("description")));
        Object sort = body.get("sort");
        body.put("sort", sort == null || String.valueOf(sort).isEmpty() ? 0 : Integer.parseInt(String.valueOf(sort)));
    }
}

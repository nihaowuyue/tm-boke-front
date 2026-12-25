package com.ruoyi.blog.controller;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.blog.service.BlogCategoryService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 博客分类管理接口
 * @desc 分类列表、下拉全量与新增、修改、删除
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/category")
public class BlogCategoryController extends BaseController
{
    @Autowired
    private BlogCategoryService categoryService;

    /**
     * 分页查询分类列表
     * @param keyword 名称或标识关键字
     * @return 分类分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:category:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword)
    {
        startPage();
        List<Map<String, Object>> list = categoryService.selectList(java.util.Collections.singletonMap("keyword", keyword == null ? "" : keyword));
        return getDataTable(list);
    }

    /**
     * 全部分类下拉选项
     * @return 全部分类
     */
    @PreAuthorize("@ss.hasPermi('blog:category:list')")
    @GetMapping("/all")
    public AjaxResult all()
    {
        return AjaxResult.success(categoryService.selectAll());
    }

    /**
     * 新增分类
     * @param body 分类字段
     * @return 新分类 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:category:add')")
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> body)
    {
        return AjaxResult.success(categoryService.addCategory(body));
    }

    /**
     * 修改分类
     * @param id 分类 ID
     * @param body 分类字段
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:category:edit')")
    @PutMapping("/{id}")
    public AjaxResult edit(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return toAjax(categoryService.updateCategory(id, body));
    }

    /**
     * 删除分类
     * @param id 分类 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:category:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(categoryService.deleteCategory(id));
    }
}

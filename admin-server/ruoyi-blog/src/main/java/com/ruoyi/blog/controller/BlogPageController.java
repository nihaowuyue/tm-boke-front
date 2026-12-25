package com.ruoyi.blog.controller;

import java.util.HashMap;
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
import com.ruoyi.blog.service.BlogPageService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 独立页面管理接口
 * @desc 独立页面分页查询与增删改
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/page")
public class BlogPageController extends BaseController
{
    @Autowired
    private BlogPageService pageService;

    /**
     * 分页查询独立页面
     * @param keyword 标题或标识关键字
     * @return 页面分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:page:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        startPage();
        List<Map<String, Object>> list = pageService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 查询独立页面详情
     * @param id 页面 ID
     * @return 页面详情
     */
    @PreAuthorize("@ss.hasPermi('blog:page:list')")
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return AjaxResult.success(pageService.detail(id));
    }

    /**
     * 新增独立页面
     * @param body 页面字段
     * @return 新页面 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:page:add')")
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> body)
    {
        return AjaxResult.success(pageService.addPage(body));
    }

    /**
     * 修改独立页面
     * @param id 页面 ID
     * @param body 页面字段
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:page:edit')")
    @PutMapping("/{id}")
    public AjaxResult edit(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return toAjax(pageService.updatePage(id, body));
    }

    /**
     * 删除独立页面
     * @param id 页面 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:page:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(pageService.deletePage(id));
    }
}

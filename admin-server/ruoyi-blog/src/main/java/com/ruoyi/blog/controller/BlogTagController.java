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
import com.ruoyi.blog.service.BlogTagService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 博客标签管理接口
 * @desc 标签列表、下拉全量、增删改与合并
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/tag")
public class BlogTagController extends BaseController
{
    @Autowired
    private BlogTagService tagService;

    /**
     * 分页查询标签
     * @param keyword 标签名关键字
     * @return 标签分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:tag:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        startPage();
        List<Map<String, Object>> list = tagService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 全部标签下拉选项
     * @return 标签列表
     */
    @PreAuthorize("@ss.hasPermi('blog:tag:list')")
    @GetMapping("/all")
    public AjaxResult all()
    {
        return AjaxResult.success(tagService.selectAll());
    }

    /**
     * 新增标签
     * @param body 标签字段
     * @return 新标签 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:tag:add')")
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> body)
    {
        return AjaxResult.success(tagService.addTag(body));
    }

    /**
     * 修改标签
     * @param id 标签 ID
     * @param body 标签字段
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:tag:edit')")
    @PutMapping("/{id}")
    public AjaxResult edit(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return toAjax(tagService.updateTag(id, body));
    }

    /**
     * 合并标签
     * @param body 含 sourceId、targetId
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:tag:merge')")
    @PostMapping("/merge")
    public AjaxResult merge(@RequestBody Map<String, Object> body)
    {
        tagService.mergeTag(body);
        return AjaxResult.success();
    }

    /**
     * 删除标签
     * @param id 标签 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:tag:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(tagService.deleteTag(id));
    }
}

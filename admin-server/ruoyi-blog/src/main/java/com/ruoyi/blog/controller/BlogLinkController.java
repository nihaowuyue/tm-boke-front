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
import com.ruoyi.blog.service.BlogLinkService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 友链管理接口
 * @desc 友情链接分页查询、新增、修改与删除
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/link")
public class BlogLinkController extends BaseController
{
    @Autowired
    private BlogLinkService linkService;

    /**
     * 分页查询友链
     * @param keyword 名称关键字
     * @param status 状态（0待审 1通过）
     * @return 友链分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:link:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Integer status)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        query.put("status", status);
        startPage();
        List<Map<String, Object>> list = linkService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 新增友链
     * @param body 友链字段
     * @return 新友链 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:link:add')")
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> body)
    {
        return AjaxResult.success(linkService.add(body));
    }

    /**
     * 修改友链
     * @param id 友链 ID
     * @param body 友链字段
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:link:edit')")
    @PutMapping("/{id}")
    public AjaxResult edit(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return toAjax(linkService.update(id, body));
    }

    /**
     * 删除友链
     * @param id 友链 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:link:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(linkService.delete(id));
    }
}

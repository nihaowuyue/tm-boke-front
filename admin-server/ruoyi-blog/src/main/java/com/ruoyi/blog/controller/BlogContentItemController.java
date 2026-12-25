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
import com.ruoyi.blog.service.BlogContentItemService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 展示内容管理接口
 * @desc 说说、相册、专栏、项目内容的分页查询与增删改
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/contentItem")
public class BlogContentItemController extends BaseController
{
    @Autowired
    private BlogContentItemService contentItemService;

    /**
     * 分页查询展示内容
     * @param type 类型（moment/gallery/collection/project）
     * @param keyword 标题关键字
     * @return 内容分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:content:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String type,
                              @RequestParam(required = false) String keyword)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("type", type);
        query.put("keyword", keyword == null ? "" : keyword);
        startPage();
        List<Map<String, Object>> list = contentItemService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 新增展示内容
     * @param body 内容字段
     * @return 新记录 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:content:add')")
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> body)
    {
        return AjaxResult.success(contentItemService.add(body));
    }

    /**
     * 修改展示内容
     * @param id 记录 ID
     * @param body 内容字段
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:content:edit')")
    @PutMapping("/{id}")
    public AjaxResult edit(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return toAjax(contentItemService.update(id, body));
    }

    /**
     * 删除展示内容
     * @param id 记录 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:content:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(contentItemService.delete(id));
    }
}

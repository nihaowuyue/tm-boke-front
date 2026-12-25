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
import com.ruoyi.blog.service.BlogAnnouncementService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 公告管理接口
 * @desc 站点公告分页查询与增删改
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/announcement")
public class BlogAnnouncementController extends BaseController
{
    @Autowired
    private BlogAnnouncementService announcementService;

    /**
     * 分页查询公告
     * @param keyword 标题或内容关键字
     * @return 公告分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:announcement:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        startPage();
        List<Map<String, Object>> list = announcementService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 新增公告
     * @param body 公告字段
     * @return 新公告 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:announcement:add')")
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> body)
    {
        return AjaxResult.success(announcementService.add(body));
    }

    /**
     * 修改公告
     * @param id 公告 ID
     * @param body 公告字段
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:announcement:edit')")
    @PutMapping("/{id}")
    public AjaxResult edit(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return toAjax(announcementService.update(id, body));
    }

    /**
     * 删除公告
     * @param id 公告 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:announcement:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(announcementService.delete(id));
    }
}

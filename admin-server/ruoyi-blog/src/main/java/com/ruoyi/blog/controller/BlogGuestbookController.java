package com.ruoyi.blog.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.blog.service.BlogGuestbookService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 留言板管理接口
 * @desc 留言列表筛选与审核通过/驳回
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/guestbook")
public class BlogGuestbookController extends BaseController
{
    @Autowired
    private BlogGuestbookService guestbookService;

    /**
     * 分页查询留言
     * @param keyword 内容或昵称关键字
     * @param status 状态（0待审 1通过 2驳回）
     * @return 留言分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:guestbook:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Integer status)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        query.put("status", status);
        startPage();
        List<Map<String, Object>> list = guestbookService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 审核留言
     * @param id 留言 ID
     * @param body 含 status
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:guestbook:audit')")
    @PutMapping("/{id}/audit")
    public AjaxResult audit(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        Integer status = body.get("status") == null ? null : Integer.valueOf(String.valueOf(body.get("status")));
        return toAjax(guestbookService.audit(id, status));
    }
}

package com.ruoyi.blog.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.blog.service.BlogLogService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 博客日志查询接口
 * @desc 查询门户业务产生的登录、操作、文章访问与页面访问日志
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/log")
public class BlogLogController extends BaseController
{
    @Autowired
    private BlogLogService logService;

    /**
     * 分页查询博客日志
     * @param type 类型（login/operation/visit/access）
     * @param keyword 关键字
     * @return 日志分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:log:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(defaultValue = "login") String type,
                              @RequestParam(required = false) String keyword)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        startPage();
        List<Map<String, Object>> list = logService.selectLogs(type, query);
        return getDataTable(list);
    }
}

package com.ruoyi.blog.controller;

import com.ruoyi.blog.service.BlogLoginLocationService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @file 登录地点分布 Controller
 * @desc 为若依后台「登录地点地图」页面提供天地图 Key 与登录 IP 省市分布数据
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/loginLocation")
public class BlogLoginLocationController extends BaseController {

    @Autowired
    private BlogLoginLocationService loginLocationService;

    /**
     * 查询登录 IP 分布与天地图配置
     * @return data 含 configured、mapKey、items
     * @example GET /blog/loginLocation/list
     */
    @PreAuthorize("@ss.hasPermi('blog:loginMap:list')")
    @GetMapping("/list")
    public AjaxResult list() {
        return AjaxResult.success(loginLocationService.getLocations());
    }
}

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
import com.ruoyi.blog.service.BlogIdentityService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 实名认证审核接口
 * @desc 实名申请分页列表、证件详情、通过或驳回审核
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/identity")
public class BlogIdentityController extends BaseController
{
    @Autowired
    private BlogIdentityService identityService;

    /**
     * 分页查询实名申请
     * @param keyword 用户名或真实姓名关键字
     * @param status 状态（0待审 1通过 2驳回）
     * @return 实名分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:identity:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Integer status)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        query.put("status", status);
        startPage();
        List<Map<String, Object>> list = identityService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 实名详情（含证件图与 OCR 记录）
     * @param id 实名记录 ID
     * @return 详情数据
     */
    @PreAuthorize("@ss.hasPermi('blog:identity:query')")
    @GetMapping("/{id}/detail")
    public AjaxResult detail(@PathVariable Long id)
    {
        return AjaxResult.success(identityService.detail(id));
    }

    /**
     * 审核实名记录
     * @param id 实名记录 ID
     * @param body 含 status、reason
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:identity:audit')")
    @PutMapping("/{id}/audit")
    public AjaxResult audit(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        Integer status = body.get("status") == null ? null : Integer.valueOf(String.valueOf(body.get("status")));
        String reason = body.get("reason") == null ? "" : String.valueOf(body.get("reason"));
        return toAjax(identityService.audit(id, status, reason));
    }
}

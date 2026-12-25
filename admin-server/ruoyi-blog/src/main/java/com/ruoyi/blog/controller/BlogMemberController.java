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
import com.ruoyi.blog.service.BlogMemberService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 博客会员管理接口
 * @desc 前台会员查询、启停、BCrypt 重置密码、账号解锁与解锁申请处理
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/member")
public class BlogMemberController extends BaseController
{
    @Autowired
    private BlogMemberService memberService;

    /**
     * 分页查询会员列表
     * @param keyword 用户名/邮箱/昵称关键字
     * @param status 状态（1正常 0禁用）
     * @return 会员分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:member:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Integer status)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        query.put("status", status);
        startPage();
        List<Map<String, Object>> list = memberService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 启用或禁用会员
     * @param id 会员 ID
     * @param body 含 status
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:member:status')")
    @PutMapping("/{id}/status")
    public AjaxResult updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        Integer status = body.get("status") == null ? null : Integer.valueOf(String.valueOf(body.get("status")));
        return toAjax(memberService.updateStatus(id, status));
    }

    /**
     * 重置会员密码
     * @param id 会员 ID
     * @param body 含明文 password
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:member:resetPwd')")
    @PutMapping("/{id}/password")
    public AjaxResult resetPassword(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        String password = body.get("password") == null ? "" : String.valueOf(body.get("password"));
        return toAjax(memberService.resetPassword(id, password));
    }

    /**
     * 解封会员账号
     * @param id 会员 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:member:unlock')")
    @PutMapping("/{id}/unlock")
    public AjaxResult unlock(@PathVariable Long id)
    {
        return toAjax(memberService.unlock(id));
    }

    /**
     * 解锁申请分页列表
     * @return 解锁申请分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:member:unlock')")
    @GetMapping("/unlock-requests")
    public TableDataInfo unlockRequests()
    {
        startPage();
        List<Map<String, Object>> list = memberService.selectUnlockRequests();
        return getDataTable(list);
    }
}

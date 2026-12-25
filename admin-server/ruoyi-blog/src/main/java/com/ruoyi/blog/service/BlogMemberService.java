package com.ruoyi.blog.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.blog.mapper.BlogMemberMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 博客会员 Service
 * @desc 管理博客前台 user 表会员（与若依 sys_user 管理员账号相互独立）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogMemberService
{
    @Autowired
    private BlogMemberMapper memberMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 分页查询博客会员（不返回密码密文；配合 startPage）
     * @param query 含 keyword、status
     * @return 会员列表
     * @example blogMemberService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return memberMapper.selectList(query);
    }

    /**
     * 启用或禁用会员登录
     * @param id 会员 ID
     * @param status 1启用 0禁用
     * @return 影响行数
     * @example blogMemberService.updateStatus(1L, 0)
     */
    public int updateStatus(Long id, Integer status)
    {
        if (status == null || (status != 0 && status != 1))
        {
            throw new ServiceException("状态值只能是 0 或 1");
        }
        return memberMapper.updateStatus(id, status);
    }

    /**
     * 重置会员密码：接收明文密码，以 BCrypt 加密后入库（与门户后端登录校验一致）
     * @param id 会员 ID
     * @param password 新明文密码（至少6位）
     * @return 影响行数
     * @example blogMemberService.resetPassword(1L, "newPass123")
     */
    public int resetPassword(Long id, String password)
    {
        String raw = password == null ? "" : password;
        if (raw.length() < 6 || raw.length() > 72)
        {
            throw new ServiceException("密码长度须在 6 到 72 位之间");
        }
        return memberMapper.updatePassword(id, passwordEncoder.encode(raw));
    }

    /**
     * 解封会员账号：清零失败次数与锁定标记，并将对应解锁申请标记已处理
     * @param id 会员 ID
     * @return 影响行数
     * @example blogMemberService.unlock(1L)
     */
    @Transactional(rollbackFor = Exception.class)
    public int unlock(Long id)
    {
        Map<String, Object> user = memberMapper.selectById(id);
        if (user == null)
        {
            throw new ServiceException("会员账号不存在");
        }
        int rows = memberMapper.unlockById(id);
        memberMapper.markUnlockRequestsHandled(String.valueOf(user.get("username")));
        return rows;
    }

    /**
     * 分页查询账号解锁申请（配合 startPage）
     * @return 解锁申请列表
     * @example blogMemberService.selectUnlockRequests()
     */
    public List<Map<String, Object>> selectUnlockRequests()
    {
        return memberMapper.selectUnlockRequests();
    }
}

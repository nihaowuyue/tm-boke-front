package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 博客会员 Mapper
 * @desc 前台 user 表的启停、解锁、密码重置与解锁申请查询
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogMemberMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    Map<String, Object> selectById(Long id);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int unlockById(Long id);

    int markUnlockRequestsHandled(String username);

    List<Map<String, Object>> selectUnlockRequests();
}

package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;

/**
 * @file 登录地点分布 Mapper
 * @desc 查询门户 login_log 按登录 IP 聚合的最近登录统计
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogLoginLocationMapper {

    /**
     * 按 IP 分组聚合登录次数、最后登录时间与最近用户名（最多返回 100 个 IP）
     * @return IP 聚合统计列表，含 ip、username、loginCount、lastLoginTime、ua
     */
    List<Map<String, Object>> selectLoginIpStats();
}

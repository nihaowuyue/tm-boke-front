package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 留言板 Mapper
 * @desc 留言分页查询与审核状态更新
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogGuestbookMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    int updateAudit(@Param("id") Long id, @Param("status") Integer status);
}

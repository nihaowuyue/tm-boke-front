package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * @file 实名审核 Mapper
 * @desc 实名认证记录分页、详情与 OCR 历史查询、审核状态更新
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogIdentityMapper
{
    List<Map<String, Object>> selectList(Map<String, Object> query);

    Map<String, Object> selectById(Long id);

    List<Map<String, Object>> selectOcrRecords(Long userId);

    int updateAudit(@Param("id") Long id, @Param("status") Integer status, @Param("reason") String reason);
}

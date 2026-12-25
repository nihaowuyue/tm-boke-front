package com.ruoyi.blog.mapper;

import java.util.List;
import java.util.Map;

/**
 * @file 博客日志 Mapper
 * @desc 查询博客业务日志表：login_log、operation_log、visit_log、access_log
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
public interface BlogLogMapper
{
    List<Map<String, Object>> selectLoginLogs(Map<String, Object> query);

    List<Map<String, Object>> selectOperationLogs(Map<String, Object> query);

    List<Map<String, Object>> selectVisitLogs(Map<String, Object> query);

    List<Map<String, Object>> selectAccessLogs(Map<String, Object> query);
}

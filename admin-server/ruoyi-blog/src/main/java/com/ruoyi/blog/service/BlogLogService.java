package com.ruoyi.blog.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.blog.mapper.BlogLogMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 博客日志 Service
 * @desc 按类型分页查询博客业务日志（区别于若依自身的 sys_oper_log / sys_logininfor）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogLogService
{
    @Autowired
    private BlogLogMapper logMapper;

    /**
     * 分页查询指定类型的博客日志（配合 startPage，首条查询直接执行对应 SQL）
     * @param type 日志类型：login / operation / visit / access
     * @param query 查询条件（keyword）
     * @return 日志列表
     * @example blogLogService.selectLogs("login", query)
     */
    public List<Map<String, Object>> selectLogs(String type, Map<String, Object> query)
    {
        String safeType = type == null ? "login" : type;
        switch (safeType)
        {
            case "login":
                return logMapper.selectLoginLogs(query);
            case "operation":
                return logMapper.selectOperationLogs(query);
            case "visit":
                return logMapper.selectVisitLogs(query);
            case "access":
                return logMapper.selectAccessLogs(query);
            default:
                throw new ServiceException("不支持的日志类型：" + safeType);
        }
    }
}

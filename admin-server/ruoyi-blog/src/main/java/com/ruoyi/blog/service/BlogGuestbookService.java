package com.ruoyi.blog.service;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.blog.mapper.BlogGuestbookMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 留言板审核 Service
 * @desc 留言列表查询与审核（0待审 1通过 2驳回）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogGuestbookService
{
    @Autowired
    private BlogGuestbookMapper guestbookMapper;

    /**
     * 分页查询留言（配合 startPage）
     * @param query 含 status、keyword
     * @return 留言列表
     * @example blogGuestbookService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return guestbookMapper.selectList(query);
    }

    /**
     * 审核留言状态
     * @param id 留言 ID
     * @param status 0待审 1通过 2驳回
     * @return 影响行数
     * @example blogGuestbookService.audit(1L, 1)
     */
    public int audit(Long id, Integer status)
    {
        if (status == null || (status != 0 && status != 1 && status != 2))
        {
            throw new ServiceException("留言状态只能是 0、1 或 2");
        }
        return guestbookMapper.updateAudit(id, status);
    }
}

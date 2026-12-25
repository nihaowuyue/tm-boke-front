package com.ruoyi.blog.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.blog.mapper.BlogIdentityMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 实名审核 Service
 * @desc 实名申请列表、证件与 OCR 详情查看、审核通过或驳回
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogIdentityService
{
    @Autowired
    private BlogIdentityMapper identityMapper;

    /**
     * 分页查询实名申请（配合 startPage）
     * @param query 含 status、keyword
     * @return 实名列表
     * @example blogIdentityService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return identityMapper.selectList(query);
    }

    /**
     * 查询实名详情（证件号、正反图片路径及近10条 OCR 记录）
     * @param id 实名记录 ID
     * @return 含 identity 与 ocrRecords 的 Map
     * @example blogIdentityService.detail(1L)
     */
    public Map<String, Object> detail(Long id)
    {
        Map<String, Object> identity = identityMapper.selectById(id);
        if (identity == null)
        {
            throw new ServiceException("实名记录不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("identity", identity);
        result.put("ocrRecords", identityMapper.selectOcrRecords(Long.valueOf(String.valueOf(identity.get("userId")))));
        return result;
    }

    /**
     * 审核实名记录：1通过 2驳回
     * @param id 实名记录 ID
     * @param status 审核结果
     * @param reason 驳回原因（驳回时必填）
     * @return 影响行数
     * @example blogIdentityService.audit(1L, 2, "证件模糊")
     */
    public int audit(Long id, Integer status, String reason)
    {
        if (status == null || (status != 1 && status != 2))
        {
            throw new ServiceException("审核状态只能是 1（通过）或 2（驳回）");
        }
        String finalReason = reason == null ? "" : reason.trim();
        if (status == 2 && finalReason.isEmpty())
        {
            throw new ServiceException("驳回时必须填写驳回原因");
        }
        if (status == 1)
        {
            finalReason = "";
        }
        return identityMapper.updateAudit(id, status, finalReason);
    }
}

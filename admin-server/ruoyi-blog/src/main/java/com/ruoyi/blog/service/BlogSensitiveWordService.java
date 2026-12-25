package com.ruoyi.blog.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.blog.mapper.BlogSensitiveWordMapper;
import com.ruoyi.common.exception.ServiceException;

/**
 * @file 敏感词 Service
 * @desc 敏感词增删查与批量导入，变更后门户后端 AC 自动机按词库签名自动重建
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogSensitiveWordService
{
    @Autowired
    private BlogSensitiveWordMapper sensitiveWordMapper;

    /**
     * 分页查询敏感词（配合 startPage）
     * @param query 含 keyword
     * @return 敏感词列表
     * @example blogSensitiveWordService.selectList(query)
     */
    public List<Map<String, Object>> selectList(Map<String, Object> query)
    {
        return sensitiveWordMapper.selectList(query);
    }

    /**
     * 新增敏感词
     * @param body 含 word、level（1提示 2替换 3拦截）
     * @return 新记录 ID
     * @example blogSensitiveWordService.add(body)
     */
    public Long add(Map<String, Object> body)
    {
        String word = body.get("word") == null ? "" : String.valueOf(body.get("word")).trim();
        if (word.isEmpty())
        {
            throw new ServiceException("敏感词不能为空");
        }
        int level = body.get("level") == null ? 2 : Integer.parseInt(String.valueOf(body.get("level")));
        body.put("word", word);
        body.put("level", level);
        try
        {
            sensitiveWordMapper.insert(body);
        }
        catch (DuplicateKeyException e)
        {
            throw new ServiceException("该敏感词已存在");
        }
        return Long.valueOf(String.valueOf(body.get("id")));
    }

    /**
     * 批量导入敏感词（按换行或中英文逗号分隔，重复词自动忽略）
     * @param text 原始多词文本
     * @return 本次成功新增的词数
     * @example blogSensitiveWordService.importWords("词1\n词2")
     */
    @Transactional(rollbackFor = Exception.class)
    public int importWords(String text)
    {
        if (text == null || text.trim().isEmpty())
        {
            throw new ServiceException("导入文本不能为空");
        }
        Map<String, Map<String, Object>> uniqueMap = new LinkedHashMap<>();
        for (String part : text.split("[\n\r,，]+"))
        {
            String word = part.trim();
            if (!word.isEmpty())
            {
                Map<String, Object> item = new HashMap<>();
                item.put("word", word);
                item.put("level", 2);
                uniqueMap.put(word, item);
            }
        }
        if (uniqueMap.isEmpty())
        {
            return 0;
        }
        // INSERT IGNORE 无法直接拿“实际新增数”（JDBC 返回值含忽略行差异），先查已存在词过滤后再插入
        List<Map<String, Object>> candidates = new ArrayList<>(uniqueMap.values());
        return insertNonExisting(candidates);
    }

    /**
     * 过滤已存在敏感词后批量插入
     * @param candidates 候选词列表
     * @return 实际新增条数
     */
    private int insertNonExisting(List<Map<String, Object>> candidates)
    {
        int inserted = 0;
        for (Map<String, Object> item : candidates)
        {
            try
            {
                sensitiveWordMapper.insert(item);
                inserted++;
            }
            catch (DuplicateKeyException ignored)
            {
                // 并发或重复导入时唯一键冲突直接跳过
            }
        }
        return inserted;
    }

    /**
     * 删除敏感词
     * @param id 记录 ID
     * @return 影响行数
     * @example blogSensitiveWordService.delete(1L)
     */
    public int delete(Long id)
    {
        return sensitiveWordMapper.deleteById(id);
    }
}

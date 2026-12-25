package com.ruoyi.blog.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.blog.service.BlogSensitiveWordService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 敏感词管理接口
 * @desc 敏感词列表、单个新增、批量导入与删除
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/sensitiveWord")
public class BlogSensitiveWordController extends BaseController
{
    @Autowired
    private BlogSensitiveWordService sensitiveWordService;

    /**
     * 分页查询敏感词
     * @param keyword 敏感词关键字
     * @return 敏感词分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:sensitive:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        startPage();
        List<Map<String, Object>> list = sensitiveWordService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 新增敏感词
     * @param body 含 word、level
     * @return 新记录 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:sensitive:add')")
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> body)
    {
        return AjaxResult.success(sensitiveWordService.add(body));
    }

    /**
     * 批量导入敏感词
     * @param body 含 text
     * @return 成功新增条数
     */
    @PreAuthorize("@ss.hasPermi('blog:sensitive:import')")
    @PostMapping("/import")
    public AjaxResult importWords(@RequestBody Map<String, Object> body)
    {
        String text = body.get("text") == null ? "" : String.valueOf(body.get("text"));
        return AjaxResult.success(sensitiveWordService.importWords(text));
    }

    /**
     * 删除敏感词
     * @param id 记录 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:sensitive:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(sensitiveWordService.delete(id));
    }
}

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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.blog.service.BlogArticleService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * @file 博客文章管理接口
 * @desc 文章 CRUD、上下线状态、置顶开关、回收站、导入导出与版本历史
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
@RequestMapping("/blog/article")
public class BlogArticleController extends BaseController
{
    @Autowired
    private BlogArticleService articleService;

    /**
     * 分页查询文章列表（默认不含回收站）
     * @param keyword 标题或摘要关键字
     * @param status 状态筛选（0草稿 1已发布，不传查全部非回收站）
     * @param categoryId 分类 ID 筛选
     * @return 文章分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:article:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Integer status,
                              @RequestParam(required = false) Long categoryId)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        query.put("status", status);
        query.put("categoryId", categoryId);
        startPage();
        List<Map<String, Object>> list = articleService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 回收站分页列表（status=2 下线文章）
     * @param keyword 关键字
     * @return 回收站文章分页数据
     */
    @PreAuthorize("@ss.hasPermi('blog:article:trash')")
    @GetMapping("/trash/list")
    public TableDataInfo trashList(@RequestParam(required = false) String keyword)
    {
        Map<String, Object> query = new HashMap<>();
        query.put("keyword", keyword == null ? "" : keyword);
        query.put("status", 2);
        startPage();
        List<Map<String, Object>> list = articleService.selectList(query);
        return getDataTable(list);
    }

    /**
     * 文章详情（含标签名数组）
     * @param id 文章 ID
     * @return 文章详情
     */
    @PreAuthorize("@ss.hasPermi('blog:article:query')")
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return AjaxResult.success(articleService.detail(id));
    }

    /**
     * 新建文章
     * @param body 文章字段
     * @return 新文章 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:article:add')")
    @PostMapping
    public AjaxResult add(@RequestBody Map<String, Object> body)
    {
        return AjaxResult.success(articleService.createArticle(body));
    }

    /**
     * 修改文章
     * @param id 文章 ID
     * @param body 文章字段
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:article:edit')")
    @PutMapping("/{id}")
    public AjaxResult edit(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return toAjax(articleService.updateArticle(id, body));
    }

    /**
     * 修改文章状态（下线移入回收站、发布、存草稿）
     * @param id 文章 ID
     * @param body 含 status
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:article:status')")
    @PutMapping("/{id}/status")
    public AjaxResult updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        Integer status = body.get("status") == null ? null : Integer.valueOf(String.valueOf(body.get("status")));
        return toAjax(articleService.updateStatus(id, status));
    }

    /**
     * 修改置顶、推荐、允许评论开关
     * @param id 文章 ID
     * @param body 开关字段
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:article:edit')")
    @PutMapping("/{id}/flags")
    public AjaxResult updateFlags(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        return toAjax(articleService.updateFlags(id, body));
    }

    /**
     * 从回收站恢复发布
     * @param id 文章 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:article:trash')")
    @PutMapping("/trash/{id}/restore")
    public AjaxResult restore(@PathVariable Long id)
    {
        return toAjax(articleService.updateStatus(id, 1));
    }

    /**
     * 回收站彻底删除文章
     * @param id 文章 ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:article:trash')")
    @DeleteMapping("/trash/{id}")
    public AjaxResult purge(@PathVariable Long id)
    {
        return toAjax(articleService.purge(id));
    }

    /**
     * 导出全部文章 JSON 数据
     * @return 文章导出数组
     */
    @PreAuthorize("@ss.hasPermi('blog:article:export')")
    @GetMapping("/export")
    public AjaxResult exportArticles()
    {
        return AjaxResult.success(articleService.exportArticles());
    }

    /**
     * 批量导入文章 JSON 数组
     * @param items 文章数组
     * @return 成功导入条数
     */
    @PreAuthorize("@ss.hasPermi('blog:article:import')")
    @PostMapping("/import")
    public AjaxResult importArticles(@RequestBody List<Map<String, Object>> items)
    {
        return AjaxResult.success(articleService.importArticles(items));
    }

    /**
     * 查询文章版本历史
     * @param id 文章 ID
     * @return 版本列表
     */
    @PreAuthorize("@ss.hasPermi('blog:article:version')")
    @GetMapping("/{id}/versions")
    public AjaxResult versions(@PathVariable Long id)
    {
        return AjaxResult.success(articleService.versions(id));
    }

    /**
     * 保存文章版本快照（基于数据库当前已保存内容）
     * @param id 文章 ID
     * @return 新版本记录 ID
     */
    @PreAuthorize("@ss.hasPermi('blog:article:version')")
    @PostMapping("/{id}/versions")
    public AjaxResult saveVersion(@PathVariable Long id)
    {
        return AjaxResult.success(articleService.saveVersion(id));
    }

    /**
     * 回滚到指定版本
     * @param body 含 versionId
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('blog:article:version')")
    @PostMapping("/versions/rollback")
    public AjaxResult rollback(@RequestBody Map<String, Object> body)
    {
        Long versionId = body.get("versionId") == null ? null : Long.valueOf(String.valueOf(body.get("versionId")));
        return toAjax(articleService.rollback(versionId));
    }
}

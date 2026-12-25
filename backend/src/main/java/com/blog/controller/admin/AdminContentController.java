package com.blog.controller.admin;

import com.blog.common.Result;
import com.blog.service.AdminContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @file 后台内容管理接口
 * @desc 分类、标签、独立页面、文章版本、回收站、文章标记、导入导出、展示型内容，业务逻辑下沉 AdminContentService
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.1.0
 */
@RestController
@RequestMapping("/api/admin")
public class AdminContentController {

    @Autowired
    private AdminContentService adminContentService;

    /** 查询全部分类 */
    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> categories() {
        return Result.success(adminContentService.listCategories());
    }

    /** 新增分类 */
    @PostMapping("/categories")
    public Result<Long> addCategory(@RequestBody Map<String, Object> body) {
        return Result.success(adminContentService.addCategory(body));
    }

    /** 编辑分类 */
    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminContentService.updateCategory(id, body);
        return Result.success(null);
    }

    /** 删除分类 */
    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        adminContentService.deleteCategory(id);
        return Result.success(null);
    }

    /** 查询全部标签 */
    @GetMapping("/tags")
    public Result<List<Map<String, Object>>> tags() {
        return Result.success(adminContentService.listTags());
    }

    /** 新增标签 */
    @PostMapping("/tags")
    public Result<Long> addTag(@RequestBody Map<String, Object> body) {
        return Result.success(adminContentService.addTag(body));
    }

    /** 编辑标签 */
    @PutMapping("/tags/{id}")
    public Result<Void> updateTag(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminContentService.updateTag(id, body);
        return Result.success(null);
    }

    /** 删除标签 */
    @DeleteMapping("/tags/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        adminContentService.deleteTag(id);
        return Result.success(null);
    }

    /** 合并标签 */
    @PostMapping("/tags/merge")
    public Result<Void> mergeTag(@RequestBody Map<String, Object> body) {
        adminContentService.mergeTag(body);
        return Result.success(null);
    }

    /** 查询独立页面 */
    @GetMapping("/pages")
    public Result<List<Map<String, Object>>> pages() {
        return Result.success(adminContentService.listPages());
    }

    /** 新增独立页面 */
    @PostMapping("/pages")
    public Result<Long> addPage(@RequestBody Map<String, Object> body) {
        return Result.success(adminContentService.addPage(body));
    }

    /** 编辑独立页面 */
    @PutMapping("/pages/{id}")
    public Result<Void> updatePage(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminContentService.updatePage(id, body);
        return Result.success(null);
    }

    /** 删除独立页面 */
    @DeleteMapping("/pages/{id}")
    public Result<Void> deletePage(@PathVariable Long id) {
        adminContentService.deletePage(id);
        return Result.success(null);
    }

    /** 查询文章版本历史 */
    @GetMapping("/article-versions/{articleId}")
    public Result<List<Map<String, Object>>> versions(@PathVariable Long articleId) {
        return Result.success(adminContentService.versions(articleId));
    }

    /** 保存文章版本快照 */
    @PostMapping("/article-versions/{articleId}")
    public Result<Long> saveVersion(@PathVariable Long articleId) {
        return Result.success(adminContentService.saveVersion(articleId));
    }

    /** 回滚文章到指定版本 */
    @PostMapping("/article-versions/rollback")
    public Result<Void> rollback(@RequestBody Map<String, Object> body) {
        adminContentService.rollback(body);
        return Result.success(null);
    }

    /** 查询回收站（status=2 下线文章） */
    @GetMapping("/article-trash")
    public Result<List<Map<String, Object>>> trash() {
        return Result.success(adminContentService.trash());
    }

    /** 从回收站恢复文章 */
    @PutMapping("/article-trash/{id}/restore")
    public Result<Void> restore(@PathVariable Long id) {
        adminContentService.restore(id);
        return Result.success(null);
    }

    /** 彻底删除文章 */
    @DeleteMapping("/article-trash/{id}")
    public Result<Void> purge(@PathVariable Long id) {
        adminContentService.purge(id);
        return Result.success(null);
    }

    /** 置顶/推荐/评论开关设置 */
    @PutMapping("/article-flags/{id}")
    public Result<Void> updateFlags(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminContentService.updateFlags(id, body);
        return Result.success(null);
    }

    /** 导出全部文章为 JSON 数组 */
    @GetMapping("/article-export")
    public Result<List<Map<String, Object>>> exportArticles() {
        return Result.success(adminContentService.exportArticles());
    }

    /** 批量导入文章 */
    @PostMapping("/article-import")
    public Result<Integer> importArticles(@RequestBody List<Map<String, Object>> items) {
        return Result.success(adminContentService.importArticles(items));
    }

    /** 展示型内容管理列表 */
    @GetMapping("/content")
    public Result<List<Map<String, Object>>> contentList(@RequestParam(required = false) String type) {
        return Result.success(adminContentService.contentList(type));
    }

    /** 新增展示型内容 */
    @PostMapping("/content")
    public Result<Long> addContent(@RequestBody Map<String, Object> body) {
        return Result.success(adminContentService.addContent(body));
    }

    /** 编辑展示型内容 */
    @PutMapping("/content/{id}")
    public Result<Void> updateContent(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminContentService.updateContent(id, body);
        return Result.success(null);
    }

    /** 删除展示型内容 */
    @DeleteMapping("/content/{id}")
    public Result<Void> deleteContent(@PathVariable Long id) {
        adminContentService.deleteContent(id);
        return Result.success(null);
    }
}

package com.blog.controller.web;

import com.blog.common.Result;
import com.blog.security.CurrentUser;
import com.blog.service.PortalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @file 前台门户扩展接口
 * @desc 站点配置、独立页面、公告、友链、点赞收藏、留言板、展示型内容、阅读上报，业务逻辑下沉 PortalService
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.1.0
 */
@RestController
@RequestMapping("/api/web")
public class WebPortalController {

    @Autowired
    private PortalService portalService;

    /**
     * 获取公开站点配置键值表（敏感配置已过滤）
     * @return 公开配置 Map
     * @example GET /api/web/configs
     */
    @GetMapping("/configs")
    public Result<Map<String, Object>> configs() {
        return Result.success(portalService.getPublicConfigs());
    }

    /**
     * 获取公开热搜榜单前20排行（若依后台每3小时采集写入，本接口只读缓存）
     * @return 热搜条目列表
     * @example GET /api/web/hot-search
     */
    @GetMapping("/hot-search")
    public Result<List<Map<String, Object>>> hotSearch() {
        return Result.success(portalService.getHotSearch());
    }

    /**
     * 按标识查询独立页面
     * @param slug 页面标识，如 about
     * @return 独立页面
     * @example GET /api/web/pages/about
     */
    @GetMapping("/pages/{slug}")
    public Result<Map<String, Object>> page(@PathVariable String slug) {
        return Result.success(portalService.getPage(slug));
    }

    /**
     * 查询当前生效公告
     * @return 公告列表
     * @example GET /api/web/announcements
     */
    @GetMapping("/announcements")
    public Result<List<Map<String, Object>>> announcements() {
        return Result.success(portalService.getAnnouncements());
    }

    /**
     * 查询已通过友链
     * @return 友链列表
     * @example GET /api/web/links
     */
    @GetMapping("/links")
    public Result<List<Map<String, Object>>> links() {
        return Result.success(portalService.getLinks());
    }

    /**
     * 提交友链申请，默认待审
     * @param body 友链信息（name/url/description）
     * @return 新友链 ID
     * @example POST /api/web/links {"name":"示例","url":"https://example.com"}
     */
    @PostMapping("/links")
    public Result<Long> applyLink(@RequestBody Map<String, Object> body) {
        return Result.success(portalService.applyLink(body));
    }

    /**
     * 查询展示型内容（说说/相册/专栏/项目）
     * @param type 内容类型
     * @return 内容列表
     * @example GET /api/web/content?type=moment
     */
    @GetMapping("/content")
    public Result<List<Map<String, Object>>> content(@RequestParam String type) {
        return Result.success(portalService.getContent(type));
    }

    /**
     * 查询文章是否已点赞，未登录返回 false
     * @param id 文章 ID
     * @return 是否已点赞
     * @example GET /api/web/articles/1/liked
     */
    @GetMapping("/articles/{id}/liked")
    public Result<Boolean> liked(@PathVariable Long id) {
        return Result.success(portalService.liked(CurrentUser.id(), id));
    }

    /**
     * 点赞文章，按用户去重
     * @param id 文章 ID
     * @return 当前点赞数
     * @example POST /api/web/articles/1/like
     */
    @PostMapping("/articles/{id}/like")
    public Result<Integer> like(@PathVariable Long id) {
        return Result.success(portalService.like(CurrentUser.id(), id));
    }

    /**
     * 取消点赞
     * @param id 文章 ID
     * @return 当前点赞数
     * @example DELETE /api/web/articles/1/like
     */
    @DeleteMapping("/articles/{id}/like")
    public Result<Integer> unlike(@PathVariable Long id) {
        return Result.success(portalService.unlike(CurrentUser.id(), id));
    }

    /**
     * 收藏文章
     * @param id 文章 ID
     * @return void
     * @example POST /api/web/articles/1/favorite
     */
    @PostMapping("/articles/{id}/favorite")
    public Result<Void> favorite(@PathVariable Long id) {
        portalService.favorite(CurrentUser.id(), id);
        return Result.success(null);
    }

    /**
     * 取消收藏
     * @param id 文章 ID
     * @return void
     * @example DELETE /api/web/articles/1/favorite
     */
    @DeleteMapping("/articles/{id}/favorite")
    public Result<Void> unfavorite(@PathVariable Long id) {
        portalService.unfavorite(CurrentUser.id(), id);
        return Result.success(null);
    }

    /**
     * 查询我的收藏列表
     * @return 收藏文章列表
     * @example GET /api/web/favorites
     */
    @GetMapping("/favorites")
    public Result<List<Map<String, Object>>> favorites() {
        return Result.success(portalService.favorites(CurrentUser.id()));
    }

    /**
     * 阅读统计上报，按客户端 IP 哈希与文章当日去重，支持匿名访客
     * @param id 文章 ID
     * @param request HTTP 请求
     * @return void
     * @example POST /api/web/articles/1/view
     */
    @PostMapping("/articles/{id}/view")
    public Result<Void> reportView(@PathVariable Long id, HttpServletRequest request) {
        portalService.reportView(id, request);
        return Result.success(null);
    }

    /**
     * 查询留言板已通过留言
     * @return 留言列表
     * @example GET /api/web/guestbook
     */
    @GetMapping("/guestbook")
    public Result<List<Map<String, Object>>> guestbook() {
        return Result.success(portalService.getGuestbook());
    }

    /**
     * 提交留言，默认待审
     * @param body 留言内容（content/parentId）
     * @return 新留言 ID
     * @example POST /api/web/guestbook {"content":"你好"}
     */
    @PostMapping("/guestbook")
    public Result<Long> addGuestbook(@RequestBody Map<String, Object> body) {
        return Result.success(portalService.addGuestbook(CurrentUser.id(), body));
    }
}

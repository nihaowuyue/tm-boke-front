package com.blog.controller.web;

import com.blog.common.Db;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @file 站点地图与爬虫协议接口
 * @desc 动态输出 sitemap.xml 与 robots.txt，同时支持根路径与 /api/web 前缀访问，适配 Nginx 反代
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@RestController
public class SiteMapController {

    @Autowired
    private Db db;

    /** 公开静态页面路径（前端 hash 路由前缀） */
    private static final String[] PUBLIC_PAGES = {"/#/", "/#/articles", "/#/archive", "/#/categories", "/#/about", "/#/guestbook", "/#/links"};

    /**
     * 输出 sitemap.xml，包含公开页面与全部已发布文章
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @throws IOException 写出异常
     * @example GET /api/web/sitemap.xml
     */
    @GetMapping(value = {"/sitemap.xml", "/api/web/sitemap.xml"}, produces = "application/xml;charset=UTF-8")
    public void sitemap(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String baseUrl = baseUrl(request);
        List<Map<String, Object>> articles = db.list(
                "SELECT id, update_time FROM article WHERE status = 1 ORDER BY published_at DESC, id DESC LIMIT 5000");

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (String page : PUBLIC_PAGES) {
            appendUrl(xml, baseUrl + page, null);
        }
        for (Map<String, Object> article : articles) {
            Object time = article.get("updateTime");
            appendUrl(xml, baseUrl + "/#/article/" + article.get("id"), time == null ? null : time.toString().substring(0, 10));
        }
        xml.append("</urlset>\n");

        response.setContentType("application/xml;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(xml.toString());
    }

    /**
     * 输出 robots.txt，放行公开页面并指向 sitemap
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @throws IOException 写出异常
     * @example GET /robots.txt
     */
    @GetMapping(value = {"/robots.txt", "/api/web/robots.txt"}, produces = "text/plain;charset=UTF-8")
    public void robots(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String baseUrl = baseUrl(request);
        String text = "User-agent: *\n"
                + "Allow: /\n"
                + "Disallow: /admin\n"
                + "Sitemap: " + baseUrl + "/api/web/sitemap.xml\n";
        response.setContentType("text/plain;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(text);
    }

    /** 追加一条 URL 节点，lastmod 非空时一并输出 */
    private void appendUrl(StringBuilder xml, String loc, String lastmod) {
        xml.append("  <url>\n    <loc>").append(escape(loc)).append("</loc>\n");
        if (lastmod != null && lastmod.length() == 10) {
            xml.append("    <lastmod>").append(lastmod).append("</lastmod>\n");
        }
        xml.append("  </url>\n");
    }

    /** 优先取请求反代协议与域名拼站点根地址，并去掉尾部斜杠 */
    private String baseUrl(HttpServletRequest request) {
        String scheme = headerOrDefault(request, "X-Forwarded-Proto", request.getScheme());
        String host = headerOrDefault(request, "X-Forwarded-Host", null);
        if (host == null || host.isEmpty()) {
            host = request.getServerName();
            int port = request.getServerPort();
            boolean defaultPort = ("http".equals(scheme) && port == 80) || ("https".equals(scheme) && port == 443);
            if (!defaultPort) {
                host = host + ":" + port;
            }
        }
        return scheme + "://" + host;
    }

    /** 读取代理头，空则回退默认值，取逗号分隔首段 */
    private String headerOrDefault(HttpServletRequest request, String name, String fallback) {
        String value = request.getHeader(name);
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.split(",")[0].trim();
    }

    /** XML 特殊字符转义 */
    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}

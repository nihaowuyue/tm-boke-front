package com.blog.controller.web;

import com.blog.common.Db;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * @file RSS 订阅接口
 * @desc 输出标准 RSS 2.0 XML，供订阅器拉取最新已发布文章
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
@RestController
public class RssController {

    @Autowired
    private Db db;

    /** 订阅源最多输出的文章数 */
    private static final int MAX_ITEMS = 30;
    /** RSS 标准日期格式（RFC 822） */
    private static final String RSS_DATE_PATTERN = "EEE, dd MMM yyyy HH:mm:ss Z";

    /**
     * 输出 RSS 2.0 订阅源
     * @param request HTTP 请求，用于拼站点根地址
     * @param response HTTP 响应，直接写入 XML
     * @throws IOException 写出异常
     * @example GET /api/web/rss
     */
    @GetMapping(value = "/api/web/rss", produces = "application/rss+xml;charset=UTF-8")
    public void rss(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String baseUrl = baseUrl(request);
        String siteName = siteName();
        List<Map<String, Object>> articles = db.list(
                "SELECT id, title, summary, published_at, create_time FROM article "
                        + "WHERE status = 1 ORDER BY published_at DESC, id DESC LIMIT " + MAX_ITEMS);

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<rss version=\"2.0\">\n");
        xml.append("<channel>\n");
        xml.append("  <title>").append(escape(siteName)).append("</title>\n");
        xml.append("  <link>").append(escape(baseUrl)).append("</link>\n");
        xml.append("  <description>").append(escape(siteName)).append(" - 最新文章</description>\n");
        xml.append("  <language>zh-CN</language>\n");
        for (Map<String, Object> article : articles) {
            String id = String.valueOf(article.get("id"));
            String title = str(article.get("title"));
            String summary = str(article.get("summary"));
            Date pubDate = pubDate(article);
            String link = baseUrl + "/#/article/" + id;

            xml.append("  <item>\n");
            xml.append("    <title>").append(escape(title)).append("</title>\n");
            xml.append("    <link>").append(escape(link)).append("</link>\n");
            xml.append("    <guid isPermaLink=\"true\">").append(escape(link)).append("</guid>\n");
            if (pubDate != null) {
                xml.append("    <pubDate>").append(formatDate(pubDate)).append("</pubDate>\n");
            }
            xml.append("    <description>").append(escape(summary)).append("</description>\n");
            xml.append("  </item>\n");
        }
        xml.append("</channel>\n");
        xml.append("</rss>\n");

        response.setContentType("application/rss+xml;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(xml.toString());
    }

    /** 从请求拼出站点根地址，兼容 Nginx 反代与直接访问 */
    private String baseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String host = request.getServerName();
        int port = request.getServerPort();
        boolean defaultPort = ("http".equals(scheme) && port == 80)
                || ("https".equals(scheme) && port == 443);
        return scheme + "://" + host + (defaultPort ? "" : ":" + port);
    }

    /** 读取站点名称，未配置时使用默认值 */
    private String siteName() {
        Map<String, Object> row = db.one("SELECT config_value FROM site_config WHERE config_key = 'name'");
        String name = row == null ? null : str(row.get("configValue"));
        return name == null || name.isEmpty() ? "个人博客" : name;
    }

    /** 取文章发布时间，为空时回退创建时间 */
    private Date pubDate(Map<String, Object> article) {
        Object value = article.get("publishedAt");
        if (value == null) {
            value = article.get("createTime");
        }
        return value instanceof Date ? (Date) value : null;
    }

    /** 按 RFC 822 格式输出日期 */
    private String formatDate(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat(RSS_DATE_PATTERN, Locale.ENGLISH);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        return sdf.format(date);
    }

    /** 安全转字符串 */
    private String str(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    /** XML 特殊字符转义 */
    private String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}

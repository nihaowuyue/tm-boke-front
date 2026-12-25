package com.ruoyi.blog.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.blog.mapper.BlogHotSearchMapper;

/**
 * @file 公开热搜榜单采集 Service
 * @desc 每3小时低频采集各平台公开榜单前20并缓存到 hot_search 表，仅读取公开页面且不绕过任何鉴权
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogHotSearchService
{
    private static final Logger log = LoggerFactory.getLogger(BlogHotSearchService.class);

    /** 每个平台展示条数 */
    private static final int TOP_N = 20;

    /** 定时采集间隔：3 小时 */
    private static final long THREE_HOURS_MS = 3 * 60 * 60 * 1000L;

    /** 正常浏览器标识，不伪造登录态 */
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private static final Pattern SOHU_LINK = Pattern.compile("<a[^>]*href=[\"'](//www\\.sohu\\.com/a/[^\"']+)[\"'][^>]*>([^<]{6,120})</a>");

    @Autowired
    private BlogHotSearchMapper hotMapper;

    /**
     * 定时采集全部公开榜单：启动 3 秒后首次执行，之后每 3 小时一次；单源失败保留旧缓存
     */
    @Scheduled(initialDelay = 3000, fixedDelay = THREE_HOURS_MS)
    public void refreshAll()
    {
        refreshOne("baidu", "百度热搜", "https://top.baidu.com/api/board?platform=pc&tab=realtime");
        refreshOne("sohu", "搜狐热点", "https://www.sohu.com/");
        refreshOne("toutiao", "今日头条热榜", "https://www.toutiao.com/hot-event/hot-board/?origin=toutiao_pc");
        String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
        refreshOne("sina", "新浪新闻排行",
                "https://top.news.sina.com.cn/ws/GetTopDataList.php?top_type=day&top_cat=www_www_all_suda_suda&top_time="
                        + today + "&top_show_num=100&top_order=DESC&js_var=all_1_data01");
    }

    /**
     * 采集单个平台并写入缓存
     * @param platform 平台标识
     * @param platformName 平台名称
     * @param url 公开榜单地址
     */
    private void refreshOne(String platform, String platformName, String url)
    {
        try
        {
            String body = httpGet(url);
            List<Map<String, String>> items = parse(platform, body);
            if (items.size() < 5)
            {
                log.warn("热搜采集跳过 {}：仅解析到 {} 条", platformName, items.size());
                return;
            }
            String fetchTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            int count = Math.min(TOP_N, items.size());
            for (int i = 0; i < count; i++)
            {
                Map<String, String> item = items.get(i);
                hotMapper.upsert(platform, platformName, i + 1, item.get("title"),
                        item.get("hotValue"), item.get("url"), fetchTime);
            }
            log.info("热搜采集完成 {}：{} 条", platformName, count);
        }
        catch (Exception e)
        {
            log.warn("热搜采集失败 {}，保留上次缓存：{}", platformName, e.getMessage());
        }
    }

    /**
     * 查询已缓存的全部热搜榜单与各平台采集时间
     * @return 含 items 与 fetchTimes 的 Map
     */
    public Map<String, Object> listData()
    {
        List<Map<String, Object>> items = hotMapper.selectAll();
        Map<String, String> fetchTimes = new LinkedHashMap<>();
        for (Map<String, Object> row : items)
        {
            String platform = String.valueOf(row.get("platform"));
            if (!fetchTimes.containsKey(platform))
            {
                fetchTimes.put(platform, String.valueOf(row.get("fetchTime")));
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", items);
        result.put("fetchTimes", fetchTimes);
        return result;
    }

    /**
     * 按平台标识解析公开榜单内容
     * @param platform 平台标识
     * @param body 页面或接口响应体
     * @return 解析出的条目列表（title、hotValue、url）
     */
    private List<Map<String, String>> parse(String platform, String body)
    {
        switch (platform)
        {
            case "baidu":
                return parseBaidu(body);
            case "toutiao":
                return parseToutiao(body);
            case "sohu":
                return parseSohu(body);
            case "sina":
                return parseSina(body);
            default:
                return new ArrayList<>();
        }
    }

    /** 解析百度热搜公开榜单 JSON */
    private List<Map<String, String>> parseBaidu(String body)
    {
        List<Map<String, String>> items = new ArrayList<>();
        JSONArray content = JSON.parseObject(body).getJSONObject("data")
                .getJSONArray("cards").getJSONObject(0).getJSONArray("content");
        for (int i = 0; i < content.size() && items.size() < TOP_N; i++)
        {
            JSONObject o = content.getJSONObject(i);
            String title = o.getString("word");
            if (isBlank(title))
            {
                continue;
            }
            items.add(buildItem(title, formatHot(o.getString("hotScore")), o.getString("url")));
        }
        return items;
    }

    /** 解析今日头条热榜公开 JSON */
    private List<Map<String, String>> parseToutiao(String body)
    {
        List<Map<String, String>> items = new ArrayList<>();
        JSONArray data = JSON.parseObject(body).getJSONArray("data");
        for (int i = 0; i < data.size() && items.size() < TOP_N; i++)
        {
            JSONObject o = data.getJSONObject(i);
            String title = o.getString("Title");
            if (isBlank(title))
            {
                continue;
            }
            items.add(buildItem(title, formatHot(o.getString("HotValue")), o.getString("Url")));
        }
        return items;
    }

    /** 解析搜狐首页公开新闻条目 */
    private List<Map<String, String>> parseSohu(String body)
    {
        List<Map<String, String>> items = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        Matcher m = SOHU_LINK.matcher(body);
        while (m.find() && items.size() < TOP_N)
        {
            String title = unescape(m.group(2)).trim();
            if (isBlank(title) || !seen.add(title))
            {
                continue;
            }
            items.add(buildItem(title, "", "https:" + m.group(1)));
        }
        return items;
    }

    /** 解析新浪公开榜单 JS 数据（var all_1_data01 = {...}） */
    private List<Map<String, String>> parseSina(String body)
    {
        List<Map<String, String>> items = new ArrayList<>();
        int start = body.indexOf('{');
        int end = body.lastIndexOf('}');
        if (start < 0 || end <= start)
        {
            return items;
        }
        JSONArray data = JSON.parseObject(body.substring(start, end + 1)).getJSONArray("data");
        for (int i = 0; i < data.size() && items.size() < TOP_N; i++)
        {
            JSONObject o = data.getJSONObject(i);
            String title = o.getString("title");
            if (isBlank(title))
            {
                continue;
            }
            items.add(buildItem(title, "", o.getString("url")));
        }
        return items;
    }

    /** 单次公开 GET 请求，8 秒超时，限制响应体最大 2MB */
    private String httpGet(String url) throws Exception
    {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("User-Agent", USER_AGENT);
        conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9");
        int code = conn.getResponseCode();
        if (code != 200)
        {
            throw new IllegalStateException("HTTP " + code);
        }
        try (InputStream in = conn.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream())
        {
            byte[] buf = new byte[8192];
            int len;
            int total = 0;
            while ((len = in.read(buf)) != -1)
            {
                total += len;
                if (total > 2 * 1024 * 1024)
                {
                    throw new IllegalStateException("响应过大");
                }
                out.write(buf, 0, len);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
        finally
        {
            conn.disconnect();
        }
    }

    /** 组装单条热搜数据 */
    private Map<String, String> buildItem(String title, String hotValue, String url)
    {
        Map<String, String> item = new LinkedHashMap<>();
        item.put("title", title);
        item.put("hotValue", hotValue == null ? "" : hotValue);
        item.put("url", url == null ? "" : url);
        return item;
    }

    /** 把纯数字热度格式化为「x.x万」 */
    private String formatHot(String value)
    {
        if (isBlank(value))
        {
            return "";
        }
        try
        {
            double num = Double.parseDouble(value.trim());
            if (num >= 10000)
            {
                return new DecimalFormat("0.0").format(num / 10000) + "万";
            }
            return value.trim();
        }
        catch (NumberFormatException e)
        {
            return value.trim();
        }
    }

    /** 还原常见 HTML 实体 */
    private String unescape(String s)
    {
        return s.replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&nbsp;", " ");
    }

    /** 判断字符串是否为空 */
    private boolean isBlank(String s)
    {
        return s == null || s.trim().isEmpty();
    }
}

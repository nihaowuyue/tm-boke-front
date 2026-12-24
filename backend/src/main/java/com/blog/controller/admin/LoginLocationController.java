package com.blog.controller.admin;

import com.blog.common.Db;
import com.blog.common.Result;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @file 登录地点分布接口
 * @desc 聚合 login_log 中的登录 IP，用本地 ip2region 离线库解析省市与运营商并匹配中心坐标，供天地图打点
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 2.0.0
 */
@RestController
@RequestMapping("/api/admin")
public class LoginLocationController {

    /** 单 IP 最多展示的聚合记录数 */
    private static final int MAX_IPS = 100;
    /** ip2region 返回字段分隔符 */
    private static final String REGION_SEP = "\\|";
    /** ip2region 无数据标记 */
    private static final String UNKNOWN = "0";

    /** 天地图 Key，由部署环境变量 TIANDITU_TK 注入，不落盘 */
    @Value("${TIANDITU_TK:}")
    private String tiandituTk;

    @Autowired
    private Db db;

    private Searcher searcher;

    /**
     * 启动时将 ip2region_v4.xdb 全量加载到内存，零文件句柄、微秒级查询
     * @return void
     * @throws Exception 数据文件缺失或格式错误时抛出
     */
    @PostConstruct
    public void initSearcher() throws Exception {
        byte[] bytes = org.springframework.util.StreamUtils.copyToByteArray(
                new ClassPathResource("ip2region_v4.xdb").getInputStream());
        searcher = Searcher.newWithBuffer(bytes);
    }

    /**
     * 关闭查询器
     * @return void
     */
    @PreDestroy
    public void closeSearcher() {
        if (searcher != null) {
            try {
                searcher.close();
            } catch (Exception ignored) {
            }
        }
    }

    /**
     * 查询登录 IP 分布及大概位置；未配置天地图 Key 时正常返回 IP 列表并标记未定位
     * @return 统一响应，data 含 mapKey、configured、items
     * @example GET /api/admin/login-locations
     */
    @GetMapping("/login-locations")
    public Result<Map<String, Object>> loginLocations() {
        boolean configured = tiandituTk != null && !tiandituTk.trim().isEmpty();
        List<Map<String, Object>> items = new ArrayList<>();

        String sql = "SELECT ip, MAX(username) AS username, COUNT(*) AS login_count, "
                + "MAX(create_time) AS last_login_time, MAX(ua) AS ua FROM login_log "
                + "WHERE ip IS NOT NULL AND ip <> '' GROUP BY ip ORDER BY last_login_time DESC LIMIT " + MAX_IPS;
        for (Map<String, Object> row : db.list(sql)) {
            String ip = String.valueOf(row.get("ip") == null ? "" : row.get("ip"));
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("ip", ip);
            item.put("username", row.get("username") == null ? "" : row.get("username"));
            item.put("loginCount", row.get("loginCount") == null ? 0 : row.get("loginCount"));
            item.put("lastLoginTime", row.get("lastLoginTime"));
            item.put("ua", row.get("ua") == null ? "" : row.get("ua"));
            item.putAll(locate(ip, configured));
            items.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("mapKey", configured ? tiandituTk.trim() : "");
        data.put("configured", configured);
        data.put("items", items);
        return Result.success(data);
    }

    /**
     * 解析单个 IP 的大概位置：内网地址与未配置 Key 直接标记，不做坐标匹配
     * @param ip 登录 IP
     * @param configured 是否配置了天地图 Key
     * @return 含 located、lat、lng、province、city、nation、isp、reason 的结果
     */
    private Map<String, Object> locate(String ip, boolean configured) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("located", false);
        result.put("lat", null);
        result.put("lng", null);
        result.put("province", "");
        result.put("city", "");
        result.put("nation", "");
        result.put("isp", "");
        result.put("reason", "");

        if (isLocalOrPrivate(ip)) {
            result.put("reason", "本地或内网地址");
            return result;
        }
        if (!configured) {
            result.put("reason", "未配置天地图 Key");
            return result;
        }
        try {
            String region = searcher.search(ip);
            if (region == null || region.isEmpty()) {
                result.put("reason", "IP 库无匹配");
                return result;
            }
            String[] parts = region.split(REGION_SEP, -1);
            String nation = parts.length > 0 ? clean(parts[0]) : "";
            // v4 数据为「国家|省份|城市|运营商|国家码」，旧格式为「国家|区域|省份|城市|ISP」
            boolean hasCountryCode = parts.length >= 5 && parts[4].matches("[A-Za-z]{2}");
            String province = hasCountryCode
                    ? (parts.length > 1 ? clean(parts[1]) : "")
                    : (parts.length > 2 ? clean(parts[2]) : "");
            String city = hasCountryCode
                    ? (parts.length > 2 ? clean(parts[2]) : "")
                    : (parts.length > 3 ? clean(parts[3]) : "");
            String isp = hasCountryCode
                    ? (parts.length > 3 ? clean(parts[3]) : "")
                    : (parts.length > 4 ? clean(parts[4]) : "");
            result.put("nation", nation);
            result.put("province", province);
            result.put("city", city);
            result.put("isp", isp);
            double[] coord = CityCoords.lookup(province, city);
            if (coord != null) {
                result.put("located", true);
                result.put("lat", coord[0]);
                result.put("lng", coord[1]);
            } else {
                result.put("reason", "暂无该省市坐标");
            }
        } catch (Exception e) {
            result.put("reason", "IP 解析失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 清理 ip2region 占位值，转为标准字符串
     * @param value 原始字段
     * @return 清理后的值
     */
    private String clean(String value) {
        return value == null || UNKNOWN.equals(value.trim()) ? "" : value.trim();
    }

    /**
     * 判断是否为回环或内网地址，此类地址无公网地理位置
     * @param ip IP 字符串
     * @return 本地或内网返回 true
     */
    private boolean isLocalOrPrivate(String ip) {
        if (ip == null || ip.isEmpty()) {
            return true;
        }
        return "::1".equals(ip) || "localhost".equalsIgnoreCase(ip)
                || ip.startsWith("127.") || ip.startsWith("10.") || ip.startsWith("192.168.")
                || ip.matches("^172\\.(1[6-9]|2\\d|3[01])\\..*");
    }
}

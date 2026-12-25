package com.ruoyi.blog.service;

import com.ruoyi.blog.mapper.BlogLoginLocationMapper;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @file 登录地点分布 Service
 * @desc 用本地 ip2region 离线库解析 login_log 中的登录 IP 省市并匹配城市中心坐标，下发天地图打点数据
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Service
public class BlogLoginLocationService {

    /** ip2region 返回字段分隔符 */
    private static final String REGION_SEP = "\\|";
    /** ip2region 未知字段占位值 */
    private static final String UNKNOWN = "0";

    /** 天地图浏览器端 Key，由环境变量 TIANDITU_TK 注入 */
    @Value("${TIANDITU_TK:}")
    private String tiandituTk;

    @Autowired
    private BlogLoginLocationMapper loginLocationMapper;

    private Searcher searcher;

    /**
     * 启动时将 ip2region_v4.xdb 加载进内存，查询时零文件句柄
     * @throws Exception 离线库文件缺失或格式异常时抛出
     */
    @PostConstruct
    public void initSearcher() throws Exception {
        byte[] bytes = StreamUtils.copyToByteArray(new ClassPathResource("ip2region_v4.xdb").getInputStream());
        searcher = Searcher.newWithBuffer(bytes);
    }

    /**
     * 关闭离线库查询器释放资源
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
     * 获取登录地点分布数据（含天地图 Key 下发与 IP 定位明细）
     * @return 含 configured、mapKey、items 的结果 Map
     * @example blogLoginLocationService.getLocations()
     */
    public Map<String, Object> getLocations() {
        boolean configured = tiandituTk != null && !tiandituTk.trim().isEmpty();
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : loginLocationMapper.selectLoginIpStats()) {
            String ip = row.get("ip") == null ? "" : String.valueOf(row.get("ip"));
            Map<String, Object> item = new LinkedHashMap<>(row);
            item.put("ip", ip);
            item.putAll(locate(ip, configured));
            items.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("mapKey", configured ? tiandituTk.trim() : "");
        data.put("configured", configured);
        data.put("items", items);
        return data;
    }

    /**
     * 解析单个公网 IP 的省市、运营商与对应城市中心坐标
     * @param ip 登录 IP
     * @param configured 是否配置了天地图 Key
     * @return 含 located、lat、lng、province、city、nation、isp、reason 的 Map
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
            // v4 格式为「国家|省份|城市|运营商|国家码」，旧格式为「国家|区域|省份|城市|ISP」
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
     * 清理 ip2region 未知占位值，统一返回去空格字符串
     * @param value 原始字段
     * @return 清理后的字符串
     */
    private String clean(String value) {
        return value == null || UNKNOWN.equals(value.trim()) ? "" : value.trim();
    }

    /**
     * 判断是否为回环或内网 IP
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

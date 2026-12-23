package com.blog.controller.admin;

import com.blog.common.Db;
import com.blog.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.InetAddress;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TimeZone;

/**
 * @file 服务器监控接口
 * @desc 聚合页面访问流量指标与服务器性能信息，供后台监控页展示
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin/monitor")
public class ServerMonitorController {

    /** 字节换算单位 */
    private static final double GB = 1024.0 * 1024.0 * 1024.0;
    private static final double MB = 1024.0 * 1024.0;

    @Autowired
    private Db db;

    /**
     * 查询服务器监控总览：访问流量 + 性能信息
     * @return 统一响应，data 含 traffic 与 system 两个对象
     * @example GET /api/admin/monitor
     */
    @GetMapping
    public Result<Map<String, Object>> monitor() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("traffic", traffic());
        data.put("system", system());
        return Result.success(data);
    }

    /**
     * 统计页面访问流量
     * @return 今日 PV/UV、近 1 小时访问、累计访问、近 7 日趋势、热门页面、最近访问
     */
    private Map<String, Object> traffic() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("todayPv", db.scalar("SELECT COUNT(*) FROM access_log WHERE DATE(create_time) = CURDATE()", Long.class));
        map.put("todayUv", db.scalar("SELECT COUNT(DISTINCT ip_hash) FROM access_log WHERE DATE(create_time) = CURDATE()", Long.class));
        map.put("recentPv", db.scalar("SELECT COUNT(*) FROM access_log WHERE create_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR)", Long.class));
        map.put("totalPv", db.scalar("SELECT COUNT(*) FROM access_log", Long.class));
        map.put("trend", db.list("SELECT DATE(create_time) AS day, COUNT(*) AS pv, COUNT(DISTINCT ip_hash) AS uv "
                + "FROM access_log WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) "
                + "GROUP BY DATE(create_time) ORDER BY day ASC"));
        map.put("topPaths", db.list("SELECT path, COUNT(*) AS pv FROM access_log "
                + "GROUP BY path ORDER BY pv DESC LIMIT 10"));
        map.put("recentVisits", db.list("SELECT path, ip_hash, ua, create_time FROM access_log "
                + "ORDER BY id DESC LIMIT 20"));
        return map;
    }

    /**
     * 采集服务器性能信息，全部基于 JDK 自带 API，无第三方依赖
     * @return CPU、内存、磁盘、JVM、系统负载与运行时间
     */
    private Map<String, Object> system() {
        Map<String, Object> map = new LinkedHashMap<>();
        com.sun.management.OperatingSystemMXBean os =
                (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        double cpuLoad = os.getSystemCpuLoad();
        map.put("cpuUsage", cpuLoad < 0 ? 0 : round(cpuLoad * 100));
        map.put("cpuCores", os.getAvailableProcessors());
        double loadAvg = os.getSystemLoadAverage();
        map.put("loadAverage", loadAvg < 0 ? 0 : round(loadAvg));

        long memTotal = os.getTotalPhysicalMemorySize();
        long memFree = os.getFreePhysicalMemorySize();
        map.put("memTotalGb", round(memTotal / GB));
        map.put("memUsedGb", round((memTotal - memFree) / GB));
        map.put("memUsage", memTotal <= 0 ? 0 : round((memTotal - memFree) * 100.0 / memTotal));

        File root = new File("/");
        long diskTotal = root.getTotalSpace();
        long diskUsable = root.getUsableSpace();
        map.put("diskTotalGb", round(diskTotal / GB));
        map.put("diskUsedGb", round((diskTotal - diskUsable) / GB));
        map.put("diskUsage", diskTotal <= 0 ? 0 : round((diskTotal - diskUsable) * 100.0 / diskTotal));

        Runtime runtime = Runtime.getRuntime();
        map.put("jvmUsedMb", round((runtime.totalMemory() - runtime.freeMemory()) / MB));
        map.put("jvmMaxMb", round(runtime.maxMemory() / MB));

        RuntimeMXBean runtimeMx = ManagementFactory.getRuntimeMXBean();
        map.put("uptimeSeconds", runtimeMx.getUptime() / 1000);
        map.put("startTime", new Date(runtimeMx.getStartTime()));
        map.put("serverTime", new Date());
        map.put("timeZone", TimeZone.getDefault().getID());
        map.put("osName", System.getProperty("os.name"));
        map.put("osArch", System.getProperty("os.arch"));
        map.put("hostName", hostName());
        return map;
    }

    /**
     * 获取主机名，异常时回退 unknown
     * @return 主机名
     */
    private String hostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }

    /**
     * 保留 1 位小数
     * @param value 原始值
     * @return 保留 1 位小数的值
     */
    private double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}

package com.blog.config;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

/**
 * @file 数据库初始化器
 * @desc 应用启动前按环境变量建库建表与初始化管理员，账号密码与 application.yml 保持一致，不再写死 localhost root
 * @author WorkBuddy
 * @create 2026-12-16
 * @version 2.0.0
 */
public class DatabaseInitializer {

    /** 默认本地开发库地址 */
    private static final String DEFAULT_DB_URL =
            "jdbc:mysql://localhost:3306/blog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false";

    /**
     * 启动入口：先建库，再执行建表脚本与种子数据
     * @example DatabaseInitializer.init()
     */
    public static void init() {
        Map<String, String> env = System.getenv();
        String dbUrl = env.getOrDefault("DB_URL", DEFAULT_DB_URL);
        String username = env.getOrDefault("DB_USERNAME", "root");
        String password = env.getOrDefault("DB_PASSWORD", "root");

        createDatabaseIfAbsent(dbUrl, username, password);
        executeSchema(dbUrl, username, password);
        seedAdminUser(dbUrl, username, password, env.getOrDefault("ADMIN_INIT_PASSWORD", "Boke@123456"));
        seedAboutPage(dbUrl, username, password);
    }

    /**
     * 首次启动时写入默认管理员账号，已存在则跳过
     */
    private static void seedAdminUser(String dbUrl, String username, String password, String adminPassword) {
        String sql = "INSERT IGNORE INTO `user` (username, password, nickname, role, status) VALUES (?, ?, ?, ?, 1)";
        String encodedPassword = new BCryptPasswordEncoder().encode(adminPassword);
        try (Connection conn = DriverManager.getConnection(dbUrl, username, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "admin");
            ps.setString(2, encodedPassword);
            ps.setString(3, "管理员");
            ps.setString(4, "ADMIN");
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("初始化管理员账号失败：" + e.getMessage(), e);
        }
    }

    /**
     * 首次启动时写入默认关于页，已存在则跳过
     */
    private static void seedAboutPage(String dbUrl, String username, String password) {
        String sql = "INSERT IGNORE INTO `page` (slug, title, content, status) VALUES (?, ?, ?, 1)";
        String content = "## 关于这个博客\n\n"
                + "欢迎来到我的个人博客，这里记录技术思考、代码实践与生活感悟。\n\n"
                + "### 写点什么\n\n"
                + "把一路走来的思考沉淀下来，让每一行文字都成为时间的注脚。\n\n"
                + "### 联系我\n\n"
                + "欢迎在文章下方留言，或在留言板与我交流。";
        try (Connection conn = DriverManager.getConnection(dbUrl, username, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "about");
            ps.setString(2, "关于我");
            ps.setString(3, content);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("初始化关于页失败：" + e.getMessage(), e);
        }
    }

    /**
     * 数据库不存在时创建；无建库权限但库已存在时允许继续启动
     */
    private static void createDatabaseIfAbsent(String dbUrl, String username, String password) {
        String serverUrl = serverUrlOf(dbUrl);
        String databaseName = databaseNameOf(dbUrl);
        String sql = "CREATE DATABASE IF NOT EXISTS `" + databaseName + "` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
        try (Connection conn = DriverManager.getConnection(serverUrl, username, password);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            // 生产环境常限制应用账号建库权限，直接连目标库验证可用性即可
            if (!canConnect(dbUrl, username, password)) {
                throw new IllegalStateException("连接并创建数据库失败：" + e.getMessage(), e);
            }
        }
    }

    /** 执行 schema.sql 建表，脚本内均为 CREATE TABLE IF NOT EXISTS，可重复执行 */
    private static void executeSchema(String dbUrl, String username, String password) {
        Resource schema = new ClassPathResource("schema.sql");
        try (Connection conn = DriverManager.getConnection(dbUrl, username, password)) {
            ScriptUtils.executeSqlScript(conn, schema);
        } catch (SQLException e) {
            throw new IllegalStateException("执行建表脚本失败：" + e.getMessage(), e);
        }
    }

    /** 从 jdbc:mysql://host:port/db?params 提取不含库名的服务器连接地址 */
    private static String serverUrlOf(String dbUrl) {
        int schemeEnd = dbUrl.indexOf("://");
        int slashIndex = schemeEnd >= 0 ? dbUrl.indexOf('/', schemeEnd + 3) : -1;
        int queryIndex = dbUrl.indexOf('?');
        if (slashIndex < 0) {
            return queryIndex >= 0 ? dbUrl.substring(0, queryIndex) : dbUrl;
        }
        String base = dbUrl.substring(0, slashIndex);
        return queryIndex > slashIndex ? base + dbUrl.substring(queryIndex) : base;
    }

    /** 从 jdbc:mysql://host:port/db?params 提取库名，默认 blog */
    private static String databaseNameOf(String dbUrl) {
        int schemeEnd = dbUrl.indexOf("://");
        int slashIndex = schemeEnd >= 0 ? dbUrl.indexOf('/', schemeEnd + 3) : -1;
        if (slashIndex < 0) {
            return "blog";
        }
        int queryIndex = dbUrl.indexOf('?', slashIndex);
        String name = queryIndex > slashIndex ? dbUrl.substring(slashIndex + 1, queryIndex) : dbUrl.substring(slashIndex + 1);
        return name.isEmpty() ? "blog" : name;
    }

    /** 验证目标库是否已可直接连接 */
    private static boolean canConnect(String dbUrl, String username, String password) {
        try (Connection ignored = DriverManager.getConnection(dbUrl, username, password)) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}

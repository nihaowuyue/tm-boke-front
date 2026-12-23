package com.blog.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * @file 数据库初始化器
 * @desc 应用启动前建库并执行建表脚本，避免首次启动因库表不存在而失败
 * @author WorkBuddy
 * @create 2026-12-16
 * @version 1.0.0
 */
public class DatabaseInitializer {

    /** MySQL 服务器地址，不带库名，用于执行建库语句 */
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false";

    /** 目标数据库名，与 application.yml 中 datasource.url 保持一致 */
    private static final String DATABASE_NAME = "blog";

    /** 数据库账号，与 application.yml 保持一致 */
    private static final String USERNAME = "root";

    /** 数据库密码，与 application.yml 保持一致 */
    private static final String PASSWORD = "root";

    /**
     * 启动入口：先建库，再执行建表脚本
     * @return void
     * @example DatabaseInitializer.init();
     */
    public static void init() {
        createDatabaseIfAbsent();
        createTablesIfAbsent();
        seedAdminUser();
        seedAboutPage();
    }

    /**
     * 首次启动时写入默认管理员账号 admin/Boke@123456，已存在则跳过
     * @return void
     */
    private static void seedAdminUser() {
        String url = SERVER_URL.replace("?", "/" + DATABASE_NAME + "?");
        String sql = "INSERT IGNORE INTO `user` (username, password, nickname, role, status) VALUES (?, ?, ?, ?, 1)";
        String encodedPassword = new BCryptPasswordEncoder().encode("Boke@123456");
        try (Connection conn = DriverManager.getConnection(url, USERNAME, PASSWORD);
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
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
     * @return void
     */
    private static void seedAboutPage() {
        String url = SERVER_URL.replace("?", "/" + DATABASE_NAME + "?");
        String sql = "INSERT IGNORE INTO `page` (slug, title, content, status) VALUES (?, ?, ?, 1)";
        String content = "## 关于这个博客\n\n"
                + "欢迎来到我的个人博客，这里记录技术思考、代码实践与生活感悟。\n\n"
                + "### 写点什么\n\n"
                + "把一路走来的思考沉淀下来，让每一行文字都成为时间的注脚。\n\n"
                + "### 联系我\n\n"
                + "欢迎在文章下方留言，或在留言板与我交流。";
        try (Connection conn = DriverManager.getConnection(url, USERNAME, PASSWORD);
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "about");
            ps.setString(2, "关于我");
            ps.setString(3, content);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("初始化关于页失败：" + e.getMessage(), e);
        }
    }

    /**
     * 数据库不存在时创建，已存在则跳过
     * @return void
     */
    private static void createDatabaseIfAbsent() {
        String sql = "CREATE DATABASE IF NOT EXISTS `" + DATABASE_NAME + "` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
        try (Connection conn = DriverManager.getConnection(SERVER_URL, USERNAME, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("创建数据库失败：" + e.getMessage(), e);
        }
    }

    /**
     * 执行 schema.sql 建表，脚本内均为 CREATE TABLE IF NOT EXISTS，可重复执行
     * @return void
     */
    private static void createTablesIfAbsent() {
        String url = SERVER_URL.replace("?", "/" + DATABASE_NAME + "?");
        Resource schema = new ClassPathResource("schema.sql");
        try (Connection conn = DriverManager.getConnection(url, USERNAME, PASSWORD)) {
            ScriptUtils.executeSqlScript(conn, schema);
        } catch (SQLException e) {
            throw new IllegalStateException("执行建表脚本失败：" + e.getMessage(), e);
        }
    }
}

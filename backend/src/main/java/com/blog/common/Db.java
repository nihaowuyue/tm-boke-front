package com.blog.common;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @file 通用数据访问封装
 * @desc 基于 JdbcTemplate 提供查询、更新、自增插入，自动将下划线列名转为驼峰
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@Component
public class Db {

    /** 下划线转驼峰正则 */
    private static final Pattern UNDERLINE = Pattern.compile("_([a-z])");

    @Autowired
    private JdbcTemplate jdbc;

    /**
     * 查询列表，列名转驼峰
     * @param sql SQL 语句
     * @param args 参数
     * @return Map 列表
     * @example db.list("SELECT * FROM category WHERE status = ?", 1)
     */
    public List<Map<String, Object>> list(String sql, Object... args) {
        return jdbc.query(sql, rowMapper(), args);
    }

    /**
     * 查询单条，列名转驼峰
     * @param sql SQL 语句
     * @param args 参数
     * @return 单条 Map，无结果返回 null
     * @example db.one("SELECT * FROM user WHERE id = ?", 1)
     */
    public Map<String, Object> one(String sql, Object... args) {
        List<Map<String, Object>> rows = list(sql, args);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /**
     * 查询单个值
     * @param sql SQL 语句
     * @param type 返回类型
     * @param args 参数
     * @param <T> 值类型
     * @return 单值
     * @example db.scalar("SELECT COUNT(*) FROM article", Long.class)
     */
    public <T> T scalar(String sql, Class<T> type, Object... args) {
        return jdbc.queryForObject(sql, type, args);
    }

    /**
     * 执行更新或删除，返回影响行数
     * @param sql SQL 语句
     * @param args 参数
     * @return 影响行数
     * @example db.update("DELETE FROM tag WHERE id = ?", 1)
     */
    public int update(String sql, Object... args) {
        return jdbc.update(sql, args);
    }

    /**
     * 执行插入并返回自增主键
     * @param sql SQL 语句
     * @param args 参数
     * @return 自增主键，无主键返回 0
     * @example long id = db.insert("INSERT INTO tag(name, slug) VALUES (?, ?)", "Java", "java")
     */
    public long insert(String sql, Object... args) {
        KeyHolder holder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < args.length; i++) {
                ps.setObject(i + 1, args[i]);
            }
            return ps;
        }, holder);
        Number key = holder.getKey();
        return key == null ? 0 : key.longValue();
    }

    /** 构造下划线转驼峰的行映射器 */
    private RowMapper<Map<String, Object>> rowMapper() {
        return (rs, rowNum) -> {
            Map<String, Object> map = new LinkedHashMap<>();
            for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                map.put(toCamel(rs.getMetaData().getColumnLabel(i)), rs.getObject(i));
            }
            return map;
        };
    }

    /** 下划线命名转驼峰命名 */
    private String toCamel(String name) {
        Matcher matcher = UNDERLINE.matcher(name.toLowerCase());
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(buffer, matcher.group(1).toUpperCase());
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    /** 构造空列表，供无数据分支返回 */
    public static List<Map<String, Object>> emptyList() {
        return new ArrayList<>();
    }
}

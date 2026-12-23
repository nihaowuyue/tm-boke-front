package com.blog;

import com.blog.config.DatabaseInitializer;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @file 后端应用入口
 * @desc 启动 Spring Boot 服务并扫描 MyBatis Mapper
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.blog.mapper")
public class BlogApplication {

    /**
     * 应用启动入口
     * @param args 启动参数
     * @return void
     * @example java -jar blog-backend.jar
     */
    public static void main(String[] args) {
        // 必须先建库建表，否则 Spring 初始化数据源时库不存在会直接启动失败
        DatabaseInitializer.init();
        SpringApplication.run(BlogApplication.class, args);
    }
}

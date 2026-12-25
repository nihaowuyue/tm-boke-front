package com.ruoyi.blog.handler;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @file 博客业务定时任务配置
 * @desc 启用 Spring @Scheduled，驱动公开热搜榜单每3小时低频采集
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
@Configuration
@EnableScheduling
public class BlogScheduleConfig
{
}

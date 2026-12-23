package com.blog.mapper;

import com.blog.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @file 用户 Mapper
 * @desc 按用户名或邮箱查询、注册写入、唯一性校验
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@Mapper
public interface UserMapper {

    /** 按用户名查询 */
    User selectByUsername(@Param("username") String username);

    /** 按邮箱查询 */
    User selectByEmail(@Param("email") String email);

    /** 按 ID 查询 */
    User selectById(@Param("id") Long id);

    /** 新增用户 */
    int insert(User user);

    /** 统计用户名数量，用于唯一性校验 */
    int countByUsername(@Param("username") String username);

    /** 统计邮箱数量，用于唯一性校验 */
    int countByEmail(@Param("email") String email);
}

package com.blog.mapper;

import com.blog.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @file 分类 Mapper
 * @desc 分类列表与基础维护
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
@Mapper
public interface CategoryMapper {

    /** 查询全部分类 */
    List<Category> selectAll();

    /** 按 ID 查询分类 */
    Category selectById(@Param("id") Long id);

    /** 新增分类 */
    int insert(Category category);

    /** 更新分类 */
    int update(Category category);

    /** 删除分类 */
    int deleteById(@Param("id") Long id);
}

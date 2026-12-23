/**
 * @file 分类与标签接口
 * @desc 前台分类、标签数据
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import request from './request'

/**
 * 查询全部分类
 * @returns {Promise<Object>} {code,message,data}
 * @example getCategories()
 */
export function getCategories() {
  return request.get('/web/categories')
}

/**
 * 查询全部标签（含文章数）
 * @returns {Promise<Object>} {code,message,data}
 * @example getTags()
 */
export function getTags() {
  return request.get('/web/tags')
}

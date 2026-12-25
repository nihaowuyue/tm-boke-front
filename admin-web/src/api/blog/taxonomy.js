/**
 * @file 博客分类与标签接口
 * @desc 分类 CRUD 与标签 CRUD、合并接口封装
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import request from '@/utils/request'

/**
 * 分页查询分类列表
 * @param {object} params 含 pageNum、pageSize、keyword
 * @returns {Promise} 分页结果
 */
export function getCategoryList(params) {
  return request.get('/blog/category/list', { params })
}

/**
 * 查询全部分类下拉选项
 * @returns {Promise} data 为分类数组
 */
export function getAllCategories() {
  return request.get('/blog/category/all')
}

/**
 * 新增分类
 * @param {object} data 分类字段
 * @returns {Promise} 新分类 ID
 */
export function addCategory(data) {
  return request.post('/blog/category', data)
}

/**
 * 修改分类
 * @param {number|string} id 分类 ID
 * @param {object} data 分类字段
 * @returns {Promise} 操作结果
 */
export function updateCategory(id, data) {
  return request.put(`/blog/category/${id}`, data)
}

/**
 * 删除分类
 * @param {number|string} id 分类 ID
 * @returns {Promise} 操作结果
 */
export function deleteCategory(id) {
  return request.delete(`/blog/category/${id}`)
}

/**
 * 分页查询标签
 * @param {object} params 含 pageNum、pageSize、keyword
 * @returns {Promise} 分页结果
 */
export function getTagList(params) {
  return request.get('/blog/tag/list', { params })
}

/**
 * 查询全部标签下拉选项
 * @returns {Promise} data 为标签数组
 */
export function getAllTags() {
  return request.get('/blog/tag/all')
}

/**
 * 新增标签
 * @param {object} data 标签字段
 * @returns {Promise} 新标签 ID
 */
export function addTag(data) {
  return request.post('/blog/tag', data)
}

/**
 * 修改标签
 * @param {number|string} id 标签 ID
 * @param {object} data 标签字段
 * @returns {Promise} 操作结果
 */
export function updateTag(id, data) {
  return request.put(`/blog/tag/${id}`, data)
}

/**
 * 删除标签
 * @param {number|string} id 标签 ID
 * @returns {Promise} 操作结果
 */
export function deleteTag(id) {
  return request.delete(`/blog/tag/${id}`)
}

/**
 * 合并标签
 * @param {object} data 含 sourceId、targetId
 * @returns {Promise} 操作结果
 */
export function mergeTag(data) {
  return request.post('/blog/tag/merge', data)
}

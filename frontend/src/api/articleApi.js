/**
 * @file 文章相关接口
 * @desc 前台文章查询、搜索、归档、后台文章 CRUD
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import request from './request'

/**
 * 分页查询文章
 * @param {Object} params page/pageSize/categoryId/tagId/keyword/sort
 * @returns {Promise<Object>} {code,message,data}
 * @example getArticleList({ page: 1, pageSize: 10 })
 */
export function getArticleList(params) {
  return request.get('/web/articles', { params })
}

/**
 * 查询文章详情
 * @param {number|string} id 文章 ID
 * @returns {Promise<Object>} {code,message,data}
 * @example getArticleDetail(1)
 */
export function getArticleDetail(id) {
  return request.get(`/web/articles/${id}`)
}

/**
 * 查询上一篇下一篇
 * @param {number|string} id 文章 ID
 * @returns {Promise<Object>} {code,message,data}
 */
export function getArticleNeighbors(id) {
  return request.get(`/web/articles/${id}/neighbors`)
}

/**
 * 查询相关推荐
 * @param {number|string} id 文章 ID
 * @returns {Promise<Object>} {code,message,data}
 */
export function getRelatedArticles(id) {
  return request.get(`/web/articles/${id}/related`)
}

/**
 * 搜索文章
 * @param {Object} params keyword/page/pageSize
 * @returns {Promise<Object>} {code,message,data}
 */
export function searchArticles(params) {
  return request.get('/web/search', { params })
}

/**
 * 查询文章归档
 * @returns {Promise<Object>} {code,message,data}
 */
export function getArchiveList() {
  return request.get('/web/archive')
}

/**
 * 后台分页查询文章
 * @param {Object} params 筛选与分页参数
 * @returns {Promise<Object>} {code,message,data}
 */
export function getAdminArticleList(params) {
  return request.get('/admin/articles', { params })
}

/**
 * 后台查询文章详情，不累加阅读数
 * @param {number} id 文章 ID
 * @returns {Promise<Object>} {code,message,data}
 */
export function getAdminArticleDetail(id) {
  return request.get(`/admin/articles/${id}`)
}

/**
 * 新建文章
 * @param {Object} data 文章表单
 * @returns {Promise<Object>} {code,message,data}
 */
export function createArticle(data) {
  return request.post('/admin/articles', data)
}

/**
 * 编辑文章
 * @param {number} id 文章 ID
 * @param {Object} data 文章表单
 * @returns {Promise<Object>} {code,message,data}
 */
export function updateArticle(id, data) {
  return request.put(`/admin/articles/${id}`, data)
}

/**
 * 删除文章
 * @param {number} id 文章 ID
 * @returns {Promise<Object>} {code,message,data}
 */
export function deleteArticle(id) {
  return request.delete(`/admin/articles/${id}`)
}

/**
 * 变更文章状态
 * @param {number} id 文章 ID
 * @param {number} status 0草稿 1发布 2下线
 * @returns {Promise<Object>} {code,message,data}
 */
export function updateArticleStatus(id, status) {
  return request.put(`/admin/articles/${id}/status`, { status })
}

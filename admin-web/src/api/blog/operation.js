/**
 * @file 博客运营内容接口
 * @desc 独立页面、展示内容、留言板、公告、友链、敏感词的接口封装
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import request from '@/utils/request'

/**
 * 分页查询独立页面
 * @param {object} params 分页与筛选参数
 * @returns {Promise} 分页结果
 */
export function getPageList(params) {
  return request.get('/blog/page/list', { params })
}

/**
 * 新增独立页面
 * @param {object} data 页面字段
 * @returns {Promise} 新 ID
 */
export function addPage(data) {
  return request.post('/blog/page', data)
}

/**
 * 修改独立页面
 * @param {number|string} id 页面 ID
 * @param {object} data 页面字段
 * @returns {Promise} 操作结果
 */
export function updatePage(id, data) {
  return request.put(`/blog/page/${id}`, data)
}

/**
 * 删除独立页面
 * @param {number|string} id 页面 ID
 * @returns {Promise} 操作结果
 */
export function deletePage(id) {
  return request.delete(`/blog/page/${id}`)
}

/**
 * 分页查询展示内容
 * @param {object} params 含 type、pageNum、pageSize、keyword
 * @returns {Promise} 分页结果
 */
export function getContentList(params) {
  return request.get('/blog/contentItem/list', { params })
}

/**
 * 新增展示内容
 * @param {object} data 内容字段
 * @returns {Promise} 新 ID
 */
export function addContent(data) {
  return request.post('/blog/contentItem', data)
}

/**
 * 修改展示内容
 * @param {number|string} id 记录 ID
 * @param {object} data 内容字段
 * @returns {Promise} 操作结果
 */
export function updateContent(id, data) {
  return request.put(`/blog/contentItem/${id}`, data)
}

/**
 * 删除展示内容
 * @param {number|string} id 记录 ID
 * @returns {Promise} 操作结果
 */
export function deleteContent(id) {
  return request.delete(`/blog/contentItem/${id}`)
}

/**
 * 分页查询留言板
 * @param {object} params 含 status、pageNum、pageSize、keyword
 * @returns {Promise} 分页结果
 */
export function getGuestbookList(params) {
  return request.get('/blog/guestbook/list', { params })
}

/**
 * 审核留言
 * @param {number|string} id 留言 ID
 * @param {number} status 1通过 2驳回
 * @returns {Promise} 操作结果
 */
export function auditGuestbook(id, status) {
  return request.put(`/blog/guestbook/${id}/audit`, { status })
}

/**
 * 分页查询公告
 * @param {object} params 分页参数
 * @returns {Promise} 分页结果
 */
export function getAnnouncementList(params) {
  return request.get('/blog/announcement/list', { params })
}

/**
 * 新增公告
 * @param {object} data 公告字段
 * @returns {Promise} 新 ID
 */
export function addAnnouncement(data) {
  return request.post('/blog/announcement', data)
}

/**
 * 修改公告
 * @param {number|string} id 公告 ID
 * @param {object} data 公告字段
 * @returns {Promise} 操作结果
 */
export function updateAnnouncement(id, data) {
  return request.put(`/blog/announcement/${id}`, data)
}

/**
 * 删除公告
 * @param {number|string} id 公告 ID
 * @returns {Promise} 操作结果
 */
export function deleteAnnouncement(id) {
  return request.delete(`/blog/announcement/${id}`)
}

/**
 * 分页查询友链
 * @param {object} params 分页与筛选参数
 * @returns {Promise} 分页结果
 */
export function getLinkList(params) {
  return request.get('/blog/link/list', { params })
}

/**
 * 新增友链
 * @param {object} data 友链字段
 * @returns {Promise} 新 ID
 */
export function addLink(data) {
  return request.post('/blog/link', data)
}

/**
 * 修改友链
 * @param {number|string} id 友链 ID
 * @param {object} data 友链字段
 * @returns {Promise} 操作结果
 */
export function updateLink(id, data) {
  return request.put(`/blog/link/${id}`, data)
}

/**
 * 删除友链
 * @param {number|string} id 友链 ID
 * @returns {Promise} 操作结果
 */
export function deleteLink(id) {
  return request.delete(`/blog/link/${id}`)
}

/**
 * 分页查询敏感词
 * @param {object} params 含 keyword、pageNum、pageSize
 * @returns {Promise} 分页结果
 */
export function getSensitiveWordList(params) {
  return request.get('/blog/sensitiveWord/list', { params })
}

/**
 * 新增敏感词
 * @param {object} data 含 word、level
 * @returns {Promise} 新 ID
 */
export function addSensitiveWord(data) {
  return request.post('/blog/sensitiveWord', data)
}

/**
 * 批量导入敏感词
 * @param {string} text 换行或逗号分隔文本
 * @returns {Promise} data 为实际新增条数
 */
export function importSensitiveWords(text) {
  return request.post('/blog/sensitiveWord/import', { text })
}

/**
 * 删除敏感词
 * @param {number|string} id 记录 ID
 * @returns {Promise} 操作结果
 */
export function deleteSensitiveWord(id) {
  return request.delete(`/blog/sensitiveWord/${id}`)
}

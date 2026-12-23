/**
 * @file 评论相关接口
 * @desc 前台评论查询提交、后台评论审核
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import request from './request'

/**
 * 查询文章已通过评论
 * @param {number} articleId 文章 ID
 * @returns {Promise<Object>} {code,message,data}
 */
export function getComments(articleId) {
  return request.get('/web/comments', { params: { articleId } })
}

/**
 * 查询本人在文章下的评论
 * @param {number} articleId 文章 ID
 * @returns {Promise<Object>} {code,message,data}
 */
export function getMyComments(articleId) {
  return request.get('/web/comments/mine', { params: { articleId } })
}

/**
 * 提交评论
 * @param {Object} data articleId/parentId/content
 * @returns {Promise<Object>} {code,message,data}
 */
export function createComment(data) {
  return request.post('/web/comments', data)
}

/**
 * 后台查询全部评论
 * @returns {Promise<Object>} {code,message,data}
 */
export function getAdminComments() {
  return request.get('/admin/comments')
}

/**
 * 审核评论，仅审核中可操作
 * @param {number} id 评论 ID
 * @param {number} status 1通过 2不通过
 * @param {string} reason 不通过原因
 * @returns {Promise<Object>} {code,message,data}
 */
export function auditComment(id, status, reason) {
  return request.put(`/admin/comments/${id}/audit`, { status, reason })
}

/**
 * 查询本人某条评论的操作历史
 * @param {number} id 评论 ID
 * @returns {Promise<Object>} {code,message,data}
 */
export function getMyCommentHistory(id) {
  return request.get(`/web/my-comments/${id}/history`)
}

/**
 * 后台查询某条评论的操作历史
 * @param {number} id 评论 ID
 * @returns {Promise<Object>} {code,message,data}
 */
export function getAdminCommentHistory(id) {
  return request.get(`/admin/comments/${id}/history`)
}

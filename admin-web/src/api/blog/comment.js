/**
 * @file 博客评论管理接口
 * @desc 评论分页、下架、恢复、删除、回复与历史记录
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import request from '@/utils/request'

/**
 * 分页查询评论
 * @param {object} params 含 pageNum、pageSize、keyword、status、articleId
 * @returns {Promise} 分页结果
 */
export function getCommentList(params) {
  return request.get('/blog/comment/list', { params })
}

/**
 * 下架评论
 * @param {number|string} id 评论 ID
 * @param {string} reason 下架原因
 * @returns {Promise} 操作结果
 */
export function takedownComment(id, reason) {
  return request.put(`/blog/comment/${id}/takedown`, { reason })
}

/**
 * 恢复评论展示
 * @param {number|string} id 评论 ID
 * @returns {Promise} 操作结果
 */
export function restoreComment(id) {
  return request.put(`/blog/comment/${id}/restore`)
}

/**
 * 删除评论（逻辑删除）
 * @param {number|string} id 评论 ID
 * @returns {Promise} 操作结果
 */
export function deleteComment(id) {
  return request.delete(`/blog/comment/${id}`)
}

/**
 * 回复评论
 * @param {number|string} id 评论 ID
 * @param {string} content 回复内容
 * @returns {Promise} 新回复 ID
 */
export function replyComment(id, content) {
  return request.post(`/blog/comment/${id}/reply`, { content })
}

/**
 * 查询评论操作历史
 * @param {number|string} id 评论 ID
 * @returns {Promise} data 为历史列表
 */
export function getCommentHistory(id) {
  return request.get(`/blog/comment/${id}/history`)
}

/**
 * @file 博客会员与实名审核接口
 * @desc 博客前台 user 表会员管理、解锁申请与 user_identity 实名审核接口
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import request from '@/utils/request'

/**
 * 分页查询博客会员
 * @param {object} params 含 pageNum、pageSize、keyword、status
 * @returns {Promise} 分页结果
 */
export function getMemberList(params) {
  return request.get('/blog/member/list', { params })
}

/**
 * 启用或禁用会员
 * @param {number|string} id 会员 ID
 * @param {number} status 1启用 0禁用
 * @returns {Promise} 操作结果
 */
export function updateMemberStatus(id, status) {
  return request.put(`/blog/member/${id}/status`, { status })
}

/**
 * 重置会员密码（后端 BCrypt 加密）
 * @param {number|string} id 会员 ID
 * @param {string} password 新明文密码
 * @returns {Promise} 操作结果
 */
export function resetMemberPassword(id, password) {
  return request.put(`/blog/member/${id}/password`, { password })
}

/**
 * 解封会员账号
 * @param {number|string} id 会员 ID
 * @returns {Promise} 操作结果
 */
export function unlockMember(id) {
  return request.put(`/blog/member/${id}/unlock`)
}

/**
 * 查询账号解锁申请分页列表
 * @param {object} params 含 pageNum、pageSize
 * @returns {Promise} 分页结果
 */
export function getUnlockRequests(params) {
  return request.get('/blog/member/unlock-requests', { params })
}

/**
 * 分页查询实名申请
 * @param {object} params 含 pageNum、pageSize、keyword、status
 * @returns {Promise} 分页结果
 */
export function getIdentityList(params) {
  return request.get('/blog/identity/list', { params })
}

/**
 * 查询实名详情（证件图与 OCR 记录）
 * @param {number|string} id 实名记录 ID
 * @returns {Promise} data 含 identity 与 ocrRecords
 */
export function getIdentityDetail(id) {
  return request.get(`/blog/identity/${id}/detail`)
}

/**
 * 审核实名认证
 * @param {number|string} id 实名记录 ID
 * @param {object} data 含 status、reason
 * @returns {Promise} 操作结果
 */
export function auditIdentity(id, data) {
  return request.put(`/blog/identity/${id}/audit`, data)
}

/**
 * @file 用户中心接口
 * @desc 个人资料、修改密码、找回密码、注销、我的评论、实名认证、会话
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
import request from './request'

/** 更新个人资料 */
export function updateProfile(data) {
  return request.put('/web/profile', data)
}

/** 修改密码，需 RSA 密文 */
export function changePassword(data) {
  return request.put('/web/password', data)
}

/** 找回密码，原密码与新密码需 RSA 密文 */
export function forgotPassword(data) {
  return request.post('/web/forgot-password', data)
}

/** 账号注销 */
export function deleteAccount() {
  return request.post('/web/delete-account')
}

/** 查询我的全部评论 */
export function getMyComments() {
  return request.get('/web/my-comments')
}

/** 删除我的评论 */
export function deleteMyComment(id) {
  return request.delete(`/web/my-comments/${id}`)
}

/** 查询我的实名状态 */
export function getIdentity() {
  return request.get('/web/identity')
}

/** 提交实名认证 */
export function submitIdentity(data) {
  return request.post('/web/identity', data)
}

/** 模拟 OCR 识别 */
export function recognizeOcr(data) {
  return request.post('/web/ocr', data)
}

/** 查询我的会话 */
export function getSessions() {
  return request.get('/web/sessions')
}

/** 下线指定会话 */
export function deleteSession(id) {
  return request.delete(`/web/sessions/${id}`)
}

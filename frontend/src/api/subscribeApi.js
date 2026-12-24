/**
 * @file 邮件订阅接口
 * @desc 访客留邮箱订阅或退订新文通知
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
import request from './request'

/**
 * 订阅新文通知
 * @param {string} email 订阅邮箱
 * @returns {Promise<Object>} {code,message,data}
 * @example subscribeEmail('tom@example.com')
 */
export function subscribeEmail(email) {
  return request.post('/web/subscribe', { email })
}

/**
 * 退订新文通知
 * @param {string} email 退订邮箱
 * @returns {Promise<Object>} {code,message,data}
 * @example unsubscribeEmail('tom@example.com')
 */
export function unsubscribeEmail(email) {
  return request.post('/web/unsubscribe', { email })
}

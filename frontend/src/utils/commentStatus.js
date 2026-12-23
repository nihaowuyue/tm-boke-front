/**
 * @file 评论状态展示配置
 * @desc 统一评论状态文案与标签配色，供前台与后台页面复用
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */

/** 状态文案：0审核中 1已通过 2不通过 3已撤回 4已删除 */
export const COMMENT_STATUS_TEXT = {
  0: '审核中',
  1: '已通过',
  2: '不通过',
  3: '已撤回',
  4: '已删除'
}

/** el-tag 类型映射，按状态区分颜色（自适应明暗主题） */
export const COMMENT_STATUS_TAG = {
  0: 'warning',
  1: 'success',
  2: 'danger',
  3: 'info',
  4: 'info'
}

/**
 * 取状态文案
 * @param {number} status 状态码
 * @returns {string} 文案
 */
export function commentStatusText(status) {
  return COMMENT_STATUS_TEXT[status] || '未知'
}

/**
 * 取状态标签类型
 * @param {number} status 状态码
 * @returns {string} el-tag type
 */
export function commentStatusTag(status) {
  return COMMENT_STATUS_TAG[status] || 'info'
}

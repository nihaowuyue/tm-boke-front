/**
 * @file 日期格式化工具
 * @desc 统一文章列表、评论、归档的时间展示格式
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */

/**
 * 格式化日期为 YYYY-MM-DD HH:mm
 * @param {string|Date} value 日期字符串或 Date 对象
 * @returns {string} 格式化后的日期，空值返回空串
 * @example formatDate('2026-12-10 19:00:00')
 */
export function formatDate(value) {
  if (!value) {
    return ''
  }
  const date = value instanceof Date ? value : new Date(String(value).replace(/-/g, '/'))
  if (Number.isNaN(date.getTime())) {
    return String(value)
  }
  const pad = (num) => String(num).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

/**
 * @file 页面访问上报接口
 * @desc 路由切换时上报访问路径，供后台服务器监控统计流量；静默埋点，失败不弹提示
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
import axios from 'axios'

const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

/**
 * 上报一次页面访问，失败静默不影响导航
 * @param {string} path 页面路径
 * @returns {Promise} axios 请求 Promise
 */
export function reportVisit(path) {
  return axios.post(`${BASE_URL}/web/visit`, { path }, { timeout: 3000 })
}

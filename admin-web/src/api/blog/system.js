/**
 * @file 博客看板、站点设置与日志接口
 * @desc 数据看板汇总、site_config 站点配置读写、博客业务日志查询
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import request from '@/utils/request'

/**
 * 查询博客数据看板汇总
 * @returns {Promise} data 含 summary 与 trend
 */
export function getDashboardSummary() {
  return request.get('/blog/dashboard/summary')
}

/**
 * 查询博客站点配置全部 KV
 * @returns {Promise} data 为配置键值对象
 */
export function getSiteConfigs() {
  return request.get('/blog/config/list')
}

/**
 * 批量保存博客站点配置
 * @param {object} data 配置键值对象
 * @returns {Promise} 保存结果
 */
export function saveSiteConfigs(data) {
  return request.put('/blog/config', data)
}

/**
 * 分页查询博客业务日志
 * @param {object} params 含 type(login/operation/visit/access)、pageNum、pageSize、keyword
 * @returns {Promise} 分页结果
 */
export function getBlogLogs(params) {
  return request.get('/blog/log/list', { params })
}

/**
 * 查询登录地点分布（天地图 Key 与 IP 定位明细）
 * @returns {Promise} data 含 configured、mapKey、items
 * @example getLoginLocations().then((res) => console.log(res.data))
 */
export function getLoginLocations() {
  return request.get('/blog/loginLocation/list')
}

/**
 * 查询博客门户前台导航菜单
 * @returns {Promise} data 为导航项数组
 * @example getNavigation().then((res) => console.log(res.data))
 */
export function getNavigation() {
  return request.get('/blog/config/navigation')
}

/**
 * 保存博客门户前台导航菜单
 * @param {Array} items 导航项数组（title、path、visible）
 * @returns {Promise} 保存结果
 * @example saveNavigation([{ title: '首页', path: '/', visible: true }])
 */
export function saveNavigation(items) {
  return request.put('/blog/config/navigation', items)
}

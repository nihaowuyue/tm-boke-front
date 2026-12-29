/**
 * @file 站点配置状态
 * @desc 缓存站点名称、Logo、签名等配置
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { reactive } from 'vue'

export const appStore = reactive({
  siteConfig: {},

  setSiteConfig(config) {
    this.siteConfig = config || {}
  },

  /**
   * 判断站点功能开关是否开启，未配置时默认开启
   * @param {string} key 配置键
   * @returns {boolean} 是否开启
   */
  isFeatureOn(key) {
    const value = this.siteConfig[key]
    if (value === undefined || value === null || value === '') return true
    return !(value === false || value === 'false' || value === 0 || value === '0')
  },

  /**
   * 判断维护模式是否开启
   * @returns {boolean} 是否处于维护模式
   */
  isMaintenanceOn() {
    const value = this.siteConfig.maintenance
    return value === true || value === 'true' || value === 1 || value === '1'
  }
})

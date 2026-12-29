/**
 * @file 全局应用状态
 * @desc 暗黑模式、站点配置、全局加载状态，仅持久化非敏感数据
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { ref } from 'vue'
import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', () => {
  const darkMode = ref(false)
  const siteConfig = ref({ name: '个人博客', icp: '', rss: '', privacy: '' })
  const globalLoading = ref(false)

  /**
   * 切换暗黑模式
   * @returns {void}
   * @example appStore.toggleDarkMode()
   */
  function toggleDarkMode() {
    darkMode.value = !darkMode.value
  }

  /**
   * 合并站点配置
   * @param {Object} config 后端下发的站点配置
   * @returns {void}
   * @example appStore.setSiteConfig({ name: '我的博客' })
   */
  function setSiteConfig(config) {
    siteConfig.value = { ...siteConfig.value, ...config }
  }

  /**
   * 设置全局加载状态
   * @param {boolean} loading 是否加载中
   * @returns {void}
   * @example appStore.setGlobalLoading(true)
   */
  function setGlobalLoading(loading) {
    globalLoading.value = loading
  }

  /**
   * 判断站点功能开关是否开启，未配置时默认开启
   * @param {string} key 配置键，如 commentEnabled / registerEnabled / ocrEnabled
   * @returns {boolean} 是否开启
   * @example appStore.isFeatureOn('commentEnabled')
   */
  function isFeatureOn(key) {
    const value = siteConfig.value[key]
    if (value === undefined || value === null || value === '') return true
    return !(value === false || value === 'false' || value === 0 || value === '0')
  }

  /**
   * 判断维护模式是否开启，仅明确配置为 true / 1 时生效
   * @returns {boolean} 是否处于维护模式
   * @example appStore.isMaintenanceOn()
   */
  function isMaintenanceOn() {
    const value = siteConfig.value.maintenance
    return value === true || value === 'true' || value === 1 || value === '1'
  }

  return { darkMode, siteConfig, globalLoading, toggleDarkMode, setSiteConfig, setGlobalLoading, isFeatureOn, isMaintenanceOn }
}, { persist: { pick: ['darkMode', 'siteConfig'] } })

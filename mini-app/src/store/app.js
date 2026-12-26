/**
 * @file 站点配置状态
 * @desc 缓存站点名称、Logo、签名与导航配置
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const siteConfig = ref({})

  /**
   * 更新站点配置
   * @param {Object} config 后端配置键值表
   * @returns {void}
   */
  function setSiteConfig(config) {
    siteConfig.value = config || {}
  }

  return { siteConfig, setSiteConfig }
})

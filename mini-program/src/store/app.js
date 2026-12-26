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
  }
})

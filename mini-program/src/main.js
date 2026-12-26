/**
 * @file 小程序入口
 * @desc 注册 uni-app Vue3 应用与 uview-plus 组件库
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { createSSRApp } from 'vue'
import uviewPlus from 'uview-plus'
import App from './App.vue'

export function createApp() {
  const app = createSSRApp(App)
  app.use(uviewPlus)
  return { app }
}

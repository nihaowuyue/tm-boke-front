/**
 * @file Vite 构建配置
 * @desc uni-app Vue3 微信小程序构建入口
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

export default defineConfig({
  plugins: [uni()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  }
})

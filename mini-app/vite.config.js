/**
 * @file Vite 构建配置
 * @desc 移动端小程序式前端分包配置：按依赖边界拆 vendor，按路由懒加载拆业务 chunk
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

/**
 * 按依赖边界拆分 vendor chunk，控制首屏体积
 * @param {string} id 模块绝对路径
 * @returns {string|undefined} 目标 chunk 名
 */
function splitVendor(id) {
  if (!id.includes('node_modules')) return undefined
  if (id.includes('element-plus') || id.includes('@element-plus')) return 'vendor-element'
  if (id.includes('highlight.js')) return 'vendor-highlight'
  if (id.includes('marked') || id.includes('dompurify')) return 'vendor-markdown'
  if (id.includes('jsencrypt') || id.includes('crypto-js')) return 'vendor-crypto'
  if (id.includes('lunar-javascript')) return 'vendor-almanac'
  if (id.includes('@vue') || id.includes('vue-router') || id.includes('pinia')) return 'vendor-vue'
  return 'vendor-misc'
}

export default defineConfig({
  base: '/miniapp/',
  plugins: [vue()],
  build: {
    outDir: 'dist',
    sourcemap: false,
    chunkSizeWarningLimit: 600,
    cssCodeSplit: true,
    rollupOptions: {
      output: {
        manualChunks: splitVendor
      }
    }
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5175,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})

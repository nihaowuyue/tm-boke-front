/**
 * @file Vite 构建配置
 * @desc 配置 Vue 插件、@ 路径别名、开发代理、依赖分包与构建压缩
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

/**
 * 按依赖边界拆分 chunk，避免入口包过大、提升浏览器缓存命中率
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
  plugins: [vue()],
  build: {
    outDir: 'tm-boke-front',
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
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})

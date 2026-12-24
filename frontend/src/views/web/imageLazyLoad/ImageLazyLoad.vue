<template>
  <div class="feature-page">
    <h1 class="page-title">图片懒加载</h1>
    <p class="page-desc">首屏外图片使用 loading="lazy" 延迟加载，封面图优先加载，减少首屏请求。</p>
    <div class="lazy-grid">
      <div v-for="item in images" :key="item.id" class="glass-card lazy-card">
        <img :src="item.url" :alt="item.label" :loading="item.id <= 2 ? 'eager' : 'lazy'" />
        <span>{{ item.label }}（{{ item.id <= 2 ? '首屏优先' : '懒加载' }}）</span>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file ImageLazyLoad 图片懒加载
 * @desc 演示首屏优先加载与首屏外懒加载
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */

/** 演示图片列表 */
const images = Array.from({ length: 12 }, (_, index) => ({
  id: index + 1,
  url: `https://picsum.photos/id/${(index + 10) * 3}/600/400`,
  label: `图片 ${index + 1}`
}))
</script>

<style lang="scss" scoped>
.feature-page { max-width: 960px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.lazy-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 14px; }
.lazy-card { padding: 10px; display: flex; flex-direction: column; gap: 8px; font-size: 12px; color: var(--blog-text-secondary); }
.lazy-card img { width: 100%; height: 140px; object-fit: cover; border-radius: 8px; display: block; }
</style>
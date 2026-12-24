<template>
  <div class="feature-page">
    <h1 class="page-title">回到顶部 + 阅读进度</h1>
    <p class="page-desc">滚动页面查看顶部的实时阅读进度条，点击悬浮按钮回到顶部。</p>
    <div class="glass-card demo-box">
      <p>当前滚动进度：<strong>{{ progress }}%</strong></p>
      <el-progress :percentage="progress" :show-text="false" />
      <div class="demo-spacer" />
      <p>继续向下滚动，观察进度变化与右下角悬浮按钮。</p>
      <el-button class="demo-top" @click="backToTop">回到顶部</el-button>
    </div>
    <div class="demo-long" />
  </div>
</template>

<script setup>
/**
 * @file BackToTop 回到顶部 + 阅读进度
 * @desc 监听页面滚动计算阅读进度，提供回到顶部交互
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, onUnmounted, ref } from 'vue'

const progress = ref(0)

/** 计算当前页面滚动进度 */
function updateProgress() {
  const max = document.documentElement.scrollHeight - window.innerHeight
  progress.value = max <= 0 ? 100 : Math.min(100, Math.round((window.scrollY / max) * 100))
}

/** 平滑回到顶部 */
function backToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => {
  window.addEventListener('scroll', updateProgress, { passive: true })
  updateProgress()
})

onUnmounted(() => {
  window.removeEventListener('scroll', updateProgress)
})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.demo-box { padding: 24px; }
.demo-spacer { height: 40px; }
.demo-top { margin-top: 16px; }
.demo-long { height: 600px; }
</style>
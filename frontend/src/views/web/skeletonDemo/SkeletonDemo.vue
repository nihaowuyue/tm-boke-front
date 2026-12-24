<template>
  <div class="feature-page">
    <h1 class="page-title">骨架屏</h1>
    <p class="page-desc">加载中显示骨架占位，减少布局抖动；点击下方按钮切换加载状态预览。</p>
    <div class="switch-bar">
      <el-button type="primary" @click="reload">重新加载预览</el-button>
    </div>
    <BaseSkeleton v-if="loading" :rows="5" />
    <div v-else class="glass-card loaded-box">
      <h3>数据加载完成</h3>
      <p>骨架屏在真实数据返回前占位，保持页面结构稳定。</p>
    </div>
  </div>
</template>

<script setup>
/**
 * @file SkeletonDemo 骨架屏
 * @desc 演示骨架屏加载占位与状态切换
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import BaseSkeleton from '@/components/BaseSkeleton.vue'

const loading = ref(false)
let timer = null

/** 模拟异步加载 */
function reload() {
  loading.value = true
  if (timer) clearTimeout(timer)
  timer = setTimeout(() => { loading.value = false }, 1500)
}

onMounted(reload)
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.switch-bar { margin-bottom: 16px; }
.loaded-box { padding: 24px; }
.loaded-box h3 { margin: 0 0 8px; }
.loaded-box p { margin: 0; color: var(--blog-text-secondary); }
</style>
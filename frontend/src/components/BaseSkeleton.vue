<template>
  <div class="base-skeleton">
    <div v-for="item in rows" :key="item" class="skeleton-row" />
  </div>
</template>

<script setup>
/**
 * @file 通用骨架屏
 * @desc 列表与详情加载占位，减少布局抖动
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
defineProps({
  rows: { type: Number, default: 4 }
})
</script>

<style lang="scss" scoped>
.skeleton-row {
  height: 18px;
  margin-bottom: 14px;
  border-radius: 4px;
  background: var(--blog-surface);
  animation: skeleton-pulse 1.4s ease-in-out infinite;
}

@keyframes skeleton-pulse {
  50% { opacity: 0.45; }
}
</style>

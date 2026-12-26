<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h1 class="page-title">全网热搜</h1>
        <p class="page-subtitle">百度 · 搜狐 · 头条 · 新浪 前 20 排行</p>
      </div>
      <button type="button" class="ma-btn-ghost" @click="fetchData">刷新</button>
    </header>
    <HotTrending :limit="20" />
    <p class="hot-note">公开榜单每 3 小时自动更新一次 · 点击条目可跳转原站查看</p>
  </div>
</template>

<script setup>
/**
 * @file 全网热搜完整榜
 * @desc 展示四平台前 20 完整排行
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import HotTrending from '@/components/HotTrending.vue'
import { getHotSearch } from '@/api'

/**
 * 刷新并校验热搜缓存
 * @returns {void}
 */
function fetchData() {
  getHotSearch().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '热搜加载失败')
    }
  }).catch(() => {})
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.hot-note {
  margin-top: 14px;
  text-align: center;
  font-size: 10px;
  color: var(--ma-text-muted);
}
</style>

<template>
  <div class="feature-page">
    <h1 class="page-title">说说动态</h1>
    <p class="page-desc">以时间线形式展示短内容动态，内容来自后台「展示型内容」的说说类型。</p>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="暂无说说动态" />
    <div v-else class="moment-list">
      <div v-for="item in list" :key="item.id" class="glass-card moment-item">
        <div class="moment-title">{{ item.title }}</div>
        <p>{{ item.content }}</p>
        <img v-if="item.imageUrl" :src="item.imageUrl" alt="" loading="lazy" />
        <span class="moment-time">{{ formatDate(item.createTime) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Moments 说说动态
 * @desc 展示说说类型内容时间线
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getContent } from '@/api/portalApi'
import { formatDate } from '@/utils/format'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const list = ref([])
const loading = ref(false)

onMounted(() => {
  loading.value = true
  getContent('moment').then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '加载说说失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('加载说说失败')
  }).finally(() => {
    loading.value = false
  })
})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 820px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.moment-item { padding: 20px; margin-bottom: 14px; }
.moment-title { font-weight: 600; margin-bottom: 8px; }
.moment-item p { margin: 0 0 10px; white-space: pre-wrap; }
.moment-item img { max-width: 100%; border-radius: 10px; margin-bottom: 10px; }
.moment-time { font-size: 12px; color: var(--blog-text-muted); }
</style>
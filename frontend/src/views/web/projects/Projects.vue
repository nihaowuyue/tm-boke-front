<template>
  <div class="feature-page">
    <h1 class="page-title">项目展示</h1>
    <p class="page-desc">展示个人项目卡片、截图与源码/演示链接。</p>
    <BaseSkeleton v-if="loading" :rows="3" />
    <BaseEmptyState v-else-if="list.length === 0" description="暂无项目" />
    <div v-else class="project-grid">
      <div v-for="item in list" :key="item.id" class="glass-card project-card">
        <img v-if="item.imageUrl" :src="item.imageUrl" alt="" loading="lazy" />
        <div class="project-body">
          <h3>{{ item.title }}</h3>
          <p>{{ item.content }}</p>
          <div class="project-links">
            <a v-if="item.linkUrl" :href="item.linkUrl" target="_blank" rel="noopener">演示 / 源码 →</a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Projects 项目展示
 * @desc 展示项目卡片与链接
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getContent } from '@/api/portalApi'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const list = ref([])
const loading = ref(false)

onMounted(() => {
  loading.value = true
  getContent('project').then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '加载项目失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('加载项目失败')
  }).finally(() => {
    loading.value = false
  })
})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 960px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.project-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.project-card { overflow: hidden; }
.project-card img { width: 100%; height: 150px; object-fit: cover; display: block; }
.project-body { padding: 16px; }
.project-body h3 { margin: 0 0 8px; font-size: 17px; }
.project-body p { margin: 0 0 12px; font-size: 13px; color: var(--blog-text-secondary); }
.project-links a { color: var(--blog-primary); font-size: 13px; }
</style>
<template>
  <div class="feature-page">
    <h1 class="page-title">专栏合集</h1>
    <p class="page-desc">按专题组织的文章合集，点击进入专栏详情或关联链接。</p>
    <BaseSkeleton v-if="loading" :rows="3" />
    <BaseEmptyState v-else-if="list.length === 0" description="暂无专栏" />
    <div v-else class="collection-grid">
      <div v-for="item in list" :key="item.id" class="glass-card collection-card">
        <img v-if="item.imageUrl" :src="item.imageUrl" alt="" loading="lazy" />
        <div class="collection-body">
          <h3>{{ item.title }}</h3>
          <p>{{ item.content }}</p>
          <a v-if="item.linkUrl" :href="item.linkUrl" target="_blank" rel="noopener">进入专栏 →</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Collections 专栏合集
 * @desc 展示专栏合集卡片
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
  getContent('collection').then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '加载专栏失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('加载专栏失败')
  }).finally(() => {
    loading.value = false
  })
})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 960px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.collection-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.collection-card { overflow: hidden; }
.collection-card img { width: 100%; height: 140px; object-fit: cover; display: block; }
.collection-body { padding: 16px; }
.collection-body h3 { margin: 0 0 8px; font-size: 17px; }
.collection-body p { margin: 0 0 12px; font-size: 13px; color: var(--blog-text-secondary); }
.collection-body a { color: var(--blog-primary); font-size: 13px; }
</style>
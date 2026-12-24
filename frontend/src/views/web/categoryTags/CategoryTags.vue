<template>
  <div class="category-tag-page">
    <h2>分类</h2>
    <div class="category-list">
      <router-link v-for="item in categories" :key="item.id" :to="`/articles?categoryId=${item.id}`" class="category-card">
        <strong>{{ item.name }}</strong>
        <p>{{ item.description }}</p>
      </router-link>
    </div>

    <h2>标签</h2>
    <div class="tag-cloud">
      <router-link v-for="item in tags" :key="item.id" :to="`/articles?tagId=${item.id}`" :style="{ fontSize: tagSize(item.articleCount) }">
        {{ item.name }}
      </router-link>
    </div>
    <BaseEmptyState v-if="categories.length === 0 && tags.length === 0" description="暂无分类和标签" />
  </div>
</template>

<script setup>
/**
 * @file F-12 分类、标签页
 * @desc 分类描述与文章数量，标签云按热度调整字号
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getCategories, getTags } from '@/api/metaApi'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 标签云最小字号 */
const MIN_FONT_SIZE = 14
/** 标签云字号上限 */
const MAX_FONT_SIZE = 28

const categories = ref([])
const tags = ref([])

onMounted(() => {
  getCategories().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取分类失败')
      return
    }
    categories.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取分类失败')
  })

  getTags().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取标签失败')
      return
    }
    tags.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取标签失败')
  })
})

/**
 * 按文章数计算标签字号
 * @param {number} count 标签文章数
 * @returns {string} CSS 字号
 */
function tagSize(count) {
  const size = MIN_FONT_SIZE + Math.min(Number(count) || 0, 10)
  return `${Math.min(size, MAX_FONT_SIZE)}px`
}
</script>

<style scoped>
.category-tag-page {
  max-width: 900px;
  margin: 0 auto;
}

.category-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 32px;
}

.category-card {
  width: 220px;
  padding: 16px;
  border: 1px solid var(--blog-border);
  border-radius: 8px;
}

.category-card p {
  color: var(--blog-text-secondary);
  font-size: 13px;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: baseline;
  color: var(--blog-primary);
}
</style>

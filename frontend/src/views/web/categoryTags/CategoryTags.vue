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
      <router-link v-for="item in tags" :key="item.id" :to="`/articles?tagId=${item.id}`" :class="`tag-size--${tagSize(item.articleCount)}`">
        {{ item.name }}
      </router-link>
    </div>
    <BaseEmptyState v-if="categories.length === 0 && tags.length === 0" description="暂无分类和标签" />
  </div>
</template>

<script setup>
/**
 * @file CategoryTags 分类、标签页
 * @desc 分类描述与文章数量，标签云按热度调整字号
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getCategories, getTags } from '@/api/metaApi'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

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
 * 按文章数计算标签字号档位（映射为 tag-size--1 ~ tag-size--11）
 * @param {number} count 标签文章数
 * @returns {number} 字号档位 1~11，对应 14~24px
 */
function tagSize(count) {
  return Math.min(Math.round(Number(count) || 0), 10) + 1
}
</script>

<style lang="scss" scoped>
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

  /* 标签字号 11 档，对应文章数 0~10+，与原 14 + min(count,10) 等价 */
  & .tag-size--1 { font-size: 14px; }
  & .tag-size--2 { font-size: 15px; }
  & .tag-size--3 { font-size: 16px; }
  & .tag-size--4 { font-size: 17px; }
  & .tag-size--5 { font-size: 18px; }
  & .tag-size--6 { font-size: 19px; }
  & .tag-size--7 { font-size: 20px; }
  & .tag-size--8 { font-size: 21px; }
  & .tag-size--9 { font-size: 22px; }
  & .tag-size--10 { font-size: 23px; }
  & .tag-size--11 { font-size: 24px; }
}
</style>
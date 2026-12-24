<template>
  <div class="feature-page">
    <h1 class="page-title">相关推荐</h1>
    <p class="page-desc">选取一篇文章，展示与它同分类或同标签的相关文章推荐。</p>
    <div class="picker">
      <el-select v-model="selectedId" placeholder="选择文章" filterable @change="fetchRelated">
        <el-option v-for="item in articles" :key="item.id" :label="item.title" :value="item.id" />
      </el-select>
    </div>
    <BaseSkeleton v-if="loading" :rows="3" />
    <BaseEmptyState v-else-if="related.length === 0" description="暂无相关推荐" />
    <div v-else class="related-list">
      <router-link v-for="item in related" :key="item.id" class="glass-card related-item" :to="`/article/${item.id}`">
        <img v-if="item.cover" :src="item.cover" alt="" loading="lazy" />
        <div>
          <strong>{{ item.title }}</strong>
          <p>{{ item.summary }}</p>
          <span class="related-meta">{{ item.categoryName || '未分类' }} · {{ formatDate(item.publishedAt || item.createTime) }}</span>
        </div>
      </router-link>
    </div>
  </div>
</template>

<script setup>
/**
 * @file RelatedArticles 相关推荐
 * @desc 按文章查询同分类相关推荐
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList, getRelatedArticles } from '@/api/articleApi'
import { formatDate } from '@/utils/format'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const articles = ref([])
const selectedId = ref(null)
const related = ref([])
const loading = ref(false)

onMounted(() => {
  getArticleList({ page: 1, pageSize: 50 }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '加载文章失败')
      return
    }
    articles.value = res.data?.list || []
    if (articles.value.length) {
      selectedId.value = articles.value[0].id
      fetchRelated()
    }
  }).catch(() => {
    ElMessage.error('加载文章失败')
  })
})

/** 查询相关推荐 */
function fetchRelated() {
  if (!selectedId.value) return
  loading.value = true
  return getRelatedArticles(selectedId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '加载推荐失败')
      return
    }
    related.value = res.data || []
  }).catch(() => {
    ElMessage.error('加载推荐失败')
  }).finally(() => {
    loading.value = false
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.picker { margin-bottom: 20px; max-width: 360px; }
.related-list { display: flex; flex-direction: column; gap: 14px; }
.related-item { display: flex; gap: 16px; padding: 14px; }
.related-item img { width: 120px; height: 80px; object-fit: cover; border-radius: 10px; }
.related-item strong { font-size: 16px; }
.related-item p { margin: 6px 0; font-size: 13px; color: var(--blog-text-secondary); }
.related-meta { font-size: 12px; color: var(--blog-text-muted); }
</style>
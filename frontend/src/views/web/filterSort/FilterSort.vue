<template>
  <div class="feature-page">
    <h1 class="page-title">筛选排序</h1>
    <p class="page-desc">按分类、标签、关键词筛选并按最新/热门/推荐排序，条件同步到 URL 便于分享。</p>
    <BaseSearch>
      <el-select v-model="query.categoryId" placeholder="全部分类" clearable @change="handleSearch">
        <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.tagId" placeholder="全部标签" clearable @change="handleSearch">
        <el-option v-for="item in tags" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="query.sort" @change="handleSearch">
        <el-option label="最新" value="latest" />
        <el-option label="热门" value="hot" />
        <el-option label="推荐" value="recommend" />
      </el-select>
      <el-input v-model="keywordInput" placeholder="关键词" clearable @keyup.enter="handleSearch" />
      <template #actions>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </template>
    </BaseSearch>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="没有符合条件的文章" />
    <div v-else class="result-list">
      <router-link v-for="item in list" :key="item.id" class="glass-card result-item" :to="`/article/${item.id}`">
        <strong>{{ item.title }}</strong>
        <span class="result-meta">{{ item.categoryName || '未分类' }} · 阅读 {{ item.viewCount || 0 }} · {{ formatDate(item.publishedAt || item.createTime) }}</span>
      </router-link>
    </div>
    <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />
  </div>
</template>

<script setup>
/**
 * @file FilterSort 筛选排序
 * @desc 多条件筛选与排序，查询参数写入 URL 便于分享
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'
import { getCategories, getTags } from '@/api/metaApi'
import { formatDate } from '@/utils/format'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import BasePagination from '@/components/BasePagination.vue'

const route = useRoute()
const router = useRouter()
const query = reactive({ page: 1, pageSize: 10, categoryId: null, tagId: null, keyword: null, sort: 'latest' })
const keywordInput = ref('')
const list = ref([])
const total = ref(0)
const categories = ref([])
const tags = ref([])
const loading = ref(false)

onMounted(() => {
  query.categoryId = route.query.categoryId || null
  query.tagId = route.query.tagId || null
  query.keyword = route.query.keyword || null
  query.sort = route.query.sort || 'latest'
  keywordInput.value = query.keyword || ''
  fetchList()
  getCategories().then((res) => { if (res?.code == 1) categories.value = res.data || [] }).catch(() => {})
  getTags().then((res) => { if (res?.code == 1) tags.value = res.data || [] }).catch(() => {})
})

/** 拉取筛选结果 */
function fetchList() {
  loading.value = true
  return getArticleList({ ...query, keyword: query.keyword || null }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取文章失败')
      return
    }
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  }).catch(() => {
    ElMessage.error('获取文章失败')
  }).finally(() => {
    loading.value = false
  })
}

/** 应用筛选并同步 URL */
function handleSearch() {
  query.page = 1
  query.keyword = keywordInput.value.trim() || null
  const params = { ...query }
  Object.keys(params).forEach((k) => { if (params[k] === null || params[k] === '') delete params[k] })
  router.replace({ path: '/feature/filter-sort', query: params })
  fetchList()
}

/** 重置筛选 */
function handleReset() {
  keywordInput.value = ''
  query.categoryId = null
  query.tagId = null
  query.keyword = null
  query.sort = 'latest'
  handleSearch()
}

/**
 * 分页变化
 * @param {number} page 页码
 * @param {number} pageSize 每页条数
 * @returns {void}
 */
function handlePageChange(page, pageSize) {
  query.page = page
  query.pageSize = pageSize || 10
  fetchList()
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 960px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.result-list { display: flex; flex-direction: column; gap: 12px; }
.result-item { padding: 16px 20px; display: flex; flex-direction: column; gap: 6px; }
.result-item strong { font-size: 16px; color: var(--blog-text); }
.result-meta { font-size: 12px; color: var(--blog-text-muted); }
</style>
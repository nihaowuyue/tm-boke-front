<template>
  <div class="search-page">
    <BaseSearch>
      <el-input v-model="keywordInput" placeholder="搜索标题、摘要、正文、标签" clearable @keyup.enter="handleSearch" />
      <template #actions>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleClearHistory">清空历史</el-button>
      </template>
    </BaseSearch>

    <div v-if="history.length" class="search-history">
      <span>搜索历史：</span>
      <el-button v-for="item in history" :key="item" text type="primary" @click="handleHistoryClick(item)">{{ item }}</el-button>
    </div>

    <BaseSkeleton v-if="loading" :rows="4" />
    <template v-else>
      <BaseEmptyState v-if="list.length === 0 && searched" description="没有找到相关文章" />
      <div v-for="item in list" :key="item.id" class="search-result">
        <router-link :to="`/article/${item.id}`" class="result-title">
          <BaseSearchHighlight :text="item.title" :keyword="keyword" />
        </router-link>
        <p>
          <BaseSearchHighlight :text="item.summary" :keyword="keyword" />
        </p>
      </div>
      <BasePagination :page="page" :page-size="pageSize" :total="total" @change="handlePageChange" />
    </template>
  </div>
</template>

<script setup>
/**
 * @file SearchPage 搜索页
 * @desc 关键词搜索、结果高亮、搜索历史本地保存
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { searchArticles } from '@/api/articleApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import BaseSearchHighlight from '@/components/BaseSearchHighlight.vue'
import BasePagination from '@/components/BasePagination.vue'

/** 搜索历史 localStorage 键 */
const HISTORY_KEY = 'blog_search_history'
/** 搜索历史最多保留条数 */
const MAX_HISTORY = 10
/** 默认每页条数 */
const DEFAULT_PAGE_SIZE = 10

const route = useRoute()
const router = useRouter()

const keywordInput = ref('')
const keyword = ref('')
const page = ref(1)
const pageSize = ref(DEFAULT_PAGE_SIZE)
const total = ref(0)
const list = ref([])
const history = ref([])
const loading = ref(false)
const searched = ref(false)

onMounted(() => {
  keyword.value = route.query.keyword || ''
  keywordInput.value = keyword.value
  history.value = loadHistory()
  if (keyword.value) {
    fetchList()
  }
})

/**
 * 读取搜索历史
 * @returns {string[]} 历史关键词
 */
function loadHistory() {
  try {
    const value = JSON.parse(localStorage.getItem(HISTORY_KEY) || '[]')
    return Array.isArray(value) ? value : []
  } catch (error) {
    return []
  }
}

/**
 * 保存搜索历史
 * @param {string} value 关键词
 * @returns {void}
 */
function saveHistory(value) {
  const next = loadHistory().filter((item) => item !== value)
  next.unshift(value)
  history.value = next.slice(0, MAX_HISTORY)
  localStorage.setItem(HISTORY_KEY, JSON.stringify(history.value))
}

/**
 * 执行搜索
 * @returns {void}
 */
function handleSearch() {
  const value = keywordInput.value.trim()
  if (!value) {
    ElMessage.warning('请输入关键词')
    return
  }
  keyword.value = value
  page.value = 1
  saveHistory(value)
  router.replace({ path: '/search', query: { keyword: value } })
  fetchList()
}

/**
 * 拉取搜索结果
 * @returns {void}
 */
function fetchList() {
  loading.value = true
  searched.value = true
  return searchArticles({ keyword: keyword.value, page: page.value, pageSize: pageSize.value }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '搜索失败')
      return
    }
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  }).catch(() => {
    ElMessage.error('搜索失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 点击历史记录
 * @param {string} value 历史关键词
 * @returns {void}
 */
function handleHistoryClick(value) {
  keywordInput.value = value
  handleSearch()
}

/**
 * 清空搜索历史
 * @returns {void}
 */
function handleClearHistory() {
  localStorage.removeItem(HISTORY_KEY)
  history.value = []
}

/**
 * 分页变化
 * @param {number} nextPage 新页码
 * @param {number} nextPageSize 新每页条数
 * @returns {void}
 */
function handlePageChange(nextPage, nextPageSize) {
  page.value = nextPage
  pageSize.value = nextPageSize || DEFAULT_PAGE_SIZE
  fetchList()
}
</script>

<style lang="scss" scoped>
.search-page {
  max-width: 900px;
  margin: 0 auto;
}

.search-history {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  color: var(--blog-text-secondary);
  font-size: 13px;
}

.search-result {
  padding: 12px 0;
  border-bottom: 1px solid var(--blog-border);
}

.result-title {
  font-size: 17px;
  font-weight: 600;
}

.search-result p {
  color: var(--blog-text-secondary);
  font-size: 13px;
}
</style>
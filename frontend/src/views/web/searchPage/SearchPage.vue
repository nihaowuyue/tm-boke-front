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

    <div v-if="instantResults.length" class="instant-box glass-card">
      <div class="instant-head">
        <span>即时匹配 <em>BM25 相关度排序</em></span>
        <span v-if="tolerant" class="instant-tip">已启用模糊容错</span>
      </div>
      <router-link v-for="item in instantResults" :key="item.doc.id" :to="`/article/${item.doc.id}`" class="instant-item">
        <BaseSearchHighlight :text="item.doc.title" :keyword="keywordInput" />
        <span class="instant-score">{{ item.score.toFixed(2) }}</span>
      </router-link>
    </div>

    <BaseSkeleton v-if="loading" :rows="4" />
    <template v-else>
      <BaseEmptyState v-if="list.length === 0 && searched && !instantResults.length" description="没有找到相关文章" />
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
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getArticleList, searchArticles } from '@/api/articleApi'
import { createSearchEngine, tokenize } from '@/utils/bm25Search'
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
/** 本地 BM25 搜索引擎与即时结果 */
let engine = null
const instantResults = ref([])
const tolerant = ref(false)
let debounceTimer = null

onMounted(() => {
  keyword.value = route.query.keyword || ''
  keywordInput.value = keyword.value
  history.value = loadHistory()
  if (keyword.value) {
    fetchList()
  }
  loadIndex()
  watch(keywordInput, (value) => {
    clearTimeout(debounceTimer)
    debounceTimer = setTimeout(() => runInstant(value.trim()), 120)
  })
})

onBeforeUnmount(() => clearTimeout(debounceTimer))

/** 拉取已发布文章构建本地倒排索引，供输入时即时排序 */
function loadIndex() {
  return getArticleList({ page: 1, pageSize: 200 }).then((res) => {
    if (res?.code != 1) return
    const rows = res.data?.list || []
    engine = createSearchEngine(rows)
    if (keywordInput.value.trim()) runInstant(keywordInput.value.trim())
  }).catch(() => {})
}

/**
 * 执行本地 BM25 即时检索，仅在精确词项全部命中不足时提示容错
 * @param {string} value 输入关键词
 * @returns {void}
 */
function runInstant(value) {
  if (!engine || !value) {
    instantResults.value = []
    tolerant.value = false
    return
  }
  const hits = engine.search(value, 5)
  const tokens = tokenize(value)
  const exact = tokens.length > 0 && hits.some((hit) => tokens.some((t) => hit.matched.includes(t)))
  tolerant.value = hits.length > 0 && !exact
  instantResults.value = hits
}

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

.instant-box {
  padding: 14px 18px;
  margin-bottom: 18px;
}

.instant-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 8px;
}

.instant-head em {
  font-style: normal;
  font-weight: 400;
  font-size: 11px;
  color: var(--blog-text-muted);
  margin-left: 6px;
}

.instant-tip {
  font-size: 11px;
  color: var(--blog-accent);
}

.instant-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 0;
  border-top: 1px dashed var(--blog-border);
  color: var(--blog-text);
}

.instant-score {
  font-size: 11px;
  color: var(--blog-text-muted);
  font-variant-numeric: tabular-nums;
}
</style>
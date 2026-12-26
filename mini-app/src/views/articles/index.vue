<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h1 class="page-title">文章</h1>
        <p class="page-subtitle">共 {{ total }} 篇 · 随时可读</p>
      </div>
      <button type="button" class="ma-btn-ghost" @click="router.push('/discover/hot-search')">🔥 热搜</button>
    </header>

    <div class="search-bar glass-card">
      <span class="search-icon">⌕</span>
      <input v-model="keyword" type="search" placeholder="搜索文章标题或内容" @keyup.enter="reload" />
      <button type="button" class="search-btn" @click="reload">搜索</button>
    </div>

    <div class="filter-row">
      <button type="button" class="filter-pill" :class="{ 'filter-pill--active': !categoryId }" @click="chooseCategory(null)">全部</button>
      <button v-for="cat in categories" :key="cat.id" type="button" class="filter-pill"
        :class="{ 'filter-pill--active': categoryId === cat.id }" @click="chooseCategory(cat.id)">
        {{ cat.name }}
      </button>
    </div>

    <div class="sort-row">
      <button v-for="s in sorts" :key="s.value" type="button" class="sort-btn"
        :class="{ 'sort-btn--active': sort === s.value }" @click="chooseSort(s.value)">
        {{ s.label }}
      </button>
    </div>

    <ArticleCard v-for="item in list" :key="item.id" :item="item" :liked="!!likedMap[item.id]" @toggle="toggleLike" />

    <div v-if="loading" class="ma-empty">加载中...</div>
    <div v-else-if="!list.length" class="glass-card ma-empty">
      <span class="ma-empty-icon">🔍</span>
      没有找到相关文章
    </div>
    <div v-else-if="finished" class="ma-empty">— 已经到底啦 —</div>
    <button v-else type="button" class="ma-btn-ghost load-more" @click="fetchList">加载更多</button>
  </div>
</template>

<script setup>
/**
 * @file 文章列表页
 * @desc 搜索、分类筛选、排序、触底加载更多与点赞同步
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import ArticleCard from '@/components/ArticleCard.vue'
import { getArticleList, getCategories, getLiked, likeArticle, unlikeArticle } from '@/api'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const list = ref([])
const categories = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const keyword = ref('')
const categoryId = ref(null)
const sort = ref(route.query.sort || 'latest')
const likedMap = reactive({})
const sorts = [
  { value: 'latest', label: '最新' },
  { value: 'hot', label: '最热' },
  { value: 'recommend', label: '精选' }
]

/**
 * 加载文章列表
 * @returns {void}
 */
function fetchList() {
  if (loading.value || finished.value) return
  loading.value = true
  const params = { page: page.value, pageSize: 10, sort: sort.value }
  if (categoryId.value) params.categoryId = categoryId.value
  if (keyword.value.trim()) params.keyword = keyword.value.trim()
  getArticleList(params).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '文章加载失败')
      return
    }
    const rows = res.data?.list || []
    list.value = page.value === 1 ? rows : list.value.concat(rows)
    total.value = res.data?.total || 0
    finished.value = list.value.length >= total.value
    page.value += 1
    syncLikedState()
  }).catch(() => {}).finally(() => {
    loading.value = false
  })
}

/**
 * 重置并重新查询
 * @returns {void}
 */
function reload() {
  page.value = 1
  finished.value = false
  list.value = []
  fetchList()
}

/**
 * 选择分类
 * @param {number|null} id 分类 ID
 * @returns {void}
 */
function chooseCategory(id) {
  categoryId.value = id
  reload()
}

/**
 * 切换排序
 * @param {string} value 排序值
 * @returns {void}
 */
function chooseSort(value) {
  sort.value = value
  reload()
}

/**
 * 同步点赞状态
 * @returns {void}
 */
function syncLikedState() {
  if (!userStore.isLogin) return
  list.value.forEach((item) => {
    if (item.id in likedMap) return
    getLiked(item.id).then((res) => {
      if (res?.code == 1) likedMap[item.id] = !!res.data
    }).catch(() => {})
  })
}

/**
 * 点赞或取消点赞
 * @param {Object} item 文章对象
 * @returns {void}
 */
function toggleLike(item) {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录后再点赞')
    router.push({ path: '/auth/login', query: { redirect: '/articles' } })
    return
  }
  const nextLiked = !likedMap[item.id]
  const call = nextLiked ? likeArticle(item.id) : unlikeArticle(item.id)
  call.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    likedMap[item.id] = nextLiked
    item.likeCount = res.data
  }).catch(() => {})
}

/**
 * 触底加载更多
 * @returns {void}
 */
function onScrollBottom() {
  if (window.innerHeight + window.scrollY >= document.body.scrollHeight - 120) {
    fetchList()
  }
}

onMounted(() => {
  getCategories().then((res) => {
    if (res?.code == 1) categories.value = res.data || []
  }).catch(() => {})
  fetchList()
  if (route.query.focus) {
    document.querySelector('.search-bar input')?.focus()
  }
  window.addEventListener('scroll', onScrollBottom)
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScrollBottom)
})
</script>

<style scoped lang="scss">
.search-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px 6px 12px;
  margin-bottom: 12px;
}

.search-icon {
  font-size: 20px;
  color: var(--ma-text-muted);
}

.search-bar input {
  flex: 1;
  min-width: 0;
  height: 34px;
  border: none;
  outline: none;
  background: transparent;
  color: var(--ma-text);
  font-size: 13px;
}

.search-btn {
  height: 32px;
  padding: 0 14px;
  border: none;
  border-radius: 10px;
  background: var(--ma-gradient);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
}

.filter-row {
  display: flex;
  gap: 7px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
}

.filter-row::-webkit-scrollbar {
  display: none;
}

.filter-pill {
  flex: none;
  height: 30px;
  padding: 0 12px;
  border-radius: 999px;
  border: 1px solid var(--ma-border);
  background: rgba(14, 19, 42, 0.7);
  color: var(--ma-text-sub);
  font-size: 12px;
  cursor: pointer;
}

.filter-pill--active {
  border-color: transparent;
  background: var(--ma-gradient);
  color: #fff;
  font-weight: 700;
}

.sort-row {
  display: flex;
  gap: 18px;
  margin: 12px 4px 14px;
}

.sort-btn {
  border: none;
  background: transparent;
  color: var(--ma-text-muted);
  font-size: 12px;
  padding: 2px 0;
  cursor: pointer;
}

.sort-btn--active {
  color: var(--ma-text);
  font-weight: 700;
  border-bottom: 2px solid var(--ma-primary);
}

.load-more {
  display: block;
  margin: 14px auto;
}
</style>

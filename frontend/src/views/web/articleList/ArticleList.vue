<template>
  <div class="article-list-page">
    <!-- 分类、标签、排序、关键词筛选 -->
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
    <template v-else>
      <BaseEmptyState v-if="list.length === 0" description="暂无文章" />
      <article v-for="item in list" :key="item.id" class="article-card glass-card">
        <router-link class="article-cover-link" :to="`/article/${item.id}`">
          <img v-if="item.cover" class="article-cover" :src="item.cover" alt="" loading="lazy" />
          <div v-else class="cover-fallback">✦</div>
        </router-link>
        <div class="article-body">
          <router-link class="article-title" :to="`/article/${item.id}`">{{ item.title }}</router-link>
          <p class="article-summary">{{ item.summary }}</p>
          <div class="article-meta">
            <span class="meta-category">{{ item.categoryName || '未分类' }}</span>
            <span>{{ formatDate(item.publishedAt || item.createTime) }}</span>
            <span>👁 {{ item.viewCount || 0 }}</span>
            <span>💬 {{ item.commentCount || 0 }}</span>
          </div>
          <div class="article-tags">
            <el-tag v-for="tag in item.tagNames || []" :key="tag" effect="plain" round># {{ tag }}</el-tag>
          </div>
          <div class="article-actions">
            <LikeButton :liked="!!likedMap[item.id]" :count="item.likeCount || 0" compact @toggle="toggleLike(item)" />
            <router-link class="article-read" :to="`/article/${item.id}`">阅读全文 →</router-link>
          </div>
        </div>
      </article>
      <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />
    </template>
  </div>
</template>

<script setup>
/**
 * @file ArticleList 文章列表
 * @desc 分类、标签、关键词筛选与排序，筛选参数写入 URL 便于分享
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
import LikeButton from '@/components/LikeButton.vue'
import { useUserStore } from '@/store/user'
import { getLiked, likeArticle, unlikeArticle } from '@/api/portalApi'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const likedMap = ref({})

const query = reactive({ page: 1, pageSize: 10, categoryId: null, tagId: null, keyword: null, sort: 'latest' })
const keywordInput = ref('')
const list = ref([])
const total = ref(0)
const categories = ref([])
const tags = ref([])
const loading = ref(false)

/** 默认分页大小，与后端每页条数一致 */
const DEFAULT_PAGE_SIZE = 10

onMounted(() => {
  query.page = Number(route.query.page) || 1
  query.categoryId = route.query.categoryId || null
  query.tagId = route.query.tagId || null
  query.keyword = route.query.keyword || null
  query.sort = route.query.sort || 'latest'
  keywordInput.value = query.keyword || ''
  fetchList()
  fetchMeta()
})

/**
 * 拉取文章列表
 * @returns {void}
 */
function fetchList() {
  loading.value = true
  return getArticleList({
    page: query.page,
    pageSize: query.pageSize,
    categoryId: query.categoryId || null,
    tagId: query.tagId || null,
    keyword: query.keyword || null,
    sort: query.sort
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取文章列表失败')
      return
    }
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
    syncLikedState()
  }).catch(() => {
    ElMessage.error('获取文章列表失败')
  }).finally(() => {
    loading.value = false
  })
}

/** 登录后并发同步当前页文章的点赞状态 */
function syncLikedState() {
  likedMap.value = {}
  if (!userStore.isLogin) return
  list.value.forEach((item) => {
    getLiked(item.id).then((res) => {
      if (res?.code == 1) likedMap.value[item.id] = !!res.data
    }).catch(() => {})
  })
}

/**
 * 在列表页直接点赞或取消点赞
 * @param {Object} item 文章对象
 * @returns {void}
 */
function toggleLike(item) {
  if (!userStore.isLogin) {
    ElMessage.info('登录后即可点赞')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  const nextLiked = !likedMap.value[item.id]
  const call = nextLiked ? likeArticle(item.id) : unlikeArticle(item.id)
  call.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    likedMap.value[item.id] = nextLiked
    item.likeCount = res.data
    ElMessage.success(nextLiked ? '点赞成功，感谢支持 ❤' : '已取消点赞')
  }).catch(() => {
    ElMessage.error('操作失败，请稍后重试')
  })
}

/**
 * 拉取分类与标签
 * @returns {void}
 */
function fetchMeta() {
  getCategories().then((res) => {
    if (res?.code == 1) {
      categories.value = res.data || []
    }
  }).catch(() => {})

  getTags().then((res) => {
    if (res?.code == 1) {
      tags.value = res.data || []
    }
  }).catch(() => {})
}

/**
 * 同步查询条件到 URL 并重新查询
 * @returns {void}
 */
function handleSearch() {
  query.page = 1
  query.keyword = keywordInput.value.trim() || null
  router.replace({ path: '/articles', query: buildRouteQuery() })
  fetchList()
}

/**
 * 重置筛选条件
 * @returns {void}
 */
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
 * @param {number} page 新页码
 * @param {number} pageSize 新每页条数
 * @returns {void}
 */
function handlePageChange(page, pageSize) {
  query.page = page
  query.pageSize = pageSize || DEFAULT_PAGE_SIZE
  router.replace({ path: '/articles', query: buildRouteQuery() })
  fetchList()
}

/**
 * 构造 URL 查询参数
 * @returns {Object} 查询参数
 */
function buildRouteQuery() {
  const result = { page: query.page }
  if (query.categoryId) result.categoryId = query.categoryId
  if (query.tagId) result.tagId = query.tagId
  if (query.keyword) result.keyword = query.keyword
  if (query.sort && query.sort !== 'latest') result.sort = query.sort
  return result
}
</script>

<style lang="scss" scoped>
.article-list-page {
  max-width: 960px;
  margin: 0 auto;
  animation: fade-up 0.6s var(--blog-ease) both;
}

.article-card {
  position: relative;
  display: flex;
  gap: 20px;
  padding: 18px;
  margin-bottom: 16px;
  overflow: hidden;
  transition: transform 0.4s var(--blog-ease), box-shadow 0.4s var(--blog-ease), border-color 0.4s var(--blog-ease);
}

.article-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: var(--blog-gradient);
  opacity: 0;
  transition: opacity 0.4s var(--blog-ease);
}

.article-card:hover {
  transform: translateY(-5px);
  border-color: var(--blog-border-strong);
  box-shadow: var(--blog-shadow-lg), var(--blog-inset-hl);
}

.article-card:hover::before {
  opacity: 1;
}

.article-cover-link {
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 12px;
}

.article-cover,
.cover-fallback {
  width: 148px;
  height: 104px;
  object-fit: cover;
  border-radius: 12px;
  transition: transform 0.5s var(--blog-ease);
}

.article-card:hover .article-cover {
  transform: scale(1.08);
}

.cover-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: var(--blog-primary);
  background: var(--blog-gradient-cool);
  opacity: 0.75;
}

.article-body {
  flex: 1;
  min-width: 0;
}

.article-title {
  display: inline-block;
  font-size: 18px;
  font-weight: 700;
  line-height: 1.5;
  transition: color 0.3s var(--blog-ease);
}

.article-card:hover .article-title {
  color: var(--blog-primary);
}

.article-summary {
  color: var(--blog-text-secondary);
  font-size: 13px;
  line-height: 1.7;
  margin: 8px 0 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta,
.article-tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  color: var(--blog-text-muted);
  font-size: 12px;
}

.meta-category {
  padding: 3px 10px;
  border-radius: 999px;
  color: var(--blog-primary);
  background: var(--blog-primary-soft);
  font-weight: 600;
}

.article-tags {
  margin-top: 10px;
}

.article-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 12px;
}

.article-read {
  color: var(--blog-primary);
  font-size: 12px;
  font-weight: 600;
  transition: transform 0.25s var(--blog-ease);
}

.article-read:hover {
  transform: translateX(3px);
}

@media (max-width: 768px) {
  .article-cover,
  .cover-fallback {
    width: 100px;
    height: 76px;
  }
}
</style>
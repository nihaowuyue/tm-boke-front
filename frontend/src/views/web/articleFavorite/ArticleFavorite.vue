<template>
  <div class="feature-page">
    <h1 class="page-title">文章收藏</h1>
    <p class="page-desc">在文章列表快捷收藏或取消收藏，收藏记录同步到个人中心。</p>
    <BaseSearch>
      <el-input v-model="keywordInput" placeholder="标题关键词" clearable @keyup.enter="fetchList" />
      <template #actions>
        <el-button type="primary" @click="fetchList">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </template>
    </BaseSearch>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="暂无文章" />
    <div v-else class="fav-list">
      <div v-for="item in list" :key="item.id" class="glass-card fav-item">
        <router-link :to="`/article/${item.id}`" class="fav-title">{{ item.title }}</router-link>
        <el-button :type="favMap[item.id] ? 'primary' : 'default'" plain @click="toggleFav(item)">
          {{ favMap[item.id] ? '已收藏' : '收藏' }}
        </el-button>
      </div>
    </div>
    <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />
  </div>
</template>

<script setup>
/**
 * @file ArticleFavorite 文章收藏
 * @desc 文章收藏与取消收藏，展示收藏状态
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'
import { favoriteArticle, getFavorites, unfavoriteArticle } from '@/api/portalApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import BasePagination from '@/components/BasePagination.vue'

const query = reactive({ page: 1, pageSize: 10, keyword: null })
const keywordInput = ref('')
const list = ref([])
const total = ref(0)
const favMap = ref({})
const loading = ref(false)

onMounted(() => {
  fetchList()
  loadFavorites()
})

/** 加载我的收藏集合 */
function loadFavorites() {
  getFavorites().then((res) => {
    if (res?.code == 1) {
      const map = {}
      ;(res.data || []).forEach((item) => { map[item.id] = true })
      favMap.value = map
    }
  }).catch(() => {})
}

/** 拉取文章列表 */
function fetchList() {
  loading.value = true
  query.keyword = keywordInput.value.trim() || null
  return getArticleList({ ...query }).then((res) => {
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

/** 重置查询 */
function handleReset() {
  keywordInput.value = ''
  query.page = 1
  fetchList()
}

/**
 * 收藏或取消收藏
 * @param {Object} item 文章对象
 * @returns {void}
 */
function toggleFav(item) {
  const isFav = !!favMap.value[item.id]
  const call = isFav ? unfavoriteArticle(item.id) : favoriteArticle(item.id)
  call.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    favMap.value[item.id] = !isFav
    ElMessage.success(isFav ? '已取消收藏' : '收藏成功')
  }).catch(() => {
    ElMessage.error('操作失败')
  })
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
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.fav-list { display: flex; flex-direction: column; gap: 12px; }
.fav-item { padding: 16px 20px; display: flex; justify-content: space-between; align-items: center; }
.fav-title { font-size: 16px; font-weight: 600; }
</style>
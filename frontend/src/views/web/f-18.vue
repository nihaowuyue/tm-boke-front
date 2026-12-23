<template>
  <div class="feature-page">
    <h1 class="page-title">文章点赞</h1>
    <p class="page-desc">登录用户按文章去重点赞，可随时取消，点赞数实时同步。</p>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="暂无文章" />
    <div v-else class="like-list">
      <div v-for="item in list" :key="item.id" class="glass-card like-item">
        <router-link :to="`/article/${item.id}`" class="like-title">{{ item.title }}</router-link>
        <div class="like-actions">
          <span class="like-count">♥ {{ item.likeCount || 0 }}</span>
          <el-button :type="likedMap[item.id] ? 'primary' : 'default'" plain @click="toggleLike(item)">
            {{ likedMap[item.id] ? '已点赞' : '点赞' }}
          </el-button>
        </div>
      </div>
    </div>
    <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />
  </div>
</template>

<script setup>
/**
 * @file F-18 文章点赞
 * @desc 文章列表点赞与取消点赞，按用户去重
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'
import { getLiked, likeArticle, unlikeArticle } from '@/api/portalApi'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import BasePagination from '@/components/BasePagination.vue'

const query = reactive({ page: 1, pageSize: 10 })
const list = ref([])
const total = ref(0)
const likedMap = ref({})
const loading = ref(false)

onMounted(() => {
  fetchList()
  getArticleList({ page: 1, pageSize: 50 }).then((res) => {
    if (res?.code != 1) return
    const ids = (res.data?.list || []).map((a) => a.id)
    ids.forEach((id) => {
      getLiked(id).then((r) => {
        if (r?.code == 1) likedMap.value[id] = !!r.data
      }).catch(() => {})
    })
  }).catch(() => {})
})

/** 拉取文章列表 */
function fetchList() {
  loading.value = true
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

/**
 * 点赞或取消点赞
 * @param {Object} item 文章对象
 * @returns {void}
 */
function toggleLike(item) {
  const isLiked = !!likedMap.value[item.id]
  const call = isLiked ? unlikeArticle(item.id) : likeArticle(item.id)
  call.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    likedMap.value[item.id] = !isLiked
    item.likeCount = res.data
    ElMessage.success(isLiked ? '已取消点赞' : '点赞成功')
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

<style scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.like-list { display: flex; flex-direction: column; gap: 12px; }
.like-item { padding: 16px 20px; display: flex; justify-content: space-between; align-items: center; }
.like-title { font-size: 16px; font-weight: 600; }
.like-actions { display: flex; align-items: center; gap: 12px; }
.like-count { color: var(--blog-primary); font-size: 14px; }
</style>

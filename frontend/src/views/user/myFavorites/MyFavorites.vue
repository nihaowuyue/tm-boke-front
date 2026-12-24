<template>
  <div class="feature-page">
    <h1 class="page-title">我的收藏</h1>
    <p class="page-desc">查看已收藏的文章，可取消收藏或跳转原文阅读。</p>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="还没有收藏任何文章" />
    <div v-else class="fav-list">
      <div v-for="item in list" :key="item.id" class="glass-card fav-item">
        <div>
          <router-link :to="`/article/${item.id}`" class="fav-title">{{ item.title }}</router-link>
          <p>{{ item.summary }}</p>
          <span class="fav-time">收藏于 {{ formatDate(item.favoriteTime) }}</span>
        </div>
        <el-button text type="danger" @click="handleCancel(item.id)">取消收藏</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file MyFavorites 我的收藏
 * @desc 收藏列表展示、取消收藏与跳转原文
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getFavorites, unfavoriteArticle } from '@/api/portalApi'
import { formatDate } from '@/utils/format'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const list = ref([])
const loading = ref(false)

onMounted(fetchList)

/** 拉取收藏列表 */
function fetchList() {
  loading.value = true
  return getFavorites().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取收藏失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取收藏失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 取消收藏
 * @param {number} id 文章 ID
 * @returns {void}
 */
function handleCancel(id) {
  unfavoriteArticle(id).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '取消失败')
      return
    }
    ElMessage.success('已取消收藏')
    fetchList()
  }).catch(() => {
    ElMessage.error('取消失败')
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.fav-list { display: flex; flex-direction: column; gap: 12px; }
.fav-item { padding: 18px 20px; display: flex; justify-content: space-between; align-items: center; }
.fav-title { font-size: 16px; font-weight: 600; color: var(--blog-primary); }
.fav-item p { margin: 6px 0; font-size: 13px; color: var(--blog-text-secondary); }
.fav-time { font-size: 12px; color: var(--blog-text-muted); }
</style>
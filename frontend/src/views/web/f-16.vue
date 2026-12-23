<template>
  <div class="feature-page">
    <h1 class="page-title">评论状态展示</h1>
    <p class="page-desc">查看自己发表的所有评论及其审核状态与驳回原因。</p>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="你还没有发表过评论" />
    <div v-else class="comment-list">
      <div v-for="item in list" :key="item.id" class="glass-card comment-item">
        <div class="comment-top">
          <span class="comment-article">{{ item.articleTitle || '文章' }}</span>
          <el-tag :type="tagType(item.status)" effect="plain" round>{{ statusText(item.status) }}</el-tag>
        </div>
        <p>{{ item.content }}</p>
        <div v-if="item.status === 2 && item.rejectReason" class="reject-reason">驳回原因：{{ item.rejectReason }}</div>
        <span class="comment-time">{{ formatDate(item.createTime) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file F-16 评论状态展示
 * @desc 展示本人评论列表与审核状态、驳回原因
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyComments } from '@/api/accountApi'
import { formatDate } from '@/utils/format'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 状态与展示文案 */
const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const list = ref([])
const loading = ref(false)

onMounted(() => {
  loading.value = true
  getMyComments().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取评论失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取评论失败')
  }).finally(() => {
    loading.value = false
  })
})

/**
 * 状态文本
 * @param {number} status 状态码
 * @returns {string} 文本
 */
function statusText(status) { return STATUS_TEXT[status] || '未知' }

/**
 * 标签类型
 * @param {number} status 状态码
 * @returns {string} Element 标签类型
 */
function tagType(status) { return status === 1 ? 'success' : status === 2 ? 'danger' : 'warning' }
</script>

<style scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.comment-list { display: flex; flex-direction: column; gap: 12px; }
.comment-item { padding: 16px 20px; }
.comment-top { display: flex; justify-content: space-between; align-items: center; }
.comment-article { font-weight: 600; }
.comment-item p { margin: 10px 0; font-size: 14px; }
.comment-time { font-size: 12px; color: var(--blog-text-muted); }
.reject-reason { font-size: 12px; color: var(--blog-danger); margin-bottom: 6px; }
</style>

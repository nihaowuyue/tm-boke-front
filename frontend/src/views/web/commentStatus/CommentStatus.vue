<template>
  <div class="feature-page">
    <h1 class="page-title">评论状态展示</h1>
    <p class="page-desc">查看自己发表的所有评论及其状态、不通过原因与完整操作历史。</p>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="你还没有发表过评论" />
    <div v-else class="comment-list">
      <div v-for="item in list" :key="item.id" class="glass-card comment-item">
        <div class="comment-top">
          <span class="comment-article">{{ item.articleTitle || '文章' }}</span>
          <div class="comment-right">
            <el-tag :type="commentStatusTag(item.status)" effect="plain" round>{{ commentStatusText(item.status) }}</el-tag>
            <el-button text @click="openHistory(item)">详情</el-button>
          </div>
        </div>
        <p>{{ item.content }}</p>
        <div v-if="item.status === 2 && item.rejectReason" class="reject-reason">不通过原因：{{ item.rejectReason }}</div>
        <span class="comment-time">{{ formatDate(item.createTime) }}</span>
      </div>
    </div>
    <CommentHistoryDialog v-model="historyVisible" :comment-id="historyId" />
  </div>
</template>

<script setup>
/**
 * @file CommentStatus 评论状态展示
 * @desc 展示本人评论列表、状态配色、驳回原因与操作历史详情
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyComments } from '@/api/accountApi'
import { commentStatusText, commentStatusTag } from '@/utils/commentStatus'
import { formatDate } from '@/utils/format'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import CommentHistoryDialog from '@/components/CommentHistoryDialog.vue'

const list = ref([])
const loading = ref(false)
const historyVisible = ref(false)
const historyId = ref(null)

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
 * 打开历史详情弹窗
 * @param {Object} item 评论项
 * @returns {void}
 */
function openHistory(item) {
  historyId.value = item.id
  historyVisible.value = true
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.comment-list { display: flex; flex-direction: column; gap: 12px; }
.comment-item { padding: 16px 20px; }
.comment-top { display: flex; justify-content: space-between; align-items: center; }
.comment-article { font-weight: 600; }
.comment-right { display: flex; align-items: center; gap: 10px; }
.comment-item p { margin: 10px 0; font-size: 14px; }
.comment-time { font-size: 12px; color: var(--blog-text-muted); }
.reject-reason { font-size: 12px; color: var(--blog-danger); margin-bottom: 6px; }
</style>
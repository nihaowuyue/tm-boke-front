<template>
  <div class="feature-page">
    <h1 class="page-title">我的评论</h1>
    <p class="page-desc">查看自己发表的全部评论与状态；展示中或已下架的评论均可删除，点击详情可查看操作历史。</p>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="你还没有发表过评论" />
    <div v-else class="comment-list">
      <div v-for="item in list" :key="item.id" class="glass-card comment-item">
        <div class="comment-top">
          <router-link :to="`/article/${item.articleId}`" class="comment-article">{{ item.articleTitle || '文章' }}</router-link>
          <div class="comment-right">
            <el-tag :type="commentStatusTag(item.status)" effect="plain" round>{{ commentStatusText(item.status) }}</el-tag>
            <el-button text @click="openHistory(item)">详情</el-button>
            <el-button
              v-if="item.status === 1 || item.status === 2"
              text
              type="danger"
              :disabled="busyId === item.id"
              @click="openDelete(item)"
            >删除</el-button>
          </div>
        </div>
        <p>{{ item.content }}</p>
        <div v-if="item.status === 2 && item.rejectReason" class="reject-reason">下架原因：{{ item.rejectReason }}</div>
        <span class="comment-time">{{ formatDate(item.createTime) }}</span>
      </div>
    </div>
    <BaseConfirmDialog v-model="deleteVisible" title="删除评论" :content="deleteHint" @confirm="doDelete" />
    <CommentHistoryDialog v-model="historyVisible" :comment-id="historyId" />
  </div>
</template>

<script setup>
/**
 * @file MyComments 我的评论
 * @desc 本人评论列表、状态展示、删除与操作历史详情
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 3.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyComments, deleteMyComment } from '@/api/accountApi'
import { commentStatusText, commentStatusTag } from '@/utils/commentStatus'
import { formatDate } from '@/utils/format'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'
import CommentHistoryDialog from '@/components/CommentHistoryDialog.vue'

const list = ref([])
const loading = ref(false)
const busyId = ref(null)
const deleteVisible = ref(false)
const pendingItem = ref(null)
const historyVisible = ref(false)
const historyId = ref(null)

/** 删除确认提示 */
const deleteHint = computed(() => '确定删除这条评论吗？删除后前台将不再展示，且不可恢复。')

onMounted(fetchList)

/** 拉取我的评论 */
function fetchList() {
  loading.value = true
  return getMyComments().then((res) => {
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
}

/**
 * 打开删除/撤回确认
 * @param {Object} item 评论项
 * @returns {void}
 */
function openDelete(item) {
  pendingItem.value = item
  deleteVisible.value = true
}

/** 执行删除 */
function doDelete() {
  if (!pendingItem.value) return
  busyId.value = pendingItem.value.id
  deleteMyComment(pendingItem.value.id).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    ElMessage.success('已删除')
    fetchList()
  }).catch(() => {
    ElMessage.error('操作失败')
  }).finally(() => {
    busyId.value = null
    pendingItem.value = null
  })
}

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
.comment-article { font-weight: 600; color: var(--blog-primary); }
.comment-right { display: flex; align-items: center; gap: 10px; }
.comment-item p { margin: 10px 0; }
.comment-time { font-size: 12px; color: var(--blog-text-muted); }
.reject-reason { font-size: 12px; color: var(--blog-danger); margin-bottom: 6px; }
</style>
<template>
  <div class="feature-page">
    <h1 class="page-title">我的评论</h1>
    <p class="page-desc">查看自己发表的全部评论与审核状态，可删除自己的评论。</p>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="你还没有发表过评论" />
    <div v-else class="comment-list">
      <div v-for="item in list" :key="item.id" class="glass-card comment-item">
        <div class="comment-top">
          <router-link :to="`/article/${item.articleId}`" class="comment-article">{{ item.articleTitle || '文章' }}</router-link>
          <div class="comment-right">
            <el-tag :type="tagType(item.status)" effect="plain" round>{{ statusText(item.status) }}</el-tag>
            <el-button text type="danger" @click="openDelete(item.id)">删除</el-button>
          </div>
        </div>
        <p>{{ item.content }}</p>
        <span class="comment-time">{{ formatDate(item.createTime) }}</span>
      </div>
    </div>
    <BaseConfirmDialog v-model="deleteVisible" title="删除评论" content="确定删除这条评论吗？" @confirm="handleDelete" />
  </div>
</template>

<script setup>
/**
 * @file U-06 我的评论
 * @desc 本人评论列表、状态展示与删除
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deleteMyComment, getMyComments } from '@/api/accountApi'
import { formatDate } from '@/utils/format'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'

/** 状态展示文案 */
const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const list = ref([])
const loading = ref(false)
const deleteVisible = ref(false)
const pendingId = ref(null)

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
 * 状态文本
 * @param {number} status 状态码
 * @returns {string} 文本
 */
function statusText(status) { return STATUS_TEXT[status] || '未知' }

/**
 * 标签类型
 * @param {number} status 状态码
 * @returns {string} 类型
 */
function tagType(status) { return status === 1 ? 'success' : status === 2 ? 'danger' : 'warning' }

/**
 * 打开删除确认
 * @param {number} id 评论 ID
 * @returns {void}
 */
function openDelete(id) {
  pendingId.value = id
  deleteVisible.value = true
}

/** 确认删除 */
function handleDelete() {
  if (!pendingId.value) return
  deleteMyComment(pendingId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '删除失败')
      return
    }
    ElMessage.success('删除成功')
    fetchList()
  }).catch(() => {
    ElMessage.error('删除失败')
  })
}
</script>

<style scoped>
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
</style>

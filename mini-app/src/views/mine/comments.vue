<template>
  <div class="page-shell">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">我的评论</h1>
      <span class="page-subtitle">{{ list.length }} 条</span>
    </header>

    <div v-for="item in list" :key="item.id" class="comment-card glass-card">
      <div class="comment-top">
        <span class="comment-article" @click="router.push(`/article/${item.articleId}`)">{{ item.articleTitle || '查看文章' }} ›</span>
        <span class="comment-date">{{ formatDate(item.createTime) }}</span>
      </div>
      <p class="comment-content">{{ item.content }}</p>
      <div class="comment-foot">
        <span class="comment-status">{{ item.status === 1 ? '已展示' : item.status === 2 ? '已下架' : '待审核' }}</span>
        <span class="comment-delete" @click="onDelete(item)">删除</span>
      </div>
    </div>
    <div v-if="!list.length" class="glass-card ma-empty">
      <span class="ma-empty-icon">💬</span>
      还没有发表过评论
    </div>
  </div>
</template>

<script setup>
/**
 * @file 我的评论页
 * @desc 展示本人评论并支持删除
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyComments, deleteMyComment } from '@/api'
import { formatDate } from '@/utils/format'

const router = useRouter()
const list = ref([])

/**
 * 加载我的评论
 * @returns {void}
 */
function fetchList() {
  getMyComments().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
}

/**
 * 删除评论
 * @param {Object} item 评论对象
 * @returns {void}
 */
function onDelete(item) {
  ElMessageBox.confirm('确定删除这条评论吗？', '提示', { type: 'warning' }).then(() => {
    return deleteMyComment(item.id)
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '删除失败')
      return
    }
    ElMessage.success('已删除')
    fetchList()
  }).catch(() => {})
}

onMounted(fetchList)
</script>

<style scoped lang="scss">
.back-btn {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}

.comment-card {
  padding: 12px;
  margin-bottom: 10px;
}

.comment-top {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  font-size: 11px;
}

.comment-article {
  color: var(--ma-primary);
  font-weight: 600;
  cursor: pointer;
}

.comment-date {
  color: var(--ma-text-muted);
}

.comment-content {
  margin-top: 8px;
  font-size: 13px;
  color: var(--ma-text-sub);
  white-space: pre-wrap;
}

.comment-foot {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 10px;
}

.comment-status {
  color: var(--ma-green);
}

.comment-delete {
  color: #ff8ea8;
  cursor: pointer;
}
</style>

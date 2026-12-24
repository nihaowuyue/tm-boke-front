<template>
  <div class="admin-page">
    <h1 class="page-title">回收站</h1>
    <p class="page-desc">已下线文章进入回收站，可恢复发布或彻底删除。</p>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="title" label="标题" min-width="220" />
      <el-table-column prop="updateTime" label="下线时间" min-width="160" />
      <el-table-column label="操作" min-width="200">
        <template #default="{ row }">
          <el-button text type="primary" @click="handleRestore(row.id)">恢复</el-button>
          <el-button text type="danger" @click="openPurge(row.id)">彻底删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BaseEmptyState v-if="!loading && list.length === 0" description="回收站为空" />
    <BaseConfirmDialog v-model="purgeVisible" title="彻底删除" content="彻底删除后不可恢复，确定继续吗？" @confirm="doPurge" />
  </div>
</template>

<script setup>
/**
 * @file RecycleBin 回收站
 * @desc 下线文章恢复与彻底删除
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleTrash, purgeArticle, restoreArticle } from '@/api/manageApi'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const list = ref([])
const loading = ref(false)
const purgeVisible = ref(false)
const pendingId = ref(null)

onMounted(fetchList)

/** 拉取回收站 */
function fetchList() {
  loading.value = true
  return getArticleTrash().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取回收站失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取回收站失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 恢复文章
 * @param {number} id 文章 ID
 * @returns {void}
 */
function handleRestore(id) {
  restoreArticle(id).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '恢复失败')
      return
    }
    ElMessage.success('文章已恢复发布')
    fetchList()
  }).catch(() => {
    ElMessage.error('恢复失败')
  })
}

/**
 * 打开彻底删除确认
 * @param {number} id 文章 ID
 * @returns {void}
 */
function openPurge(id) { pendingId.value = id; purgeVisible.value = true }

/** 执行彻底删除 */
function doPurge() {
  purgeArticle(pendingId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '删除失败')
      return
    }
    ElMessage.success('已彻底删除')
    fetchList()
  }).catch(() => {
    ElMessage.error('删除失败')
  })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>
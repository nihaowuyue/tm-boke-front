<template>
  <div class="feature-page">
    <h1 class="page-title">会话管理</h1>
    <p class="page-desc">查看近期登录设备与记录，可主动移除指定登录记录。</p>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="暂无登录记录" />
    <el-table v-else :data="list" :header-cell-style="{ textAlign: 'center' }" v-loading="loading">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="ip" label="IP" min-width="140" />
      <el-table-column prop="ua" label="设备摘要" min-width="220" show-overflow-tooltip />
      <el-table-column prop="status" label="结果" min-width="90">
        <template #default="{ row }">{{ row.status === 1 ? '成功' : '失败' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="登录时间" min-width="160" />
      <el-table-column label="操作" min-width="120">
        <template #default="{ row }">
          <el-button text type="danger" @click="handleRemove(row.id)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
/**
 * @file SessionManage 会话管理
 * @desc 展示登录记录并支持移除指定会话记录
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deleteSession, getSessions } from '@/api/accountApi'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const list = ref([])
const loading = ref(false)

onMounted(fetchList)

/** 拉取会话记录 */
function fetchList() {
  loading.value = true
  return getSessions().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取会话失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取会话失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 移除指定会话记录
 * @param {number} id 记录 ID
 * @returns {void}
 */
function handleRemove(id) {
  deleteSession(id).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '移除失败')
      return
    }
    ElMessage.success('已移除')
    fetchList()
  }).catch(() => {
    ElMessage.error('移除失败')
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
</style>
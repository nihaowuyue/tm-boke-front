<template>
  <div class="comment-admin-page">
    <el-table :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="nickname" label="评论人" min-width="100" />
      <el-table-column prop="articleId" label="文章 ID" min-width="90" />
      <el-table-column prop="content" label="内容" min-width="240" />
      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" min-width="150" />
      <el-table-column label="操作" min-width="160">
        <template #default="{ row }">
          <el-button text type="primary" @click="handleAudit(row, 1, '')">通过</el-button>
          <el-button text type="danger" @click="handleReject(row)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BaseEmptyState v-if="list.length === 0" description="暂无评论" />
  </div>
</template>

<script setup>
/**
 * @file B-13 后台评论列表
 * @desc 评论审核：通过、驳回并填写原因
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { auditComment, getAdminComments } from '@/api/commentApi'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 评论状态展示文本 */
const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }

const list = ref([])

onMounted(() => {
  getAdminComments().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取评论失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取评论失败')
  })
})

/**
 * 审核评论
 * @param {Object} row 评论行
 * @param {number} status 审核状态
 * @param {string} reason 驳回原因
 * @returns {void}
 */
function handleAudit(row, status, reason) {
  auditComment(row.id, status, reason).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '审核失败')
      return
    }
    ElMessage.success('审核完成')
    row.status = status
    row.rejectReason = reason
  }).catch(() => {
    ElMessage.error('审核失败')
  })
}

/**
 * 驳回评论并填写原因
 * @param {Object} row 评论行
 * @returns {void}
 */
function handleReject(row) {
  ElMessageBox.prompt('请输入驳回原因', '驳回评论', {
    inputPattern: /\S+/,
    inputErrorMessage: '驳回原因不能为空'
  }).then(({ value }) => {
    handleAudit(row, 2, value)
  }).catch(() => {})
}

/**
 * 状态文本
 * @param {number} status 状态值
 * @returns {string} 展示文本
 */
function statusText(status) {
  return STATUS_TEXT[status] || '未知'
}
</script>

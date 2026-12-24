<template>
  <div class="comment-admin-page">
    <el-table :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="nickname" label="评论人" min-width="100" />
      <el-table-column prop="articleId" label="文章 ID" min-width="90" />
      <el-table-column prop="content" label="内容" min-width="240" />
      <el-table-column prop="status" label="状态" min-width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="commentStatusTag(row.status)" effect="plain" round>{{ commentStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" min-width="150" />
      <el-table-column label="操作" min-width="200">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button text type="success" :disabled="busyId === row.id" @click="handleAudit(row, 1, '')">通过</el-button>
            <el-button text type="warning" :disabled="busyId === row.id" @click="handleReject(row)">不通过</el-button>
          </template>
          <el-button text @click="openHistory(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BaseEmptyState v-if="list.length === 0" description="暂无评论" />
    <CommentHistoryDialog v-model="historyVisible" :comment-id="historyId" admin />
  </div>
</template>

<script setup>
/**
 * @file CommentList 后台评论列表
 * @desc 仅审核中可审核，状态按颜色标记，点击详情查看操作历史
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 3.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { auditComment, getAdminComments } from '@/api/commentApi'
import { commentStatusText, commentStatusTag } from '@/utils/commentStatus'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import CommentHistoryDialog from '@/components/CommentHistoryDialog.vue'

const list = ref([])
const busyId = ref(null)
const historyVisible = ref(false)
const historyId = ref(null)

onMounted(fetchList)

/** 拉取后台评论列表 */
function fetchList() {
  return getAdminComments().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取评论失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取评论失败')
  })
}

/**
 * 审核评论
 * @param {Object} row 评论行
 * @param {number} status 目标状态：1通过 2不通过
 * @param {string} reason 不通过原因
 * @returns {void}
 */
function handleAudit(row, status, reason) {
  busyId.value = row.id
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
  }).finally(() => {
    busyId.value = null
  })
}

/**
 * 审核不通过并填写原因
 * @param {Object} row 评论行
 * @returns {void}
 */
function handleReject(row) {
  ElMessageBox.prompt('请输入不通过原因', '审核不通过', {
    inputPattern: /\S+/,
    inputErrorMessage: '不通过原因不能为空'
  }).then(({ value }) => {
    handleAudit(row, 2, value)
  }).catch(() => {})
}

/**
 * 打开历史详情弹窗
 * @param {Object} row 评论行
 * @returns {void}
 */
function openHistory(row) {
  historyId.value = row.id
  historyVisible.value = true
}
</script>

<style lang="scss" scoped>
</style>
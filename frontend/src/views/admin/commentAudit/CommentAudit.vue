<template>
  <div class="admin-page">
    <h1 class="page-title">评论审核</h1>
    <p class="page-desc">仅审核中的评论可审核；通过后前台直接展示，不通过需填写原因，已审核完不可重复操作。点击详情可查看操作历史。</p>
    <BaseSearch>
      <el-select v-model="status" placeholder="全部状态" clearable @change="fetchList">
        <el-option label="审核中" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="不通过" :value="2" />
        <el-option label="已撤回" :value="3" />
        <el-option label="已删除" :value="4" />
      </el-select>
      <template #actions><el-button @click="fetchList">刷新</el-button></template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="nickname" label="评论人" min-width="120" />
      <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" min-width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="commentStatusTag(row.status)" effect="plain" round>{{ commentStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" min-width="150" />
      <el-table-column label="操作" min-width="200">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button text type="success" :disabled="busyId === row.id" @click="handleAudit(row, 1)">通过</el-button>
            <el-button text type="warning" :disabled="busyId === row.id" @click="openReject(row)">不通过</el-button>
          </template>
          <el-button text @click="openHistory(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="rejectVisible" title="审核不通过" width="420px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入不通过原因" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="warning" @click="doReject">确认不通过</el-button>
      </template>
    </el-dialog>
    <CommentHistoryDialog v-model="historyVisible" :comment-id="historyId" admin />
  </div>
</template>

<script setup>
/**
 * @file CommentAudit 评论审核
 * @desc 仅审核中可审核，状态按颜色标记，点击详情查看操作历史
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 3.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { auditComment, getAdminComments } from '@/api/commentApi'
import { commentStatusText, commentStatusTag } from '@/utils/commentStatus'
import BaseSearch from '@/components/BaseSearch.vue'
import CommentHistoryDialog from '@/components/CommentHistoryDialog.vue'

const status = ref(null)
const list = ref([])
const loading = ref(false)
const busyId = ref(null)
const rejectVisible = ref(false)
const rejectReason = ref('')
const pendingRow = ref(null)
const historyVisible = ref(false)
const historyId = ref(null)

onMounted(fetchList)

/** 拉取后台评论列表 */
function fetchList() {
  loading.value = true
  return getAdminComments({ status: status.value }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取评论失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取评论失败') }).finally(() => { loading.value = false })
}

/**
 * 审核评论
 * @param {Object} row 评论行
 * @param {number} targetStatus 目标状态：1通过 2不通过
 * @param {string} reason 不通过原因
 * @returns {void}
 */
function handleAudit(row, targetStatus, reason) {
  busyId.value = row.id
  auditComment(row.id, targetStatus, reason || '').then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '审核失败'); return }
    ElMessage.success('审核完成')
    fetchList()
  }).catch(() => { ElMessage.error('审核失败') }).finally(() => { busyId.value = null })
}

/**
 * 打开不通过弹窗
 * @param {Object} row 评论行
 * @returns {void}
 */
function openReject(row) { pendingRow.value = row; rejectReason.value = ''; rejectVisible.value = true }

/** 执行不通过，原因必填 */
function doReject() {
  const reason = rejectReason.value.trim()
  if (!reason) {
    ElMessage.error('请填写不通过原因')
    return
  }
  rejectVisible.value = false
  handleAudit(pendingRow.value, 2, reason)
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
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>
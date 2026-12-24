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
      <el-table-column label="操作" min-width="220">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" text type="warning" :disabled="busyId === row.id" @click="handleTakedown(row)">下架</el-button>
          <el-button v-if="row.status === 2" text type="success" :disabled="busyId === row.id" @click="handleRestore(row)">恢复</el-button>
          <el-button
            v-if="row.status === 1 || row.status === 2"
            text
            type="danger"
            :disabled="busyId === row.id"
            @click="openDelete(row)"
          >删除</el-button>
          <el-button text @click="openHistory(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BaseEmptyState v-if="list.length === 0" description="暂无评论" />
    <BaseConfirmDialog v-model="deleteVisible" title="删除评论" content="确定删除这条评论吗？删除后前台不再展示，且不可恢复。" @confirm="doDelete" />
    <CommentHistoryDialog v-model="historyVisible" :comment-id="historyId" admin />
  </div>
</template>

<script setup>
/**
 * @file CommentList 后台评论列表
 * @desc 评论提交即展示，管理员可下架、恢复或删除，状态按颜色标记，点击详情查看操作历史
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 4.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deleteCommentAdmin, getAdminComments, restoreComment, takedownComment } from '@/api/commentApi'
import { commentStatusText, commentStatusTag } from '@/utils/commentStatus'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'
import CommentHistoryDialog from '@/components/CommentHistoryDialog.vue'

const list = ref([])
const busyId = ref(null)
const deleteVisible = ref(false)
const pendingRow = ref(null)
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
 * 下架评论
 * @param {Object} row 评论行
 * @returns {void}
 */
function handleTakedown(row) {
  busyId.value = row.id
  takedownComment(row.id, '').then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '下架失败'); return }
    ElMessage.success('已下架')
    fetchList()
  }).catch(() => { ElMessage.error('下架失败') }).finally(() => { busyId.value = null })
}

/**
 * 恢复展示
 * @param {Object} row 评论行
 * @returns {void}
 */
function handleRestore(row) {
  busyId.value = row.id
  restoreComment(row.id).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '恢复失败'); return }
    ElMessage.success('已恢复展示')
    fetchList()
  }).catch(() => { ElMessage.error('恢复失败') }).finally(() => { busyId.value = null })
}

/** 打开删除确认 */
function openDelete(row) { pendingRow.value = row; deleteVisible.value = true }

/** 执行删除 */
function doDelete() {
  busyId.value = pendingRow.value.id
  deleteCommentAdmin(pendingRow.value.id).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '删除失败'); return }
    ElMessage.success('已删除')
    fetchList()
  }).catch(() => { ElMessage.error('删除失败') }).finally(() => { busyId.value = null })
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

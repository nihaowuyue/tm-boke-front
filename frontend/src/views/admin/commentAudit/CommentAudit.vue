<template>
  <div class="admin-page">
    <h1 class="page-title">评论管理</h1>
    <p class="page-desc">评论提交后敏感词自动打码并直接展示；管理员可下架、恢复或删除评论。点击详情可查看操作历史。</p>
    <BaseSearch>
      <el-select v-model="status" placeholder="全部状态" clearable @change="fetchList">
        <el-option label="展示中" :value="1" />
        <el-option label="已下架" :value="2" />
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
      <el-table-column label="操作" min-width="220">
        <template #default="{ row }">
          <template v-if="row.status === 1">
            <el-button text type="warning" :disabled="busyId === row.id" @click="openTakedown(row)">下架</el-button>
          </template>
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
    <el-dialog v-model="takedownVisible" title="下架评论" width="420px">
      <el-input v-model="takedownReason" type="textarea" :rows="3" placeholder="下架原因（可选，将展示给评论作者）" />
      <template #footer>
        <el-button @click="takedownVisible = false">取消</el-button>
        <el-button type="warning" @click="doTakedown">确认下架</el-button>
      </template>
    </el-dialog>
    <BaseConfirmDialog v-model="deleteVisible" title="删除评论" content="确定删除这条评论吗？删除后前台不再展示，且不可恢复。" @confirm="doDelete" />
    <CommentHistoryDialog v-model="historyVisible" :comment-id="historyId" admin />
  </div>
</template>

<script setup>
/**
 * @file CommentAudit 评论管理
 * @desc 评论提交即展示，管理员可下架、恢复或删除，状态按颜色标记，点击详情查看操作历史
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 4.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deleteCommentAdmin, getAdminComments, restoreComment, takedownComment } from '@/api/commentApi'
import { commentStatusText, commentStatusTag } from '@/utils/commentStatus'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'
import CommentHistoryDialog from '@/components/CommentHistoryDialog.vue'

const status = ref(null)
const list = ref([])
const loading = ref(false)
const busyId = ref(null)
const takedownVisible = ref(false)
const takedownReason = ref('')
const pendingRow = ref(null)
const deleteVisible = ref(false)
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

/** 打开下架弹窗 */
function openTakedown(row) { pendingRow.value = row; takedownReason.value = ''; takedownVisible.value = true }

/** 执行下架 */
function doTakedown() {
  busyId.value = pendingRow.value.id
  takedownComment(pendingRow.value.id, takedownReason.value.trim()).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '下架失败'); return }
    ElMessage.success('已下架')
    takedownVisible.value = false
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
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>

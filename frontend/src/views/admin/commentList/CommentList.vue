<template>
  <div class="comment-admin-page">
    <BaseSearch>
      <el-select v-model="statusFilter" placeholder="全部状态" clearable class="status-select">
        <el-option label="展示中" :value="1" />
        <el-option label="已下架" :value="2" />
        <el-option label="已撤回" :value="3" />
        <el-option label="已删除" :value="4" />
      </el-select>
      <template #actions>
        <el-button @click="fetchList">刷新</el-button>
      </template>
    </BaseSearch>

    <el-table :data="filteredList" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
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
      <el-table-column label="操作" min-width="280">
        <template #default="{ row }">
          <el-button text type="primary" @click="openReply(row)">回复</el-button>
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
    <BaseEmptyState v-if="!loading && filteredList.length === 0" description="暂无评论" />

    <el-dialog v-model="replyVisible" title="回复评论" width="520px" append-to-body>
      <p class="reply-target">回复 {{ replyRow?.nickname || '' }}：{{ replyRow?.content || '' }}</p>
      <el-input v-model="replyContent" type="textarea" :rows="3" maxlength="500" placeholder="请输入管理员回复内容" />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="submitReply">发布回复</el-button>
      </template>
    </el-dialog>

    <BaseConfirmDialog v-model="deleteVisible" title="删除评论" content="确定删除这条评论吗？删除后前台不再展示，且不可恢复。" @confirm="doDelete" />
    <CommentHistoryDialog v-model="historyVisible" :comment-id="historyId" admin />
  </div>
</template>

<script setup>
/**
 * @file CommentList 后台评论管理
 * @desc 整合评论状态筛选、下架/恢复/删除、管理员回复与操作历史查看
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 5.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { deleteCommentAdmin, getAdminComments, restoreComment, takedownComment } from '@/api/commentApi'
import { replyComment } from '@/api/manageApi'
import { commentStatusText, commentStatusTag } from '@/utils/commentStatus'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'
import CommentHistoryDialog from '@/components/CommentHistoryDialog.vue'

const list = ref([])
const loading = ref(false)
const statusFilter = ref(null)
const busyId = ref(null)
const deleteVisible = ref(false)
const pendingRow = ref(null)
const historyVisible = ref(false)
const historyId = ref(null)

// 回复弹窗状态
const replyVisible = ref(false)
const replyRow = ref(null)
const replyContent = ref('')
const replying = ref(false)

/** 按所选状态过滤评论列表 */
const filteredList = computed(() => {
  if (statusFilter.value === null) return list.value
  return list.value.filter((item) => item.status === statusFilter.value)
})

onMounted(fetchList)

/** 拉取后台评论列表 */
function fetchList() {
  loading.value = true
  return getAdminComments().then((res) => {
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

/**
 * 打开管理员回复弹窗
 * @param {Object} row 评论行
 * @returns {void}
 */
function openReply(row) {
  replyRow.value = row
  replyContent.value = ''
  replyVisible.value = true
}

/** 提交管理员回复并刷新列表 */
function submitReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replying.value = true
  replyComment(replyRow.value.id, replyContent.value.trim()).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '回复失败')
      return
    }
    ElMessage.success('回复已发布')
    replyVisible.value = false
    fetchList()
  }).catch(() => {
    ElMessage.error('回复失败')
  }).finally(() => {
    replying.value = false
  })
}
</script>

<style lang="scss" scoped>
.comment-admin-page {
  max-width: 1200px;
  margin: 0 auto;
}

.status-select {
  width: 180px;
}

.reply-target {
  margin-top: 0;
  color: var(--blog-text-secondary);
  font-size: 13px;
}
</style>

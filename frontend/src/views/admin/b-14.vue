<template>
  <div class="admin-page">
    <h1 class="page-title">评论审核</h1>
    <p class="page-desc">对待审评论执行通过、驳回或标记垃圾操作，驳回可填写原因。</p>
    <BaseSearch>
      <el-select v-model="status" placeholder="全部状态" clearable @change="fetchList">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已驳回" :value="2" />
      </el-select>
      <template #actions><el-button @click="fetchList">刷新</el-button></template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="nickname" label="评论人" min-width="120" />
      <el-table-column prop="content" label="内容" min-width="260" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" min-width="150" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button text type="success" @click="handleAudit(row, 1)">通过</el-button>
          <el-button text type="warning" @click="openReject(row)">驳回</el-button>
          <el-button text type="danger" @click="handleAudit(row, 2, '垃圾评论')">垃圾</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="rejectVisible" title="驳回评论" width="420px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入驳回原因" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="warning" @click="doReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * @file B-14 评论审核
 * @desc 评论通过、驳回与标记垃圾
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { auditComment, getAdminComments } from '@/api/commentApi'
import BaseSearch from '@/components/BaseSearch.vue'

/** 状态文案 */
const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const status = ref(null)
const list = ref([])
const loading = ref(false)
const rejectVisible = ref(false)
const rejectReason = ref('')
const pendingRow = ref(null)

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
 * @param {number} targetStatus 目标状态
 * @param {string} reason 驳回原因
 * @returns {void}
 */
function handleAudit(row, targetStatus, reason) {
  auditComment(row.id, targetStatus, reason || '').then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '审核失败'); return }
    ElMessage.success('审核完成')
    fetchList()
  }).catch(() => { ElMessage.error('审核失败') })
}

/** 打开驳回弹窗 */
function openReject(row) { pendingRow.value = row; rejectReason.value = ''; rejectVisible.value = true }

/** 执行驳回 */
function doReject() {
  handleAudit(pendingRow.value, 2, rejectReason.value.trim() || '不符合社区规范')
  rejectVisible.value = false
}

/**
 * 状态文本
 * @param {number} value 状态码
 * @returns {string} 文本
 */
function statusText(value) { return STATUS_TEXT[value] || '未知' }
</script>

<style scoped>
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>

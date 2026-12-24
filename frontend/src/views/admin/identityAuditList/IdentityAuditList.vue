<template>
  <div class="admin-page">
    <h1 class="page-title">实名认证审核列表</h1>
    <p class="page-desc">筛选待审与已审核实名记录，查看识别信息、置信度并执行单条审核。</p>
    <BaseSearch>
      <el-select v-model="status" placeholder="全部状态" clearable @change="fetchList">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已驳回" :value="2" />
      </el-select>
      <template #actions><el-button @click="fetchList">刷新</el-button></template>
    </BaseSearch>
    <el-table :data="filteredList" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="realName" label="真实姓名" min-width="120" />
      <el-table-column prop="confidence" label="置信度" min-width="100" />
      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" min-width="160" />
      <el-table-column label="操作" min-width="220">
        <template #default="{ row }">
          <el-button text type="primary" @click="goDetail(row.id)">图片 / 记录</el-button>
          <el-button text type="success" @click="handleAudit(row, 1)">通过</el-button>
          <el-button text type="danger" @click="openReject(row)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="rejectVisible" title="驳回实名认证" width="420px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入驳回原因" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="doReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * @file IdentityAuditList 实名审核列表
 * @desc 实名认证记录筛选、单条审核与详情跳转
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { auditIdentity, getIdentityAudits } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'

const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const router = useRouter()
const status = ref(null)
const list = ref([])
const loading = ref(false)
const rejectVisible = ref(false)
const rejectReason = ref('')
const pendingRow = ref(null)

/** 按状态过滤 */
const filteredList = computed(() => status.value === null ? list.value : list.value.filter((r) => r.status === status.value))

onMounted(fetchList)

/** 拉取审核列表 */
function fetchList() {
  loading.value = true
  return getIdentityAudits().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取审核列表失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取审核列表失败') }).finally(() => { loading.value = false })
}

/**
 * 审核单条记录
 * @param {Object} row 记录行
 * @param {number} targetStatus 目标状态
 * @param {string} reason 驳回原因
 * @returns {void}
 */
function handleAudit(row, targetStatus, reason) {
  auditIdentity(row.id, { status: targetStatus, reason: reason || '' }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '审核失败'); return }
    ElMessage.success('审核完成')
    fetchList()
  }).catch(() => { ElMessage.error('审核失败') })
}

/** 打开驳回弹窗 */
function openReject(row) { pendingRow.value = row; rejectReason.value = ''; rejectVisible.value = true }

/** 执行驳回 */
function doReject() {
  handleAudit(pendingRow.value, 2, rejectReason.value.trim() || '材料不符合要求')
  rejectVisible.value = false
}

/**
 * 跳转图片与审核记录页
 * @param {number} id 实名记录 ID
 * @returns {void}
 */
function goDetail(id) { router.push({ path: '/admin/identity-image-viewer', query: { id } }) }

/**
 * 状态文本
 * @param {number} value 状态码
 * @returns {string} 文本
 */
function statusText(value) { return STATUS_TEXT[value] || '未知' }
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1120px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>
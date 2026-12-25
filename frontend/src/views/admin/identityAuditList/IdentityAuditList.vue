<template>
  <div class="admin-page">
    <h1 class="page-title">实名认证审核</h1>
    <p class="page-desc">筛选待审与已审核实名记录，查看证件图片、OCR 记录并执行单条审核。</p>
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
      <el-table-column prop="status" label="状态" min-width="100" align="center">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" min-width="160" />
      <el-table-column label="操作" min-width="220">
        <template #default="{ row }">
          <el-button text type="primary" @click="openDetail(row.id)">图片 / 记录</el-button>
          <el-button text type="success" @click="handleAudit(row, 1)">通过</el-button>
          <el-button text type="danger" @click="openReject(row)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BaseEmptyState v-if="!loading && filteredList.length === 0" description="暂无实名认证记录" />

    <!-- 证件图片与 OCR 审核记录合并弹窗 -->
    <el-dialog v-model="detailVisible" title="实名详情与审核记录" width="760px" append-to-body>
      <div v-loading="detailLoading">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="真实姓名">{{ detailIdentity.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核状态">{{ statusText(detailIdentity.status) }}</el-descriptions-item>
          <el-descriptions-item label="识别置信度">{{ detailIdentity.confidence ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ formatDate(detailIdentity.createTime) }}</el-descriptions-item>
          <el-descriptions-item v-if="detailIdentity.rejectReason" label="驳回原因" :span="2">
            {{ detailIdentity.rejectReason }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="img-grid">
          <div class="img-box">
            <p class="img-label">证件正面</p>
            <img v-if="detailIdentity.frontImage" :src="detailIdentity.frontImage" alt="证件正面" />
            <BaseEmptyState v-else description="无正面图片" />
          </div>
          <div class="img-box">
            <p class="img-label">证件反面</p>
            <img v-if="detailIdentity.backImage" :src="detailIdentity.backImage" alt="证件反面" />
            <BaseEmptyState v-else description="无反面图片" />
          </div>
        </div>

        <h3 class="ocr-title">近期 OCR 识别记录</h3>
        <el-table :data="ocrRecords" :header-cell-style="{ textAlign: 'center' }">
          <el-table-column type="index" width="80" label="序号" align="center" />
          <el-table-column prop="id" label="记录 ID" min-width="90" />
          <el-table-column prop="confidence" label="置信度" min-width="100" />
          <el-table-column prop="costMs" label="耗时(ms)" min-width="100" />
          <el-table-column prop="needReview" label="需复核" min-width="90">
            <template #default="{ row }">{{ row.needReview === 1 ? '是' : '否' }}</template>
          </el-table-column>
          <el-table-column prop="createTime" label="识别时间" min-width="160" />
        </el-table>
        <BaseEmptyState v-if="ocrRecords.length === 0" description="暂无 OCR 识别记录" />
      </div>
    </el-dialog>

    <el-dialog v-model="rejectVisible" title="驳回实名认证" width="420px" append-to-body>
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
 * @desc 整合实名认证记录筛选、证件图片查看、OCR 审核记录弹窗与单条审核
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { auditIdentity, getIdentityAudits, getIdentityDetail } from '@/api/manageApi'
import { formatDate } from '@/utils/format'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const route = useRoute()
const status = ref(null)
const list = ref([])
const loading = ref(false)
const rejectVisible = ref(false)
const rejectReason = ref('')
const pendingRow = ref(null)

// 详情弹窗状态
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailIdentity = ref({})
const ocrRecords = ref([])

/** 按状态过滤 */
const filteredList = computed(() => {
  if (status.value === null) return list.value
  return list.value.filter((r) => r.status === status.value)
})

onMounted(() => {
  fetchList()
  if (route.query.id) openDetail(Number(route.query.id))
})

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
 * 打开实名图片与 OCR 审核记录弹窗
 * @param {number} id 实名记录 ID
 * @returns {void}
 */
function openDetail(id) {
  detailVisible.value = true
  detailLoading.value = true
  getIdentityDetail(id).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '加载详情失败'); return }
    detailIdentity.value = res.data?.identity || {}
    ocrRecords.value = res.data?.ocrRecords || []
  }).catch(() => { ElMessage.error('加载详情失败') }).finally(() => { detailLoading.value = false })
}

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

.img-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin: 16px 0;
}

.img-box {
  text-align: center;

  img {
    max-width: 100%;
    max-height: 220px;
    border-radius: 6px;
    border: 1px solid var(--blog-border);
  }
}

.img-label {
  margin: 0 0 8px;
  font-weight: 600;
}

.ocr-title {
  margin: 16px 0 12px;
  font-size: 15px;
}

@media (max-width: 768px) {
  .img-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>

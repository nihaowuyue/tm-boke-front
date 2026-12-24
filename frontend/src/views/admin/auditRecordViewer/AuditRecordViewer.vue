<template>
  <div class="admin-page">
    <h1 class="page-title">审核记录查看</h1>
    <p class="page-desc">查看实名审核结果与 OCR 识别记录（审核人、时间、结果、置信度）。</p>
    <div class="glass-card box">
      <el-select v-model="recordId" placeholder="选择实名记录" filterable class="fill-width-gap" @change="loadDetail">
        <el-option v-for="item in records" :key="item.id" :label="`#${item.id} ${item.username} ${item.realName}`" :value="item.id" />
      </el-select>
      <template v-if="detail.identity">
        <h3>审核结果</h3>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="状态">{{ statusText(detail.identity.status) }}</el-descriptions-item>
          <el-descriptions-item label="置信度">{{ detail.identity.confidence }}</el-descriptions-item>
          <el-descriptions-item label="驳回原因">{{ detail.identity.rejectReason || '无' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ formatDate(detail.identity.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </template>
      <h3 class="ocr-title">OCR 识别记录</h3>
      <el-table :data="detail.ocrRecords || []" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="confidence" label="置信度" min-width="100" />
        <el-table-column prop="costMs" label="耗时(ms)" min-width="100" />
        <el-table-column prop="needReview" label="人工复核" min-width="100">
          <template #default="{ row }">{{ row.needReview === 1 ? '需要' : '不需要' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="识别时间" min-width="160" />
      </el-table>
      <BaseEmptyState v-if="detail.identity && !(detail.ocrRecords || []).length" description="暂无 OCR 识别记录" />
    </div>
  </div>
</template>

<script setup>
/**
 * @file AuditRecordViewer 审核记录查看
 * @desc 展示实名审核结果与 OCR 识别历史
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getIdentityAudits, getIdentityDetail } from '@/api/manageApi'
import { formatDate } from '@/utils/format'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const records = ref([])
const recordId = ref(null)
const detail = reactive({ identity: null, ocrRecords: [] })

onMounted(() => {
  getIdentityAudits().then((res) => {
    if (res?.code == 1) {
      records.value = res.data || []
      if (records.value.length) {
        recordId.value = records.value[0].id
        loadDetail()
      }
    }
  }).catch(() => {})
})

/** 加载审核记录详情 */
function loadDetail() {
  if (!recordId.value) return
  getIdentityDetail(recordId.value).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '加载失败'); return }
    detail.identity = res.data?.identity || null
    detail.ocrRecords = res.data?.ocrRecords || []
  }).catch(() => { ElMessage.error('加载失败') })
}

/**
 * 状态文本
 * @param {number} value 状态码
 * @returns {string} 文本
 */
function statusText(value) { return STATUS_TEXT[value] || '未知' }
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.box { padding: 24px; }
.ocr-title { margin-top: 24px; }
</style>
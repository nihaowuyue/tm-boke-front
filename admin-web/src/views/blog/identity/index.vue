<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="用户名或真实姓名" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="审核状态">
        <el-select v-model="queryParams.status" class="query-select" placeholder="全部状态" clearable>
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="用户名" prop="username" min-width="130" align="center" />
      <el-table-column label="真实姓名" prop="realName" min-width="120" align="center" />
      <el-table-column label="邮箱" prop="email" min-width="190" align="center" show-overflow-tooltip />
      <el-table-column label="OCR 最低置信度" min-width="130" align="center">
        <template #default="scope">{{ scope.row.confidence ?? 0 }}%</template>
      </el-table-column>
      <el-table-column label="状态" min-width="100" align="center">
        <template #default="scope">
          <el-tag :type="statusTagType(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" min-width="170" align="center">
        <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="200" align="center">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="openDetail(scope.row)" v-hasPermi="['blog:identity:query']">详情/审核</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog v-model="detailOpen" title="实名认证审核详情" width="860px" append-to-body>
      <div v-loading="detailLoading">
        <template v-if="detail.identity">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="用户名">{{ detail.identity.username }}</el-descriptions-item>
            <el-descriptions-item label="真实姓名">{{ detail.identity.realName }}</el-descriptions-item>
            <el-descriptions-item label="身份证号" :span="2">{{ detail.identity.idCard }}</el-descriptions-item>
            <el-descriptions-item label="当前状态">
              <el-tag :type="statusTagType(detail.identity.status)">{{ statusLabel(detail.identity.status) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="OCR 置信度">{{ detail.identity.confidence }}%</el-descriptions-item>
          </el-descriptions>

          <div class="image-section">
            <div class="sub-title">证件照片（点击可放大查看）</div>
            <div class="image-grid">
              <div class="image-item">
                <p>身份证人像面</p>
                <el-image v-if="detail.identity.frontImage" :src="detail.identity.frontImage" fit="contain" class="id-image" :preview-src-list="[detail.identity.frontImage, detail.identity.backImage].filter(Boolean)" preview-teleported />
                <span v-else>未上传</span>
              </div>
              <div class="image-item">
                <p>身份证国徽面</p>
                <el-image v-if="detail.identity.backImage" :src="detail.identity.backImage" fit="contain" class="id-image" :preview-src-list="[detail.identity.frontImage, detail.identity.backImage].filter(Boolean)" preview-teleported />
                <span v-else>未上传</span>
              </div>
            </div>
          </div>

          <div class="audit-section" v-if="detail.identity.status !== 1">
            <el-form label-width="90px">
              <el-form-item label="审核结果">
                <el-radio-group v-model="auditStatus">
                  <el-radio :value="1">审核通过</el-radio>
                  <el-radio :value="2">驳回申请</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item v-if="auditStatus === 2" label="驳回原因" required>
                <el-input v-model="auditReason" type="textarea" :rows="3" placeholder="填写原因后展示给申请人" />
              </el-form-item>
            </el-form>
          </div>

          <div class="ocr-section">
            <div class="sub-title">近期 OCR 识别记录（最多10条）</div>
            <el-table :data="detail.ocrRecords || []" :header-cell-style="{ textAlign: 'center' }">
              <el-table-column label="置信度" prop="confidence" min-width="110" align="center" />
              <el-table-column label="耗时(ms)" prop="costMs" min-width="110" align="center" />
              <el-table-column label="需人工复核" min-width="120" align="center">
                <template #default="scope">{{ scope.row.needReview === 1 ? '是' : '否' }}</template>
              </el-table-column>
              <el-table-column label="识别时间" min-width="180" align="center">
                <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
              </el-table-column>
            </el-table>
          </div>
        </template>
      </div>
      <template #footer>
        <el-button v-if="detail.identity && detail.identity.status !== 1" type="primary" @click="submitAudit" v-hasPermi="['blog:identity:audit']">提交审核结果</el-button>
        <el-button @click="detailOpen = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogIdentity">
/**
 * @file 实名认证审核页面
 * @desc 实名列表筛选、证件正反面与身份证号查看、近期 OCR 记录与人工审核
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getIdentityList, getIdentityDetail, auditIdentity } from '@/api/blog/user'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined })

const detailOpen = ref(false)
const detailLoading = ref(false)
const detail = reactive({ identity: null, ocrRecords: [] })
const auditStatus = ref(1)
const auditReason = ref('')
const currentDetailId = ref(null)

/**
 * 实名状态文案
 * @param {number} status 状态值
 * @returns {string} 文案
 */
function statusLabel(status) {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || String(status)
}

/**
 * 状态标签颜色
 * @param {number} status 状态值
 * @returns {string} tag type
 */
function statusTagType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

/** 加载实名申请分页 */
function getList() {
  loading.value = true
  getIdentityList(queryParams).then((res) => {
    list.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 执行查询 */
function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

/** 重置查询 */
function handleReset() {
  queryParams.keyword = ''
  queryParams.status = undefined
  handleQuery()
}

/**
 * 打开实名详情弹窗并加载证件图与 OCR 记录
 * @param {object} row 列表行
 */
function openDetail(row) {
  currentDetailId.value = row.id
  detail.identity = null
  detail.ocrRecords = []
  auditStatus.value = 1
  auditReason.value = ''
  detailOpen.value = true
  detailLoading.value = true
  getIdentityDetail(row.id).then((res) => {
    detail.identity = res.data?.identity || null
    detail.ocrRecords = res.data?.ocrRecords || []
    detailLoading.value = false
  }).catch(() => {
    detailLoading.value = false
  })
}

/** 提交实名审核 */
function submitAudit() {
  if (auditStatus.value === 2 && !auditReason.value.trim()) {
    proxy.$modal.msgWarning('驳回时必须填写驳回原因')
    return
  }
  auditIdentity(currentDetailId.value, { status: auditStatus.value, reason: auditReason.value.trim() }).then(() => {
    proxy.$modal.msgSuccess('审核提交成功')
    detailOpen.value = false
    getList()
  }).catch(() => {})
}

onMounted(getList)
</script>

<style lang="scss" scoped>
.query-input {
  width: 220px;
}
.query-select {
  width: 150px;
}
.sub-title {
  margin: 16px 0 10px;
  font-weight: 600;
}
.image-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.image-item p {
  margin: 0 0 8px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
.id-image {
  width: 100%;
  height: 220px;
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  background: var(--el-fill-color-lighter);
}
.audit-section {
  margin-top: 8px;
  padding: 12px 12px 0;
  background: var(--el-fill-color-light);
  border-radius: 4px;
}
</style>

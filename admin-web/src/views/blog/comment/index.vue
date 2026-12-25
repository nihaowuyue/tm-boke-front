<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="评论内容或昵称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="评论状态">
        <el-select v-model="queryParams.status" class="query-select" placeholder="全部状态" clearable>
          <el-option label="展示中" :value="1" />
          <el-option label="已下架" :value="2" />
          <el-option label="已撤回" :value="3" />
          <el-option label="已删除" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="文章标题" prop="articleTitle" min-width="180" align="center" show-overflow-tooltip />
      <el-table-column label="评论人" prop="nickname" min-width="120" align="center" />
      <el-table-column label="评论内容" prop="content" min-width="280" align="center" show-overflow-tooltip />
      <el-table-column label="状态" min-width="100" align="center">
        <template #default="scope">
          <el-tag :type="statusTagType(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="评论时间" min-width="170" align="center">
        <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="290" align="center">
        <template #default="scope">
          <el-button link type="primary" @click="openReplyDialog(scope.row)" v-hasPermi="['blog:comment:reply']">回复</el-button>
          <el-button v-if="scope.row.status === 1" link type="warning" @click="openTakedownDialog(scope.row)" v-hasPermi="['blog:comment:audit']">下架</el-button>
          <el-button v-if="scope.row.status === 2" link type="success" @click="handleRestore(scope.row)" v-hasPermi="['blog:comment:audit']">恢复</el-button>
          <el-button v-if="scope.row.status === 1 || scope.row.status === 2" link type="danger" @click="handleDelete(scope.row)" v-hasPermi="['blog:comment:remove']">删除</el-button>
          <el-button link type="info" @click="openHistoryDialog(scope.row)" v-hasPermi="['blog:comment:query']">记录</el-button>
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

    <el-dialog v-model="replyOpen" title="回复评论" width="540px" append-to-body>
      <p class="quote-box">原评论（{{ replyRow.nickname }}）：{{ replyRow.content }}</p>
      <el-input v-model="replyContent" type="textarea" :rows="5" placeholder="输入管理员回复内容，提交后直接在前台展示" />
      <template #footer>
        <el-button type="primary" @click="submitReply">提交回复</el-button>
        <el-button @click="replyOpen = false">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="takedownOpen" title="下架评论" width="480px" append-to-body>
      <el-input v-model="takedownReason" type="textarea" :rows="4" placeholder="请输入下架原因（选填，将展示在评论历史中）" />
      <template #footer>
        <el-button type="warning" @click="submitTakedown">确认下架</el-button>
        <el-button @click="takedownOpen = false">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="historyOpen" title="评论操作记录" width="640px" append-to-body>
      <el-timeline>
        <el-timeline-item v-for="(item, index) in historyList" :key="index" :timestamp="item.createTime">
          <div class="history-line">{{ item.actionText }}（操作人：{{ item.operator }}）</div>
          <div class="history-detail">{{ item.detail }}</div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="!historyList.length" description="暂无操作记录" :image-size="80" />
    </el-dialog>
  </div>
</template>

<script setup name="BlogComment">
/**
 * @file 博客评论管理页面
 * @desc 评论分页筛选、回复、下架/恢复、逻辑删除与操作历史查看
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getCommentList, takedownComment, restoreComment, deleteComment, replyComment, getCommentHistory } from '@/api/blog/comment'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined })

const replyOpen = ref(false)
const replyRow = reactive({ id: null, nickname: '', content: '' })
const replyContent = ref('')

const takedownOpen = ref(false)
const takedownRowId = ref(null)
const takedownReason = ref('')

const historyOpen = ref(false)
const historyList = ref([])

/**
 * 评论状态文案
 * @param {number} status 状态码
 * @returns {string} 文案
 */
function statusLabel(status) {
  const map = { 1: '展示中', 2: '已下架', 3: '已撤回', 4: '已删除' }
  return map[status] || String(status)
}

/**
 * 状态对应标签颜色
 * @param {number} status 状态码
 * @returns {string} tag type
 */
function statusTagType(status) {
  const map = { 1: 'success', 2: 'warning', 3: 'info', 4: 'danger' }
  return map[status] || 'info'
}

/** 加载评论分页列表 */
function getList() {
  loading.value = true
  getCommentList(queryParams).then((res) => {
    list.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 执行搜索 */
function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

/** 重置筛选 */
function handleReset() {
  queryParams.keyword = ''
  queryParams.status = undefined
  handleQuery()
}

/**
 * 打开回复弹窗
 * @param {object} row 评论行
 */
function openReplyDialog(row) {
  Object.assign(replyRow, row)
  replyContent.value = ''
  replyOpen.value = true
}

/** 提交回复 */
function submitReply() {
  if (!replyContent.value.trim()) {
    proxy.$modal.msgWarning('请输入回复内容')
    return
  }
  replyComment(replyRow.id, replyContent.value.trim()).then(() => {
    proxy.$modal.msgSuccess('回复成功')
    replyOpen.value = false
    getList()
  }).catch(() => {})
}

/**
 * 打开下架弹窗
 * @param {object} row 评论行
 */
function openTakedownDialog(row) {
  takedownRowId.value = row.id
  takedownReason.value = ''
  takedownOpen.value = true
}

/** 提交下架 */
function submitTakedown() {
  takedownComment(takedownRowId.value, takedownReason.value.trim()).then(() => {
    proxy.$modal.msgSuccess('已下架')
    takedownOpen.value = false
    getList()
  }).catch(() => {})
}

/**
 * 恢复评论展示
 * @param {object} row 评论行
 */
function handleRestore(row) {
  proxy.$modal.confirm('确认恢复该评论在前台的展示吗？').then(() => {
    return restoreComment(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess('已恢复展示')
    getList()
  }).catch(() => {})
}

/**
 * 删除评论
 * @param {object} row 评论行
 */
function handleDelete(row) {
  proxy.$modal.confirm('确认删除该评论吗？删除为逻辑删除并保留历史记录。').then(() => {
    return deleteComment(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  }).catch(() => {})
}

/**
 * 查看评论操作历史
 * @param {object} row 评论行
 */
function openHistoryDialog(row) {
  historyList.value = []
  getCommentHistory(row.id).then((res) => {
    historyList.value = res.data || []
    historyOpen.value = true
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
.quote-box {
  margin: 0 0 12px;
  padding: 10px 12px;
  background: var(--el-fill-color-light);
  border-radius: 4px;
  font-size: 13px;
  line-height: 1.6;
}
.history-line {
  font-weight: 500;
}
.history-detail {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  margin-top: 4px;
}
</style>

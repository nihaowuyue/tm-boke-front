<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="留言内容或昵称" clearable @keyup.enter="handleQuery" />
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
      <el-table-column label="昵称" prop="nickname" min-width="130" align="center" />
      <el-table-column label="留言内容" prop="content" min-width="320" align="center" show-overflow-tooltip />
      <el-table-column label="状态" min-width="100" align="center">
        <template #default="scope">
          <el-tag :type="statusTagType(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="留言时间" min-width="170" align="center">
        <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="200" align="center">
        <template #default="scope">
          <el-button link type="success" @click="handleAudit(scope.row, 1)" v-hasPermi="['blog:guestbook:audit']">通过</el-button>
          <el-button link type="danger" @click="handleAudit(scope.row, 2)" v-hasPermi="['blog:guestbook:audit']">驳回</el-button>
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
  </div>
</template>

<script setup name="BlogGuestbook">
/**
 * @file 留言板审核页面
 * @desc 查看前台留言板内容并执行通过/驳回审核
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getGuestbookList, auditGuestbook } from '@/api/blog/operation'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined })

/**
 * 留言状态文案
 * @param {number} status 状态值
 * @returns {string} 文案
 */
function statusLabel(status) {
  const map = { 0: '待审核', 1: '已通过', 2: '已驳回' }
  return map[status] || '未知'
}

/**
 * 状态标签颜色
 * @param {number} status 状态值
 * @returns {string} Element Plus tag type
 */
function statusTagType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

/** 加载留言分页列表 */
function getList() {
  loading.value = true
  getGuestbookList(queryParams).then((res) => {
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
 * 审核留言（1通过 2驳回）
 * @param {object} row 留言行
 * @param {number} status 目标状态
 */
function handleAudit(row, status) {
  const actionText = status === 1 ? '通过' : '驳回'
  proxy.$modal.confirm(`确认${actionText}该条留言吗？`).then(() => {
    return auditGuestbook(row.id, status)
  }).then(() => {
    proxy.$modal.msgSuccess('审核完成')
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
</style>

<template>
  <div class="admin-page">
    <h1 class="page-title">发布控制</h1>
    <p class="page-desc">对文章执行立即发布、下线操作，并可预览前台页面。</p>
    <BaseSearch>
      <el-select v-model="query.status" placeholder="全部状态" clearable @change="handleSearch">
        <el-option label="草稿" :value="0" />
        <el-option label="已发布" :value="1" />
        <el-option label="已下线" :value="2" />
      </el-select>
      <el-input v-model="keywordInput" placeholder="标题关键词" clearable @keyup.enter="handleSearch" />
      <template #actions>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="publishedAt" label="发布时间" min-width="160" />
      <el-table-column label="操作" min-width="230">
        <template #default="{ row }">
          <el-button text type="primary" @click="changeStatus(row, 1)">发布</el-button>
          <el-button text type="warning" @click="changeStatus(row, 2)">下线</el-button>
          <el-button text @click="preview(row.id)">前台预览</el-button>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />
  </div>
</template>

<script setup>
/**
 * @file PublishControl 发布控制
 * @desc 文章发布、下线与前台预览
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminArticleList, updateArticleStatus } from '@/api/articleApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BasePagination from '@/components/BasePagination.vue'

/** 状态文案 */
const STATUS_TEXT = { 0: '草稿', 1: '已发布', 2: '已下线' }
const query = reactive({ page: 1, pageSize: 10, status: null })
const keywordInput = ref('')
const list = ref([])
const total = ref(0)
const loading = ref(false)

onMounted(fetchList)

/** 拉取文章列表 */
function fetchList() {
  loading.value = true
  return getAdminArticleList({ ...query, keyword: keywordInput.value.trim() || null }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取文章失败')
      return
    }
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  }).catch(() => {
    ElMessage.error('获取文章失败')
  }).finally(() => {
    loading.value = false
  })
}

/** 查询 */
function handleSearch() { query.page = 1; fetchList() }

/** 重置 */
function handleReset() { query.status = null; keywordInput.value = ''; handleSearch() }

/**
 * 变更发布状态
 * @param {Object} row 文章行
 * @param {number} status 目标状态
 * @returns {void}
 */
function changeStatus(row, status) {
  updateArticleStatus(row.id, status).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '状态更新失败')
      return
    }
    ElMessage.success('状态已更新')
    fetchList()
  }).catch(() => {
    ElMessage.error('状态更新失败')
  })
}

/**
 * 预览前台文章
 * @param {number} id 文章 ID
 * @returns {void}
 */
function preview(id) { window.open(`/article/${id}`, '_blank') }

/**
 * 分页变化
 * @param {number} page 页码
 * @param {number} pageSize 每页条数
 * @returns {void}
 */
function handlePageChange(page, pageSize) { query.page = page; query.pageSize = pageSize || 10; fetchList() }

/**
 * 状态文本
 * @param {number} status 状态
 * @returns {string} 文本
 */
function statusText(status) { return STATUS_TEXT[status] || '未知' }
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>
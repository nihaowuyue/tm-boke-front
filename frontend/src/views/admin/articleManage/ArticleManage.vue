<template>
  <div class="admin-article-page">
    <BaseSearch>
      <el-select v-model="query.status" placeholder="全部状态" clearable>
        <el-option label="草稿" :value="0" />
        <el-option label="已发布" :value="1" />
        <el-option label="已下线" :value="2" />
      </el-select>
      <el-select v-model="query.categoryId" placeholder="全部分类" clearable>
        <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-input v-model="keywordInput" placeholder="标题关键词" clearable @keyup.enter="handleSearch" />
      <template #actions>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="primary" @click="goCreate">新增文章</el-button>
      </template>
    </BaseSearch>

    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column prop="categoryName" label="分类" min-width="100" />
      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column prop="viewCount" label="阅读数" min-width="90" />
      <el-table-column prop="publishedAt" label="发布时间" min-width="150" />
      <el-table-column label="操作" min-width="180">
        <template #default="{ row }">
          <el-button text type="primary" @click="goEdit(row.id)">编辑</el-button>
          <el-button text type="primary" @click="handleStatus(row)">{{ row.status === 1 ? '下线' : '发布' }}</el-button>
          <el-button text type="danger" @click="openDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />
    <BaseConfirmDialog v-model="deleteVisible" title="删除确认" content="确定删除该文章吗？" @confirm="handleDelete" />
  </div>
</template>

<script setup>
/**
 * @file ArticleManage 后台文章列表
 * @desc 状态、分类、关键词筛选，发布/下线/删除操作
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { deleteArticle, getAdminArticleList, updateArticleStatus } from '@/api/articleApi'
import { getCategories } from '@/api/metaApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BasePagination from '@/components/BasePagination.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'

/** 文章状态展示文本 */
const STATUS_TEXT = { 0: '草稿', 1: '已发布', 2: '已下线' }

const router = useRouter()
const query = reactive({ page: 1, pageSize: 10, status: null, categoryId: null })
const keywordInput = ref('')
const list = ref([])
const total = ref(0)
const categories = ref([])
const loading = ref(false)
const deleteVisible = ref(false)
const pendingDeleteId = ref(null)

onMounted(() => {
  fetchList()
  getCategories().then((res) => {
    if (res?.code == 1) {
      categories.value = res.data || []
    }
  }).catch(() => {})
})

/**
 * 拉取后台文章列表
 * @returns {void}
 */
function fetchList() {
  loading.value = true
  return getAdminArticleList({
    page: query.page,
    pageSize: query.pageSize,
    status: query.status,
    categoryId: query.categoryId,
    keyword: keywordInput.value.trim() || null
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取文章列表失败')
      return
    }
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  }).catch(() => {
    ElMessage.error('获取文章列表失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 查询
 * @returns {void}
 */
function handleSearch() {
  query.page = 1
  fetchList()
}

/**
 * 重置查询
 * @returns {void}
 */
function handleReset() {
  query.status = null
  query.categoryId = null
  keywordInput.value = ''
  handleSearch()
}

/**
 * 跳转新建
 * @returns {void}
 */
function goCreate() {
  router.push('/admin/articles/edit')
}

/**
 * 跳转编辑
 * @param {number} id 文章 ID
 * @returns {void}
 */
function goEdit(id) {
  router.push({ path: '/admin/articles/edit', query: { id } })
}

/**
 * 发布或下线
 * @param {Object} row 表格行
 * @returns {void}
 */
function handleStatus(row) {
  const status = row.status === 1 ? 2 : 1
  updateArticleStatus(row.id, status).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '状态变更失败')
      return
    }
    ElMessage.success('状态已更新')
    fetchList()
  }).catch(() => {
    ElMessage.error('状态变更失败')
  })
}

/**
 * 打开删除确认
 * @param {number} id 文章 ID
 * @returns {void}
 */
function openDelete(id) {
  pendingDeleteId.value = id
  deleteVisible.value = true
}

/**
 * 删除文章
 * @returns {void}
 */
function handleDelete() {
  if (!pendingDeleteId.value) {
    return
  }
  deleteArticle(pendingDeleteId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '删除失败')
      return
    }
    ElMessage.success('删除成功')
    fetchList()
  }).catch(() => {
    ElMessage.error('删除失败')
  })
}

/**
 * 分页变化
 * @param {number} page 新页码
 * @param {number} pageSize 新每页条数
 * @returns {void}
 */
function handlePageChange(page, pageSize) {
  query.page = page
  query.pageSize = pageSize
  fetchList()
}

/**
 * 状态文本
 * @param {number} status 状态值
 * @returns {string} 展示文本
 */
function statusText(status) {
  return STATUS_TEXT[status] || '未知'
}
</script>
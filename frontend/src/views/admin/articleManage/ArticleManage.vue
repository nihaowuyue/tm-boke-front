<template>
  <div class="admin-article-page">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="文章列表" name="list">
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
            <el-button @click="importDialogVisible = true">导入导出</el-button>
          </template>
        </BaseSearch>

        <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
          <el-table-column type="index" width="80" label="序号" align="center" />
          <el-table-column prop="title" label="标题" min-width="200" />
          <el-table-column prop="categoryName" label="分类" min-width="100" />
          <el-table-column prop="status" label="状态" min-width="100" align="center">
            <template #default="{ row }">{{ statusText(row.status) }}</template>
          </el-table-column>
          <el-table-column prop="viewCount" label="阅读数" min-width="90" />
          <el-table-column prop="publishedAt" label="发布时间" min-width="150" />
          <el-table-column label="操作" min-width="260">
            <template #default="{ row }">
              <el-button text type="primary" @click="goEdit(row.id)">编辑</el-button>
              <el-button text type="primary" @click="handleStatus(row)">{{ row.status === 1 ? '下线' : '发布' }}</el-button>
              <el-button text @click="previewRow(row)">预览</el-button>
              <el-button text type="danger" @click="openDelete(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <BaseEmptyState v-if="!loading && list.length === 0" description="暂无文章" />
        <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />
      </el-tab-pane>

      <el-tab-pane label="回收站" name="trash">
        <el-table :data="trashList" v-loading="trashLoading" :header-cell-style="{ textAlign: 'center' }">
          <el-table-column type="index" width="80" label="序号" align="center" />
          <el-table-column prop="title" label="标题" min-width="220" />
          <el-table-column prop="updateTime" label="下线时间" min-width="160" />
          <el-table-column label="操作" min-width="200">
            <template #default="{ row }">
              <el-button text type="primary" @click="handleRestore(row.id)">恢复</el-button>
              <el-button text type="danger" @click="openPurge(row.id)">彻底删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <BaseEmptyState v-if="!trashLoading && trashList.length === 0" description="回收站为空" />
      </el-tab-pane>
    </el-tabs>

    <!-- 文章批量导入导出弹窗 -->
    <el-dialog v-model="importDialogVisible" title="文章导入导出" width="640px" append-to-body>
      <div class="io-section">
        <el-button type="primary" :loading="exporting" @click="handleExport">导出全部文章 JSON</el-button>
        <p class="io-hint">导出全部文章为 JSON 文件，可用于备份与迁移。</p>
      </div>
      <el-divider />
      <div class="io-section">
        <p class="io-label">批量导入 JSON 数组</p>
        <el-input v-model="importText" type="textarea" :rows="6" placeholder='例如 [{"title":"标题","content":"正文","summary":"摘要"}]' />
        <div class="io-actions">
          <el-button type="primary" :loading="importing" @click="handleImport">开始导入</el-button>
        </div>
      </div>
    </el-dialog>

    <BaseConfirmDialog v-model="deleteVisible" title="删除确认" content="确定删除该文章吗？" @confirm="handleDelete" />
    <BaseConfirmDialog v-model="purgeVisible" title="彻底删除" content="彻底删除后不可恢复（同时删除关联标签、版本与评论），确定继续吗？" @confirm="doPurge" />
  </div>
</template>

<script setup>
/**
 * @file ArticleManage 后台文章管理
 * @desc 整合文章列表筛选、发布/下线/预览、回收站恢复与彻底删除、JSON 导入导出
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { deleteArticle, getAdminArticleList, updateArticleStatus } from '@/api/articleApi'
import { exportArticles, getArticleTrash, importArticles, purgeArticle, restoreArticle } from '@/api/manageApi'
import { getCategories } from '@/api/metaApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BasePagination from '@/components/BasePagination.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 文章状态展示文本 */
const STATUS_TEXT = { 0: '草稿', 1: '已发布', 2: '已下线' }

const route = useRoute()
const router = useRouter()
const activeTab = ref(route.query.tab === 'trash' ? 'trash' : 'list')

// 文章列表状态
const query = reactive({ page: 1, pageSize: 10, status: null, categoryId: null })
const keywordInput = ref('')
const list = ref([])
const total = ref(0)
const categories = ref([])
const loading = ref(false)
const deleteVisible = ref(false)
const pendingDeleteId = ref(null)

// 回收站状态
const trashList = ref([])
const trashLoading = ref(false)
const purgeVisible = ref(false)
const pendingPurgeId = ref(null)

// 导入导出状态
const importDialogVisible = ref(route.query.dialog === 'import')
const importText = ref('')
const importing = ref(false)
const exporting = ref(false)

onMounted(() => {
  fetchList()
  if (activeTab.value === 'trash') fetchTrash()
  getCategories().then((res) => {
    if (res?.code == 1) categories.value = res.data || []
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

/** 拉取回收站列表 */
function fetchTrash() {
  trashLoading.value = true
  return getArticleTrash().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取回收站失败')
      return
    }
    trashList.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取回收站失败')
  }).finally(() => {
    trashLoading.value = false
  })
}

/**
 * 切换页签时加载对应数据
 * @param {string} tabName 页签名称
 * @returns {void}
 */
function handleTabChange(tabName) {
  if (tabName === 'trash') fetchTrash()
  if (tabName === 'list') fetchList()
}

/** 查询 */
function handleSearch() {
  query.page = 1
  fetchList()
}

/** 重置查询 */
function handleReset() {
  query.status = null
  query.categoryId = null
  keywordInput.value = ''
  handleSearch()
}

/** 跳转新建文章 */
function goCreate() {
  router.push('/admin/articles/edit')
}

/**
 * 跳转编辑文章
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
 * 新窗口预览前台文章页，hash 路由下使用 router.resolve 生成正确地址
 * @param {Object} row 文章行
 * @returns {void}
 */
function previewRow(row) {
  const { href } = router.resolve({ path: `/article/${row.id}` })
  window.open(href, '_blank')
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

/** 删除文章 */
function handleDelete() {
  if (!pendingDeleteId.value) return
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
 * 恢复回收站文章为发布状态
 * @param {number} id 文章 ID
 * @returns {void}
 */
function handleRestore(id) {
  restoreArticle(id).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '恢复失败')
      return
    }
    ElMessage.success('文章已恢复发布')
    fetchTrash()
  }).catch(() => {
    ElMessage.error('恢复失败')
  })
}

/**
 * 打开彻底删除确认框
 * @param {number} id 文章 ID
 * @returns {void}
 */
function openPurge(id) {
  pendingPurgeId.value = id
  purgeVisible.value = true
}

/** 执行彻底删除 */
function doPurge() {
  purgeArticle(pendingPurgeId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '删除失败')
      return
    }
    ElMessage.success('已彻底删除')
    fetchTrash()
  }).catch(() => {
    ElMessage.error('删除失败')
  })
}

/** 导出全部文章为 JSON 文件下载 */
function handleExport() {
  exporting.value = true
  exportArticles().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '导出失败')
      return
    }
    const blob = new Blob([JSON.stringify(res.data || [], null, 2)], { type: 'application/json' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = 'articles-export.json'
    link.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  }).catch(() => {
    ElMessage.error('导出失败')
  }).finally(() => {
    exporting.value = false
  })
}

/** 解析 JSON 数组并批量导入文章 */
function handleImport() {
  let items
  try {
    items = JSON.parse(importText.value)
    if (!Array.isArray(items)) throw new Error('格式错误')
  } catch (e) {
    ElMessage.error('请输入合法的 JSON 数组')
    return
  }
  importing.value = true
  importArticles(items).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '导入失败')
      return
    }
    ElMessage.success(`成功导入 ${res.data || 0} 篇文章`)
    importText.value = ''
    importDialogVisible.value = false
    fetchList()
  }).catch(() => {
    ElMessage.error('导入失败')
  }).finally(() => {
    importing.value = false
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

<style lang="scss" scoped>
.admin-article-page {
  max-width: 1200px;
  margin: 0 auto;
}

.io-section {
  margin-bottom: 8px;
}

.io-hint {
  font-size: 12px;
  color: var(--blog-text-muted);
}

.io-label {
  margin-top: 0;
  font-weight: 600;
}

.io-actions {
  margin-top: 12px;
}
</style>

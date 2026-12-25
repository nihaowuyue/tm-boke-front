<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="文章列表" name="list" />
      <el-tab-pane label="回收站" name="trash" />
    </el-tabs>

    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="标题或摘要关键字" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item v-if="activeTab === 'list'" label="分类">
        <el-select v-model="queryParams.categoryId" class="query-select" placeholder="全部分类" clearable>
          <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="activeTab === 'list'" label="状态">
        <el-select v-model="queryParams.status" class="query-select" placeholder="全部非回收站文章" clearable>
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="toolbar-row" v-if="activeTab === 'list'">
      <el-button type="primary" icon="Plus" @click="goEdit()" v-hasPermi="['blog:article:add']">新建文章</el-button>
      <el-button icon="Upload" @click="openImportDialog" v-hasPermi="['blog:article:import']">导入文章</el-button>
      <el-button icon="Download" @click="handleExport" v-hasPermi="['blog:article:export']">导出 JSON</el-button>
    </div>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="文章标题" prop="title" min-width="260" align="center" show-overflow-tooltip>
        <template #default="scope">
          <el-tag v-if="scope.row.isTop === 1" type="danger" class="inline-tag">置顶</el-tag>
          <span>{{ scope.row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column label="分类" prop="categoryName" min-width="120" align="center">
        <template #default="scope">{{ scope.row.categoryName || '未分类' }}</template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'list'" label="状态" min-width="100" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">{{ scope.row.status === 1 ? '已发布' : '草稿' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'list'" label="置顶" min-width="80" align="center">
        <template #default="scope">
          <el-switch :model-value="scope.row.isTop" :active-value="1" :inactive-value="0" @change="handleFlagChange(scope.row, 'isTop', $event)" v-hasPermi="['blog:article:edit']" />
        </template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'list'" label="推荐" min-width="80" align="center">
        <template #default="scope">
          <el-switch :model-value="scope.row.isRecommend" :active-value="1" :inactive-value="0" @change="handleFlagChange(scope.row, 'isRecommend', $event)" v-hasPermi="['blog:article:edit']" />
        </template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'list'" label="评论开关" min-width="90" align="center">
        <template #default="scope">
          <el-switch :model-value="scope.row.allowComment" :active-value="1" :inactive-value="0" @change="handleFlagChange(scope.row, 'allowComment', $event)" v-hasPermi="['blog:article:edit']" />
        </template>
      </el-table-column>
      <el-table-column label="阅读量" prop="viewCount" min-width="90" align="center" />
      <el-table-column label="评论数" prop="commentCount" min-width="90" align="center" />
      <el-table-column label="发布时间" min-width="170" align="center">
        <template #default="scope">{{ scope.row.publishedAt ? parseTime(scope.row.publishedAt) : '-' }}</template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'list'" label="操作" min-width="260" align="center">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="goEdit(scope.row.id)" v-hasPermi="['blog:article:edit']">编辑</el-button>
          <el-button v-if="scope.row.status !== 1" link type="success" icon="Promotion" @click="handleStatus(scope.row, 1)" v-hasPermi="['blog:article:status']">发布</el-button>
          <el-button v-if="scope.row.status === 1" link type="warning" icon="Bottom" @click="handleStatus(scope.row, 2)" v-hasPermi="['blog:article:status']">下线</el-button>
        </template>
      </el-table-column>
      <el-table-column v-else label="操作" min-width="200" align="center">
        <template #default="scope">
          <el-button link type="success" icon="RefreshLeft" @click="handleRestore(scope.row)" v-hasPermi="['blog:article:trash']">恢复发布</el-button>
          <el-button link type="danger" icon="Delete" @click="handlePurge(scope.row)" v-hasPermi="['blog:article:trash']">彻底删除</el-button>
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

    <el-dialog v-model="importOpen" title="批量导入文章" width="680px" append-to-body>
      <el-alert title="导入格式与导出的 JSON 一致：文章对象数组，每项至少包含非空的 title 和 content，支持 tagNames 标签数组。" type="info" :closable="false" class="import-alert" />
      <div class="import-file-row">
        <input ref="fileInputRef" type="file" accept=".json,application/json" class="file-input" @change="handleFileChange" />
      </div>
      <el-input v-model="importText" type="textarea" :rows="12" placeholder='粘贴或选择 JSON 文件，如 [{"title":"示例","content":"正文"}]' />
      <template #footer>
        <el-button type="primary" @click="submitImport">确认导入</el-button>
        <el-button @click="importOpen = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogArticle">
/**
 * @file 博客文章管理列表
 * @desc 文章分页筛选、快捷置顶/推荐开关、上下线、回收站恢复/彻底删除与 JSON 导入导出
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { saveAs } from 'file-saver'
import {
  getArticleList,
  getTrashList,
  updateArticleStatus,
  updateArticleFlags,
  restoreTrashArticle,
  purgeTrashArticle,
  exportArticles,
  importArticles
} from '@/api/blog/article'
import { getAllCategories } from '@/api/blog/taxonomy'

const { proxy } = getCurrentInstance()
const router = useRouter()
const activeTab = ref('list')
const loading = ref(false)
const list = ref([])
const total = ref(0)
const categories = ref([])
const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', categoryId: undefined, status: undefined })

const importOpen = ref(false)
const importText = ref('')
const fileInputRef = ref(null)

/** 根据当前 Tab 加载文章或回收站分页数据 */
function getList() {
  loading.value = true
  const params = { pageNum: queryParams.pageNum, pageSize: queryParams.pageSize, keyword: queryParams.keyword || undefined }
  const request = activeTab.value === 'trash' ? getTrashList(params) : getArticleList({
    ...params,
    categoryId: queryParams.categoryId,
    status: queryParams.status
  })
  request.then((res) => {
    list.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 加载分类下拉数据 */
function loadCategories() {
  getAllCategories().then((res) => {
    categories.value = res.data || []
  }).catch(() => {})
}

/** 切换文章列表 / 回收站 Tab */
function handleTabChange() {
  queryParams.pageNum = 1
  getList()
}

/** 执行搜索 */
function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

/** 重置筛选 */
function handleReset() {
  queryParams.keyword = ''
  queryParams.categoryId = undefined
  queryParams.status = undefined
  handleQuery()
}

/**
 * 跳转到文章编辑器
 * @param {number} [id] 编辑时传文章 ID，新建不传
 */
function goEdit(id) {
  router.push(id ? `/blog/article-edit/edit/${id}` : '/blog/article-edit/edit')
}

/**
 * 切换文章发布/下线状态
 * @param {object} row 文章行
 * @param {number} status 目标状态（1发布 2下线）
 */
function handleStatus(row, status) {
  const actionText = status === 1 ? '发布' : '下线'
  proxy.$modal.confirm(`确认${actionText}文章“${row.title}”吗？`).then(() => {
    return updateArticleStatus(row.id, status)
  }).then(() => {
    proxy.$modal.msgSuccess(`${actionText}成功`)
    getList()
  }).catch(() => {})
}

/**
 * 切换置顶、推荐、评论开关
 * @param {object} row 文章行
 * @param {string} field 字段名 isTop/isRecommend/allowComment
 * @param {number} value 新值 1 或 0
 */
function handleFlagChange(row, field, value) {
  const payload = { isTop: row.isTop, isRecommend: row.isRecommend, allowComment: row.allowComment }
  payload[field] = value
  updateArticleFlags(row.id, payload).then(() => {
    row[field] = value
    proxy.$modal.msgSuccess('已更新')
  }).catch(() => {})
}

/**
 * 从回收站恢复发布
 * @param {object} row 文章行
 */
function handleRestore(row) {
  proxy.$modal.confirm(`确认将“${row.title}”恢复发布吗？`).then(() => {
    return restoreTrashArticle(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess('已恢复发布')
    getList()
  }).catch(() => {})
}

/**
 * 彻底删除文章（不可恢复）
 * @param {object} row 文章行
 */
function handlePurge(row) {
  proxy.$modal.confirm(`彻底删除后无法恢复！确认彻底删除“${row.title}”及其评论和版本记录吗？`).then(() => {
    return purgeTrashArticle(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess('已彻底删除')
    getList()
  }).catch(() => {})
}

/** 导出全部文章为 JSON 文件 */
function handleExport() {
  exportArticles().then((res) => {
    const jsonText = JSON.stringify(res.data || [], null, 2)
    saveAs(new Blob([jsonText], { type: 'application/json;charset=utf-8' }), `blog-articles-${Date.now()}.json`)
  }).catch(() => {})
}

/** 打开导入弹窗 */
function openImportDialog() {
  importText.value = ''
  importOpen.value = true
}

/**
 * 读取用户选择的 JSON 文件到文本框
 * @param {Event} event input change 事件
 * @returns {void}
 */
function handleFileChange(event) {
  const file = event.target.files && event.target.files[0]
  if (!file) return
  file.text().then((text) => {
    importText.value = text
  }).catch(() => {
    proxy.$modal.msgError('文件读取失败，请重试或直接粘贴 JSON')
  })
  event.target.value = ''
}

/** 解析 JSON 并提交批量导入 */
function submitImport() {
  let items
  try {
    items = JSON.parse(importText.value)
  } catch (e) {
    proxy.$modal.msgError('JSON 格式不正确，请检查语法')
    return
  }
  if (!Array.isArray(items)) {
    proxy.$modal.msgError('导入内容必须是 JSON 数组（[...]）')
    return
  }
  importArticles(items).then((res) => {
    proxy.$modal.msgSuccess(`成功导入 ${res.data} 篇文章`)
    importOpen.value = false
    getList()
  }).catch(() => {})
}

onMounted(() => {
  loadCategories()
  getList()
})
</script>

<style lang="scss" scoped>
.query-input {
  width: 220px;
}
.query-select {
  width: 170px;
}
.toolbar-row {
  margin-bottom: 14px;
}
.inline-tag {
  margin-right: 6px;
}
.import-alert {
  margin-bottom: 12px;
}
.import-file-row {
  margin-bottom: 12px;
}
.file-input {
  font-size: 13px;
}
</style>

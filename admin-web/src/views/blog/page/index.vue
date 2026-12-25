<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="页面标题或 slug" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="toolbar-row">
      <el-button type="primary" icon="Plus" @click="handleAdd" v-hasPermi="['blog:page:add']">新增独立页面</el-button>
    </div>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="页面标题" prop="title" min-width="180" align="center" />
      <el-table-column label="标识 slug" prop="slug" min-width="140" align="center" />
      <el-table-column label="状态" min-width="100" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">{{ scope.row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="更新时间" min-width="170" align="center">
        <template #default="scope">{{ parseTime(scope.row.updateTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="160" align="center">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)" v-hasPermi="['blog:page:edit']">编辑</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['blog:page:remove']">删除</el-button>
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

    <el-dialog v-model="open" :title="form.id ? '编辑独立页面' : '新增独立页面'" width="920px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="12">
          <el-col :span="10">
            <el-form-item label="页面标题" prop="title">
              <el-input v-model="form.title" placeholder="如：关于我" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="标识 slug" prop="slug">
              <el-input v-model="form.slug" placeholder="如：about" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="启用状态" label-width="80px">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="页面内容">
          <div class="editor-area">
            <div class="editor-toolbar">
              <el-upload :show-file-list="false" accept="image/jpeg,image/png,image/gif,image/webp" :http-request="handleUploadImage">
                <el-button icon="Picture" v-hasPermi="['blog:upload:image']">插入图片</el-button>
              </el-upload>
              <el-switch v-model="previewMode" active-text="Markdown 预览" />
            </div>
            <el-input v-if="!previewMode" v-model="form.content" type="textarea" :rows="16" placeholder="支持 Markdown 语法" />
            <div v-else class="markdown-preview" v-html="previewHtml"></div>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="open = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogPage">
/**
 * @file 独立页面管理
 * @desc 维护关于页等独立 Markdown 页面，支持插图与实时预览
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { getPageList, addPage, updatePage, deletePage } from '@/api/blog/operation'
import { uploadBlogImage, validateBlogImage } from '@/api/blog/article'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const open = ref(false)
const previewMode = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const form = reactive({ id: null, slug: '', title: '', content: '', status: 1 })
const rules = {
  title: [{ required: true, message: '页面标题不能为空', trigger: 'blur' }],
  slug: [{ required: true, message: '页面标识 slug 不能为空', trigger: 'blur' }]
}

const previewHtml = computed(() => DOMPurify.sanitize(marked.parse(form.content || '')))

/** 加载独立页面分页列表 */
function getList() {
  loading.value = true
  getPageList(queryParams).then((res) => {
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
  handleQuery()
}

/** 打开新增弹窗 */
function handleAdd() {
  Object.assign(form, { id: null, slug: '', title: '', content: '', status: 1 })
  previewMode.value = false
  open.value = true
}

/**
 * 打开编辑弹窗
 * @param {object} row 页面行
 */
function handleEdit(row) {
  Object.assign(form, { id: row.id, slug: row.slug, title: row.title, content: row.content || '', status: row.status })
  previewMode.value = false
  open.value = true
}

/**
 * 上传图片并把 Markdown 图片语法追加到正文末尾
 * @param {object} options el-upload http-request 参数
 * @returns {void}
 */
function handleUploadImage(options) {
  const errorMsg = validateBlogImage(options.file)
  if (errorMsg) {
    proxy.$modal.msgError(errorMsg)
    return
  }
  uploadBlogImage(options.file).then((res) => {
    const url = res.data?.url || ''
    form.content = `${form.content || ''}\n\n![图片](${url})\n`
    proxy.$modal.msgSuccess('图片已插入正文')
  }).catch(() => {})
}

/** 校验并保存页面 */
function submitForm() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const request = form.id ? updatePage(form.id, { ...form }) : addPage({ ...form })
    request.then(() => {
      proxy.$modal.msgSuccess('保存成功')
      open.value = false
      getList()
    }).catch(() => {})
  })
}

/**
 * 删除独立页面
 * @param {object} row 页面行
 */
function handleDelete(row) {
  proxy.$modal.confirm(`确认删除独立页面“${row.title}”吗？`).then(() => {
    return deletePage(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  }).catch(() => {})
}

onMounted(getList)
</script>

<style lang="scss" scoped>
.query-input {
  width: 220px;
}
.toolbar-row {
  margin-bottom: 14px;
}
.editor-area {
  width: 100%;
}
.editor-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.markdown-preview {
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  padding: 12px 16px;
  min-height: 380px;
  max-height: 480px;
  overflow-y: auto;
  line-height: 1.7;
}
</style>

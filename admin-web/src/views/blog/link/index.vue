<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="站点名称">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="搜索友链名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="审核状态">
        <el-select v-model="queryParams.status" class="query-select" placeholder="全部状态" clearable>
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="toolbar-row">
      <el-button type="primary" icon="Plus" @click="handleAdd" v-hasPermi="['blog:link:add']">新增友链</el-button>
    </div>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="Logo" min-width="90" align="center">
        <template #default="scope">
          <el-image v-if="scope.row.logo" :src="scope.row.logo" fit="cover" class="logo-thumb" :preview-src-list="[scope.row.logo]" preview-teleported />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="站点名称" prop="name" min-width="150" align="center" />
      <el-table-column label="站点地址" prop="url" min-width="240" align="center" show-overflow-tooltip />
      <el-table-column label="描述" prop="description" min-width="200" align="center" show-overflow-tooltip />
      <el-table-column label="排序" prop="sort" min-width="80" align="center" />
      <el-table-column label="状态" min-width="100" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">{{ scope.row.status === 1 ? '已通过' : '待审核' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="160" align="center">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)" v-hasPermi="['blog:link:edit']">编辑</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['blog:link:remove']">删除</el-button>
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

    <el-dialog v-model="open" :title="form.id ? '编辑友链' : '新增友链'" width="560px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="站点名称" prop="name">
          <el-input v-model="form.name" placeholder="友链站点名称" />
        </el-form-item>
        <el-form-item label="站点地址" prop="url">
          <el-input v-model="form.url" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="Logo 图标">
          <div class="logo-row">
            <el-input v-model="form.logo" placeholder="图片 URL 或点击右侧上传" />
            <el-upload :show-file-list="false" accept="image/jpeg,image/png,image/gif,image/webp" :http-request="handleUploadLogo">
              <el-button icon="Upload" v-hasPermi="['blog:upload:image']">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="站点描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sort" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="0">待审</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="open = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogLink">
/**
 * @file 友情链接管理页面
 * @desc 友链查询、审核状态调整、Logo 上传与增删改
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getLinkList, addLink, updateLink, deleteLink } from '@/api/blog/operation'
import { uploadBlogImage, validateBlogImage } from '@/api/blog/article'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const open = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined })
const form = reactive({ id: null, name: '', url: '', logo: '', description: '', sort: 0, status: 1 })
const rules = {
  name: [{ required: true, message: '站点名称不能为空', trigger: 'blur' }],
  url: [{ required: true, message: '站点地址不能为空', trigger: 'blur' }]
}

/** 加载友链分页 */
function getList() {
  loading.value = true
  getLinkList(queryParams).then((res) => {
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

/** 打开新增弹窗 */
function handleAdd() {
  Object.assign(form, { id: null, name: '', url: '', logo: '', description: '', sort: 0, status: 1 })
  open.value = true
}

/**
 * 打开编辑弹窗
 * @param {object} row 友链行
 */
function handleEdit(row) {
  Object.assign(form, { id: row.id, name: row.name, url: row.url, logo: row.logo || '', description: row.description || '', sort: row.sort || 0, status: row.status })
  open.value = true
}

/**
 * 上传友链 Logo 图片
 * @param {object} options el-upload 参数
 * @returns {void}
 */
function handleUploadLogo(options) {
  const errorMsg = validateBlogImage(options.file)
  if (errorMsg) {
    proxy.$modal.msgError(errorMsg)
    return
  }
  uploadBlogImage(options.file).then((res) => {
    form.logo = res.data?.url || ''
    proxy.$modal.msgSuccess('Logo 上传成功')
  }).catch(() => {})
}

/** 保存友链 */
function submitForm() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const request = form.id ? updateLink(form.id, { ...form }) : addLink({ ...form })
    request.then(() => {
      proxy.$modal.msgSuccess('保存成功')
      open.value = false
      getList()
    }).catch(() => {})
  })
}

/**
 * 删除友链
 * @param {object} row 友链行
 */
function handleDelete(row) {
  proxy.$modal.confirm(`确认删除友链“${row.name}”吗？`).then(() => {
    return deleteLink(row.id)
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
.query-select {
  width: 150px;
}
.toolbar-row {
  margin-bottom: 14px;
}
.logo-thumb {
  width: 36px;
  height: 36px;
  border-radius: 4px;
}
.logo-row {
  width: 100%;
  display: flex;
  gap: 8px;
}
</style>

<template>
  <div class="app-container">
    <el-tabs v-model="activeType" @tab-change="handleTabChange">
      <el-tab-pane label="说说" name="moment" />
      <el-tab-pane label="相册" name="gallery" />
      <el-tab-pane label="专栏" name="collection" />
      <el-tab-pane label="项目" name="project" />
    </el-tabs>

    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="标题">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="按标题搜索" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="toolbar-row">
      <el-button type="primary" icon="Plus" @click="handleAdd" v-hasPermi="['blog:content:add']">新增内容</el-button>
    </div>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="图片" min-width="90" align="center">
        <template #default="scope">
          <el-image v-if="scope.row.imageUrl" :src="scope.row.imageUrl" fit="cover" class="content-thumb" :preview-src-list="[scope.row.imageUrl]" preview-teleported />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="标题" prop="title" min-width="180" align="center" show-overflow-tooltip />
      <el-table-column label="内容描述" prop="content" min-width="280" align="center" show-overflow-tooltip />
      <el-table-column label="跳转链接" prop="linkUrl" min-width="180" align="center" show-overflow-tooltip />
      <el-table-column label="排序" prop="sort" min-width="80" align="center" />
      <el-table-column label="状态" min-width="90" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">{{ scope.row.status === 1 ? '显示' : '隐藏' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="160" align="center">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)" v-hasPermi="['blog:content:edit']">编辑</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['blog:content:remove']">删除</el-button>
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

    <el-dialog v-model="open" :title="form.id ? '编辑展示内容' : '新增展示内容'" width="640px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="内容类型">
          <el-tag>{{ typeLabel(form.type) }}</el-tag>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容描述">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="正文描述或摘要" />
        </el-form-item>
        <el-form-item label="展示图片">
          <div class="image-row">
            <el-input v-model="form.imageUrl" placeholder="图片 URL 或点击右侧上传" />
            <el-upload :show-file-list="false" accept="image/jpeg,image/png,image/gif,image/webp" :http-request="handleUploadImage">
              <el-button icon="Picture" v-hasPermi="['blog:upload:image']">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="form.linkUrl" placeholder="点击卡片跳转的外部或内部链接（可选）" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sort" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="显示状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="open = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogContent">
/**
 * @file 展示型内容管理页面
 * @desc 说说、相册、专栏、项目四类 content_item 的分类型维护
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getContentList, addContent, updateContent, deleteContent } from '@/api/blog/operation'
import { uploadBlogImage, validateBlogImage } from '@/api/blog/article'

const { proxy } = getCurrentInstance()
const activeType = ref('moment')
const loading = ref(false)
const list = ref([])
const total = ref(0)
const open = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const form = reactive({ id: null, type: 'moment', title: '', content: '', imageUrl: '', linkUrl: '', extraJson: '', sort: 0, status: 1 })
const rules = { title: [{ required: true, message: '标题不能为空', trigger: 'blur' }] }

/**
 * 内容类型中文名
 * @param {string} type 类型标识
 * @returns {string} 中文名
 */
function typeLabel(type) {
  const map = { moment: '说说', gallery: '相册', collection: '专栏', project: '项目' }
  return map[type] || type
}

/** 加载当前类型下的分页数据 */
function getList() {
  loading.value = true
  getContentList({ ...queryParams, type: activeType.value }).then((res) => {
    list.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 切换类型 Tab */
function handleTabChange() {
  queryParams.pageNum = 1
  getList()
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
  Object.assign(form, { id: null, type: activeType.value, title: '', content: '', imageUrl: '', linkUrl: '', extraJson: '', sort: 0, status: 1 })
  open.value = true
}

/**
 * 打开编辑弹窗
 * @param {object} row 内容行
 */
function handleEdit(row) {
  Object.assign(form, {
    id: row.id,
    type: row.type,
    title: row.title || '',
    content: row.content || '',
    imageUrl: row.imageUrl || '',
    linkUrl: row.linkUrl || '',
    extraJson: row.extraJson || '',
    sort: row.sort || 0,
    status: row.status
  })
  open.value = true
}

/**
 * 上传展示图片并回填 URL
 * @param {object} options el-upload 参数
 * @returns {void}
 */
function handleUploadImage(options) {
  const errorMsg = validateBlogImage(options.file)
  if (errorMsg) {
    proxy.$modal.msgError(errorMsg)
    return
  }
  uploadBlogImage(options.file).then((res) => {
    form.imageUrl = res.data?.url || ''
    proxy.$modal.msgSuccess('图片上传成功')
  }).catch(() => {})
}

/** 保存展示内容 */
function submitForm() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const request = form.id ? updateContent(form.id, { ...form }) : addContent({ ...form })
    request.then(() => {
      proxy.$modal.msgSuccess('保存成功')
      open.value = false
      getList()
    }).catch(() => {})
  })
}

/**
 * 删除展示内容
 * @param {object} row 内容行
 */
function handleDelete(row) {
  proxy.$modal.confirm('确认删除该条展示内容吗？').then(() => {
    return deleteContent(row.id)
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
.content-thumb {
  width: 56px;
  height: 36px;
  border-radius: 4px;
}
.image-row {
  width: 100%;
  display: flex;
  gap: 8px;
}
</style>

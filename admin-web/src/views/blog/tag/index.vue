<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="标签名">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="按标签名称搜索" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="toolbar-row">
      <el-button type="primary" icon="Plus" @click="handleAdd" v-hasPermi="['blog:tag:add']">新增标签</el-button>
      <el-button type="warning" icon="Connection" @click="openMergeDialog" v-hasPermi="['blog:tag:merge']">合并标签</el-button>
    </div>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="标签名称" prop="name" min-width="180" align="center" />
      <el-table-column label="slug" prop="slug" min-width="160" align="center" />
      <el-table-column label="关联文章数" prop="articleCount" min-width="120" align="center" />
      <el-table-column label="创建时间" min-width="180" align="center">
        <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="160" align="center">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)" v-hasPermi="['blog:tag:edit']">修改</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['blog:tag:remove']">删除</el-button>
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

    <el-dialog v-model="open" :title="form.id ? '修改标签' : '新增标签'" width="460px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="slug">
          <el-input v-model="form.slug" placeholder="留空自动生成" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="open = false">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="mergeOpen" title="合并标签" width="480px" append-to-body>
      <p class="merge-tip">合并后，源标签下的所有文章将自动改用目标标签，并删除源标签（该操作不可撤销）。</p>
      <el-form label-width="90px">
        <el-form-item label="源标签">
          <el-select v-model="mergeForm.sourceId" class="full-select" placeholder="选择要被合并掉的标签" filterable>
            <el-option v-for="item in allTags" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标标签">
          <el-select v-model="mergeForm.targetId" class="full-select" placeholder="选择合并后保留的标签" filterable>
            <el-option v-for="item in allTags" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="warning" @click="submitMerge">确认合并</el-button>
        <el-button @click="mergeOpen = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogTag">
/**
 * @file 博客标签管理页面
 * @desc 标签分页查询、增删改与两个标签的合并迁移
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getTagList, getAllTags, addTag, updateTag, deleteTag, mergeTag } from '@/api/blog/taxonomy'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const list = ref([])
const allTags = ref([])
const total = ref(0)
const open = ref(false)
const mergeOpen = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const form = reactive({ id: null, name: '', slug: '' })
const mergeForm = reactive({ sourceId: null, targetId: null })
const rules = { name: [{ required: true, message: '标签名称不能为空', trigger: 'blur' }] }

/** 加载标签分页列表 */
function getList() {
  loading.value = true
  getTagList(queryParams).then((res) => {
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

/** 重置搜索 */
function handleReset() {
  queryParams.keyword = ''
  handleQuery()
}

/** 打开新增弹窗 */
function handleAdd() {
  Object.assign(form, { id: null, name: '', slug: '' })
  open.value = true
}

/**
 * 打开修改弹窗
 * @param {object} row 标签行
 */
function handleEdit(row) {
  Object.assign(form, { id: row.id, name: row.name, slug: row.slug })
  open.value = true
}

/** 提交保存标签 */
function submitForm() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const request = form.id ? updateTag(form.id, { ...form }) : addTag({ ...form })
    request.then(() => {
      proxy.$modal.msgSuccess('保存成功')
      open.value = false
      getList()
    }).catch(() => {})
  })
}

/**
 * 删除标签
 * @param {object} row 标签行
 */
function handleDelete(row) {
  proxy.$modal.confirm(`确认删除标签“${row.name}”吗？文章与该标签的关联也会一并解除。`).then(() => {
    return deleteTag(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  }).catch(() => {})
}

/** 打开合并标签弹窗并加载标签下拉 */
function openMergeDialog() {
  mergeForm.sourceId = null
  mergeForm.targetId = null
  getAllTags().then((res) => {
    allTags.value = res.data || []
    mergeOpen.value = true
  }).catch(() => {})
}

/** 提交合并请求 */
function submitMerge() {
  if (!mergeForm.sourceId || !mergeForm.targetId || mergeForm.sourceId === mergeForm.targetId) {
    proxy.$modal.msgWarning('请选择两个不同的标签')
    return
  }
  proxy.$modal.confirm('确认执行合并吗？合并后源标签将被删除。').then(() => {
    return mergeTag({ sourceId: mergeForm.sourceId, targetId: mergeForm.targetId })
  }).then(() => {
    proxy.$modal.msgSuccess('合并成功')
    mergeOpen.value = false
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
.full-select {
  width: 100%;
}
.merge-tip {
  margin: 0 0 16px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
  line-height: 1.6;
}
</style>

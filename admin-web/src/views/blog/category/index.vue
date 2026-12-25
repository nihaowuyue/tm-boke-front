<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="分类名称或 slug" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="toolbar-row">
      <el-button type="primary" icon="Plus" @click="handleAdd" v-hasPermi="['blog:category:add']">新增分类</el-button>
    </div>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="分类名称" prop="name" min-width="150" align="center" />
      <el-table-column label="路由标识 slug" prop="slug" min-width="150" align="center" />
      <el-table-column label="分类描述" prop="description" min-width="220" align="center" show-overflow-tooltip />
      <el-table-column label="排序" prop="sort" min-width="80" align="center" />
      <el-table-column label="文章数" prop="articleCount" min-width="90" align="center" />
      <el-table-column label="创建时间" min-width="170" align="center">
        <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="170" align="center">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)" v-hasPermi="['blog:category:edit']">修改</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['blog:category:remove']">删除</el-button>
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

    <el-dialog v-model="open" :title="form.id ? '修改分类' : '新增分类'" width="520px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="如：技术笔记" />
        </el-form-item>
        <el-form-item label="标识 slug" prop="slug">
          <el-input v-model="form.slug" placeholder="如：tech（URL 友好标识，唯一）" />
        </el-form-item>
        <el-form-item label="分类描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="分类简介（可选）" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sort" :min="0" controls-position="right" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="open = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogCategory">
/**
 * @file 博客分类管理页面
 * @desc 分类分页列表查询、新增、修改与删除（有文章的分类后端拒绝删除）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getCategoryList, addCategory, updateCategory, deleteCategory } from '@/api/blog/taxonomy'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const open = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const form = reactive({ id: null, name: '', slug: '', description: '', sort: 0 })
const rules = {
  name: [{ required: true, message: '分类名称不能为空', trigger: 'blur' }],
  slug: [{ required: true, message: '分类标识 slug 不能为空', trigger: 'blur' }]
}

/** 查询分类列表 */
function getList() {
  loading.value = true
  getCategoryList(queryParams).then((res) => {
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

/** 重置筛选条件 */
function handleReset() {
  queryParams.keyword = ''
  handleQuery()
}

/** 打开新增弹窗 */
function handleAdd() {
  Object.assign(form, { id: null, name: '', slug: '', description: '', sort: 0 })
  open.value = true
}

/**
 * 打开修改弹窗并回填行数据
 * @param {object} row 分类行
 */
function handleEdit(row) {
  Object.assign(form, { id: row.id, name: row.name, slug: row.slug, description: row.description, sort: row.sort })
  open.value = true
}

/** 校验并提交保存 */
function submitForm() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const request = form.id ? updateCategory(form.id, { ...form }) : addCategory({ ...form })
    request.then(() => {
      proxy.$modal.msgSuccess(form.id ? '修改成功' : '新增成功')
      open.value = false
      getList()
    }).catch(() => {})
  })
}

/**
 * 确认后删除分类
 * @param {object} row 分类行
 */
function handleDelete(row) {
  proxy.$modal.confirm(`确认删除分类“${row.name}”吗？`).then(() => {
    return deleteCategory(row.id)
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
</style>

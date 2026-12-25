<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="公告标题或内容" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="toolbar-row">
      <el-button type="primary" icon="Plus" @click="handleAdd" v-hasPermi="['blog:announcement:add']">新增公告</el-button>
    </div>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="公告标题" prop="title" min-width="200" align="center" show-overflow-tooltip />
      <el-table-column label="公告内容" prop="content" min-width="280" align="center" show-overflow-tooltip />
      <el-table-column label="生效时间" min-width="165" align="center">
        <template #default="scope">{{ scope.row.startTime || '立即生效' }}</template>
      </el-table-column>
      <el-table-column label="失效时间" min-width="165" align="center">
        <template #default="scope">{{ scope.row.endTime || '长期有效' }}</template>
      </el-table-column>
      <el-table-column label="显示状态" min-width="100" align="center">
        <template #default="scope">
          <el-tag :type="scope.row.visible === 1 ? 'success' : 'info'">{{ scope.row.visible === 1 ? '显示' : '隐藏' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="160" align="center">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)" v-hasPermi="['blog:announcement:edit']">编辑</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['blog:announcement:remove']">删除</el-button>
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

    <el-dialog v-model="open" :title="form.id ? '编辑公告' : '新增公告'" width="640px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告内容">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入公告内容" />
        </el-form-item>
        <el-form-item label="生效时间">
          <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="不填则立即生效" class="full-select" />
        </el-form-item>
        <el-form-item label="失效时间">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="不填则长期有效" class="full-select" />
        </el-form-item>
        <el-form-item label="是否显示">
          <el-switch v-model="form.visible" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitForm">保存</el-button>
        <el-button @click="open = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogAnnouncement">
/**
 * @file 站点公告管理页面
 * @desc 公告的分页查询、定时生效时间设置、显示开关与增删改
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getAnnouncementList, addAnnouncement, updateAnnouncement, deleteAnnouncement } from '@/api/blog/operation'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const open = ref(false)
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const form = reactive({ id: null, title: '', content: '', startTime: null, endTime: null, visible: 1 })
const rules = { title: [{ required: true, message: '公告标题不能为空', trigger: 'blur' }] }

/** 加载公告分页 */
function getList() {
  loading.value = true
  getAnnouncementList(queryParams).then((res) => {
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
  Object.assign(form, { id: null, title: '', content: '', startTime: null, endTime: null, visible: 1 })
  open.value = true
}

/**
 * 打开编辑弹窗
 * @param {object} row 公告行
 */
function handleEdit(row) {
  Object.assign(form, {
    id: row.id,
    title: row.title,
    content: row.content || '',
    startTime: row.startTime || null,
    endTime: row.endTime || null,
    visible: row.visible
  })
  open.value = true
}

/** 保存公告 */
function submitForm() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const request = form.id ? updateAnnouncement(form.id, { ...form }) : addAnnouncement({ ...form })
    request.then(() => {
      proxy.$modal.msgSuccess('保存成功')
      open.value = false
      getList()
    }).catch(() => {})
  })
}

/**
 * 删除公告
 * @param {object} row 公告行
 */
function handleDelete(row) {
  proxy.$modal.confirm(`确认删除公告“${row.title}”吗？`).then(() => {
    return deleteAnnouncement(row.id)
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
.full-select {
  width: 100%;
}
</style>

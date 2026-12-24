<template>
  <div class="admin-page">
    <h1 class="page-title">分类管理</h1>
    <p class="page-desc">分类增删改查与排序，删除前会将关联文章置为未分类。</p>
    <BaseSearch>
      <template #actions><el-button type="primary" @click="openEdit()">新增分类</el-button></template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="name" label="分类名" min-width="160" />
      <el-table-column prop="slug" label="路由标识" min-width="140" />
      <el-table-column prop="description" label="描述" min-width="220" />
      <el-table-column prop="sort" label="排序" min-width="80" />
      <el-table-column label="操作" min-width="160">
        <template #default="{ row }">
          <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button text type="danger" @click="openDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分类' : '新增分类'" width="440px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="分类名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="路由标识" prop="slug"><el-input v-model="form.slug" placeholder="如 java" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
    <BaseConfirmDialog v-model="deleteVisible" title="删除分类" content="删除后关联文章将变为未分类，确定继续吗？" @confirm="doDelete" />
  </div>
</template>

<script setup>
/**
 * @file CategoryManage 分类管理
 * @desc 分类增删改查与排序
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createCategory, deleteCategory, getCategoriesAdmin, updateCategory } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const deleteVisible = ref(false)
const saving = ref(false)
const formRef = ref(null)
const pendingId = ref(null)
const form = reactive({ id: null, name: '', slug: '', description: '', sort: 0 })
const rules = {
  name: [{ required: true, message: '请输入分类名', trigger: 'blur' }],
  slug: [{ required: true, message: '请输入路由标识', trigger: 'blur' }]
}

onMounted(fetchList)

/** 拉取分类列表 */
function fetchList() {
  loading.value = true
  return getCategoriesAdmin().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取分类失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取分类失败') }).finally(() => { loading.value = false })
}

/**
 * 打开编辑弹窗
 * @param {Object} row 分类行，空则为新增
 * @returns {void}
 */
function openEdit(row) {
  Object.assign(form, row ? { ...row } : { id: null, name: '', slug: '', description: '', sort: 0 })
  dialogVisible.value = true
}

/** 保存分类 */
function handleSave() {
  formRef.value.validate((valid) => {
    if (!valid) return
    saving.value = true
    const call = form.id ? updateCategory(form.id, form) : createCategory(form)
    call.then((res) => {
      if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
      ElMessage.success('保存成功')
      dialogVisible.value = false
      fetchList()
    }).catch(() => { ElMessage.error('保存失败') }).finally(() => { saving.value = false })
  })
}

/**
 * 打开删除确认
 * @param {number} id 分类 ID
 * @returns {void}
 */
function openDelete(id) { pendingId.value = id; deleteVisible.value = true }

/** 执行删除 */
function doDelete() {
  deleteCategory(pendingId.value).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '删除失败'); return }
    ElMessage.success('删除成功')
    fetchList()
  }).catch(() => { ElMessage.error('删除失败') })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>
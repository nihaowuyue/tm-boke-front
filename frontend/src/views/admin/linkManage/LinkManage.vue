<template>
  <div class="admin-page">
    <h1 class="page-title">友链管理</h1>
    <p class="page-desc">维护友链卡片、排序与审核状态。</p>
    <BaseSearch>
      <template #actions><el-button type="primary" @click="openEdit()">新增友链</el-button></template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="name" label="站点名称" min-width="150" />
      <el-table-column prop="url" label="地址" min-width="200" show-overflow-tooltip />
      <el-table-column prop="sort" label="排序" min-width="80" />
      <el-table-column prop="status" label="状态" min-width="100">
        <template #default="{ row }">{{ row.status === 1 ? '已通过' : '待审核' }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="180">
        <template #default="{ row }">
          <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button text type="success" v-if="row.status !== 1" @click="approve(row)">通过</el-button>
          <el-button text type="danger" @click="openDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑友链' : '新增友链'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="站点名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="站点地址" prop="url"><el-input v-model="form.url" placeholder="https://" /></el-form-item>
        <el-form-item label="站点 Logo"><ImageUploadField v-model="form.logo" label="友链 Logo" shape="circle" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="审核通过"><el-switch v-model="form.approved" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
    <BaseConfirmDialog v-model="deleteVisible" title="删除友链" content="确定删除该友链吗？" @confirm="doDelete" />
  </div>
</template>

<script setup>
/**
 * @file LinkManage 友链管理
 * @desc 友链增删改查、排序与审核
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createLink, deleteLink, getLinksAdmin, updateLink } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'
import ImageUploadField from '@/components/ImageUploadField.vue'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const deleteVisible = ref(false)
const pendingId = ref(null)
const formRef = ref(null)
const form = reactive({ id: null, name: '', url: '', logo: '', description: '', sort: 0, approved: false })
const rules = {
  name: [{ required: true, message: '请输入站点名称', trigger: 'blur' }],
  url: [{ required: true, message: '请输入站点地址', trigger: 'blur' }]
}

onMounted(fetchList)

/** 拉取友链列表 */
function fetchList() {
  loading.value = true
  return getLinksAdmin().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取友链失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取友链失败') }).finally(() => { loading.value = false })
}

/** 打开编辑 */
function openEdit(row) {
  Object.assign(form, row ? { ...row, approved: row.status === 1 } : { id: null, name: '', url: '', logo: '', description: '', sort: 0, approved: false })
  dialogVisible.value = true
}

/** 保存友链 */
function handleSave() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const payload = { ...form, status: form.approved ? 1 : 0 }
    const call = form.id ? updateLink(form.id, payload) : createLink(payload)
    call.then((res) => {
      if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
      ElMessage.success('保存成功')
      dialogVisible.value = false
      fetchList()
    }).catch(() => { ElMessage.error('保存失败') })
  })
}

/** 快速通过审核 */
function approve(row) {
  updateLink(row.id, { ...row, status: 1 }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '操作失败'); return }
    ElMessage.success('已通过审核')
    fetchList()
  }).catch(() => { ElMessage.error('操作失败') })
}

/** 打开删除确认 */
function openDelete(id) { pendingId.value = id; deleteVisible.value = true }

/** 执行删除 */
function doDelete() {
  deleteLink(pendingId.value).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '删除失败'); return }
    ElMessage.success('删除成功')
    fetchList()
  }).catch(() => { ElMessage.error('删除失败') })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1120px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>
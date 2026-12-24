<template>
  <div class="admin-page">
    <h1 class="page-title">独立页面管理</h1>
    <p class="page-desc">维护关于页、留言板说明等独立 Markdown 页面。</p>
    <BaseSearch>
      <template #actions><el-button type="primary" @click="openEdit()">新增页面</el-button></template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="title" label="标题" min-width="180" />
      <el-table-column prop="slug" label="标识" min-width="140" />
      <el-table-column prop="status" label="状态" min-width="90">
        <template #default="{ row }">{{ row.status === 1 ? '启用' : '禁用' }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="160">
        <template #default="{ row }">
          <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button text type="danger" @click="openDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑页面' : '新增页面'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="标识" prop="slug"><el-input v-model="form.slug" placeholder="如 about" /></el-form-item>
        <el-form-item label="Markdown 内容"><el-input v-model="form.content" type="textarea" :rows="8" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.enabled" active-text="启用" inactive-text="禁用" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
    <BaseConfirmDialog v-model="deleteVisible" title="删除页面" content="确定删除该独立页面吗？" @confirm="doDelete" />
  </div>
</template>

<script setup>
/**
 * @file PageManage 独立页面管理
 * @desc 独立页面增删改查
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createPage, deletePage, getPagesAdmin, updatePage } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const deleteVisible = ref(false)
const pendingId = ref(null)
const formRef = ref(null)
const form = reactive({ id: null, title: '', slug: '', content: '', enabled: true })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  slug: [{ required: true, message: '请输入标识', trigger: 'blur' }]
}

onMounted(fetchList)

/** 拉取页面列表 */
function fetchList() {
  loading.value = true
  return getPagesAdmin().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取页面失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取页面失败') }).finally(() => { loading.value = false })
}

/** 打开编辑 */
function openEdit(row) {
  Object.assign(form, row ? { ...row, enabled: row.status === 1 } : { id: null, title: '', slug: '', content: '', enabled: true })
  dialogVisible.value = true
}

/** 保存页面 */
function handleSave() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const payload = { title: form.title, slug: form.slug, content: form.content, status: form.enabled ? 1 : 0 }
    const call = form.id ? updatePage(form.id, payload) : createPage(payload)
    call.then((res) => {
      if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
      ElMessage.success('保存成功')
      dialogVisible.value = false
      fetchList()
    }).catch(() => { ElMessage.error('保存失败') })
  })
}

/** 打开删除确认 */
function openDelete(id) { pendingId.value = id; deleteVisible.value = true }

/** 执行删除 */
function doDelete() {
  deletePage(pendingId.value).then((res) => {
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
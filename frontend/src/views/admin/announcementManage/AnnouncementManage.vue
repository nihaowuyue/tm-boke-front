<template>
  <div class="admin-page">
    <h1 class="page-title">公告管理</h1>
    <p class="page-desc">新增、编辑公告，设置生效有效期与显隐状态。</p>
    <BaseSearch>
      <template #actions><el-button type="primary" @click="openEdit()">新增公告</el-button></template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip />
      <el-table-column prop="visible" label="显示" min-width="90">
        <template #default="{ row }">{{ row.visible === 1 ? '显示' : '隐藏' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="160" />
      <el-table-column label="操作" min-width="160">
        <template #default="{ row }">
          <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button text type="danger" @click="openDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑公告' : '新增公告'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="生效时间"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" class="fill-width" /></el-form-item>
        <el-form-item label="失效时间"><el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" class="fill-width" /></el-form-item>
        <el-form-item label="显示"><el-switch v-model="form.visibleFlag" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
    <BaseConfirmDialog v-model="deleteVisible" title="删除公告" content="确定删除该公告吗？" @confirm="doDelete" />
  </div>
</template>

<script setup>
/**
 * @file AnnouncementManage 公告管理
 * @desc 公告增删改查、有效期与显隐配置
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createAnnouncement, deleteAnnouncement, getAnnouncementsAdmin, updateAnnouncement } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const deleteVisible = ref(false)
const pendingId = ref(null)
const formRef = ref(null)
const form = reactive({ id: null, title: '', content: '', startTime: null, endTime: null, visibleFlag: true })
const rules = { title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }] }

onMounted(fetchList)

/** 拉取公告列表 */
function fetchList() {
  loading.value = true
  return getAnnouncementsAdmin().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取公告失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取公告失败') }).finally(() => { loading.value = false })
}

/** 打开编辑 */
function openEdit(row) {
  Object.assign(form, row ? { ...row, visibleFlag: row.visible === 1 } : { id: null, title: '', content: '', startTime: null, endTime: null, visibleFlag: true })
  dialogVisible.value = true
}

/** 保存公告 */
function handleSave() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const payload = { title: form.title, content: form.content, startTime: form.startTime || null, endTime: form.endTime || null, visible: form.visibleFlag ? 1 : 0 }
    const call = form.id ? updateAnnouncement(form.id, payload) : createAnnouncement(payload)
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
  deleteAnnouncement(pendingId.value).then((res) => {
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
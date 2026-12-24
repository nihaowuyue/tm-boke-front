<template>
  <div class="admin-page">
    <h1 class="page-title">标签管理</h1>
    <p class="page-desc">标签增删改查、标识唯一校验，支持将重复标签合并。</p>
    <BaseSearch>
      <template #actions>
        <el-button type="primary" @click="openEdit()">新增标签</el-button>
        <el-button @click="openMerge">合并标签</el-button>
      </template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="name" label="标签名" min-width="180" />
      <el-table-column prop="slug" label="路由标识" min-width="180" />
      <el-table-column label="操作" min-width="160">
        <template #default="{ row }">
          <el-button text type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button text type="danger" @click="openDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑标签' : '新增标签'" width="400px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="标签名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="路由标识" prop="slug"><el-input v-model="form.slug" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="mergeVisible" title="合并标签" width="440px">
      <p class="merge-tip">将「来源标签」的文章关联迁移到「目标标签」后删除来源标签。</p>
      <el-form label-position="top">
        <el-form-item label="来源标签（将被删除）">
          <el-select v-model="mergeForm.sourceId" placeholder="请选择" class="fill-width">
            <el-option v-for="item in list" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标标签（保留）">
          <el-select v-model="mergeForm.targetId" placeholder="请选择" class="fill-width">
            <el-option v-for="item in list" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="mergeVisible = false">取消</el-button>
        <el-button type="primary" @click="doMerge">确认合并</el-button>
      </template>
    </el-dialog>
    <BaseConfirmDialog v-model="deleteVisible" title="删除标签" content="确定删除该标签吗？" @confirm="doDelete" />
  </div>
</template>

<script setup>
/**
 * @file TagManage 标签管理
 * @desc 标签增删改查与标签合并
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createTag, deleteTag, getTagsAdmin, mergeTag, updateTag } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const deleteVisible = ref(false)
const mergeVisible = ref(false)
const pendingId = ref(null)
const formRef = ref(null)
const form = reactive({ id: null, name: '', slug: '' })
const mergeForm = reactive({ sourceId: null, targetId: null })
const rules = {
  name: [{ required: true, message: '请输入标签名', trigger: 'blur' }],
  slug: [{ required: true, message: '请输入路由标识', trigger: 'blur' }]
}

onMounted(fetchList)

/** 拉取标签列表 */
function fetchList() {
  loading.value = true
  return getTagsAdmin().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取标签失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取标签失败') }).finally(() => { loading.value = false })
}

/** 打开编辑 */
function openEdit(row) {
  Object.assign(form, row ? { ...row } : { id: null, name: '', slug: '' })
  dialogVisible.value = true
}

/** 保存标签 */
function handleSave() {
  formRef.value.validate((valid) => {
    if (!valid) return
    const call = form.id ? updateTag(form.id, form) : createTag(form)
    call.then((res) => {
      if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
      ElMessage.success('保存成功')
      dialogVisible.value = false
      fetchList()
    }).catch(() => { ElMessage.error('保存失败') })
  })
}

/** 打开合并弹窗 */
function openMerge() { mergeForm.sourceId = null; mergeForm.targetId = null; mergeVisible.value = true }

/** 执行合并 */
function doMerge() {
  mergeTag({ ...mergeForm }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '合并失败'); return }
    ElMessage.success('标签已合并')
    mergeVisible.value = false
    fetchList()
  }).catch(() => { ElMessage.error('合并失败') })
}

/** 打开删除确认 */
function openDelete(id) { pendingId.value = id; deleteVisible.value = true }

/** 执行删除 */
function doDelete() {
  deleteTag(pendingId.value).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '删除失败'); return }
    ElMessage.success('删除成功')
    fetchList()
  }).catch(() => { ElMessage.error('删除失败') })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.merge-tip { font-size: 13px; color: var(--blog-text-secondary); }
</style>
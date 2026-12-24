<template>
  <div class="admin-page">
    <h1 class="page-title">敏感词管理</h1>
    <p class="page-desc">维护敏感词库，支持新增、批量导入与删除。</p>
    <BaseSearch>
      <template #actions>
        <el-button type="primary" @click="openAdd">新增敏感词</el-button>
        <el-button @click="importVisible = true">批量导入</el-button>
      </template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="word" label="敏感词" min-width="180" />
      <el-table-column prop="level" label="级别" min-width="120">
        <template #default="{ row }">{{ levelText(row.level) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="添加时间" min-width="160" />
      <el-table-column label="操作" min-width="100">
        <template #default="{ row }"><el-button text type="danger" @click="handleDelete(row.id)">删除</el-button></template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" title="新增敏感词" width="400px">
      <el-form label-position="top">
        <el-form-item label="敏感词"><el-input v-model="form.word" /></el-form-item>
        <el-form-item label="处理级别">
          <el-select v-model="form.level" class="fill-width">
            <el-option label="1 提示" :value="1" />
            <el-option label="2 替换" :value="2" />
            <el-option label="3 拦截" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdd">保存</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="importVisible" title="批量导入敏感词" width="460px">
      <p class="tip">每行一个或用逗号分隔</p>
      <el-input v-model="importText" type="textarea" :rows="6" placeholder="敏感词1,敏感词2" />
      <template #footer>
        <el-button @click="importVisible = false">取消</el-button>
        <el-button type="primary" @click="handleImport">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * @file SensitiveWordManage 敏感词管理
 * @desc 敏感词新增、批量导入、删除
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createSensitiveWord, deleteSensitiveWord, getSensitiveWords, importSensitiveWords } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'

/** 级别文案 */
const LEVEL_TEXT = { 1: '提示', 2: '替换', 3: '拦截' }
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const importVisible = ref(false)
const importText = ref('')
const form = reactive({ word: '', level: 1 })

onMounted(fetchList)

/** 拉取敏感词 */
function fetchList() {
  loading.value = true
  return getSensitiveWords().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取敏感词失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取敏感词失败') }).finally(() => { loading.value = false })
}

/** 打开新增 */
function openAdd() { form.word = ''; form.level = 1; dialogVisible.value = true }

/** 新增敏感词 */
function handleAdd() {
  if (!form.word.trim()) { ElMessage.warning('请输入敏感词'); return }
  createSensitiveWord({ ...form }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
    ElMessage.success('已添加')
    dialogVisible.value = false
    fetchList()
  }).catch(() => { ElMessage.error('保存失败') })
}

/** 批量导入 */
function handleImport() {
  importSensitiveWords(importText.value).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '导入失败'); return }
    ElMessage.success(`导入 ${res.data || 0} 个敏感词`)
    importVisible.value = false
    importText.value = ''
    fetchList()
  }).catch(() => { ElMessage.error('导入失败') })
}

/**
 * 删除敏感词
 * @param {number} id 敏感词 ID
 * @returns {void}
 */
function handleDelete(id) {
  deleteSensitiveWord(id).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '删除失败'); return }
    ElMessage.success('删除成功')
    fetchList()
  }).catch(() => { ElMessage.error('删除失败') })
}

/**
 * 级别文本
 * @param {number} level 级别
 * @returns {string} 文本
 */
function levelText(level) { return LEVEL_TEXT[level] || '未知' }
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.tip { font-size: 12px; color: var(--blog-text-muted); }
</style>
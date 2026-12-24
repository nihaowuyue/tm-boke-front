<template>
  <div class="admin-page">
    <h1 class="page-title">敏感词管理</h1>
    <p class="page-desc">评论提交时对词库做模糊匹配（包含即命中），命中词自动替换为下方配置的文本，随后直接展示。</p>

    <!-- 替换文本配置 -->
    <div class="glass-card config-box">
      <div class="config-label">替换文本</div>
      <el-input v-model="replacement" class="config-input" placeholder="默认 ***" maxlength="20" />
      <el-button type="primary" :loading="savingConfig" @click="saveReplacement">保存替换文本</el-button>
      <span class="config-tip">评论命中敏感词后统一替换为该文本，留空则使用 ***</span>
    </div>

    <BaseSearch>
      <template #actions>
        <el-button type="primary" @click="openAdd">新增敏感词</el-button>
        <el-button @click="importVisible = true">批量导入</el-button>
      </template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="word" label="敏感词" min-width="180" />
      <el-table-column prop="createTime" label="添加时间" min-width="160" />
      <el-table-column label="操作" min-width="100">
        <template #default="{ row }"><el-button text type="danger" @click="handleDelete(row.id)">删除</el-button></template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialogVisible" title="新增敏感词" width="400px">
      <el-form label-position="top">
        <el-form-item label="敏感词"><el-input v-model="form.word" placeholder="输入关键字，评论包含即命中" /></el-form-item>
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
 * @desc 维护敏感词库与替换文本，评论模糊匹配命中后自动替换
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createSensitiveWord, deleteSensitiveWord, getConfigsAdmin, getSensitiveWords, importSensitiveWords, saveConfigs } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'

/** 替换文本配置项键名 */
const CONFIG_KEY = 'sensitive_replacement'
const list = ref([])
const loading = ref(false)
const replacement = ref('')
const savingConfig = ref(false)
const dialogVisible = ref(false)
const importVisible = ref(false)
const importText = ref('')
const form = reactive({ word: '', level: 2 })

onMounted(() => {
  fetchList()
  loadReplacement()
})

/** 拉取敏感词 */
function fetchList() {
  loading.value = true
  return getSensitiveWords().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取敏感词失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取敏感词失败') }).finally(() => { loading.value = false })
}

/** 加载替换文本配置 */
function loadReplacement() {
  return getConfigsAdmin().then((res) => {
    if (res?.code == 1) replacement.value = res.data?.[CONFIG_KEY] || ''
  }).catch(() => {})
}

/** 保存替换文本配置 */
function saveReplacement() {
  savingConfig.value = true
  saveConfigs({ [CONFIG_KEY]: replacement.value.trim() }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
    ElMessage.success('替换文本已保存')
  }).catch(() => { ElMessage.error('保存失败') }).finally(() => { savingConfig.value = false })
}

/** 打开新增 */
function openAdd() { form.word = ''; dialogVisible.value = true }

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
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.tip { font-size: 12px; color: var(--blog-text-muted); }
.config-box { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 20px; padding: 18px 20px; }
.config-label { font-weight: 600; }
.config-input { width: 160px; }
.config-tip { font-size: 12px; color: var(--blog-text-muted); }
</style>

<template>
  <div class="admin-page">
    <h1 class="page-title">文章导入导出</h1>
    <p class="page-desc">导出全部文章为 JSON 文件，或粘贴 JSON 数组批量导入文章。</p>
    <div class="glass-card box">
      <div class="op-row">
        <el-button type="primary" :loading="exporting" @click="handleExport">导出全部文章</el-button>
        <span class="op-hint">导出为 JSON 文件下载到本地</span>
      </div>
      <el-divider />
      <div class="op-row"><strong>批量导入</strong></div>
      <el-input v-model="importText" type="textarea" :rows="8" placeholder='粘贴 JSON 数组，例如 [{"title":"标题","content":"正文","summary":"摘要"}]' />
      <div class="op-row">
        <el-button type="primary" :loading="importing" @click="handleImport">开始导入</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file ArticleImportExport 文章导入导出
 * @desc 导出文章 JSON 文件与批量导入
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { exportArticles, importArticles } from '@/api/manageApi'

const importText = ref('')
const exporting = ref(false)
const importing = ref(false)

/** 导出文章为 JSON 文件 */
function handleExport() {
  exporting.value = true
  exportArticles().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '导出失败')
      return
    }
    const blob = new Blob([JSON.stringify(res.data || [], null, 2)], { type: 'application/json' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = 'articles-export.json'
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  }).catch(() => {
    ElMessage.error('导出失败')
  }).finally(() => {
    exporting.value = false
  })
}

/** 解析并导入文章 */
function handleImport() {
  let items
  try {
    items = JSON.parse(importText.value)
    if (!Array.isArray(items)) throw new Error('格式错误')
  } catch (e) {
    ElMessage.error('请输入合法的 JSON 数组')
    return
  }
  importing.value = true
  importArticles(items).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '导入失败')
      return
    }
    ElMessage.success(`成功导入 ${res.data || 0} 篇文章`)
    importText.value = ''
  }).catch(() => {
    ElMessage.error('导入失败')
  }).finally(() => {
    importing.value = false
  })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.box { padding: 24px; }
.op-row { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.op-hint { font-size: 12px; color: var(--blog-text-muted); }
</style>
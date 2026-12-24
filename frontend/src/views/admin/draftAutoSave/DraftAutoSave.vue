<template>
  <div class="admin-page">
    <h1 class="page-title">草稿自动保存</h1>
    <p class="page-desc">编辑内容定时自动保存到本地，打开编辑器时提示恢复未提交草稿。</p>
    <div class="glass-card box">
      <el-alert v-if="draft" :title="`检测到 ${formatDate(draft.savedAt)} 的草稿，是否恢复？`" type="info" show-icon class="mb">
        <template #default>
          <el-button text type="primary" @click="restoreDraft">恢复草稿</el-button>
          <el-button text @click="discardDraft">忽略</el-button>
        </template>
      </el-alert>
      <el-form label-position="top">
        <el-form-item label="标题"><el-input v-model="form.title" placeholder="输入标题，自动保存" /></el-form-item>
        <el-form-item label="正文"><el-input v-model="form.content" type="textarea" :rows="6" placeholder="输入正文，自动保存" /></el-form-item>
      </el-form>
      <div class="status-row">
        <span class="status-text">{{ statusText }}</span>
        <el-button @click="clearDraft">清空草稿</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file DraftAutoSave 草稿自动保存
 * @desc 定时将编辑内容存 localStorage，打开时提示恢复
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { formatDate } from '@/utils/format'

/** 本地草稿存储键 */
const DRAFT_KEY = 'blog_admin_draft'
/** 自动保存间隔（毫秒） */
const SAVE_INTERVAL = 3000

const form = reactive({ title: '', content: '' })
const draft = ref(null)
const savedAt = ref('')
let timer = null

/** 自动保存状态文案 */
const statusText = computed(() => savedAt.value ? `已自动保存：${formatDate(savedAt.value)}` : '编辑后每 3 秒自动保存')

onMounted(() => {
  const raw = localStorage.getItem(DRAFT_KEY)
  if (raw) {
    try { draft.value = JSON.parse(raw) } catch (e) { draft.value = null }
  }
  timer = setInterval(() => {
    if (!form.title && !form.content) return
    const data = { title: form.title, content: form.content, savedAt: new Date().toISOString() }
    localStorage.setItem(DRAFT_KEY, JSON.stringify(data))
    savedAt.value = data.savedAt
  }, SAVE_INTERVAL)
})

onUnmounted(() => { if (timer) clearInterval(timer) })

/** 恢复本地草稿 */
function restoreDraft() {
  form.title = draft.value.title || ''
  form.content = draft.value.content || ''
  draft.value = null
  ElMessage.success('草稿已恢复')
}

/** 忽略本地草稿 */
function discardDraft() {
  draft.value = null
  localStorage.removeItem(DRAFT_KEY)
}

/** 清空当前草稿 */
function clearDraft() {
  form.title = ''
  form.content = ''
  savedAt.value = ''
  draft.value = null
  localStorage.removeItem(DRAFT_KEY)
  ElMessage.success('草稿已清空')
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.box { padding: 24px; }
.mb { margin-bottom: 16px; }
.status-row { display: flex; justify-content: space-between; align-items: center; }
.status-text { font-size: 12px; color: var(--blog-text-muted); }
</style>
<template>
  <div class="article-edit-page">
    <div class="edit-header">
      <h2>{{ articleId ? '编辑文章' : '新建文章' }}</h2>
      <span class="draft-status">{{ draftStatusText }}</span>
    </div>

    <!-- 本地未提交草稿恢复提示 -->
    <el-alert v-if="draftCandidate" type="info" show-icon :closable="false" class="draft-alert">
      <template #title>
        <div class="draft-alert-body">
          <span>检测到 {{ formatDate(draftCandidate.savedAt) }} 保存的本地草稿</span>
          <div class="draft-actions">
            <el-button text type="primary" @click="restoreDraft">恢复草稿</el-button>
            <el-button text @click="discardDraft">忽略</el-button>
          </div>
        </div>
      </template>
    </el-alert>

    <el-form :model="form" label-width="90px">
      <el-form-item label="标题">
        <el-input v-model="form.title" placeholder="请输入标题" />
      </el-form-item>
      <el-form-item label="摘要">
        <el-input v-model="form.summary" type="textarea" :rows="2" />
      </el-form-item>

      <el-form-item label="正文">
        <div class="content-editor">
          <div class="editor-toolbar">
            <el-upload
              ref="contentImageUploadRef"
              action="#"
              accept="image/jpeg,image/png,image/gif,image/webp"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleContentImageChange"
            >
              <el-button :loading="imageUploading">插入图片</el-button>
            </el-upload>
            <el-button @click="previewEnabled = !previewEnabled">{{ previewEnabled ? '关闭预览' : 'Markdown 预览' }}</el-button>
            <span class="editor-tip">支持直接粘贴或拖拽图片上传</span>
          </div>
          <div class="editor-grid" :class="{ 'is-split': previewEnabled }">
            <el-input
              ref="contentInputRef"
              v-model="form.content"
              type="textarea"
              :rows="18"
              placeholder="支持 Markdown 语法，可直接粘贴或拖拽图片到此处上传"
              @paste="handleContentPaste"
              @drop="handleContentDrop"
              @dragover.prevent
            />
            <div v-if="previewEnabled" class="markdown-preview" v-html="previewHtml" />
          </div>
        </div>
      </el-form-item>

      <el-form-item label="封面">
        <div class="cover-field">
          <el-input v-model="form.cover" placeholder="图片地址，可直接上传封面" />
          <el-upload
            ref="coverUploadRef"
            action="#"
            accept="image/jpeg,image/png,image/gif,image/webp"
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleCoverChange"
          >
            <el-button :loading="coverUploading">上传封面</el-button>
          </el-upload>
        </div>
        <img v-if="form.cover" class="cover-preview" :src="form.cover" alt="封面预览" />
      </el-form-item>

      <el-form-item label="分类">
        <el-select v-model="form.categoryId" placeholder="请选择分类" clearable>
          <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="标签">
        <BaseTagSelector v-model="form.tagNames" :options="tagOptions" />
      </el-form-item>
      <el-form-item label="slug">
        <el-input v-model="form.slug" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="form.status">
          <el-option label="草稿" :value="0" />
          <el-option label="发布" :value="1" />
          <el-option label="下线" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="置顶">
        <el-switch v-model="form.isTop" />
      </el-form-item>
      <el-form-item label="推荐">
        <el-switch v-model="form.isRecommend" />
      </el-form-item>
      <el-form-item label="允许评论">
        <el-switch v-model="form.allowComment" />
      </el-form-item>

      <el-form-item>
        <div class="action-bar">
          <div class="action-group">
            <el-button type="primary" :loading="saving" @click="handleSave()">保存</el-button>
            <el-button :loading="saving" @click="handleSave(0)">存为草稿</el-button>
            <el-button type="success" :loading="saving" @click="handleSave(1)">立即发布</el-button>
            <el-button v-if="articleId" :disabled="saving" @click="handleSave(2)">下线</el-button>
          </div>
          <div class="action-group">
            <el-button v-if="articleId" @click="openVersions">版本历史</el-button>
            <el-button :disabled="!articleId" @click="previewArticle">前台预览</el-button>
            <el-button @click="router.back()">返回</el-button>
          </div>
        </div>
      </el-form-item>
    </el-form>

    <!-- 历史版本抽屉：快照列表、查看、回滚 -->
    <el-dialog v-model="versionDrawerVisible" title="文章版本历史" width="780px" append-to-body>
      <div class="version-header">
        <span class="version-tip">快照保存的是数据库中已提交的版本，未保存的修改请先点击保存。</span>
        <el-button type="primary" :loading="versionSaving" @click="handleSaveVersion">保存当前快照</el-button>
      </div>
      <el-table :data="versionList" v-loading="versionLoading" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="version" label="版本" min-width="80" />
        <el-table-column prop="title" label="标题快照" min-width="160" />
        <el-table-column prop="createTime" label="保存时间" min-width="150" />
        <el-table-column label="操作" min-width="130">
          <template #default="{ row }">
            <el-button text type="primary" @click="openVersionPreview(row)">查看</el-button>
            <el-button text type="warning" @click="openRollback(row)">回滚</el-button>
          </template>
        </el-table-column>
      </el-table>
      <BaseEmptyState v-if="!versionLoading && versionList.length === 0" description="暂无历史版本快照" />
    </el-dialog>

    <el-dialog v-model="versionPreviewVisible" :title="`版本 v${previewVersion.version} 快照`" width="640px" append-to-body>
      <h3 class="preview-title">{{ previewVersion.title }}</h3>
      <p class="preview-summary">{{ previewVersion.summary }}</p>
      <pre class="preview-content">{{ previewVersion.content }}</pre>
    </el-dialog>

    <BaseConfirmDialog
      v-model="rollbackVisible"
      title="版本回滚"
      content="确定回滚到该版本吗？当前数据库中的文章标题、摘要与正文将被覆盖。"
      @confirm="doRollback"
    />
  </div>
</template>

<script setup>
/**
 * @file ArticleEdit 新建/编辑文章
 * @desc 集成 Markdown 写作预览、图片上传（按钮/粘贴/拖拽）、封面传图、自动草稿恢复、版本快照回滚与发布控制
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { createArticle, getAdminArticleDetail, updateArticle } from '@/api/articleApi'
import { getCategories, getTags } from '@/api/metaApi'
import { getArticleVersions, rollbackArticle, saveArticleVersion } from '@/api/manageApi'
import { uploadImage, validateImageFile } from '@/api/uploadApi'
import { formatDate } from '@/utils/format'
import BaseTagSelector from '@/components/BaseTagSelector.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 本地草稿自动保存间隔（毫秒） */
const DRAFT_SAVE_INTERVAL = 3000
/** 无文章 ID 时新建草稿的本地存储键后缀 */
const NEW_ARTICLE_KEY = 'new'

const route = useRoute()
const router = useRouter()

const articleId = ref(route.query.id ? Number(route.query.id) : null)
const saving = ref(false)
const categories = ref([])
const tagOptions = ref([])
const form = reactive({
  title: '',
  summary: '',
  content: '',
  cover: '',
  categoryId: null,
  tagNames: [],
  slug: '',
  status: 0,
  isTop: false,
  isRecommend: false,
  allowComment: true
})

// 图片上传与编辑器预览
const contentInputRef = ref(null)
const contentImageUploadRef = ref(null)
const coverUploadRef = ref(null)
const imageUploading = ref(false)
const coverUploading = ref(false)
const previewEnabled = ref(false)

// 本地草稿状态
const draftCandidate = ref(null)
const lastSavedAt = ref('')
let draftTimer = null

// 版本历史状态
const versionDrawerVisible = ref(false)
const versionList = ref([])
const versionLoading = ref(false)
const versionSaving = ref(false)
const versionPreviewVisible = ref(false)
const previewVersion = reactive({ version: 0, title: '', summary: '', content: '' })
const rollbackVisible = ref(false)
const pendingVersionId = ref(null)

/** 按文章维度隔离草稿键，避免编辑不同文章时串草稿 */
const draftStorageKey = computed(() => `blog_admin_draft_${articleId.value || NEW_ARTICLE_KEY}`)

/** 草稿状态展示文案 */
const draftStatusText = computed(() => {
  if (saving.value) return '正在保存...'
  return lastSavedAt.value ? `已自动保存本地草稿：${formatDate(lastSavedAt.value)}` : '每 3 秒自动保存本地草稿'
})

/** Markdown 实时预览 HTML，经 DOMPurify 白名单消毒 */
const previewHtml = computed(() => DOMPurify.sanitize(marked.parse(form.content || '')))

onMounted(() => {
  fetchMeta()
  if (articleId.value) fetchDetail()
  loadDraftCandidate()
  draftTimer = setInterval(saveLocalDraft, DRAFT_SAVE_INTERVAL)
  if (articleId.value && route.query.panel === 'versions') openVersions()
})

onUnmounted(() => {
  if (draftTimer) clearInterval(draftTimer)
})

/**
 * 拉取分类与标签选项
 * @returns {void}
 */
function fetchMeta() {
  getCategories().then((res) => {
    if (res?.code == 1) categories.value = res.data || []
  }).catch(() => {})

  getTags().then((res) => {
    if (res?.code == 1) tagOptions.value = (res.data || []).map((item) => item.name)
  }).catch(() => {})
}

/**
 * 回显文章详情
 * @returns {void}
 */
function fetchDetail() {
  return getAdminArticleDetail(articleId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取文章详情失败')
      return
    }
    const data = res.data || {}
    Object.keys(form).forEach((key) => {
      if (data[key] !== undefined && data[key] !== null) form[key] = data[key]
    })
  }).catch(() => {
    ElMessage.error('获取文章详情失败')
  })
}

/**
 * 通用单图上传与提示
 * @param {File} file 图片文件
 * @param {string} successText 上传成功提示
 * @returns {Promise<string>} 图片访问 URL，失败返回空串
 */
function doUploadImage(file, successText) {
  const invalidReason = validateImageFile(file)
  if (invalidReason) {
    ElMessage.warning(invalidReason)
    return Promise.resolve('')
  }
  return uploadImage(file).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '图片上传失败')
      return ''
    }
    if (successText) ElMessage.success(successText)
    return res.data?.url || ''
  }).catch(() => {
    ElMessage.error('图片上传失败，请稍后重试')
    return ''
  })
}

/** 工具栏选择正文插图 */
function handleContentImageChange(uploadFile) {
  contentImageUploadRef.value?.clearFiles()
  const file = uploadFile?.raw
  if (!file) return
  imageUploading.value = true
  doUploadImage(file, '插图上传成功').then((url) => {
    if (url) insertImageMarkdown(file.name, url)
  }).finally(() => {
    imageUploading.value = false
  })
}

/** 正文粘贴图片：拦截剪贴板中的图片文件走上传 */
function handleContentPaste(event) {
  const items = Array.from(event.clipboardData?.items || [])
  const imageFiles = []
  items.forEach((item) => {
    if (item.type && item.type.startsWith('image/')) {
      const file = item.getAsFile()
      if (file) imageFiles.push(file)
    }
  })
  if (!imageFiles.length) return
  event.preventDefault()
  uploadImageQueue(imageFiles)
}

/** 正文拖拽图片：阻止浏览器直接打开文件并上传 */
function handleContentDrop(event) {
  event.preventDefault()
  const files = Array.from(event.dataTransfer?.files || []).filter((file) => file.type.startsWith('image/'))
  if (!files.length) return
  uploadImageQueue(files)
}

/**
 * 按顺序依次上传多张图片并依次插入光标位置，避免并发导致图片顺序错乱
 * @param {File[]} files 图片文件队列
 * @returns {void}
 */
function uploadImageQueue(files) {
  if (!files.length) return
  const current = files[0]
  imageUploading.value = true
  doUploadImage(current, '').then((url) => {
    if (url) insertImageMarkdown(current.name, url)
  }).finally(() => {
    imageUploading.value = false
    uploadImageQueue(files.slice(1))
  })
}

/**
 * 在当前光标位置插入 Markdown 图片语法
 * @param {string} fileName 原始文件名，用作默认 alt
 * @param {string} url 图片 URL
 * @returns {void}
 */
function insertImageMarkdown(fileName, url) {
  const alt = String(fileName || '图片').replace(/\.[a-z0-9]+$/i, '')
  const snippet = `\n![${alt}](${url})\n`
  const componentEl = contentInputRef.value?.$el
  const textarea = componentEl ? componentEl.querySelector('textarea') : null
  if (!textarea) {
    form.content = form.content + snippet
    return
  }
  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  form.content = form.content.slice(0, start) + snippet + form.content.slice(end)
}

/** 上传封面图片 */
function handleCoverChange(uploadFile) {
  coverUploadRef.value?.clearFiles()
  const file = uploadFile?.raw
  if (!file) return
  coverUploading.value = true
  doUploadImage(file, '封面上传成功').then((url) => {
    if (url) form.cover = url
  }).finally(() => {
    coverUploading.value = false
  })
}

/** 读取本地草稿供用户确认恢复 */
function loadDraftCandidate() {
  try {
    const raw = localStorage.getItem(draftStorageKey.value)
    if (!raw) return
    const parsed = JSON.parse(raw)
    if (parsed && (parsed.title || parsed.content)) draftCandidate.value = parsed
  } catch (e) {
    draftCandidate.value = null
  }
}

/** 定时把当前表单快照写入本地存储 */
function saveLocalDraft() {
  if (saving.value) return
  if (!form.title.trim() && !form.content.trim()) return
  const data = { ...form, savedAt: new Date().toISOString() }
  try {
    localStorage.setItem(draftStorageKey.value, JSON.stringify(data))
    lastSavedAt.value = data.savedAt
  } catch (e) {
    // 本地存储超限时静默跳过，不打断写作
  }
}

/** 恢复本地草稿到表单 */
function restoreDraft() {
  if (!draftCandidate.value) return
  Object.keys(form).forEach((key) => {
    if (draftCandidate.value[key] !== undefined) form[key] = draftCandidate.value[key]
  })
  draftCandidate.value = null
  ElMessage.success('本地草稿已恢复')
}

/** 忽略并清除本地草稿 */
function discardDraft() {
  draftCandidate.value = null
  localStorage.removeItem(draftStorageKey.value)
}

/**
 * 保存文章到服务端
 * @param {number} [statusOverride] 指定目标状态（0草稿 1发布 2下线），不传则沿用表单状态
 * @returns {void}
 */
function handleSave(statusOverride) {
  if (!form.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请输入正文')
    return
  }
  if (typeof statusOverride === 'number') form.status = statusOverride
  saving.value = true
  const request = articleId.value ? updateArticle(articleId.value, form) : createArticle(form)
  request.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '保存失败')
      return
    }
    localStorage.removeItem(draftStorageKey.value)
    lastSavedAt.value = ''
    ElMessage.success('保存成功')
    router.push('/admin/articles')
  }).catch(() => {
    ElMessage.error('保存失败')
  }).finally(() => {
    saving.value = false
  })
}

/** 打开版本历史抽屉并拉取列表 */
function openVersions() {
  if (!articleId.value) return
  versionDrawerVisible.value = true
  fetchVersions()
}

/** 查询当前文章的历史版本 */
function fetchVersions() {
  versionLoading.value = true
  return getArticleVersions(articleId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取版本失败')
      return
    }
    versionList.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取版本失败')
  }).finally(() => {
    versionLoading.value = false
  })
}

/** 保存数据库当前版本快照 */
function handleSaveVersion() {
  versionSaving.value = true
  saveArticleVersion(articleId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '保存快照失败')
      return
    }
    ElMessage.success('快照已保存')
    fetchVersions()
  }).catch(() => {
    ElMessage.error('保存快照失败')
  }).finally(() => {
    versionSaving.value = false
  })
}

/**
 * 预览指定版本快照
 * @param {Object} row 版本记录
 * @returns {void}
 */
function openVersionPreview(row) {
  previewVersion.version = row.version || 0
  previewVersion.title = row.title || ''
  previewVersion.summary = row.summary || ''
  previewVersion.content = row.content || ''
  versionPreviewVisible.value = true
}

/**
 * 打开回滚确认框
 * @param {Object} row 版本记录
 * @returns {void}
 */
function openRollback(row) {
  pendingVersionId.value = row.id
  rollbackVisible.value = true
}

/** 执行回滚并刷新编辑器内容与版本列表 */
function doRollback() {
  rollbackArticle({ versionId: pendingVersionId.value }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '回滚失败')
      return
    }
    ElMessage.success('已回滚到指定版本')
    discardDraft()
    fetchDetail()
    fetchVersions()
  }).catch(() => {
    ElMessage.error('回滚失败')
  })
}

/** 在新窗口预览前台文章详情 */
function previewArticle() {
  if (!articleId.value) {
    ElMessage.warning('请先保存文章后再预览')
    return
  }
  const { href } = router.resolve({ path: `/article/${articleId.value}` })
  window.open(href, '_blank')
}
</script>

<style lang="scss" scoped>
.article-edit-page {
  max-width: 1080px;
  margin: 0 auto;
}

.edit-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.draft-status {
  font-size: 12px;
  color: var(--blog-text-muted);
}

.draft-alert {
  margin-bottom: 16px;
}

.draft-alert-body {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.content-editor {
  width: 100%;
}

.editor-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 10px;
}

.editor-tip {
  font-size: 12px;
  color: var(--blog-text-muted);
}

.editor-grid {
  &.is-split {
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
    gap: 16px;
    align-items: start;
  }
}

.markdown-preview {
  padding: 12px 16px;
  border: 1px solid var(--blog-border);
  border-radius: 6px;
  background: var(--blog-surface);
  max-height: 560px;
  overflow: auto;
  line-height: 1.7;
  word-break: break-word;
}

.cover-field {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 12px;
}

.cover-preview {
  display: block;
  width: 220px;
  max-height: 130px;
  object-fit: cover;
  margin-top: 10px;
  border-radius: 6px;
  border: 1px solid var(--blog-border);
}

.action-bar {
  width: 100%;
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.action-group {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.version-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.version-tip {
  font-size: 12px;
  color: var(--blog-text-muted);
}

.preview-summary {
  color: var(--blog-text-secondary);
}

.preview-content {
  white-space: pre-wrap;
  max-height: 360px;
  overflow: auto;
  padding: 12px;
  background: var(--blog-bg);
  border-radius: 6px;
}

@media (max-width: 900px) {
  .editor-grid.is-split {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>

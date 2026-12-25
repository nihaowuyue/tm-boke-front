<template>
  <div class="app-container edit-page">
    <div class="editor-header">
      <div class="header-left">
        <el-button icon="Back" @click="handleBack">返回列表</el-button>
        <h3 class="article-id-label">{{ articleId ? '编辑文章 #' + articleId : '新建文章' }}</h3>
        <span v-if="autoSaveTip" class="autosave-tip">{{ autoSaveTip }}</span>
      </div>
      <div class="header-actions">
        <el-button icon="FolderOpened" :disabled="!articleId" @click="openVersions" v-hasPermi="['blog:article:version']">版本历史</el-button>
        <el-button icon="CollectionTag" :disabled="!articleId" @click="handleSaveSnapshot" v-hasPermi="['blog:article:version']">保存版本快照</el-button>
        <el-button :loading="saving" icon="Document" @click="saveArticle(0)" v-hasPermi="['blog:article:add']">存为草稿</el-button>
        <el-button type="primary" :loading="saving" icon="Promotion" @click="saveArticle(1)" v-hasPermi="['blog:article:add']">发布文章</el-button>
      </div>
    </div>

    <el-alert
      v-if="localDraftTip"
      title="检测到本浏览器中有一份未发布的本地草稿（每 3 秒自动保存）"
      type="warning"
      class="draft-alert"
      :closable="false"
    >
      <template #default>
        <div class="draft-actions">
          <span>最后修改时间：{{ localDraftTip }}</span>
          <el-button link type="primary" @click="restoreLocalDraft">恢复本地草稿</el-button>
          <el-button link type="info" @click="discardLocalDraft">忽略并删除</el-button>
        </div>
      </template>
    </el-alert>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="17">
        <el-card shadow="never">
          <el-input v-model="form.title" class="title-input" placeholder="请输入文章标题" maxlength="200" />
          <el-input v-model="form.summary" class="summary-input" type="textarea" :rows="2" placeholder="文章摘要（展示在列表和 SEO 中，选填）" maxlength="500" />

          <div class="content-toolbar">
            <div class="toolbar-left">
              <el-upload multiple :show-file-list="false" accept="image/jpeg,image/png,image/gif,image/webp" :http-request="handleBodyImageUpload">
                <el-button type="primary" plain icon="Picture" v-hasPermi="['blog:upload:image']">上传插图</el-button>
              </el-upload>
              <span class="toolbar-hint">支持直接 Ctrl+V 粘贴或拖拽图片到输入框；正在上传图片 {{ uploadingCount }} 张</span>
            </div>
            <el-switch v-model="splitPreview" active-text="分栏预览" />
          </div>

          <div class="content-area">
            <el-input
              ref="contentRef"
              v-model="form.content"
              :class="['content-textarea', splitPreview ? 'half-textarea' : 'full-textarea']"
              type="textarea"
              :rows="24"
              placeholder="使用 Markdown 编写正文，支持代码块、表格、图片语法 ![](url)..."
              @paste="handlePaste"
              @drop="handleDrop"
              @dragover.prevent
            />
            <div v-if="splitPreview" class="preview-panel markdown-body" v-html="previewHtml"></div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="7">
        <el-card shadow="never" class="meta-card">
          <template #header>
            <span>发布设置</span>
          </template>
          <el-form label-position="top">
            <el-form-item label="文章分类">
              <el-select v-model="form.categoryId" class="full-width" placeholder="请选择分类" clearable>
                <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="文章标签（回车可创建新标签）">
              <el-select v-model="form.tagNames" class="full-width" multiple filterable allow-create default-first-option placeholder="选择或输入新标签">
                <el-option v-for="tag in tagOptions" :key="tag.id" :label="tag.name" :value="tag.name" />
              </el-select>
            </el-form-item>
            <el-form-item label="URL 标识 slug">
              <el-input v-model="form.slug" placeholder="英文或拼音标识（选填）" />
            </el-form-item>
            <el-form-item label="文章封面">
              <el-input v-model="form.cover" placeholder="封面图片 URL" />
              <el-upload :show-file-list="false" accept="image/jpeg,image/png,image/gif,image/webp" :http-request="handleCoverUpload" class="cover-upload">
                <el-button icon="Upload" v-hasPermi="['blog:upload:image']">上传封面图</el-button>
              </el-upload>
              <el-image v-if="form.cover" :src="form.cover" fit="cover" class="cover-preview" :preview-src-list="[form.cover]" preview-teleported />
            </el-form-item>
            <el-form-item label="置顶">
              <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item label="推荐">
              <el-switch v-model="form.isRecommend" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item label="允许评论">
              <el-switch v-model="form.allowComment" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="versionOpen" title="文章版本历史" width="920px" append-to-body>
      <p class="version-tip">提示：版本快照保存的是“数据库中已保存”的内容。若有未保存的正文改动，请先点击“发布文章”或“存为草稿”再保存版本快照。</p>
      <el-row :gutter="16">
        <el-col :span="9">
          <el-table :data="versionList" :header-cell-style="{ textAlign: 'center' }" max-height="420" highlight-current-row @row-click="handleSelectVersion">
            <el-table-column label="版本号" prop="version" width="80" align="center" />
            <el-table-column label="保存时间" min-width="160" align="center">
              <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="scope">
                <el-button link type="warning" @click.stop="handleRollback(scope.row)">回滚</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-col>
        <el-col :span="15">
          <div v-if="selectedVersion" class="version-preview">
            <h4>{{ selectedVersion.title }}</h4>
            <pre class="version-content">{{ selectedVersion.content }}</pre>
          </div>
          <el-empty v-else description="点击左侧版本查看快照内容" :image-size="80" />
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<script setup name="BlogArticleEdit">
/**
 * @file 博客文章编辑器页面
 * @desc 支持多图/粘贴/拖拽上传插图、Markdown 分栏预览、封面传图、3秒本地草稿、版本快照与回滚
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { ElMessageBox } from 'element-plus'
import {
  getArticleDetail,
  addArticle,
  updateArticle,
  getArticleVersions,
  saveArticleVersion,
  rollbackArticleVersion,
  uploadBlogImage,
  validateBlogImage
} from '@/api/blog/article'
import { getAllCategories, getAllTags } from '@/api/blog/taxonomy'

const { proxy } = getCurrentInstance()
const route = useRoute()
const router = useRouter()
const contentRef = ref(null)

const articleId = computed(() => route.params.id ? Number(route.params.id) : null)
const draftStorageKey = computed(() => `blog_ruoyi_admin_draft_${articleId.value || 'new'}`)

const form = reactive({
  title: '',
  summary: '',
  content: '',
  cover: '',
  categoryId: undefined,
  slug: '',
  status: 0,
  isTop: 0,
  isRecommend: 0,
  allowComment: 1,
  tagNames: []
})

const categories = ref([])
const tagOptions = ref([])
const saving = ref(false)
const uploadingCount = ref(0)
const splitPreview = ref(false)
const autoSaveTip = ref('')
const localDraftTip = ref('')
const localDraftData = ref(null)
const savedSnapshot = ref('')
let draftTimer = null
let uploadBatchQueue = []
let uploadBatchTimer = null

const isDirty = computed(() => `${form.title}\n${form.content}` !== savedSnapshot.value)

const versionOpen = ref(false)
const versionList = ref([])
const selectedVersion = ref(null)

const previewHtml = computed(() => DOMPurify.sanitize(marked.parse(form.content || '')))

/**
 * 加载编辑器初始化数据（分类下拉、标签选项与文章详情）
 * @returns {void}
 */
function initPage() {
  getAllCategories().then((res) => {
    categories.value = res.data || []
  }).catch(() => {})
  getAllTags().then((res) => {
    tagOptions.value = res.data || []
  }).catch(() => {})

  if (articleId.value) {
    loadArticleDetail(articleId.value).then(() => checkLocalDraft())
  } else {
    checkLocalDraft()
  }
  draftTimer = setInterval(saveLocalDraft, 3000)
}

/**
 * 拉取服务端文章详情并回填表单
 * @param {number} id 文章 ID
 * @returns {Promise} 加载完成的 Promise
 */
function loadArticleDetail(id) {
  return getArticleDetail(id).then((res) => {
    const data = res.data || {}
    Object.assign(form, {
      title: data.title || '',
      summary: data.summary || '',
      content: data.content || '',
      cover: data.cover || '',
      categoryId: data.categoryId || undefined,
      slug: data.slug || '',
      status: data.status ?? 0,
      isTop: data.isTop ?? 0,
      isRecommend: data.isRecommend ?? 0,
      allowComment: data.allowComment ?? 1,
      tagNames: Array.isArray(data.tagNames) ? data.tagNames : []
    })
    savedSnapshot.value = `${form.title}\n${form.content}`
  }).catch(() => {})
}

/**
 * 在正文光标位置插入文本片段
 * @param {string} snippet 要插入的 Markdown 片段
 * @returns {void}
 */
function insertAtCursor(snippet) {
  const elInput = contentRef.value
  const textarea = elInput && elInput.$el ? elInput.$el.querySelector('textarea') : null
  if (!textarea) {
    form.content = (form.content || '') + '\n' + snippet
    return
  }
  const start = textarea.selectionStart ?? form.content.length
  const end = textarea.selectionEnd ?? form.content.length
  form.content = (form.content || '').slice(0, start) + snippet + (form.content || '').slice(end)
  nextTick(() => {
    textarea.focus()
    const cursorPos = start + snippet.length
    textarea.setSelectionRange(cursorPos, cursorPos)
  })
}

/**
 * 上传单个图片并返回 URL Promise
 * @param {File} file 图片文件
 * @returns {Promise<string>} 成功返回图片 URL 的 Promise
 */
function uploadSingleImage(file) {
  const errorMsg = validateBlogImage(file)
  if (errorMsg) {
    proxy.$modal.msgError(`${file.name || '图片'}：${errorMsg}`)
    return Promise.reject(new Error(errorMsg))
  }
  uploadingCount.value++
  return uploadBlogImage(file).then((res) => {
    uploadingCount.value--
    return res.data?.url || ''
  }).catch((err) => {
    uploadingCount.value--
    return Promise.reject(err)
  })
}

/**
 * 工具栏多图上传：50ms 内选中的多个文件归为同一批，全部上传完成后按选择顺序一次性插入光标处
 * @param {object} options el-upload http-request 参数
 * @returns {void}
 */
function handleBodyImageUpload(options) {
  uploadBatchQueue.push(uploadSingleImage(options.file))
  if (uploadBatchTimer) clearTimeout(uploadBatchTimer)
  uploadBatchTimer = setTimeout(flushUploadBatch, 50)
}

/**
 * 将同一批已完成的图片 URL 按原顺序拼成 Markdown 插入正文
 * @returns {void}
 */
function flushUploadBatch() {
  const currentBatch = uploadBatchQueue
  uploadBatchQueue = []
  Promise.allSettled(currentBatch).then((results) => {
    const urls = results
      .filter((r) => r.status === 'fulfilled' && r.value)
      .map((r) => `\n\n![图片](${r.value})\n\n`)
      .join('')
    if (urls) insertAtCursor(urls)
  })
}

/**
 * 封面图上传
 * @param {object} options el-upload http-request 参数
 * @returns {void}
 */
function handleCoverUpload(options) {
  uploadSingleImage(options.file).then((url) => {
    form.cover = url
    proxy.$modal.msgSuccess('封面上传成功')
  }).catch(() => {})
}

/**
 * 正文粘贴图片处理（从剪贴板提取图片文件上传）
 * @param {ClipboardEvent} event 粘贴事件
 * @returns {void}
 */
function handlePaste(event) {
  const items = event.clipboardData?.items || []
  const imageFiles = []
  for (const item of items) {
    if (item.kind === 'file' && item.type.startsWith('image/')) {
      const file = item.getAsFile()
      if (file) imageFiles.push(file)
    }
  }
  if (imageFiles.length) {
    event.preventDefault()
    Promise.allSettled(imageFiles.map(uploadSingleImage)).then((results) => {
      const urls = results.filter((r) => r.status === 'fulfilled' && r.value).map((r) => `\n\n![图片](${r.value})\n\n`).join('')
      if (urls) insertAtCursor(urls)
    })
  }
}

/**
 * 正文拖拽图片处理
 * @param {DragEvent} event 拖拽放置事件
 * @returns {void}
 */
function handleDrop(event) {
  event.preventDefault()
  const files = Array.from(event.dataTransfer?.files || []).filter((f) => f.type.startsWith('image/'))
  if (!files.length) return
  Promise.allSettled(files.map(uploadSingleImage)).then((results) => {
    const urls = results.filter((r) => r.status === 'fulfilled' && r.value).map((r) => `\n\n![图片](${r.value})\n\n`).join('')
    if (urls) insertAtCursor(urls)
  })
}

/**
 * 保存文章（同时创建时自动跳转为编辑态 URL）
 * @param {number} status 目标状态（0草稿 1发布）
 * @returns {void}
 */
function saveArticle(status) {
  if (!form.title.trim()) {
    proxy.$modal.msgWarning('请输入文章标题')
    return
  }
  if (!form.content.trim()) {
    proxy.$modal.msgWarning('请输入文章正文')
    return
  }
  saving.value = true
  const payload = { ...form, status }
  const request = articleId.value ? updateArticle(articleId.value, payload) : addArticle(payload)
  request.then((res) => {
    saving.value = false
    proxy.$modal.msgSuccess(status === 1 ? '文章已发布' : '草稿已保存')
    localStorage.removeItem(draftStorageKey.value)
    form.status = status
    savedSnapshot.value = `${form.title}\n${form.content}`
    if (!articleId.value && res.data) {
      router.replace(`/blog/article-edit/edit/${res.data}`)
    } else {
      loadArticleDetail(articleId.value)
    }
  }).catch(() => {
    saving.value = false
  })
}

/**
 * 保存当前内容到浏览器本地草稿（3秒定时执行）
 * @returns {void}
 */
function saveLocalDraft() {
  const hasContent = form.title.trim() || form.content.trim()
  if (!hasContent) return
  const snapshot = {
    data: { ...form },
    savedAt: new Date().toLocaleString('zh-CN')
  }
  try {
    localStorage.setItem(draftStorageKey.value, JSON.stringify(snapshot))
    autoSaveTip.value = `本地草稿已自动保存（${snapshot.savedAt}）`
  } catch (e) {
    // 浏览器存储满或隐私模式下写入失败时静默忽略，不影响手动保存到后端
  }
}

/** 检查是否存在本地草稿并提示恢复 */
function checkLocalDraft() {
  try {
    const raw = localStorage.getItem(draftStorageKey.value)
    if (!raw) return
    const parsed = JSON.parse(raw)
    if (parsed && parsed.data && (parsed.data.title || parsed.data.content)) {
      localDraftData.value = parsed.data
      localDraftTip.value = parsed.savedAt || ''
    }
  } catch (e) {
    localStorage.removeItem(draftStorageKey.value)
  }
}

/** 恢复本地草稿到编辑器表单 */
function restoreLocalDraft() {
  if (!localDraftData.value) return
  Object.assign(form, localDraftData.value)
  localDraftTip.value = ''
  localDraftData.value = null
  proxy.$modal.msgSuccess('本地草稿已恢复，请检查后保存到服务器')
}

/** 忽略并清除本地草稿 */
function discardLocalDraft() {
  localStorage.removeItem(draftStorageKey.value)
  localDraftTip.value = ''
  localDraftData.value = null
}

/**
 * 保存文章版本快照（提示先保存未提交改动）
 * @returns {void}
 */
function handleSaveSnapshot() {
  proxy.$modal.confirm('版本快照基于数据库已保存的文章内容生成。确认保存当前已入库内容的版本快照吗？').then(() => {
    return saveArticleVersion(articleId.value)
  }).then(() => {
    proxy.$modal.msgSuccess('版本快照已保存')
  }).catch(() => {})
}

/** 打开版本历史弹窗并加载版本列表 */
function openVersions() {
  selectedVersion.value = null
  getArticleVersions(articleId.value).then((res) => {
    versionList.value = res.data || []
    versionOpen.value = true
  }).catch(() => {})
}

/**
 * 选中左侧版本查看正文快照
 * @param {object} row 版本行
 */
function handleSelectVersion(row) {
  selectedVersion.value = row
}

/**
 * 回滚到指定版本并重新加载文章详情
 * @param {object} row 版本行
 */
function handleRollback(row) {
  proxy.$modal.confirm(`确认回滚到版本 V${row.version} 吗？文章标题、摘要和正文会被该快照覆盖。`).then(() => {
    return rollbackArticleVersion(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess('版本回滚成功')
    localStorage.removeItem(draftStorageKey.value)
    versionOpen.value = false
    loadArticleDetail(articleId.value)
  }).catch(() => {})
}

/** 返回文章列表（有未保存改动时二次确认） */
function handleBack() {
  if (isDirty.value) {
    ElMessageBox.confirm('当前编辑器有改动尚未保存到服务器，确认直接离开吗？（本地草稿仍在）', '提示', {
      confirmButtonText: '离开',
      cancelButtonText: '继续编辑',
      type: 'warning'
    }).then(() => {
      router.push('/blog/article')
    }).catch(() => {})
    return
  }
  router.push('/blog/article')
}

onMounted(initPage)
onUnmounted(() => {
  if (draftTimer) clearInterval(draftTimer)
  if (uploadBatchTimer) clearTimeout(uploadBatchTimer)
})
</script>

<style lang="scss" scoped>
.edit-page {
  padding-bottom: 32px;
}
.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 10px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.article-id-label {
  margin: 0;
  font-size: 18px;
}
.autosave-tip {
  font-size: 12px;
  color: var(--el-color-success);
}
.draft-alert {
  margin-bottom: 16px;
}
.draft-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
.title-input {
  font-size: 20px;
  font-weight: 600;
}
.summary-input {
  margin-top: 12px;
}
.content-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 14px 0 12px;
}
.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.toolbar-hint {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
.content-area {
  display: flex;
  gap: 12px;
  align-items: stretch;
}
.content-textarea {
  width: 100%;
}
.half-textarea {
  width: 50%;
  flex: 1;
}
.content-area :deep(.el-textarea__inner) {
  font-family: Consolas, Monaco, Menlo, monospace;
  line-height: 1.7;
  font-size: 14px;
}
.preview-panel {
  flex: 1;
  width: 50%;
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  padding: 12px 16px;
  overflow-y: auto;
  max-height: 620px;
  line-height: 1.7;
  word-break: break-word;
}
.full-width {
  width: 100%;
}
.cover-upload {
  margin-top: 8px;
}
.cover-preview {
  margin-top: 10px;
  width: 100%;
  height: 140px;
  border-radius: 4px;
}
.version-tip {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
.version-preview h4 {
  margin: 0 0 8px;
}
.version-content {
  background: var(--el-fill-color-light);
  padding: 12px;
  border-radius: 4px;
  max-height: 360px;
  overflow: auto;
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 13px;
}
.markdown-body :deep(pre) {
  background: #f6f8fa;
  padding: 12px;
  border-radius: 4px;
  overflow-x: auto;
}
.markdown-body :deep(img) {
  max-width: 100%;
}
</style>

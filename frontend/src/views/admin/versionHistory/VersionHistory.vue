<template>
  <div class="admin-page">
    <h1 class="page-title">版本历史</h1>
    <p class="page-desc">选择文章查看历史版本快照，可将文章回滚到指定版本。</p>
    <BaseSearch>
      <el-select v-model="articleId" placeholder="选择文章" filterable @change="fetchList">
        <el-option v-for="item in articles" :key="item.id" :label="item.title" :value="item.id" />
      </el-select>
      <template #actions>
        <el-button type="primary" :disabled="!articleId" @click="handleSaveVersion">保存当前快照</el-button>
      </template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="version" label="版本" min-width="80" />
      <el-table-column prop="title" label="标题快照" min-width="200" />
      <el-table-column prop="createTime" label="保存时间" min-width="160" />
      <el-table-column label="操作" min-width="140">
        <template #default="{ row }">
          <el-button text type="primary" @click="openPreview(row)">查看</el-button>
          <el-button text type="warning" @click="openRollback(row.id)">回滚</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="previewVisible" title="版本内容" width="600px">
      <h3>{{ preview.title }}</h3>
      <p class="preview-summary">{{ preview.summary }}</p>
      <pre class="preview-content">{{ preview.content }}</pre>
    </el-dialog>
    <BaseConfirmDialog v-model="rollbackVisible" title="版本回滚" content="确定回滚到该版本吗？当前内容将被覆盖。" @confirm="doRollback" />
  </div>
</template>

<script setup>
/**
 * @file VersionHistory 版本历史
 * @desc 文章版本快照列表、内容预览与回滚
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'
import { getArticleVersions, rollbackArticle, saveArticleVersion } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'

const articles = ref([])
const articleId = ref(null)
const list = ref([])
const loading = ref(false)
const previewVisible = ref(false)
const preview = reactive({ title: '', summary: '', content: '' })
const rollbackVisible = ref(false)
const pendingVersionId = ref(null)

onMounted(() => {
  getArticleList({ page: 1, pageSize: 50 }).then((res) => {
    if (res?.code == 1) {
      articles.value = res.data?.list || []
      if (articles.value.length) {
        articleId.value = articles.value[0].id
        fetchList()
      }
    }
  }).catch(() => {})
})

/** 拉取版本列表 */
function fetchList() {
  if (!articleId.value) return
  loading.value = true
  return getArticleVersions(articleId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取版本失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取版本失败')
  }).finally(() => {
    loading.value = false
  })
}

/** 保存当前文章快照 */
function handleSaveVersion() {
  saveArticleVersion(articleId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '保存快照失败')
      return
    }
    ElMessage.success('快照已保存')
    fetchList()
  }).catch(() => {
    ElMessage.error('保存快照失败')
  })
}

/**
 * 预览版本内容
 * @param {Object} row 版本行
 * @returns {void}
 */
function openPreview(row) {
  preview.title = row.title || ''
  preview.summary = row.summary || ''
  preview.content = row.content || ''
  previewVisible.value = true
}

/**
 * 打开回滚确认
 * @param {number} id 版本 ID
 * @returns {void}
 */
function openRollback(id) {
  pendingVersionId.value = id
  rollbackVisible.value = true
}

/** 执行回滚 */
function doRollback() {
  rollbackArticle({ versionId: pendingVersionId.value }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '回滚失败')
      return
    }
    ElMessage.success('已回滚到指定版本')
    fetchList()
  }).catch(() => {
    ElMessage.error('回滚失败')
  })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.preview-summary { color: var(--blog-text-secondary); }
.preview-content { white-space: pre-wrap; max-height: 360px; }
</style>
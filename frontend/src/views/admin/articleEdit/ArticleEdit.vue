<template>
  <div class="article-edit-page">
    <h2>{{ articleId ? '编辑文章' : '新建文章' }}</h2>
    <el-form :model="form" label-width="90px">
      <el-form-item label="标题">
        <el-input v-model="form.title" placeholder="请输入标题" />
      </el-form-item>
      <el-form-item label="摘要">
        <el-input v-model="form.summary" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="正文">
        <el-input v-model="form.content" type="textarea" :rows="14" placeholder="支持 Markdown" />
      </el-form-item>
      <el-form-item label="封面">
        <el-input v-model="form.cover" placeholder="图片地址" />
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
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
        <el-button @click="router.back()">返回</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
/**
 * @file ArticleEdit 新建/编辑文章
 * @desc 文章表单校验与保存，编辑时回显详情
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createArticle, getAdminArticleDetail, updateArticle } from '@/api/articleApi'
import { getCategories, getTags } from '@/api/metaApi'
import BaseTagSelector from '@/components/BaseTagSelector.vue'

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

onMounted(() => {
  fetchMeta()
  if (articleId.value) {
    fetchDetail()
  }
})

/**
 * 拉取分类与标签选项
 * @returns {void}
 */
function fetchMeta() {
  getCategories().then((res) => {
    if (res?.code == 1) {
      categories.value = res.data || []
    }
  }).catch(() => {})

  getTags().then((res) => {
    if (res?.code == 1) {
      tagOptions.value = (res.data || []).map((item) => item.name)
    }
  }).catch(() => {})
}

/**
 * 回显文章详情
 * @returns {void}
 */
function fetchDetail() {
  getAdminArticleDetail(articleId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取文章详情失败')
      return
    }
    const data = res.data || {}
    Object.keys(form).forEach((key) => {
      if (data[key] !== undefined && data[key] !== null) {
        form[key] = data[key]
      }
    })
  }).catch(() => {
    ElMessage.error('获取文章详情失败')
  })
}

/**
 * 保存文章
 * @returns {void}
 */
function handleSave() {
  if (!form.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请输入正文')
    return
  }
  saving.value = true
  const request = articleId.value ? updateArticle(articleId.value, form) : createArticle(form)
  return request.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '保存失败')
      return
    }
    ElMessage.success('保存成功')
    router.push('/admin/articles')
  }).catch(() => {
    ElMessage.error('保存失败')
  }).finally(() => {
    saving.value = false
  })
}
</script>

<style lang="scss" scoped>
.article-edit-page {
  max-width: 900px;
  margin: 0 auto;
}
</style>
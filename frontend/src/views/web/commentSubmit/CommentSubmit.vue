<template>
  <div class="feature-page">
    <h1 class="page-title">评论提交</h1>
    <p class="page-desc">登录用户可选择文章发表评论，提交后进入审核中，审核通过后前台展示；未审核成功的评论可在「我的评论」撤回，已通过的可删除。</p>
    <div class="glass-card form-box">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="选择文章" prop="articleId">
          <el-select v-model="form.articleId" placeholder="请选择文章" filterable class="fill-width">
            <el-option v-for="item in articles" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="评论内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" maxlength="1000" show-word-limit placeholder="请输入评论内容" />
        </el-form-item>
        <el-button type="primary" :loading="loading" @click="handleSubmit">提交评论</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file CommentSubmit 评论提交
 * @desc 登录用户提交评论，含表单校验与待审提示
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'
import { createComment } from '@/api/commentApi'

const formRef = ref(null)
const loading = ref(false)
const articles = ref([])
const form = reactive({ articleId: null, content: '' })
const rules = {
  articleId: [{ required: true, message: '请选择文章', trigger: 'change' }],
  content: [{ required: true, message: '请输入评论内容', trigger: 'blur' }]
}

onMounted(() => {
  getArticleList({ page: 1, pageSize: 50 }).then((res) => {
    if (res?.code == 1) articles.value = res.data?.list || []
  }).catch(() => {})
})

/** 校验并提交评论 */
function handleSubmit() {
  formRef.value.validate((valid) => {
    if (!valid) return
    loading.value = true
    createComment({ articleId: form.articleId, content: form.content.trim() }).then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '提交失败')
        return
      }
      ElMessage.success('评论已提交，进入审核中，审核通过后展示')
      form.content = ''
    }).catch(() => {
      ElMessage.error('提交失败')
    }).finally(() => {
      loading.value = false
    })
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 760px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.form-box { padding: 24px; }
</style>
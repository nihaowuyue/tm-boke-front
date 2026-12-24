<template>
  <div class="feature-page">
    <h1 class="page-title">评论防刷交互</h1>
    <p class="page-desc">高频提交会被前端拦截冷却，并通过简单人机问答验证后才允许发送。</p>
    <div class="glass-card form-box">
      <el-alert v-if="cooldown > 0" :title="`提交过于频繁，请 ${cooldown} 秒后再试`" type="warning" :closable="false" show-icon class="mb" />
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="选择文章" prop="articleId">
          <el-select v-model="form.articleId" placeholder="请选择文章" filterable class="fill-width">
            <el-option v-for="item in articles" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="人机验证：请输入 3 + 5 的结果" prop="captcha">
          <el-input v-model="form.captcha" placeholder="请输入计算结果" />
        </el-form-item>
        <el-form-item label="评论内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="3" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-button type="primary" :loading="loading" :disabled="cooldown > 0" @click="handleSubmit">提交评论</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file CommentAntiSpam 评论防刷交互
 * @desc 高频提交冷却与人机问答校验，拦截后再调用评论接口
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'
import { createComment } from '@/api/commentApi'

/** 两次提交的最小间隔（秒） */
const COOLDOWN_SECONDS = 10
/** 人机验证正确答案 */
const CAPTCHA_ANSWER = '8'

const formRef = ref(null)
const loading = ref(false)
const cooldown = ref(0)
const articles = ref([])
const form = reactive({ articleId: null, captcha: '', content: '' })
const rules = {
  articleId: [{ required: true, message: '请选择文章', trigger: 'change' }],
  captcha: [{ required: true, message: '请完成人机验证', trigger: 'blur' }],
  content: [{ required: true, message: '请输入评论内容', trigger: 'blur' }]
}
let timer = null

onMounted(() => {
  getArticleList({ page: 1, pageSize: 50 }).then((res) => {
    if (res?.code == 1) articles.value = res.data?.list || []
  }).catch(() => {})
})

onUnmounted(() => { if (timer) clearInterval(timer) })

/** 启动冷却倒计时 */
function startCooldown() {
  cooldown.value = COOLDOWN_SECONDS
  if (timer) clearInterval(timer)
  timer = setInterval(() => {
    cooldown.value -= 1
    if (cooldown.value <= 0) {
      cooldown.value = 0
      clearInterval(timer)
    }
  }, 1000)
}

/** 校验人机问答与频率后提交 */
function handleSubmit() {
  if (cooldown.value > 0) {
    ElMessage.warning('提交过于频繁，请稍后再试')
    return
  }
  formRef.value.validate((valid) => {
    if (!valid) return
    if (form.captcha.trim() !== CAPTCHA_ANSWER) {
      ElMessage.error('人机验证答案不正确')
      return
    }
    loading.value = true
    startCooldown()
    createComment({ articleId: form.articleId, content: form.content.trim() }).then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '提交失败')
        return
      }
      ElMessage.success('评论已提交')
      form.content = ''
      form.captcha = ''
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
.mb { margin-bottom: 16px; }
</style>
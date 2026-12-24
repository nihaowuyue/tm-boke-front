<template>
  <div class="feature-page">
    <h1 class="page-title">私密文章适配</h1>
    <p class="page-desc">私密文章需输入访问密码解锁后查看，未解锁时仅展示标题与提示。</p>
    <div class="glass-card private-box">
      <template v-if="!unlocked">
        <div class="lock-icon">🔒</div>
        <h3>{{ article.title }}</h3>
        <p class="private-hint">这是一篇私密文章，请输入访问密码</p>
        <el-input v-model="password" type="password" show-password placeholder="请输入访问密码" @keyup.enter="unlock" />
        <el-button type="primary" class="unlock-btn" @click="unlock">解锁阅读</el-button>
      </template>
      <template v-else>
        <h3>{{ article.title }}</h3>
        <p>{{ article.summary }}</p>
        <el-button @click="locked">重新锁定</el-button>
      </template>
    </div>
  </div>
</template>

<script setup>
/**
 * @file PrivateArticleDemo 私密文章适配
 * @desc 私密文章密码输入解锁与重新锁定演示
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'

/** 演示访问密码 */
const ACCESS_PASSWORD = 'blog2026'

const article = ref({ title: '私密文章示例', summary: '这是解锁后展示的正文摘要内容。' })
const password = ref('')
const unlocked = ref(false)

onMounted(() => {
  getArticleList({ page: 1, pageSize: 1 }).then((res) => {
    if (res?.code == 1) {
      const first = res.data?.list?.[0]
      if (first) article.value = first
    }
  }).catch(() => {})
})

/** 校验密码并解锁 */
function unlock() {
  if (password.value.trim() !== ACCESS_PASSWORD) {
    ElMessage.error('访问密码不正确')
    return
  }
  unlocked.value = true
  password.value = ''
  ElMessage.success('解锁成功')
}

/** 重新锁定 */
function locked() {
  unlocked.value = false
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 760px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.private-box { padding: 36px; text-align: center; }
.lock-icon { font-size: 44px; }
.private-box h3 { margin: 12px 0; }
.private-hint { color: var(--blog-text-secondary); font-size: 14px; }
.unlock-btn { margin-top: 14px; }
</style>
<template>
  <div class="error-page">
    <h1>404</h1>
    <p>页面不存在或已被移动</p>
    <div class="error-actions">
      <el-input v-model="keyword" placeholder="输入关键词搜索" @keyup.enter="goSearch" />
      <el-button type="primary" @click="goSearch">搜索</el-button>
      <el-button @click="router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 404 异常页面
 * @desc 页面不存在或已被移动，提供返回首页与搜索入口
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const keyword = ref('')

/**
 * 跳转搜索页并带上关键词
 * @returns {void}
 * @example goSearch()
 */
function goSearch() {
  router.push({ path: '/search', query: { keyword: keyword.value } })
}
</script>

<style lang="scss" scoped>
.error-page {
  text-align: center;
  padding: 80px 16px;
}

.error-page h1 {
  font-size: 72px;
  margin: 0 0 16px;
}

.error-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  max-width: 520px;
  margin: 24px auto 0;
}
</style>

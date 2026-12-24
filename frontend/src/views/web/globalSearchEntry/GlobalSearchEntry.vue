<template>
  <div class="feature-page">
    <h1 class="page-title">全局搜索入口</h1>
    <p class="page-desc">输入关键词后回车或点击搜索，跳转到搜索页并携带关键词。</p>
    <div class="glass-card search-box">
      <el-input v-model="keyword" placeholder="请输入文章标题、摘要或标签关键词" clearable @keyup.enter="doSearch" />
      <el-button type="primary" @click="doSearch">搜索</el-button>
    </div>
    <div class="quick-tags">
      <span class="quick-label">热门搜索：</span>
      <el-tag v-for="tag in hotTags" :key="tag" effect="plain" round class="quick-tag" @click="searchTag(tag)">{{ tag }}</el-tag>
    </div>
  </div>
</template>

<script setup>
/**
 * @file GlobalSearchEntry 全局搜索入口
 * @desc 搜索框与快捷标签，跳转搜索页并携带关键词
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const keyword = ref('')

/** 快捷搜索标签 */
const hotTags = ['Java', 'Vue', 'Spring', 'MySQL', '前端']

/** 执行搜索跳转 */
function doSearch() {
  const value = keyword.value.trim()
  router.push({ path: '/search', query: value ? { keyword: value } : {} })
}

/**
 * 点击热门标签搜索
 * @param {string} tag 标签名
 * @returns {void}
 */
function searchTag(tag) {
  keyword.value = tag
  doSearch()
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.search-box { padding: 24px; display: flex; gap: 12px; }
.quick-tags { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-top: 20px; }
.quick-label { font-size: 13px; color: var(--blog-text-muted); }
.quick-tag { cursor: pointer; }
</style>
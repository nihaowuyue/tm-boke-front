<template>
  <div class="feature-page">
    <BaseSkeleton v-if="loading" :rows="6" />
    <div v-else-if="pageData" class="glass-card about-box">
      <h1>{{ pageData.title }}</h1>
      <div class="markdown-body" v-html="safeHtml" />
    </div>
    <BaseEmptyState v-else description="关于页面尚未配置" />
  </div>
</template>

<script setup>
/**
 * @file About 关于页
 * @desc 读取后台配置的独立页面并安全渲染 Markdown 内容
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { ElMessage } from 'element-plus'
import { getPageBySlug } from '@/api/portalApi'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const pageData = ref(null)
const loading = ref(false)

/** 经过 DOMPurify 过滤的 HTML */
const safeHtml = computed(() => DOMPurify.sanitize(marked.parse(pageData.value?.content || '')))

onMounted(() => {
  loading.value = true
  getPageBySlug('about').then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '加载关于页失败')
      return
    }
    pageData.value = res.data
  }).catch(() => {
    ElMessage.error('加载关于页失败')
  }).finally(() => {
    loading.value = false
  })
})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.about-box { padding: 32px; }
.about-box h1 { font-size: 26px; margin: 0 0 20px; }
</style>
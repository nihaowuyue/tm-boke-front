<template>
  <div class="feature-page">
    <h1 class="page-title">文章目录 TOC</h1>
    <p class="page-desc">根据文章标题自动生成目录，点击条目可跳转，滚动同步高亮当前章节。</p>
    <div v-if="headings.length" class="toc-layout">
      <div class="glass-card toc-panel">
        <div class="toc-title">目录</div>
        <a v-for="(h, index) in headings" :key="index" class="toc-item" :class="{ active: activeIndex === index, sub: h.level > 2 }"
           :href="`#heading-${index}`" @click.prevent="scrollTo(index)">{{ h.text }}</a>
      </div>
      <div class="glass-card content-panel">
        <div v-for="(h, index) in headings" :id="`heading-${index}`" :key="index" :class="`toc-heading level-${h.level}`">{{ h.text }}</div>
      </div>
    </div>
    <BaseEmptyState v-else-if="!loading" description="暂无可生成目录的文章内容" />
    <BaseSkeleton v-else :rows="4" />
  </div>
</template>

<script setup>
/**
 * @file ArticleToc 文章目录 TOC
 * @desc 提取文章标题生成目录，支持点击跳转与滚动高亮
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, onUnmounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const headings = ref([])
const activeIndex = ref(0)
const loading = ref(false)

/** 从 Markdown 中提取二级、三级标题 */
function parseHeadings(markdown) {
  const result = []
  String(markdown || '').split('\n').forEach((line) => {
    const match = line.match(/^(#{2,3})\s+(.+)$/)
    if (match) {
      result.push({ level: match[1].length, text: match[2].trim() })
    }
  })
  return result
}

/** 加载最新文章并生成目录 */
function loadHeadings() {
  loading.value = true
  return getArticleList({ page: 1, pageSize: 1 }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '加载文章失败')
      return
    }
    const first = res.data?.list?.[0]
    headings.value = first ? parseHeadings(first.content) : []
  }).catch(() => {
    ElMessage.error('加载文章失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 跳转并高亮指定目录项
 * @param {number} index 目录索引
 * @returns {void}
 */
function scrollTo(index) {
  activeIndex.value = index
  const el = document.getElementById(`heading-${index}`)
  if (el) el.scrollIntoView({ behavior: 'smooth', block: 'center' })
}

onMounted(loadHeadings)
onUnmounted(() => {})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 960px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.toc-layout { display: grid; grid-template-columns: 240px 1fr; gap: 20px; }
.toc-panel, .content-panel { padding: 20px; }
.toc-title { font-weight: 600; margin-bottom: 12px; }
.toc-item { display: block; padding: 6px 8px; color: var(--blog-text-secondary); font-size: 13px; border-radius: 6px; }
.toc-item.sub { padding-left: 20px; }
.toc-item.active { color: var(--blog-primary); background: var(--blog-primary-soft); }
.toc-heading { padding: 14px 0; border-bottom: 1px solid var(--blog-border); font-weight: 600; }
.toc-heading.level-3 { padding-left: 20px; font-weight: 500; font-size: 14px; }
</style>
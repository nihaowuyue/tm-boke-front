<template>
  <div class="page-detail">
    <div class="page-nav">
      <router-link to="/" class="page-back">← 返回首页</router-link>
    </div>
    <article v-if="page" class="page-card glass-card">
      <span class="page-eyebrow">PAGE</span>
      <h1 class="page-title">{{ page.title }}</h1>
      <div class="page-content" v-html="contentHtml" />
    </article>
    <div v-else-if="!loading" class="page-card glass-card page-empty">
      <h2>页面不存在或已停用</h2>
      <p>请检查链接是否正确，或返回首页继续浏览。</p>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 独立页面详情
 * @desc 按 slug 读取后台配置的独立页面并渲染 Markdown 内容
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { getPageBySlug } from '@/api/portalApi'

const route = useRoute()
const page = ref(null)
const contentHtml = ref('')
const loading = ref(true)

onMounted(() => {
  const slug = String(route.params.slug || '')
  getPageBySlug(slug).then((res) => {
    if (res?.code == 1 && res.data) {
      page.value = res.data
      contentHtml.value = DOMPurify.sanitize(marked.parse(res.data.content || ''))
    }
  }).catch(() => {}).finally(() => {
    loading.value = false
  })
})
</script>

<style lang="scss" scoped>
.page-detail {
  max-width: 900px;
  margin: 0 auto;
}

.page-nav {
  margin-bottom: 16px;
}

.page-back {
  color: var(--blog-text-secondary);
  font-size: 13px;

  &:hover {
    color: var(--blog-primary);
  }
}

.page-card {
  padding: 40px 44px;
}

.page-eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--blog-primary);
}

.page-title {
  margin: 8px 0 28px;
  font-size: 32px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.page-content {
  font-size: 15px;
  line-height: 1.9;
  color: var(--blog-text-secondary);

  :deep(h1),
  :deep(h2),
  :deep(h3) {
    margin: 28px 0 12px;
    color: var(--blog-text);
  }

  :deep(a) {
    color: var(--blog-primary);
  }

  :deep(code) {
    padding: 2px 6px;
    border-radius: 5px;
    background: var(--blog-surface-2);
  }

  :deep(pre) {
    padding: 16px;
    border-radius: 10px;
    overflow-x: auto;
    background: var(--blog-code-bg);
    color: var(--blog-code-text);
  }
}

.page-empty {
  text-align: center;
  color: var(--blog-text-secondary);
}

@media (max-width: 768px) {
  .page-card {
    padding: 24px 20px;
  }
}
</style>

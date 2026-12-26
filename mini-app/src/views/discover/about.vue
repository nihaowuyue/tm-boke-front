<template>
  <div class="page-shell about-page">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">关于我</h1>
      <span />
    </header>

    <div class="about-hero glass-card">
      <div class="halo-ring" />
      <div class="about-avatar" :class="{ 'about-avatar--image': isLogoImage }">
        <img v-if="isLogoImage" :src="appStore.siteConfig.logo" alt="头像" />
        <span v-else>✦</span>
      </div>
      <h2 class="about-name">你好，我是 <span class="gradient-text">{{ appStore.siteConfig.name || '站长' }}</span></h2>
      <p class="about-slogan">{{ appStore.siteConfig.slogan || appStore.siteConfig.signature || '用文字记录成长，用代码创造可能。' }}</p>
      <div class="about-tags">
        <span>前端开发</span><span>技术写作</span><span>生活记录</span>
      </div>
      <div class="about-actions">
        <button type="button" class="ma-btn-ghost" @click="router.push('/discover/guestbook')">✉ 给我留言</button>
        <button type="button" class="ma-btn-ghost" @click="router.push('/articles')">▤ 阅读文章</button>
      </div>
    </div>

    <div class="about-stats">
      <div class="stat-card glass-card"><b>{{ articleCount }}</b><span>已发布文章</span></div>
      <div class="stat-card glass-card"><b>{{ appStore.siteConfig.icp ? '已备案' : '持续更新' }}</b><span>站点状态</span></div>
      <div class="stat-card glass-card"><b>✦</b><span>热爱分享</span></div>
    </div>

    <div v-if="safeHtml" class="about-content glass-card" v-html="safeHtml" />
  </div>
</template>

<script setup>
/**
 * @file 关于我页面
 * @desc 光环头像名片、站点签名、后台维护的个人手札
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { getArticleList, getPageBySlug } from '@/api'
import { useAppStore } from '@/store/app'

const router = useRouter()
const appStore = useAppStore()
const pageContent = ref('')
const articleCount = ref(0)
const isLogoImage = computed(() => /^(https?:|\/)/.test(String(appStore.siteConfig.logo || '')))
const safeHtml = computed(() => DOMPurify.sanitize(marked.parse(pageContent.value || '')))

onMounted(() => {
  getPageBySlug('about').then((res) => {
    if (res?.code == 1) pageContent.value = res.data?.content || ''
  }).catch(() => {})
  getArticleList({ page: 1, pageSize: 1 }).then((res) => {
    if (res?.code == 1) articleCount.value = res.data?.total || 0
  }).catch(() => {})
})
</script>

<style scoped lang="scss">
.about-page {
  padding-top: calc(env(safe-area-inset-top) + 10px);
}

.back-btn {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}

.about-hero {
  position: relative;
  padding: 32px 16px 22px;
  text-align: center;
  overflow: hidden;
}

.halo-ring {
  position: absolute;
  top: 18px;
  left: 50%;
  width: 108px;
  height: 108px;
  margin-left: -54px;
  border-radius: 50%;
  background: conic-gradient(#7c6bff, #ff6ec7, #48e5ff, #7c6bff);
  filter: blur(2px);
  animation: ma-spin 8s linear infinite;
}

.about-avatar {
  position: relative;
  width: 92px;
  height: 92px;
  margin: 0 auto 14px;
  border-radius: 50%;
  border: 4px solid #0c1026;
  background: var(--ma-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  overflow: hidden;
}

.about-avatar--image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.about-name {
  font-size: 20px;
  font-weight: 900;
}

.about-slogan {
  margin-top: 8px;
  font-size: 12px;
  color: var(--ma-text-sub);
}

.about-tags {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 12px;

  span {
    padding: 3px 10px;
    border-radius: 999px;
    font-size: 10px;
    color: var(--ma-text-sub);
    border: 1px solid var(--ma-border);
  }
}

.about-actions {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 16px;
}

.about-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-top: 12px;
}

.stat-card {
  padding: 12px 6px;
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 2px;

  b {
    font-size: 16px;
    background: var(--ma-gradient);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }

  span {
    font-size: 10px;
    color: var(--ma-text-muted);
  }
}

.about-content {
  margin-top: 12px;
  padding: 16px;
  font-size: 13px;
  line-height: 1.8;
  color: var(--ma-text-sub);
}
</style>

<template>
  <div class="about-page">
    <div class="about-aurora about-aurora-a" />
    <div class="about-aurora about-aurora-b" />
    <svg class="about-orbit" viewBox="0 0 420 420" fill="none" aria-hidden="true">
      <circle cx="210" cy="210" r="196" stroke="currentColor" stroke-width="1" stroke-dasharray="3 8" />
      <circle cx="210" cy="210" r="150" stroke="currentColor" stroke-width="1" opacity="0.6" />
      <circle cx="210" cy="210" r="104" stroke="currentColor" stroke-width="1" stroke-dasharray="2 6" opacity="0.5" />
      <path d="M210 14v392M14 210h392" stroke="currentColor" stroke-width="1" opacity="0.25" />
    </svg>

    <BaseSkeleton v-if="loading" :rows="6" />

    <template v-else-if="pageData">
      <!-- 个人名片 Hero -->
      <section class="profile-hero">
        <div class="avatar-halo">
          <div class="avatar-ring" />
          <div class="avatar-core">
            <img v-if="isLogoImage" :src="appStore.siteConfig.logo" alt="头像" />
            <span v-else class="avatar-glyph">✦</span>
          </div>
          <span class="avatar-online" title="在线" />
        </div>

        <div class="profile-info">
          <span class="profile-eyebrow">✦ ABOUT ME · 关于我 ✦</span>
          <h1 class="profile-title">
            你好，我是 <span>{{ siteName }}</span>
          </h1>
          <p class="profile-sign">{{ signature }}</p>
          <div class="profile-roles">
            <span v-for="role in ROLES" :key="role" class="role-chip">{{ role }}</span>
          </div>
          <div class="profile-actions">
            <el-button class="btn-primary" type="primary" round @click="router.push('/guestbook')">
              给我留言 <span class="btn-arrow">→</span>
            </el-button>
            <el-button class="btn-ghost" round @click="router.push('/articles')">读点文章</el-button>
          </div>
        </div>
      </section>

      <!-- 数据亮点 -->
      <section class="stats-row">
        <div v-for="item in statItems" :key="item.label" class="stat-tile glass-card">
          <span class="stat-icon">{{ item.icon }}</span>
          <strong class="stat-value">{{ item.value }}</strong>
          <span class="stat-label">{{ item.label }}</span>
        </div>
      </section>

      <!-- 手札正文 -->
      <section class="story-card glass-card">
        <div class="story-head">
          <span class="story-eyebrow">MY STORY · 个人手札</span>
          <h2 class="story-title">{{ pageData.title }}</h2>
        </div>
        <div class="markdown-body story-body" v-html="safeHtml" />
      </section>

      <!-- 技术栈与热爱 -->
      <section class="stack-card glass-card">
        <div class="story-head">
          <span class="story-eyebrow">STACK &amp; INTERESTS</span>
          <h2 class="story-title">技术栈与热爱</h2>
        </div>
        <div class="stack-group">
          <span class="stack-label">技术栈</span>
          <div class="stack-tags">
            <span v-for="tag in TECH_STACK" :key="tag" class="stack-tag">{{ tag }}</span>
          </div>
        </div>
        <div class="stack-group">
          <span class="stack-label">生活里</span>
          <div class="stack-tags">
            <span v-for="tag in INTERESTS" :key="tag" class="stack-tag stack-tag--warm">{{ tag }}</span>
          </div>
        </div>
      </section>

      <!-- 尾部 CTA -->
      <section class="about-cta">
        <div class="cta-glow" />
        <div class="cta-content">
          <span class="cta-eyebrow">LET'S CONNECT</span>
          <h2>有想法？随时聊聊</h2>
          <p>关于技术、设计或任何有趣的事，都欢迎在留言板留下只言片语。</p>
          <el-button class="btn-primary" type="primary" round @click="router.push('/guestbook')">
            去留言板 <span class="btn-arrow">→</span>
          </el-button>
        </div>
      </section>
    </template>

    <BaseEmptyState v-else description="关于页面尚未配置" />
  </div>
</template>

<script setup>
/**
 * @file About 关于页
 * @desc 炫酷个人名片式关于页，展示头像光环、站点数据、技术栈与后台配置的 Markdown 手札
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { ElMessage } from 'element-plus'
import { useAppStore } from '@/store/app'
import { getArticleList } from '@/api/articleApi'
import { getCategories, getTags } from '@/api/metaApi'
import { getPageBySlug } from '@/api/portalApi'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 身份标签 */
const ROLES = ['代码匠人', '文字记录者', '终身学习者']
/** 技术栈标签 */
const TECH_STACK = ['Vue 3', 'Spring Boot', 'MySQL', 'Redis', 'Nginx', 'Linux', 'Vite', 'Markdown']
/** 生活兴趣标签 */
const INTERESTS = ['阅读', '摄影', '咖啡', '散步', '折腾新工具']

const router = useRouter()
const appStore = useAppStore()
const pageData = ref(null)
const loading = ref(false)
const stats = reactive({ articles: 0, categories: 0, tags: 0, views: 0 })

/** 站点名称 */
const siteName = computed(() => appStore.siteConfig.name || '个人博客')
/** 站点签名 */
const signature = computed(() => appStore.siteConfig.description || '记录思考，沉淀热爱 · 让每一行文字都成为时间的注脚')
/** 站点 logo 是否为图片地址 */
const isLogoImage = computed(() => /^(https?:|\/)/.test(String(appStore.siteConfig.logo || '')))
/** 经过 DOMPurify 过滤的 HTML */
const safeHtml = computed(() => DOMPurify.sanitize(marked.parse(pageData.value?.content || '')))
/** 数据亮点列表 */
const statItems = computed(() => [
  { icon: '✎', value: stats.articles, label: '篇文章' },
  { icon: '◇', value: stats.categories, label: '个分类' },
  { icon: '⌗', value: stats.tags, label: '个标签' },
  { icon: '◉', value: stats.views, label: '次阅读' }
])

/**
 * 加载文章、分类与标签统计
 * @returns {void}
 */
function loadStats() {
  getArticleList({ page: 1, pageSize: 6 }).then((res) => {
    if (res?.code != 1) return
    stats.articles = res.data?.total || 0
    stats.views = (res.data?.list || []).reduce((sum, item) => sum + (Number(item.viewCount) || 0), 0)
  }).catch(() => {})

  getCategories().then((res) => {
    if (res?.code == 1) stats.categories = (res.data || []).length
  }).catch(() => {})

  getTags().then((res) => {
    if (res?.code == 1) stats.tags = (res.data || []).length
  }).catch(() => {})
}

onMounted(() => {
  loading.value = true
  loadStats()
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
.about-page {
  position: relative;
  max-width: 960px;
  margin: 0 auto;
  padding: 16px 0 40px;
  isolation: isolate;
}

.about-aurora {
  position: absolute;
  z-index: -1;
  border-radius: 50%;
  filter: blur(80px);
  pointer-events: none;
  animation: aurora-float 14s ease-in-out infinite;
}

.about-aurora-a {
  top: -80px;
  left: -100px;
  width: 420px;
  height: 420px;
  background: var(--blog-aurora-1);
}

.about-aurora-b {
  top: 220px;
  right: -120px;
  width: 380px;
  height: 380px;
  background: var(--blog-aurora-2);
  animation-delay: -6s;
}

.about-orbit {
  position: absolute;
  top: -70px;
  right: -90px;
  z-index: -1;
  width: 420px;
  height: 420px;
  color: var(--blog-primary);
  opacity: 0.18;
  animation: orbit-spin 90s linear infinite;
  pointer-events: none;
}

/* 个人名片 Hero */
.profile-hero {
  display: flex;
  align-items: center;
  gap: 38px;
  padding: 44px 40px;
  margin-bottom: 20px;
  border-radius: var(--blog-radius-lg);
  border: 1px solid var(--blog-border-strong);
  background:
    linear-gradient(120deg, rgba(91, 91, 214, 0.12), rgba(236, 72, 153, 0.06) 55%, rgba(14, 165, 183, 0.08)),
    var(--blog-glass-bg);
  box-shadow: var(--blog-shadow-md), var(--blog-inset-hl);
  overflow: hidden;
}

.avatar-halo {
  position: relative;
  flex: none;
  width: 156px;
  height: 156px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-ring {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background: conic-gradient(from 0deg, #5b5bd6, #8b5cf6, #ec4899, #0ea5b7, #5b5bd6);
  animation: halo-spin 8s linear infinite;
  filter: blur(1px);
}

.avatar-ring::after {
  content: '';
  position: absolute;
  inset: 5px;
  border-radius: 50%;
  background: var(--blog-surface);
}

.avatar-core {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 126px;
  height: 126px;
  border-radius: 50%;
  overflow: hidden;
  background: var(--blog-gradient);
  box-shadow: 0 0 32px rgba(124, 108, 255, 0.35);
}

.avatar-core img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-glyph {
  font-size: 56px;
  color: #fff;
  text-shadow: 0 0 24px rgba(255, 255, 255, 0.6);
  animation: glyph-breathe 3.4s ease-in-out infinite;
}

.avatar-online {
  position: absolute;
  right: 10px;
  bottom: 10px;
  z-index: 2;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: #10b981;
  border: 3px solid var(--blog-surface);
  box-shadow: 0 0 12px rgba(16, 185, 129, 0.7);
}

.profile-info {
  min-width: 0;
}

.profile-eyebrow {
  display: inline-block;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.profile-title {
  margin: 12px 0 10px;
  font-size: clamp(30px, 4.6vw, 46px);
  font-weight: 900;
  line-height: 1.2;
  color: var(--blog-text);
}

.profile-title span {
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.profile-sign {
  margin: 0;
  font-size: 15px;
  line-height: 1.8;
  color: var(--blog-text-secondary);
}

.profile-roles {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 18px;
}

.role-chip {
  padding: 5px 14px;
  border-radius: 999px;
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-size: 12px;
  font-weight: 600;
}

.profile-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 22px;
}

.btn-primary {
  padding: 14px 26px;
  font-weight: 700;
  color: #fff;
  background: var(--blog-gradient);
  border: none;
  box-shadow: var(--blog-shadow-glow);
  transition: transform 0.3s var(--blog-ease), box-shadow 0.3s var(--blog-ease);
}

.btn-primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 20px 46px rgba(124, 108, 255, 0.45);
}

.btn-primary span { color: #fff; }
.btn-arrow { margin-left: 6px; }

.btn-ghost {
  padding: 14px 26px;
  font-weight: 700;
  color: var(--blog-text);
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-glass-bg);
  transition: transform 0.3s var(--blog-ease), border-color 0.3s var(--blog-ease);
}

.btn-ghost:hover {
  transform: translateY(-3px);
  border-color: var(--blog-primary);
}

/* 数据亮点 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 20px;
}

.stat-tile {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 20px 12px;
  transition: transform 0.3s var(--blog-ease), border-color 0.3s var(--blog-ease);
}

.stat-tile:hover {
  transform: translateY(-5px);
  border-color: var(--blog-border-strong);
}

.stat-icon {
  font-size: 20px;
  color: var(--blog-primary);
}

.stat-value {
  font-size: 28px;
  font-weight: 900;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  font-variant-numeric: tabular-nums;
}

.stat-label {
  font-size: 12px;
  color: var(--blog-text-secondary);
}

/* 手札与技术栈 */
.story-card,
.stack-card {
  position: relative;
  padding: 30px 32px;
  margin-bottom: 20px;
  overflow: hidden;
}

.story-card::before {
  content: '';
  position: absolute;
  inset: 0 auto 0 0;
  width: 3px;
  background: var(--blog-gradient);
}

.story-head {
  margin-bottom: 20px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--blog-border);
}

.story-eyebrow {
  display: block;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--blog-primary);
}

.story-title {
  margin: 8px 0 0;
  font-size: 24px;
  font-weight: 800;
  color: var(--blog-text);
}

.story-body {
  font-size: 15px;
  line-height: 2;
}

.story-body :deep(h2) {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 28px 0 12px;
  font-size: 19px;
  font-weight: 800;
  color: var(--blog-text);
}

.story-body :deep(h2::before) {
  content: '◆';
  font-size: 11px;
  color: var(--blog-primary);
}

.story-body :deep(h3) {
  margin: 22px 0 10px;
  font-size: 16px;
  font-weight: 700;
  color: var(--blog-primary);
}

.story-body :deep(p) {
  margin: 0 0 14px;
  color: var(--blog-text-secondary);
}

.story-body :deep(a) {
  color: var(--blog-primary);
  text-decoration: underline;
  text-underline-offset: 3px;
}

.story-body :deep(blockquote) {
  margin: 16px 0;
  padding: 10px 16px;
  border-left: 3px solid var(--blog-primary);
  border-radius: 0 10px 10px 0;
  background: var(--blog-primary-soft);
}

.stack-group {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 14px;
}

.stack-group:last-child {
  margin-bottom: 0;
}

.stack-label {
  flex: none;
  width: 56px;
  padding-top: 7px;
  font-size: 12px;
  font-weight: 700;
  color: var(--blog-text-muted);
}

.stack-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.stack-tag {
  padding: 7px 16px;
  border-radius: 999px;
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-size: 13px;
  font-weight: 600;
  transition: transform 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease);
  animation: tag-float 5s ease-in-out infinite;
}

.stack-tag:nth-child(2n) { animation-delay: -1.5s; }
.stack-tag:nth-child(3n) { animation-delay: -3s; }

.stack-tag--warm {
  background: rgba(236, 72, 153, 0.1);
  border-color: rgba(236, 72, 153, 0.3);
  color: #ec4899;
}

.stack-tag:hover {
  transform: translateY(-4px);
  box-shadow: var(--blog-shadow-glow);
}

/* 尾部 CTA */
.about-cta {
  position: relative;
  padding: 52px 24px;
  border-radius: var(--blog-radius-lg);
  background: var(--blog-gradient);
  color: #fff;
  text-align: center;
  overflow: hidden;
  box-shadow: var(--blog-shadow-lg);
}

.cta-glow {
  position: absolute;
  top: -80px;
  right: -60px;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.22);
  filter: blur(60px);
  animation: glyph-breathe 3.5s ease-in-out infinite;
}

.cta-content {
  position: relative;
}

.cta-eyebrow {
  font-size: 11px;
  letter-spacing: 3px;
  opacity: 0.85;
}

.cta-content h2 {
  margin: 12px 0;
  font-size: 30px;
}

.cta-content p {
  margin: 0 0 24px;
  opacity: 0.92;
}

.about-cta .btn-primary {
  background: #fff;
  color: var(--blog-primary);
}

.about-cta .btn-primary span {
  color: var(--blog-primary);
}

@keyframes halo-spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes orbit-spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes aurora-float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(24px, 18px) scale(1.1); }
}

@keyframes glyph-breathe {
  0%, 100% { opacity: 0.85; transform: scale(1); }
  50% { opacity: 1; transform: scale(1.06); }
}

@keyframes tag-float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-3px); }
}

@media (max-width: 768px) {
  .profile-hero {
    flex-direction: column;
    text-align: center;
    gap: 24px;
    padding: 32px 20px;
  }

  .profile-roles,
  .profile-actions {
    justify-content: center;
  }

  .stats-row {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .story-card,
  .stack-card {
    padding: 22px 18px;
  }

  .stack-group {
    flex-direction: column;
    gap: 8px;
  }
}
</style>

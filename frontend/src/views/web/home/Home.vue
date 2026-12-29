<template>
  <div class="home-page">
    <!-- Hero 主视觉 -->
    <section class="hero">
      <div class="hero-aurora hero-aurora-one" />
      <div class="hero-aurora hero-aurora-two" />
      <div class="hero-aurora hero-aurora-three" />
      <div class="hero-grid" />
      <div class="hero-inner">
        <div class="hero-badge">
          <span class="badge-dot" />
          <span>{{ heroBadge }}</span>
        </div>
        <h1 class="hero-title">
          记录思考，<span class="gradient-text">沉淀热爱</span>
        </h1>
        <p class="hero-subtitle">{{ heroSubtitle }}</p>
        <div class="hero-actions">
          <el-button class="btn-primary" type="primary" round @click="router.push('/articles')">
            探索文章 <span class="btn-arrow">→</span>
          </el-button>
          <el-button class="btn-ghost" round @click="router.push('/about')">
            关于我
          </el-button>
        </div>
        <div class="hero-scroll">
          <span class="scroll-line" />
          <span>SCROLL DOWN</span>
        </div>
      </div>
    </section>

    <!-- 数据统计 -->
    <section class="stats-wrap fade-in">
      <div class="stat-card glass-card">
        <span class="stat-number">{{ stats.articles }}</span>
        <span class="stat-label">篇文章</span>
      </div>
      <div class="stat-card glass-card">
        <span class="stat-number">{{ stats.categories }}</span>
        <span class="stat-label">个分类</span>
      </div>
      <div class="stat-card glass-card">
        <span class="stat-number">{{ stats.tags }}</span>
        <span class="stat-label">个标签</span>
      </div>
      <div class="stat-card glass-card">
        <span class="stat-number">{{ stats.views }}</span>
        <span class="stat-label">次阅读</span>
      </div>
    </section>

    <!-- 快捷入口：一键直达常用板块 -->
    <nav class="quick-nav fade-in">
      <router-link to="/articles" class="quick-item"><span class="quick-icon">✎</span><span>全部文章</span></router-link>
      <router-link to="/categories" class="quick-item"><span class="quick-icon">◇</span><span>分类浏览</span></router-link>
      <router-link to="/archive" class="quick-item"><span class="quick-icon">◷</span><span>时间归档</span></router-link>
      <router-link to="/guestbook" class="quick-item"><span class="quick-icon">✉</span><span>留言板</span></router-link>
      <router-link to="/galaxy" class="quick-item"><span class="quick-icon">✧</span><span>文章星系</span></router-link>
      <router-link to="/reading-report" class="quick-item"><span class="quick-icon">▤</span><span>阅读报告</span></router-link>
      <a href="#hot-trending" class="quick-item"><span class="quick-icon">🔥</span><span>全网热搜</span></a>
    </nav>

    <!-- 精选文章 -->
    <section class="section fade-in">
      <div class="section-head">
        <div>
          <span class="section-eyebrow">FEATURED</span>
          <h2 class="section-title">精选文章</h2>
        </div>
        <router-link class="section-more" to="/articles">查看全部 <span>→</span></router-link>
      </div>
      <div v-if="featured.length" class="article-grid">
        <router-link
          v-for="(item, index) in featured"
          :key="item.id"
          :to="`/article/${item.id}`"
          class="article-card glass-card"
        >
          <div class="card-media">
            <img v-if="item.cover" :src="item.cover" alt="" loading="lazy" />
            <div v-else class="media-fallback">{{ String(index + 1).padStart(2, '0') }}</div>
            <span v-if="item.isTop" class="card-pin">置顶</span>
          </div>
          <div class="card-body">
            <div class="card-meta">
              <span class="meta-category">{{ item.categoryName || '未分类' }}</span>
              <span>{{ formatDate(item.publishedAt || item.createTime) }}</span>
            </div>
            <h3 class="card-title">{{ item.title }}</h3>
            <p class="card-summary">{{ item.summary || '点开阅读全文' }}</p>
            <div class="card-footer">
              <span>👁 {{ item.viewCount || 0 }}</span>
              <span>💬 {{ item.commentCount || 0 }}</span>
              <span class="read-more">阅读全文 →</span>
            </div>
          </div>
        </router-link>
      </div>
      <div v-else class="empty-hint glass-card">
        <span class="empty-icon">✦</span>
        <p>精选文章正在准备中，敬请期待。</p>
      </div>
    </section>

    <!-- 全网热搜榜单 -->
    <div id="hot-trending">
      <HotTrending />
    </div>

    <!-- 分类与标签并排，减少纵向滚动 -->
    <div v-if="categories.length || tags.length" class="explore-grid fade-in">
      <section v-if="categories.length" class="explore-block">
        <div class="section-head">
          <div>
            <span class="section-eyebrow">CATEGORIES</span>
            <h2 class="section-title">探索分类</h2>
          </div>
        </div>
        <div class="category-grid">
          <router-link
            v-for="item in categories"
            :key="item.id"
            :to="`/articles?categoryId=${item.id}`"
            class="category-card glass-card"
          >
            <span class="category-icon">◇</span>
            <strong>{{ item.name }}</strong>
            <p>{{ item.description || '点击进入该分类' }}</p>
          </router-link>
        </div>
      </section>

      <section v-if="tags.length" class="explore-block">
        <div class="section-head">
          <div>
            <span class="section-eyebrow">TAGS</span>
            <h2 class="section-title">热门标签</h2>
          </div>
        </div>
        <div class="tag-cloud glass-card">
          <router-link
            v-for="item in tags"
            :key="item.id"
            :to="`/articles?tagId=${item.id}`"
            :class="`tag-pill tag-pill--${tagWeight(item.articleCount)}`"
          >
            # {{ item.name }}
          </router-link>
        </div>
      </section>
    </div>

    <!-- 侧栏挂件与邮件订阅并排 -->
    <div class="extras-grid fade-in">
      <SidebarWidgets />
      <SubscribeBox />
    </div>

    <!-- 尾部 CTA -->
    <section class="cta-panel fade-in">
      <div class="cta-glow" />
      <div class="cta-content">
        <span class="cta-eyebrow">LET'S CONNECT</span>
        <h2>有想法？随时聊聊</h2>
        <p>关于技术、设计或任何有趣的事，欢迎留言交流。</p>
        <el-button class="btn-primary" type="primary" round @click="router.push('/guestbook')">
          给我留言 <span class="btn-arrow">→</span>
        </el-button>
      </div>
    </section>
  </div>
</template>

<script setup>
/**
 * @file Home 首页聚合
 * @desc Hero 主视觉、数据统计、侧栏挂件、精选文章、分类入口、标签云、邮件订阅与留言 CTA
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getArticleList } from '@/api/articleApi'
import { getCategories, getTags } from '@/api/metaApi'
import { formatDate } from '@/utils/format'
import SidebarWidgets from '@/components/SidebarWidgets.vue'
import HotTrending from '@/components/HotTrending.vue'
import SubscribeBox from '@/components/SubscribeBox.vue'

/** Hero 徽章文案 */
const heroBadge = 'THOUGHTS · CODE · LIFE'
/** Hero 副标题 */
const heroSubtitle = '在这个角落里，记录一路走来的思考与灵感。让每一行文字，都成为时间的注脚。'
const router = useRouter()

const featured = ref([])
const categories = ref([])
const tags = ref([])
const stats = reactive({ articles: 0, categories: 0, tags: 0, views: 0 })

onMounted(() => {
  loadFeatured()
  loadMeta()
})

/**
 * 加载精选文章，并汇总文章数与阅读数
 * @returns {void}
 */
function loadFeatured() {
  getArticleList({ page: 1, pageSize: 6, sort: 'recommend' }).then((res) => {
    if (res?.code != 1) {
      return
    }
    featured.value = res.data?.list || []
    stats.articles = res.data?.total || 0
    stats.views = featured.value.reduce((sum, item) => sum + (Number(item.viewCount) || 0), 0)
  }).catch(() => {})
}

/**
 * 加载分类与标签，并汇总数量
 * @returns {void}
 */
function loadMeta() {
  getCategories().then((res) => {
    if (res?.code == 1) {
      categories.value = res.data || []
      stats.categories = categories.value.length
    }
  }).catch(() => {})

  getTags().then((res) => {
    if (res?.code == 1) {
      tags.value = res.data || []
      stats.tags = tags.value.length
    }
  }).catch(() => {})
}

/**
 * 按文章数计算标签字号档位（映射为 tag-pill--1 ~ tag-pill--7）
 * @param {number} count 标签下的文章数
 * @returns {number} 字号档位 1~7
 */
function tagWeight(count) {
  return Math.min(Math.round(Number(count) || 0) + 1, 7)
}
</script>

<style lang="scss" scoped>
.home-page {
  overflow: hidden;
}

/* Hero 主视觉：多层极光 + 网格 + 呼吸动画，压缩高度让核心内容更早可见 */
.hero {
  position: relative;
  min-height: 380px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: -24px -16px 24px;
  padding: 48px 24px;
  isolation: isolate;
}

.hero-aurora {
  position: absolute;
  z-index: -2;
  border-radius: 50%;
  filter: blur(70px);
  animation: aurora-float 14s ease-in-out infinite;
  pointer-events: none;
}

.hero-aurora-one {
  width: 460px;
  height: 460px;
  top: -120px;
  left: 8%;
  background: var(--blog-aurora-1);
}

.hero-aurora-two {
  width: 420px;
  height: 420px;
  top: 40px;
  right: 6%;
  background: var(--blog-aurora-2);
  animation-delay: -5s;
}

.hero-aurora-three {
  width: 360px;
  height: 360px;
  bottom: -80px;
  left: 42%;
  background: var(--blog-aurora-3);
  animation-delay: -9s;
}

.hero-grid {
  position: absolute;
  inset: 0;
  z-index: -1;
  background-image:
    linear-gradient(var(--blog-grid-line) 1px, transparent 1px),
    linear-gradient(90deg, var(--blog-grid-line) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.9), transparent 88%);
}

.hero-inner {
  position: relative;
  text-align: center;
  max-width: 760px;
  animation: fade-up 0.8s var(--blog-ease) both;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 7px 18px;
  border: 1px solid var(--blog-border-strong);
  border-radius: 999px;
  background: var(--blog-glass-bg);
  backdrop-filter: blur(12px);
  font-size: 12px;
  letter-spacing: 2px;
  color: var(--blog-text-secondary);
}

.badge-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--blog-primary);
  box-shadow: 0 0 12px 3px var(--blog-primary);
  animation: glow-pulse 2.4s ease-in-out infinite;
}

.hero-title {
  margin: 18px 0 12px;
  font-size: clamp(34px, 5vw, 56px);
  line-height: 1.15;
  font-weight: 800;
  letter-spacing: -1px;
}

.hero-subtitle {
  margin: 0 auto 24px;
  max-width: 560px;
  color: var(--blog-text-secondary);
  font-size: 15px;
  line-height: 1.75;
}

.hero-actions {
  display: flex;
  justify-content: center;
  gap: 14px;
  flex-wrap: wrap;
}

/* 主按钮：渐变底 + 发光，覆盖 Element Plus 默认蓝 */
.btn-primary {
  padding: 14px 26px;
  font-weight: 600;
  color: #fff;
  background: var(--blog-gradient);
  border: none;
  box-shadow: var(--blog-shadow-glow);
  transition: transform 0.3s var(--blog-ease), box-shadow 0.3s var(--blog-ease);
}

.btn-primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 22px 54px rgba(124, 108, 255, 0.45);
}

.btn-primary span {
  color: #fff;
}

.btn-arrow {
  margin-left: 6px;
}

.btn-ghost {
  padding: 14px 26px;
  font-weight: 600;
  color: var(--blog-text);
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-glass-bg);
  backdrop-filter: blur(12px);
  transition: transform 0.3s var(--blog-ease), border-color 0.3s var(--blog-ease);
}

.btn-ghost:hover {
  transform: translateY(-3px);
  border-color: var(--blog-primary);
}

.hero-scroll {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  margin-top: 28px;
  font-size: 10px;
  letter-spacing: 3px;
  color: var(--blog-text-muted);
}

.scroll-line {
  width: 1px;
  height: 26px;
  background: linear-gradient(to bottom, transparent, var(--blog-primary));
  animation: glow-pulse 2.4s ease-in-out infinite;
}

/* 数据统计 */
.stats-wrap {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin-bottom: 24px;
}

.stat-card {
  padding: 16px 20px;
  text-align: center;
  transition: transform 0.3s var(--blog-ease), border-color 0.3s var(--blog-ease);
}

.stat-card:hover {
  transform: translateY(-6px);
  border-color: var(--blog-border-strong);
}

.stat-number {
  display: block;
  font-size: 26px;
  font-weight: 800;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.stat-label {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: var(--blog-text-secondary);
}

/* 快捷入口：常用板块一键直达 */
.quick-nav {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 32px;
}

.quick-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 14px 12px;
  border: 1px solid var(--blog-border);
  border-radius: var(--blog-radius);
  background: var(--blog-glass-bg);
  box-shadow: var(--blog-shadow-sm), var(--blog-inset-hl);
  color: var(--blog-text);
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: transform 0.3s var(--blog-ease), border-color 0.3s var(--blog-ease), color 0.3s var(--blog-ease);
}

.quick-item:hover {
  transform: translateY(-4px);
  border-color: var(--blog-border-strong);
  color: var(--blog-primary);
}

.quick-icon {
  font-size: 18px;
  color: var(--blog-primary);
}

/* 通用区块 */
.section {
  margin-bottom: 36px;
}

.section-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 18px;
}

.section-eyebrow {
  display: block;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--blog-primary);
}

.section-title {
  margin: 6px 0 0;
  font-size: 24px;
  font-weight: 700;
}

.section-more {
  color: var(--blog-text-secondary);
  font-size: 13px;
  transition: color 0.3s var(--blog-ease);
}

.section-more:hover {
  color: var(--blog-primary);
}

.section-more span {
  margin-left: 4px;
}

/* 精选文章卡片 */
.article-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.article-card {
  position: relative;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: transform 0.4s var(--blog-ease), box-shadow 0.4s var(--blog-ease), border-color 0.4s var(--blog-ease);
}

.article-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--blog-gradient);
  opacity: 0;
  transition: opacity 0.4s var(--blog-ease);
}

.article-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--blog-shadow-lg), var(--blog-inset-hl);
  border-color: var(--blog-border-strong);
}

.article-card:hover::before {
  opacity: 1;
}

.card-media {
  position: relative;
  height: 148px;
  overflow: hidden;
}

.card-media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s var(--blog-ease);
}

.article-card:hover .card-media img {
  transform: scale(1.08);
}

.media-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  font-size: 54px;
  font-weight: 800;
  color: var(--blog-primary);
  opacity: 0.22;
  background: var(--blog-gradient-cool);
}

.card-pin {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 11px;
  color: #fff;
  background: var(--blog-gradient);
  box-shadow: var(--blog-shadow-sm);
}

.card-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 18px;
}

.card-meta {
  display: flex;
  gap: 12px;
  align-items: center;
  font-size: 12px;
  color: var(--blog-text-muted);
}

.meta-category {
  padding: 3px 10px;
  border-radius: 999px;
  color: var(--blog-primary);
  background: var(--blog-primary-soft);
  font-weight: 600;
}

.card-title {
  margin: 12px 0 8px;
  font-size: 17px;
  font-weight: 700;
  line-height: 1.5;
  transition: color 0.3s var(--blog-ease);
}

.article-card:hover .card-title {
  color: var(--blog-primary);
}

.card-summary {
  margin: 0 0 16px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--blog-text-secondary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: auto;
  font-size: 12px;
  color: var(--blog-text-muted);
}

.read-more {
  margin-left: auto;
  color: var(--blog-primary);
  font-weight: 600;
}

.empty-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 48px 24px;
  color: var(--blog-text-secondary);
}

.empty-icon {
  font-size: 22px;
  color: var(--blog-primary);
}

/* 热搜锚点：跳转到此时留出顶部间距 */
#hot-trending {
  scroll-margin-top: 24px;
  margin-bottom: 36px;
}

/* 分类与标签并排 */
.explore-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  align-items: start;
  margin-bottom: 36px;
}

.explore-block {
  min-width: 0;
}

.explore-block .section-head {
  margin-bottom: 14px;
}

.explore-block .section-title {
  font-size: 20px;
}

/* 挂件与订阅并排 */
.extras-grid {
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  gap: 20px;
  align-items: stretch;
  margin-bottom: 24px;
}

.extras-grid :deep(.widget-row) {
  grid-template-columns: 1fr;
  gap: 12px;
  margin-bottom: 0;
}

.extras-grid :deep(.subscribe-box) {
  flex-direction: column;
  align-items: stretch;
  justify-content: center;
  gap: 20px;
  margin-bottom: 0;
  padding: 28px;
}

.extras-grid :deep(.subscribe-form) {
  width: 100%;
}

/* 分类入口 */
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 12px;
}

.category-card {
  padding: 16px;
  transition: transform 0.3s var(--blog-ease), border-color 0.3s var(--blog-ease);
}

.category-card:hover {
  transform: translateY(-6px);
  border-color: var(--blog-border-strong);
}

.category-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  margin-bottom: 12px;
  border-radius: 12px;
  font-size: 20px;
  color: var(--blog-primary);
  background: var(--blog-primary-soft);
}

.category-card strong {
  display: block;
  font-size: 16px;
}

.category-card p {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--blog-text-secondary);
}

/* 标签云 */
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 22px;
}

.tag-pill {
  padding: 7px 16px;
  border: 1px solid var(--blog-border);
  border-radius: 999px;
  font-size: calc(13px * var(--tag-weight, 1));
  color: var(--blog-text-secondary);
  transition: color 0.3s var(--blog-ease), border-color 0.3s var(--blog-ease), transform 0.3s var(--blog-ease), box-shadow 0.3s var(--blog-ease);

  /* 标签字号 7 档，对应文章数 0~6+，与原 1 + count*0.1 上限 1.6 等价 */
  &--1 { --tag-weight: 1; }
  &--2 { --tag-weight: 1.1; }
  &--3 { --tag-weight: 1.2; }
  &--4 { --tag-weight: 1.3; }
  &--5 { --tag-weight: 1.4; }
  &--6 { --tag-weight: 1.5; }
  &--7 { --tag-weight: 1.6; }
}

.tag-pill:hover {
  transform: translateY(-3px);
  color: var(--blog-primary);
  border-color: var(--blog-border-strong);
  box-shadow: var(--blog-shadow-glow);
}

/* 尾部 CTA */
.cta-panel {
  position: relative;
  overflow: hidden;
  padding: 64px 24px;
  border-radius: var(--blog-radius-lg);
  background: var(--blog-gradient);
  color: #fff;
  text-align: center;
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
  animation: glow-pulse 3.5s ease-in-out infinite;
}

.cta-content {
  position: relative;
}

.cta-eyebrow {
  font-size: 11px;
  letter-spacing: 3px;
  opacity: 0.8;
}

.cta-content h2 {
  margin: 12px 0;
  font-size: 32px;
}

.cta-content p {
  margin: 0 0 24px;
  opacity: 0.9;
}

.cta-panel .btn-primary {
  background: #fff;
  color: var(--blog-primary);
}

.cta-panel .btn-primary span {
  color: var(--blog-primary);
}

/* 渐显入场 */
.fade-in {
  animation: fade-up 0.7s var(--blog-ease) both;
}

@media (max-width: 900px) {
  .quick-nav {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .article-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .explore-grid,
  .extras-grid {
    grid-template-columns: 1fr;
  }

  .extras-grid :deep(.widget-row) {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .hero {
    min-height: 320px;
    padding: 36px 16px;
  }

  .hero-subtitle {
    font-size: 14px;
  }

  .quick-nav {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .stats-wrap {
    grid-template-columns: repeat(2, 1fr);
  }

  .article-grid {
    grid-template-columns: 1fr;
  }

  .extras-grid :deep(.widget-row) {
    grid-template-columns: 1fr;
  }

  .cta-content h2 {
    font-size: 26px;
  }
}
</style>
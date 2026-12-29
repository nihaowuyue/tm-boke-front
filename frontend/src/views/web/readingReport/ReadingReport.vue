<template>
  <div class="report-page">
    <section class="report-hero glass-card">
      <span class="report-eyebrow">READING REPORT</span>
      <h1 class="report-title">{{ hasFootprint ? '我的阅读报告' : '博客内容图谱' }}</h1>
      <p class="report-desc">
        {{ hasFootprint
          ? '基于本机阅读足迹生成，记录你在这里停留过的每一篇文章。'
          : '打开任意文章后，这里会逐步点亮你的个人阅读足迹；当前展示全站文章概览。' }}
      </p>
      <div class="report-stats">
        <div class="report-stat">
          <strong>{{ totalCount }}</strong>
          <span>{{ hasFootprint ? '累计阅读次数' : '全站文章' }}</span>
        </div>
        <div class="report-stat">
          <strong>{{ uniqueCount }}</strong>
          <span>{{ hasFootprint ? '读过的文章' : '覆盖分类' }}</span>
        </div>
        <div class="report-stat">
          <strong>{{ activeDays }}</strong>
          <span>{{ hasFootprint ? '活跃天数' : '内容月份' }}</span>
        </div>
        <div class="report-stat">
          <strong>{{ topCategory }}</strong>
          <span>{{ hasFootprint ? '最爱分类' : '最多分类' }}</span>
        </div>
      </div>
    </section>

    <section class="report-block glass-card">
      <div class="block-head">
        <h2>{{ hasFootprint ? '阅读月份分布' : '文章发布月份分布' }}</h2>
        <span>近 12 个月</span>
      </div>
      <div class="month-chart">
        <div v-for="item in monthly" :key="item.month" class="month-col">
          <div class="month-bar-wrap">
            <div :class="['month-bar', `month-bar--${item.level}`]" />
          </div>
          <span class="month-value">{{ item.count || '' }}</span>
          <span class="month-label">{{ item.month }}月</span>
        </div>
      </div>
    </section>

    <div class="report-grid">
      <section class="report-block glass-card">
        <div class="block-head">
          <h2>分类偏好</h2>
          <span>{{ categoryRank.length }} 个分类</span>
        </div>
        <div v-if="categoryRank.length" class="category-list">
          <div v-for="item in categoryRank" :key="item.name" class="category-row">
            <span class="category-name">{{ item.name }}</span>
            <div class="category-track">
              <div :class="['category-fill', `category-fill--${item.level}`]" />
            </div>
            <span class="category-count">{{ item.count }}</span>
          </div>
        </div>
        <p v-else class="report-empty">暂无数据</p>
      </section>

      <section class="report-block glass-card">
        <div class="block-head">
          <h2>{{ hasFootprint ? '最近阅读' : '最新文章' }}</h2>
          <router-link to="/articles" class="block-more">逛逛文章 →</router-link>
        </div>
        <div v-if="topList.length" class="article-list">
          <router-link v-for="item in topList" :key="item.id" :to="`/article/${item.id}`" class="article-row">
            <span class="article-index">✦</span>
            <span class="article-title">{{ item.title }}</span>
            <span class="article-meta">{{ item.categoryName || '未分类' }}</span>
          </router-link>
        </div>
        <p v-else class="report-empty">暂无数据</p>
      </section>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 阅读报告页面
 * @desc 基于本机阅读足迹统计阅读次数、活跃天数、分类偏好与月度分布；无足迹时展示全站文章概览
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 2.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { getArticleList } from '@/api/articleApi'

const FOOTPRINT_KEY = 'blogReadingFootprint'
const MONTH_COUNT = 12

const footprint = ref([])
const articles = ref([])

const hasFootprint = computed(() => footprint.value.length > 0)
const totalCount = computed(() => hasFootprint.value
  ? footprint.value.reduce((sum, item) => sum + Number(item.count || 1), 0)
  : articles.value.length)
const uniqueCount = computed(() => hasFootprint.value ? footprint.value.length : categoryRank.value.length)
const activeDays = computed(() => new Set((hasFootprint.value ? footprint.value : articles.value)
  .map((item) => String(item.lastRead || item.publishedAt || item.createTime || '').slice(0, 10))
  .filter(Boolean)).size)
const topCategory = computed(() => categoryRank.value.length ? categoryRank.value[0].name : '—')

/** 按分类统计阅读或文章数量，降序排列 */
const categoryRank = computed(() => {
  const map = {}
  for (const item of hasFootprint.value ? footprint.value : articles.value) {
    const name = item.categoryName || '未分类'
    map[name] = (map[name] || 0) + Number(hasFootprint.value ? item.count || 1 : 1)
  }
  const max = Math.max(1, ...Object.values(map))
  return Object.keys(map).map((name) => ({
    name,
    count: map[name],
    level: Math.max(1, Math.round(map[name] / max * 10))
  })).sort((a, b) => b.count - a.count)
})

/** 近 12 个月分布，高度量化为 1~10 档避免行内样式 */
const monthly = computed(() => {
  const now = new Date()
  const buckets = []
  for (let i = MONTH_COUNT - 1; i >= 0; i -= 1) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
    const key = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
    buckets.push({ month: d.getMonth() + 1, key, count: 0, level: 1 })
  }
  const indexByKey = {}
  buckets.forEach((item, i) => { indexByKey[item.key] = i })
  for (const item of hasFootprint.value ? footprint.value : articles.value) {
    const date = String(item.lastRead || item.publishedAt || item.createTime || '')
    const target = indexByKey[date.slice(0, 7)]
    if (target !== undefined) buckets[target].count += Number(hasFootprint.value ? item.count || 1 : 1)
  }
  const max = Math.max(1, ...buckets.map((item) => item.count))
  return buckets.map((item) => ({ ...item, level: item.count ? Math.max(1, Math.round(item.count / max * 10)) : 1 }))
})

/** 最近阅读或最新文章列表 */
const topList = computed(() => {
  const source = hasFootprint.value ? footprint.value : articles.value
  return [...source].sort((a, b) => {
    if (hasFootprint.value) return String(b.lastRead || '').localeCompare(String(a.lastRead || ''))
    return String(b.publishedAt || b.createTime || '').localeCompare(String(a.publishedAt || a.createTime || ''))
  }).slice(0, 6)
})

onMounted(() => {
  try {
    const data = JSON.parse(localStorage.getItem(FOOTPRINT_KEY) || '{}')
    footprint.value = Object.values(data || {})
  } catch (e) {
    footprint.value = []
  }
  getArticleList({ page: 1, pageSize: 100 }).then((res) => {
    if (res?.code == 1) articles.value = res.data?.list || []
  }).catch(() => {})
})
</script>

<style lang="scss" scoped>
.report-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.report-hero {
  padding: 40px 44px;
  position: relative;
  overflow: hidden;
}

.report-eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--blog-primary);
}

.report-title {
  margin: 8px 0 6px;
  font-size: 30px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.report-desc {
  margin: 0 0 28px;
  font-size: 14px;
  color: var(--blog-text-secondary);
}

.report-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
}

.report-stat {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 18px;
  border-radius: var(--blog-radius);
  background: var(--blog-surface-2);

  strong {
    font-size: 26px;
    background: var(--blog-gradient-text);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }

  span {
    font-size: 12px;
    color: var(--blog-text-muted);
  }
}

.report-block {
  padding: 24px 28px;
}

.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;

  h2 {
    margin: 0;
    font-size: 17px;
  }

  span,
  .block-more {
    font-size: 12px;
    color: var(--blog-text-muted);
  }
}

.month-chart {
  display: grid;
  grid-template-columns: repeat(12, 1fr);
  gap: 8px;
  align-items: end;
}

.month-col {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.month-bar-wrap {
  display: flex;
  align-items: flex-end;
  width: 100%;
  height: 140px;
}

.month-bar {
  width: 100%;
  border-radius: 6px 6px 0 0;
  background: var(--blog-gradient);
  opacity: 0.9;
  transition: height 0.4s var(--blog-ease);

  @for $level from 1 through 10 {
    &--#{$level} { height: #{$level * 10}%; }
  }
}

.month-value,
.month-label {
  font-size: 11px;
  color: var(--blog-text-muted);
}

.report-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}

.category-list,
.article-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.category-row {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
}

.category-name {
  width: 96px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.category-track {
  flex: 1;
  height: 8px;
  border-radius: 999px;
  background: var(--blog-surface-2);
  overflow: hidden;
}

.category-fill {
  height: 100%;
  border-radius: 999px;
  background: var(--blog-gradient-cool);

  @for $level from 1 through 10 {
    &--#{$level} { width: #{$level * 10}%; }
  }
}

.category-count {
  width: 28px;
  text-align: right;
  color: var(--blog-text-muted);
}

.article-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: 10px;
  color: var(--blog-text);
  font-size: 13px;

  &:hover {
    background: var(--blog-primary-soft);
  }
}

.article-index {
  color: var(--blog-primary);
}

.article-title {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.article-meta {
  font-size: 11px;
  color: var(--blog-text-muted);
}

.report-empty {
  color: var(--blog-text-muted);
  font-size: 13px;
}

@media (max-width: 768px) {
  .report-hero { padding: 28px 20px; }
  .report-stats { grid-template-columns: repeat(2, 1fr); }
  .report-grid { grid-template-columns: 1fr; }
  .month-chart { gap: 3px; }
  .month-bar-wrap { height: 100px; }
}
</style>

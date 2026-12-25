<template>
  <section v-if="platforms.length" class="hot-section fade-in">
    <div class="hot-glow hot-glow-left" />
    <div class="hot-glow hot-glow-right" />

    <div class="hot-head">
      <div class="hot-heading">
        <span class="hot-eyebrow">TRENDING NOW</span>
        <h2 class="hot-title">全网热搜 <span class="hot-title-accent">实时榜</span></h2>
        <div class="hot-meta">
          <span class="live-dot" />
          <span>每 3 小时自动更新</span>
          <span v-if="updateText" class="hot-update">{{ updateText }}</span>
        </div>
      </div>
      <div class="platform-tabs">
        <button
          v-for="p in platforms"
          :key="p.key"
          type="button"
          class="platform-tab"
          :class="{ 'platform-tab--active': activeKey === p.key }"
          @click="activeKey = p.key"
        >{{ p.name }}</button>
      </div>
    </div>

    <div class="hot-body">
      <div class="podium">
        <a
          v-for="item in topThree"
          :key="item.rankNo"
          :href="item.url"
          target="_blank"
          rel="noopener noreferrer"
          class="podium-card"
          :class="`podium-card--rank${item.rankNo}`"
        >
          <span class="podium-rank">{{ item.rankNo }}</span>
          <span v-if="Number(item.rankNo) === 1" class="podium-crown">✦</span>
          <h3 class="podium-title">{{ item.title }}</h3>
          <div class="podium-foot">
            <span class="hot-pill">🔥 {{ item.hotValue || '热门' }}</span>
            <span class="podium-arrow">↗</span>
          </div>
        </a>
      </div>

      <div class="rank-list">
        <a
          v-for="item in restItems"
          :key="item.rankNo"
          :href="item.url"
          target="_blank"
          rel="noopener noreferrer"
          class="rank-row"
        >
          <span class="rank-index">{{ String(item.rankNo).padStart(2, '0') }}</span>
          <span class="rank-title">{{ item.title }}</span>
          <span class="rank-heat">
            <span class="heat-bar" :class="`heat-bar--${heatLevel(item.rankNo)}`"><i /></span>
            <span class="heat-text">{{ item.hotValue || '热' }}</span>
          </span>
        </a>
      </div>
    </div>
  </section>
</template>

<script setup>
/**
 * @file 全网热搜榜单组件
 * @desc 博客首页展示各平台公开热搜前20，Top3 领奖台 + 4~20 热度条 + 平台切换
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { getHotSearch } from '@/api/portalApi'

/** 平台固定顺序与显示名称 */
const PLATFORM_ORDER = ['baidu', 'sohu', 'toutiao', 'sina']
const PLATFORM_NAMES = {
  baidu: '百度热搜',
  sohu: '搜狐热点',
  toutiao: '今日头条',
  sina: '新浪新闻'
}

const allItems = ref([])
const activeKey = ref('baidu')

const platforms = computed(() =>
  PLATFORM_ORDER
    .filter((key) => allItems.value.some((item) => item.platform === key))
    .map((key) => ({ key, name: PLATFORM_NAMES[key] }))
)

const currentItems = computed(() => allItems.value.filter((item) => item.platform === activeKey.value))

/** 领奖台按 2、1、3 顺序排列，让第一名居中最高 */
const topThree = computed(() => [2, 1, 3]
  .map((rank) => currentItems.value.find((item) => Number(item.rankNo) === rank))
  .filter(Boolean))

const restItems = computed(() => currentItems.value.filter((item) => Number(item.rankNo) > 3))

const updateText = computed(() => {
  const raw = currentItems.value[0]?.fetchTime
  return raw ? String(raw).replace('T', ' ').slice(5, 16) + ' 更新' : ''
})

/** 按排名映射热度条档位 1~5 */
function heatLevel(rankNo) {
  const rank = Number(rankNo) || 20
  if (rank <= 6) return 5
  if (rank <= 10) return 4
  if (rank <= 15) return 3
  return 2
}

/** 加载公开热搜缓存 */
function loadHotSearch() {
  getHotSearch().then((res) => {
    if (res?.code == 1 && Array.isArray(res.data)) {
      allItems.value = res.data
    }
  }).catch(() => {})
}

onMounted(loadHotSearch)
</script>

<style lang="scss" scoped>
.hot-section {
  position: relative;
  margin: 48px 0;
  padding: 36px 32px 32px;
  border-radius: var(--blog-radius-lg);
  background: linear-gradient(145deg, rgba(91, 91, 214, 0.09), rgba(236, 72, 153, 0.07) 55%, rgba(14, 165, 183, 0.08));
  border: 1px solid var(--blog-border-strong);
  box-shadow: var(--blog-shadow-md), var(--blog-inset-hl);
  overflow: hidden;
  isolation: isolate;
}

.hot-glow {
  position: absolute;
  z-index: -1;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  filter: blur(80px);
  pointer-events: none;
  animation: hot-float 12s ease-in-out infinite;
}

.hot-glow-left {
  top: -180px;
  left: -100px;
  background: var(--blog-aurora-1);
}

.hot-glow-right {
  bottom: -220px;
  right: -80px;
  background: var(--blog-aurora-2);
  animation-delay: -6s;
}

.hot-head {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 28px;
}

.hot-eyebrow {
  display: inline-block;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hot-title {
  margin: 6px 0 8px;
  font-size: 30px;
  font-weight: 800;
  letter-spacing: -0.5px;
  color: var(--blog-text);
}

.hot-title-accent {
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hot-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--blog-text-secondary);
}

.live-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10b981;
  box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.55);
  animation: live-pulse 2s infinite;
}

.hot-update {
  opacity: 0.75;
}

.platform-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.platform-tab {
  padding: 8px 16px;
  border: 1px solid var(--blog-border);
  border-radius: 999px;
  background: var(--blog-glass-bg);
  color: var(--blog-text-secondary);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s var(--blog-ease);
}

.platform-tab:hover {
  border-color: var(--blog-border-strong);
  color: var(--blog-text);
  transform: translateY(-2px);
}

.platform-tab--active {
  border-color: transparent;
  background: var(--blog-gradient);
  color: #fff;
  box-shadow: var(--blog-shadow-glow);
}

.hot-body {
  display: grid;
  grid-template-columns: 1.05fr 1fr;
  gap: 22px;
  align-items: start;
}

/* Top3 领奖台 */
.podium {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  align-items: end;
}

.podium-card {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 168px;
  padding: 18px 14px 14px;
  border-radius: 18px;
  border: 1px solid var(--blog-glass-border);
  background: var(--blog-surface);
  box-shadow: var(--blog-shadow-sm);
  text-decoration: none;
  color: var(--blog-text);
  overflow: hidden;
  transition: transform 0.3s var(--blog-ease), box-shadow 0.3s var(--blog-ease);
}

.podium-card::before {
  content: '';
  position: absolute;
  inset: 0 0 auto 0;
  height: 4px;
}

.podium-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--blog-shadow-lg);
}

.podium-card--rank1 {
  min-height: 208px;
  box-shadow: 0 18px 40px rgba(245, 158, 11, 0.22);
  animation: champion-breathe 3.4s ease-in-out infinite;
}

.podium-card--rank1::before { background: linear-gradient(90deg, #f59e0b, #fbbf24, #f97316); }
.podium-card--rank2::before { background: linear-gradient(90deg, #94a3b8, #e2e8f0, #cbd5e1); }
.podium-card--rank3::before { background: linear-gradient(90deg, #d97706, #fb923c, #f59e0b); }

.podium-rank {
  font-size: 34px;
  font-weight: 900;
  line-height: 1;
  font-style: italic;
  opacity: 0.9;
}

.podium-card--rank1 .podium-rank { color: #f59e0b; }
.podium-card--rank2 .podium-rank { color: #94a3b8; }
.podium-card--rank3 .podium-rank { color: #d97706; }

.podium-crown {
  position: absolute;
  top: 12px;
  right: 14px;
  font-size: 20px;
  color: #fbbf24;
  text-shadow: 0 0 14px rgba(251, 191, 36, 0.8);
}

.podium-title {
  margin: 14px 0;
  font-size: 14px;
  font-weight: 700;
  line-height: 1.5;
  color: var(--blog-text);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.podium-card--rank1 .podium-title {
  font-size: 15px;
  -webkit-line-clamp: 4;
}

.podium-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
}

.hot-pill {
  font-size: 11px;
  color: var(--blog-text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.podium-arrow {
  font-size: 14px;
  color: var(--blog-primary);
  transition: transform 0.25s var(--blog-ease);
}

.podium-card:hover .podium-arrow {
  transform: translate(3px, -3px);
}

/* 4~20 名榜单 */
.rank-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.rank-row {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 9px 12px;
  border-radius: 10px;
  background: var(--blog-glass-bg);
  border: 1px solid transparent;
  text-decoration: none;
  color: var(--blog-text);
  overflow: hidden;
  transition: all 0.25s var(--blog-ease);
}

.rank-row::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: var(--blog-gradient);
  transform: scaleY(0);
  transition: transform 0.25s var(--blog-ease);
}

.rank-row:hover {
  transform: translateX(4px);
  border-color: var(--blog-border-strong);
  box-shadow: var(--blog-shadow-sm);
}

.rank-row:hover::before {
  transform: scaleY(1);
}

.rank-index {
  flex: none;
  width: 24px;
  font-size: 13px;
  font-weight: 800;
  font-style: italic;
  color: var(--blog-text-muted);
}

.rank-title {
  flex: 1;
  font-size: 13px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.rank-row:hover .rank-title {
  color: var(--blog-primary);
}

.rank-heat {
  flex: none;
  display: flex;
  align-items: center;
  gap: 8px;
}

.heat-bar {
  display: block;
  width: 54px;
  height: 4px;
  border-radius: 99px;
  background: var(--blog-surface-2);
  overflow: hidden;
}

.heat-bar i {
  display: block;
  height: 100%;
  border-radius: 99px;
  background: var(--blog-gradient);
  transition: width 0.3s var(--blog-ease);
}

.heat-bar--5 i { width: 100%; }
.heat-bar--4 i { width: 78%; }
.heat-bar--3 i { width: 56%; }
.heat-bar--2 i { width: 36%; }

.heat-text {
  min-width: 54px;
  text-align: right;
  font-size: 11px;
  color: var(--blog-text-muted);
  font-variant-numeric: tabular-nums;
}

@keyframes live-pulse {
  0% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.55); }
  70% { box-shadow: 0 0 0 8px rgba(16, 185, 129, 0); }
  100% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0); }
}

@keyframes hot-float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(30px, 24px) scale(1.12); }
}

@keyframes champion-breathe {
  0%, 100% { box-shadow: 0 14px 34px rgba(245, 158, 11, 0.18); }
  50% { box-shadow: 0 20px 46px rgba(245, 158, 11, 0.34); }
}

@media (max-width: 900px) {
  .hot-section { padding: 26px 18px; }
  .hot-body { grid-template-columns: 1fr; }
  .podium-card { min-height: 140px; }
  .podium-card--rank1 { min-height: 164px; }
  .podium-rank { font-size: 26px; }
  .podium-title { font-size: 12px; }
  .heat-bar { display: none; }
}
</style>

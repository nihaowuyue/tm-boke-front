<template>
  <section v-if="platforms.length" class="hot-section fade-in">
    <div class="hot-glow hot-glow-left" />
    <div class="hot-glow hot-glow-right" />

    <header class="hot-head">
      <div class="hot-heading">
        <div class="hot-title-row">
          <span class="hot-flame">🔥</span>
          <h2 class="hot-title">全网热搜榜</h2>
          <span class="live-badge"><span class="live-dot" />LIVE</span>
        </div>
        <p class="hot-subtitle">
          汇聚公开榜单 · 每 3 小时自动更新
          <span v-if="updateText" class="hot-update">· {{ updateText }}</span>
        </p>
      </div>
      <div class="platform-tabs">
        <button
          v-for="p in platforms"
          :key="p.key"
          type="button"
          class="platform-tab"
          :class="[`platform-tab--${p.key}`, { 'platform-tab--active': activeKey === p.key }]"
          @click="activeKey = p.key"
        ><span class="tab-dot" />{{ p.name }}</button>
      </div>
    </header>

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
        <div class="podium-top">
          <span class="podium-num">{{ String(item.rankNo).padStart(2, '0') }}</span>
          <span class="podium-tag">{{ Number(item.rankNo) === 1 ? '✦ TOP 1' : `TOP ${item.rankNo}` }}</span>
        </div>
        <h3 class="podium-title">{{ item.title }}</h3>
        <div class="podium-foot">
          <span class="hot-value">🔥 {{ item.hotValue || '热门' }}</span>
          <span class="podium-arrow">↗</span>
        </div>
      </a>
    </div>

    <div class="rank-divider"><span>04 — 20</span></div>

    <div class="rank-list">
      <a
        v-for="item in restItems"
        :key="item.rankNo"
        :href="item.url"
        target="_blank"
        rel="noopener noreferrer"
        class="rank-row"
        :class="`rank-row--${heatLevel(item.rankNo)}`"
      >
        <span class="rank-index">{{ String(item.rankNo).padStart(2, '0') }}</span>
        <span class="rank-title">{{ item.title }}</span>
        <span class="rank-heat">
          <span class="heat-bar"><i /></span>
          <span class="heat-text">{{ item.hotValue || '热' }}</span>
        </span>
        <span class="rank-arrow">↗</span>
      </a>
    </div>
  </section>
</template>

<script setup>
/**
 * @file 全网热搜榜单组件
 * @desc 博客首页展示各平台公开热搜前20，全宽对齐榜单面板：Top3 奖牌卡 + 4~20 紧凑列表 + 平台切换
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 2.0.0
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

/** 领奖台按 2、1、3 顺序排列，让第一名居中 */
const topThree = computed(() => [2, 1, 3]
  .map((rank) => currentItems.value.find((item) => Number(item.rankNo) === rank))
  .filter(Boolean))

const restItems = computed(() => currentItems.value.filter((item) => Number(item.rankNo) > 3))

const updateText = computed(() => {
  const raw = currentItems.value[0]?.fetchTime
  return raw ? String(raw).replace('T', ' ').slice(5, 16) + ' 更新' : ''
})

/**
 * 按排名映射热度条档位 1~5
 * @param {number} rankNo 榜单名次
 * @returns {number} 热度档位 2~5
 */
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
  margin: 24px 0 0;
  padding: 28px 28px 24px;
  border-radius: var(--blog-radius-lg);
  background: linear-gradient(145deg, rgba(91, 91, 214, 0.06), rgba(236, 72, 153, 0.04) 55%, rgba(14, 165, 183, 0.05));
  border: 1px solid var(--blog-border);
  box-shadow: var(--blog-shadow-md), var(--blog-inset-hl);
  overflow: hidden;
  isolation: isolate;
}

.hot-glow {
  position: absolute;
  z-index: -1;
  width: 380px;
  height: 380px;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.55;
  pointer-events: none;
  animation: hot-float 14s ease-in-out infinite;
}

.hot-glow-left {
  top: -200px;
  left: -120px;
  background: var(--blog-aurora-1);
}

.hot-glow-right {
  bottom: -240px;
  right: -100px;
  background: var(--blog-aurora-2);
  animation-delay: -7s;
}

/* 头部工具栏：标题与平台切换左右对齐 */
.hot-head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 20px;
  margin-bottom: 22px;
  border-bottom: 1px solid var(--blog-border);
}

.hot-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.hot-flame {
  font-size: 22px;
}

.hot-title {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  letter-spacing: -0.5px;
  color: var(--blog-text);
}

.live-badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 3px 9px;
  border-radius: 999px;
  border: 1px solid rgba(16, 185, 129, 0.3);
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1px;
}

.live-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #10b981;
  animation: live-pulse 2s infinite;
}

.hot-subtitle {
  margin: 6px 0 0;
  font-size: 12px;
  color: var(--blog-text-muted);
}

.hot-update {
  margin-left: 6px;
}

.platform-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.platform-tab {
  --tab-color: var(--blog-primary);
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 9px 14px;
  border: 1px solid var(--blog-border);
  border-radius: 12px;
  background: var(--blog-glass-bg);
  color: var(--blog-text-secondary);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.25s var(--blog-ease), border-color 0.25s var(--blog-ease), color 0.25s var(--blog-ease);
}

.platform-tab--baidu { --tab-color: #3b82f6; }
.platform-tab--sohu { --tab-color: #f97316; }
.platform-tab--toutiao { --tab-color: #ef4444; }
.platform-tab--sina { --tab-color: #a855f7; }

.tab-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--tab-color);
}

.platform-tab:hover {
  transform: translateY(-2px);
  border-color: var(--tab-color);
  color: var(--blog-text);
}

.platform-tab--active {
  border-color: var(--tab-color);
  background: var(--blog-primary-soft);
  color: var(--blog-text);
  box-shadow: 0 4px 16px rgba(91, 91, 214, 0.12);
}

/* Top3 全宽三等分，避免窄卡片挤压标题 */
.podium {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  align-items: stretch;
}

.podium-card {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 156px;
  padding: 18px 20px 16px;
  border-radius: 18px;
  border: 1px solid var(--blog-border);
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
  height: 3px;
}

.podium-card:hover {
  transform: translateY(-5px);
  box-shadow: var(--blog-shadow-lg);
}

.podium-card--rank1 {
  border-color: rgba(245, 158, 11, 0.4);
  box-shadow: 0 12px 32px rgba(245, 158, 11, 0.14);
}

.podium-card--rank1::before { background: linear-gradient(90deg, #f59e0b, #fbbf24, #f97316); }
.podium-card--rank2::before { background: linear-gradient(90deg, #94a3b8, #e2e8f0, #cbd5e1); }
.podium-card--rank3::before { background: linear-gradient(90deg, #d97706, #fb923c, #f59e0b); }

.podium-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.podium-num {
  font-size: 30px;
  font-weight: 900;
  font-style: italic;
  line-height: 1;
  letter-spacing: -1px;
}

.podium-card--rank1 .podium-num { color: #f59e0b; }
.podium-card--rank2 .podium-num { color: #94a3b8; }
.podium-card--rank3 .podium-num { color: #d97706; }

.podium-tag {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.8px;
  color: #fff;
}

.podium-card--rank1 .podium-tag { background: #f59e0b; }
.podium-card--rank2 .podium-tag { background: #94a3b8; }
.podium-card--rank3 .podium-tag { background: #d97706; }

.podium-title {
  margin: 12px 0;
  font-size: 15px;
  font-weight: 700;
  line-height: 1.55;
  color: var(--blog-text);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.podium-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.hot-value {
  font-size: 11px;
  color: var(--blog-text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.podium-arrow {
  font-size: 15px;
  color: var(--blog-primary);
  transition: transform 0.25s var(--blog-ease);
}

.podium-card:hover .podium-arrow {
  transform: translate(3px, -3px);
}

/* 分隔线 */
.rank-divider {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 20px 0 12px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--blog-text-muted);
}

.rank-divider::before,
.rank-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--blog-border);
}

/* 4~20 名紧凑榜单 */
.rank-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.rank-row {
  display: grid;
  grid-template-columns: 30px minmax(0, 1fr) 130px 16px;
  align-items: center;
  gap: 10px;
  padding: 9px 12px;
  border-radius: 10px;
  border: 1px solid transparent;
  background: var(--blog-glass-bg);
  text-decoration: none;
  color: var(--blog-text);
  transition: transform 0.25s var(--blog-ease), border-color 0.25s var(--blog-ease), background 0.25s var(--blog-ease);
}

.rank-row:hover {
  transform: translateX(3px);
  border-color: var(--blog-border-strong);
  background: var(--blog-surface);
}

.rank-index {
  font-size: 12px;
  font-weight: 800;
  font-style: italic;
  font-variant-numeric: tabular-nums;
  color: var(--blog-text-muted);
}

.rank-row--5 .rank-index,
.rank-row--4 .rank-index {
  color: var(--blog-primary);
}

.rank-title {
  font-size: 13px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.rank-row:hover .rank-title {
  color: var(--blog-primary);
}

.rank-heat {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
}

.heat-bar {
  display: block;
  width: 44px;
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

.rank-row--5 .heat-bar i { width: 100%; }
.rank-row--4 .heat-bar i { width: 78%; }
.rank-row--3 .heat-bar i { width: 56%; }
.rank-row--2 .heat-bar i { width: 36%; }

.heat-text {
  min-width: 56px;
  text-align: right;
  font-size: 11px;
  font-variant-numeric: tabular-nums;
  color: var(--blog-text-muted);
}

.rank-arrow {
  font-size: 12px;
  color: var(--blog-primary);
  opacity: 0;
  transition: opacity 0.25s var(--blog-ease);
}

.rank-row:hover .rank-arrow {
  opacity: 1;
}

@keyframes live-pulse {
  0% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.55); }
  70% { box-shadow: 0 0 0 7px rgba(16, 185, 129, 0); }
  100% { box-shadow: 0 0 0 0 rgba(16, 185, 129, 0); }
}

@keyframes hot-float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(24px, 20px) scale(1.1); }
}

@media (max-width: 900px) {
  .hot-section { padding: 22px 16px 18px; }
  .hot-head { align-items: flex-start; }
  .podium { grid-template-columns: 1fr; gap: 10px; }
  .podium-card { min-height: 0; padding: 14px 16px; }
  .podium-title { margin: 8px 0; -webkit-line-clamp: 3; }
  .rank-row { grid-template-columns: 26px minmax(0, 1fr) auto; }
  .heat-bar,
  .rank-arrow { display: none; }
  .heat-text { min-width: 0; }
}
</style>

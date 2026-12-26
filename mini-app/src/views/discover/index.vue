<template>
  <div class="page-shell discover-page">
    <header class="page-head">
      <div>
        <h1 class="page-title">发现</h1>
        <p class="page-subtitle">热搜 · 命理 · 游戏 · 留言</p>
      </div>
      <span class="discover-badge">✦ 掌上百宝箱</span>
    </header>

    <div class="feature-banner glass-card">
      <div class="banner-glow" />
      <div class="banner-text">
        <p class="banner-kicker">天机历 · 每日宜忌</p>
        <h2 class="banner-title">{{ todayText }}</h2>
        <p class="banner-sub">宜：{{ todayAlmanac.yi.slice(0, 3).join(' · ') || '静心阅读' }}</p>
      </div>
      <button type="button" class="banner-btn" @click="router.push('/discover/calendar')">查看黄历 ›</button>
    </div>

    <div class="section-head"><span class="section-title">◈ 玩乐与工具</span></div>
    <div class="tool-grid">
      <button v-for="tool in tools" :key="tool.path" type="button" class="tool-card glass-card" @click="router.push(tool.path)">
        <span class="tool-icon" :style="{ background: tool.bg }">{{ tool.icon }}</span>
        <span class="tool-name">{{ tool.name }}</span>
        <span class="tool-desc">{{ tool.desc }}</span>
      </button>
    </div>

    <div class="section-head"><span class="section-title">✧ 更多内容</span></div>
    <div class="link-list glass-card">
      <button v-for="item in moreLinks" :key="item.path" type="button" class="link-row" @click="router.push(item.path)">
        <span class="link-icon">{{ item.icon }}</span>
        <span class="link-name">{{ item.name }}</span>
        <span class="link-arrow">›</span>
      </button>
    </div>

    <div class="section-head"><span class="section-title">🔥 热搜速览</span></div>
    <HotTrending :limit="8" />
  </div>
</template>

<script setup>
/**
 * @file 发现页
 * @desc 今日黄历横幅、工具宫格、内容入口与热搜速览
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import HotTrending from '@/components/HotTrending.vue'
import { getDayAlmanac } from '@/utils/almanac'

const router = useRouter()
const todayAlmanac = computed(() => getDayAlmanac(new Date()).lunar)
const todayText = computed(() => `${todayAlmanac.value.monthInChinese}${todayAlmanac.value.dayInChinese} · ${todayAlmanac.value.dayGanZhi}`)

const tools = [
  { path: '/discover/calendar', name: '天机历', desc: '黄历八字卜卦风水', icon: '☷', bg: 'linear-gradient(135deg,#fbe3a1,#d78a3c)' },
  { path: '/discover/games', name: '游戏厅', desc: '四款零负担小游戏', icon: '🎮', bg: 'linear-gradient(135deg,#48e5ff,#5b8cff)' },
  { path: '/discover/guestbook', name: '留言墙', desc: '留下此刻的心情', icon: '✉', bg: 'linear-gradient(135deg,#ff6ec7,#ff8b6b)' },
  { path: '/discover/hot-search', name: '全网热搜', desc: '四平台实时前20', icon: '🔥', bg: 'linear-gradient(135deg,#ff7a59,#ff4f7b)' }
]

const moreLinks = [
  { path: '/discover/content/moment', name: '说说动态', icon: '💭' },
  { path: '/discover/content/gallery', name: '光影相册', icon: '🖼' },
  { path: '/discover/content/collection', name: '专栏合集', icon: '📚' },
  { path: '/discover/content/project', name: '项目展示', icon: '🚀' },
  { path: '/discover/links', name: '友情链接', icon: '🔗' },
  { path: '/discover/about', name: '关于我', icon: '☺' }
]
</script>

<style scoped lang="scss">
.discover-page {
  padding-top: calc(env(safe-area-inset-top) + 12px);
}

.discover-badge {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 10px;
  color: var(--ma-gold);
  border: 1px solid rgba(247, 200, 107, 0.35);
  background: rgba(247, 200, 107, 0.1);
}

.feature-banner {
  position: relative;
  padding: 18px 16px;
  overflow: hidden;
  border-color: rgba(247, 200, 107, 0.28);
  background: linear-gradient(135deg, rgba(38, 30, 26, 0.9), rgba(20, 24, 52, 0.85));
}

.banner-glow {
  position: absolute;
  top: -60px;
  right: -30px;
  width: 160px;
  height: 160px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(247, 200, 107, 0.35), transparent 70%);
}

.banner-kicker {
  font-size: 10px;
  letter-spacing: 2px;
  color: var(--ma-gold);
}

.banner-title {
  margin-top: 6px;
  font-size: 20px;
  font-weight: 900;
  background: var(--ma-gold-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.banner-sub {
  margin-top: 6px;
  font-size: 11px;
  color: var(--ma-text-sub);
}

.banner-btn {
  margin-top: 14px;
  height: 30px;
  padding: 0 12px;
  border-radius: 10px;
  border: 1px solid rgba(247, 200, 107, 0.4);
  background: rgba(247, 200, 107, 0.14);
  color: var(--ma-gold);
  font-size: 11px;
  font-weight: 700;
  cursor: pointer;
}

.tool-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.tool-card {
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 5px;
  cursor: pointer;
}

.tool-icon {
  width: 40px;
  height: 40px;
  border-radius: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #fff;
  margin-bottom: 4px;
}

.tool-name {
  font-size: 14px;
  font-weight: 800;
}

.tool-desc {
  font-size: 11px;
  color: var(--ma-text-muted);
}

.link-list {
  padding: 2px 12px;
}

.link-row {
  width: 100%;
  height: 46px;
  border: none;
  border-bottom: 1px solid var(--ma-border);
  background: transparent;
  color: var(--ma-text);
  display: flex;
  align-items: center;
  gap: 10px;
  text-align: left;
  cursor: pointer;
}

.link-row:last-child {
  border-bottom: none;
}

.link-icon {
  font-size: 17px;
}

.link-name {
  flex: 1;
  font-size: 13px;
}

.link-arrow {
  color: var(--ma-text-muted);
  font-size: 18px;
}
</style>

<template>
  <view class="page-shell discover-page">
    <PageHeader title="发现" :back="false">
      <template #right>
        <text class="discover-badge">✦ 百宝箱</text>
      </template>
    </PageHeader>

    <view class="feature-banner glass-card">
      <view class="banner-glow" />
      <text class="banner-kicker">☷ 天机历 · 每日宜忌</text>
      <text class="banner-title">{{ todayText }}</text>
      <text class="banner-sub">宜：{{ todayAlmanac.yi.slice(0, 3).join(' · ') || '静心阅读' }}</text>
      <view class="banner-btn" @tap="go('/pages/discover/fun/calendar')">查看黄历 ›</view>
    </view>

    <view class="section-head"><text class="section-title">◈ 玩乐与工具</text></view>
    <view class="tool-grid">
      <view v-for="tool in tools" :key="tool.path" class="tool-card glass-card" @tap="go(tool.path)">
        <view class="tool-icon" :style="{ background: tool.bg }"><text>{{ tool.icon }}</text></view>
        <text class="tool-name">{{ tool.name }}</text>
        <text class="tool-desc">{{ tool.desc }}</text>
      </view>
    </view>

    <view class="section-head"><text class="section-title">✧ 更多内容</text></view>
    <view class="link-list glass-card">
      <view v-for="item in moreLinks" :key="item.path" class="link-row" @tap="go(item.path)">
        <text class="link-icon">{{ item.icon }}</text>
        <text class="link-name">{{ item.name }}</text>
        <text class="link-arrow">›</text>
      </view>
    </view>

    <view class="section-head"><text class="section-title">🔥 热搜速览</text></view>
    <HotTrending :limit="8" />
  </view>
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
import { onShow } from '@dcloudio/uni-app'
import PageHeader from '@/components/PageHeader.vue'
import HotTrending from '@/components/HotTrending.vue'
import { getDayAlmanac } from '@/utils/almanac'

const todayAlmanac = computed(() => getDayAlmanac(new Date()).lunar)
const todayText = computed(() => `${todayAlmanac.value.monthInChinese}${todayAlmanac.value.dayInChinese} · ${todayAlmanac.value.dayGanZhi}`)

const tools = [
  { path: '/pages/discover/fun/calendar', name: '天机历', desc: '黄历八字卜卦风水', icon: '☷', bg: 'linear-gradient(135deg,#fbe3a1,#d78a3c)' },
  { path: '/pages/discover/fun/games', name: '游戏厅', desc: '四款零负担小游戏', icon: '🎮', bg: 'linear-gradient(135deg,#48e5ff,#5b8cff)' },
  { path: '/pages/discover/sub/guestbook', name: '留言墙', desc: '留下此刻的心情', icon: '✉', bg: 'linear-gradient(135deg,#ff6ec7,#ff8b6b)' },
  { path: '/pages/discover/sub/hot-search', name: '全网热搜', desc: '四平台实时前20', icon: '🔥', bg: 'linear-gradient(135deg,#ff7a59,#ff4f7b)' }
]

const moreLinks = [
  { path: '/pages/discover/sub/galaxy', name: '文章星系', icon: '✧' },
  { path: '/pages/discover/sub/reading-report', name: '阅读报告', icon: '▤' },
  { path: '/pages/discover/sub/content?type=moment', name: '说说动态', icon: '💭' },
  { path: '/pages/discover/sub/content?type=gallery', name: '光影相册', icon: '🖼' },
  { path: '/pages/discover/sub/content?type=collection', name: '专栏合集', icon: '📚' },
  { path: '/pages/discover/sub/content?type=project', name: '项目展示', icon: '🚀' },
  { path: '/pages/discover/sub/links', name: '友情链接', icon: '🔗' },
  { path: '/pages/discover/sub/about', name: '关于我', icon: '☺' }
]

/**
 * 跳转页面
 * @param {string} path 路径
 * @returns {void}
 */
function go(path) {
  uni.navigateTo({ url: path })
}

onShow(() => {
  uni.$emit('tabChange', 2)
})
</script>

<style scoped lang="scss">
.discover-page {
  padding-top: env(safe-area-inset-top);
}

.discover-badge {
  padding: 6rpx 18rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  color: #f7c86b;
  border: 1rpx solid rgba(247, 200, 107, 0.35);
  background: rgba(247, 200, 107, 0.1);
}

.feature-banner {
  position: relative;
  padding: 36rpx 32rpx;
  overflow: hidden;
  border-color: rgba(247, 200, 107, 0.28);
  background: linear-gradient(135deg, rgba(38, 30, 26, 0.9), rgba(20, 24, 52, 0.85));
}

.banner-glow {
  position: absolute;
  top: -120rpx;
  right: -60rpx;
  width: 320rpx;
  height: 320rpx;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(247, 200, 107, 0.35), transparent 70%);
}

.banner-kicker {
  display: block;
  font-size: 20rpx;
  letter-spacing: 4rpx;
  color: #f7c86b;
}

.banner-title {
  display: block;
  margin-top: 12rpx;
  font-size: 40rpx;
  font-weight: 900;
  background: linear-gradient(135deg, #fbe3a1, #f1b95a, #d78a3c);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.banner-sub {
  display: block;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: #aeb8dc;
}

.banner-btn {
  display: inline-block;
  margin-top: 28rpx;
  height: 60rpx;
  line-height: 58rpx;
  padding: 0 24rpx;
  border-radius: 18rpx;
  border: 1rpx solid rgba(247, 200, 107, 0.4);
  background: rgba(247, 200, 107, 0.14);
  color: #f7c86b;
  font-size: 22rpx;
  font-weight: 700;
}

.tool-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.tool-card {
  width: calc(50% - 10rpx);
  padding: 28rpx;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.tool-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  color: #fff;
  margin-bottom: 8rpx;
}

.tool-name {
  font-size: 28rpx;
  font-weight: 800;
}

.tool-desc {
  font-size: 22rpx;
  color: #7b86b0;
}

.link-list {
  padding: 0 24rpx;
}

.link-row {
  height: 92rpx;
  display: flex;
  align-items: center;
  gap: 20rpx;
  border-bottom: 1rpx solid rgba(140, 160, 255, 0.14);
}

.link-row:last-child {
  border-bottom: none;
}

.link-icon {
  font-size: 34rpx;
}

.link-name {
  flex: 1;
  font-size: 26rpx;
}

.link-arrow {
  font-size: 36rpx;
  color: #7b86b0;
}
</style>

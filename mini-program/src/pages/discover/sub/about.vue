<template>
  <view class="page-shell">
    <view class="about-hero glass-card">
      <view class="halo-ring" />
      <view class="about-avatar" :class="{ 'about-avatar--image': isLogoImage }">
        <image v-if="isLogoImage" :src="appStore.siteConfig.logo" mode="aspectFill" />
        <text v-else>✦</text>
      </view>
      <text class="about-name">你好，我是 <text class="gradient-text">{{ appStore.siteConfig.name || '站长' }}</text></text>
      <text class="about-slogan">{{ appStore.siteConfig.slogan || appStore.siteConfig.signature || '用文字记录成长，用代码创造可能。' }}</text>
      <view class="about-tags">
        <text>前端开发</text><text>技术写作</text><text>生活记录</text>
      </view>
      <view class="about-actions">
        <view class="ma-btn-ghost" @tap="go('/pages/discover/sub/guestbook')">✉ 给我留言</view>
        <view class="ma-btn-ghost" @tap="goArticles">▤ 阅读文章</view>
      </view>
    </view>

    <view class="about-stats">
      <view class="stat-card glass-card"><text class="stat-num">{{ articleCount }}</text><text class="stat-label">已发布文章</text></view>
      <view class="stat-card glass-card"><text class="stat-num">{{ appStore.siteConfig.icp ? '已备案' : '持续更新' }}</text><text class="stat-label">站点状态</text></view>
      <view class="stat-card glass-card"><text class="stat-num">✦</text><text class="stat-label">热爱分享</text></view>
    </view>

    <view v-if="safeHtml" class="about-content glass-card">
      <rich-text :nodes="safeHtml" />
    </view>
  </view>
</template>

<script setup>
/**
 * @file 关于我（分包）
 * @desc 光环头像名片、站点签名与 hand-written 手札
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { marked } from 'marked'
import { getArticleList, getPageBySlug } from '@/api'
import { appStore } from '@/store/app'

const pageContent = ref('')
const articleCount = ref(0)
const isLogoImage = computed(() => /^(https?:|\/)/.test(String(appStore.siteConfig.logo || '')))
const safeHtml = computed(() => String(marked.parse(pageContent.value || ''))
  .replace(/<script[\s\S]*?<\/script>/gi, '')
  .replace(/\son\w+\s*=\s*["'][^"']*["']/gi, ''))

/**
 * 跳转页面
 * @param {string} path 路径
 * @returns {void}
 */
function go(path) {
  uni.navigateTo({ url: path })
}

/**
 * 跳转到文章 Tab
 * @returns {void}
 */
function goArticles() {
  uni.switchTab({ url: '/pages/articles/index' })
}

onShow(() => {
  getPageBySlug('about').then((res) => {
    if (res?.code == 1) pageContent.value = res.data?.content || ''
  }).catch(() => {})
  getArticleList({ page: 1, pageSize: 1 }).then((res) => {
    if (res?.code == 1) articleCount.value = res.data?.total || 0
  }).catch(() => {})
})
</script>

<style scoped lang="scss">
.about-hero {
  position: relative;
  padding: 64rpx 32rpx 44rpx;
  text-align: center;
  overflow: hidden;
}

.halo-ring {
  position: absolute;
  top: 36rpx;
  left: 50%;
  width: 210rpx;
  height: 210rpx;
  margin-left: -105rpx;
  border-radius: 50%;
  background: conic-gradient(#7c6bff, #ff6ec7, #48e5ff, #7c6bff);
}

.about-avatar {
  position: relative;
  width: 180rpx;
  height: 180rpx;
  margin: 0 auto 24rpx;
  border-radius: 50%;
  border: 8rpx solid #0c1026;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 80rpx;
  color: #fff;
  overflow: hidden;
}

.about-avatar--image image {
  width: 100%;
  height: 100%;
}

.about-name {
  display: block;
  font-size: 40rpx;
  font-weight: 900;
}

.about-slogan {
  display: block;
  margin-top: 14rpx;
  font-size: 24rpx;
  color: #aeb8dc;
}

.about-tags {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 24rpx;

  text {
    padding: 6rpx 20rpx;
    border-radius: 999rpx;
    font-size: 20rpx;
    color: #aeb8dc;
    border: 1rpx solid rgba(140, 160, 255, 0.2);
  }
}

.about-actions {
  display: flex;
  justify-content: center;
  gap: 20rpx;
  margin-top: 32rpx;
}

.about-stats {
  display: flex;
  gap: 16rpx;
  margin-top: 24rpx;
}

.stat-card {
  flex: 1;
  padding: 24rpx 10rpx;
  text-align: center;
  display: flex;
  flex-direction: column;
}

.stat-num {
  font-size: 32rpx;
  font-weight: 800;
  background: linear-gradient(135deg, #a79bff, #ff9ad9);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.stat-label {
  font-size: 20rpx;
  color: #7b86b0;
}

.about-content {
  margin-top: 24rpx;
  padding: 32rpx;
  font-size: 26rpx;
  color: #aeb8dc;
}
</style>

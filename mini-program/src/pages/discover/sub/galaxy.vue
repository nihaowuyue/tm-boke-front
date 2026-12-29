<template>
  <view class="page-shell galaxy-page">
    <view class="galaxy-hero glass-card">
      <text class="galaxy-kicker">ARTICLE UNIVERSE</text>
      <text class="galaxy-title">文章星系</text>
      <text class="galaxy-desc">每篇文章都是一颗星，按分类聚成星座，点击抵达。</text>
    </view>

    <scroll-view scroll-x class="filter-row">
      <view class="filter-pill" :class="{ 'filter-pill--active': !selectedCategory }" @tap="selectedCategory = 0">全部星团</view>
      <view v-for="cat in categories" :key="cat.id" class="filter-pill"
        :class="{ 'filter-pill--active': selectedCategory === cat.id }" @tap="selectedCategory = cat.id">
        {{ cat.name }}
      </view>
    </scroll-view>

    <view v-for="cluster in clusters" :key="cluster.id" class="cluster-card glass-card">
      <view class="cluster-head">
        <view class="cluster-core" :style="{ background: cluster.color }" />
        <text class="cluster-name">{{ cluster.name }}</text>
        <text class="cluster-count">{{ cluster.stars.length }} 颗星</text>
      </view>
      <view class="star-field">
        <view v-for="star in cluster.stars" :key="star.id" class="star-node" @tap="openArticle(star.id)">
          <view class="star-glow" :style="{ background: cluster.color }" />
          <text class="star-dot" />
          <text class="star-title">{{ star.title }}</text>
        </view>
      </view>
    </view>

    <view v-if="!loading && !clusters.length" class="glass-card ma-empty">还没有点亮星辰，先发布一篇文章吧</view>
    <view v-if="loading" class="ma-empty">正在点亮星图...</view>
  </view>
</template>

<script setup>
/**
 * @file 小程序文章星系页
 * @desc 按分类把文章聚成星团，以星点卡片形式展示并支持分类筛选与点击跳转
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getArticleList, getCategories } from '@/api'

const COLORS = ['#a5a1ff', '#4dd8e6', '#ff87b8', '#ffd166', '#7ee7a0', '#ff9f68']
const articles = ref([])
const categories = ref([])
const selectedCategory = ref(0)
const loading = ref(true)

const clusters = computed(() => {
  const groups = {}
  for (const item of articles.value) {
    if (selectedCategory.value && item.categoryId !== selectedCategory.value) continue
    const key = item.categoryId || 0
    if (!groups[key]) groups[key] = []
    groups[key].push(item)
  }
  return Object.keys(groups).map((key, index) => ({
    id: key,
    name: groups[key][0]?.categoryName || categories.value.find((c) => c.id === Number(key))?.name || '未分类',
    color: COLORS[index % COLORS.length],
    stars: groups[key]
  }))
})

/**
 * 打开文章详情
 * @param {number|string} id 文章 ID
 * @returns {void}
 */
function openArticle(id) {
  uni.navigateTo({ url: `/pages/articles/detail/index?id=${id}` })
}

onLoad(() => {
  Promise.all([getArticleList({ page: 1, pageSize: 100 }), getCategories()])
    .then(([articleRes, categoryRes]) => {
      if (articleRes?.code == 1) articles.value = articleRes.data?.list || []
      if (categoryRes?.code == 1) categories.value = categoryRes.data || []
    })
    .catch(() => {})
    .finally(() => { loading.value = false })
})
</script>

<style scoped lang="scss">
.galaxy-hero {
  padding: 32rpx;
  margin-bottom: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.galaxy-kicker {
  font-size: 20rpx;
  letter-spacing: 4rpx;
  color: #a5a1ff;
}

.galaxy-title {
  font-size: 44rpx;
  font-weight: 700;
  color: #eef0fb;
}

.galaxy-desc {
  font-size: 24rpx;
  color: #9aa3c4;
}

.cluster-card {
  padding: 28rpx;
  margin-bottom: 24rpx;
}

.cluster-head {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 24rpx;
}

.cluster-core {
  width: 18rpx;
  height: 18rpx;
  border-radius: 50%;
  box-shadow: 0 0 16rpx currentColor;
}

.cluster-name {
  flex: 1;
  font-size: 30rpx;
  font-weight: 600;
  color: #eef0fb;
}

.cluster-count {
  font-size: 22rpx;
  color: #7b86b0;
}

.star-field {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.star-node {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 14rpx 18rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.05);
  border: 1rpx solid rgba(255, 255, 255, 0.08);
}

.star-glow {
  position: absolute;
  left: 12rpx;
  width: 24rpx;
  height: 24rpx;
  border-radius: 50%;
  opacity: 0.35;
  filter: blur(8rpx);
  animation: star-pulse 2.4s ease-in-out infinite;
}

.star-dot {
  position: relative;
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: #ffffff;
}

.star-title {
  position: relative;
  max-width: 380rpx;
  font-size: 24rpx;
  color: #d5d9ea;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

@keyframes star-pulse {
  0%, 100% { transform: scale(0.8); opacity: 0.25; }
  50% { transform: scale(1.4); opacity: 0.6; }
}
</style>

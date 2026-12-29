<template>
  <view class="page-shell report-page">
    <view class="report-hero glass-card">
      <text class="report-kicker">READING REPORT</text>
      <text class="report-title">博客内容图谱</text>
      <text class="report-desc">按分类与月份一览本站沉淀的全部文章。</text>
      <view class="report-stats">
        <view class="stat-box"><text class="stat-num">{{ articles.length }}</text><text class="stat-label">篇文章</text></view>
        <view class="stat-box"><text class="stat-num">{{ categoryRank.length }}</text><text class="stat-label">个分类</text></view>
        <view class="stat-box"><text class="stat-num">{{ activeMonths }}</text><text class="stat-label">活跃月份</text></view>
      </view>
    </view>

    <view class="report-block glass-card">
      <text class="block-title">▤ 分类分布</text>
      <view v-for="item in categoryRank" :key="item.name" class="rank-row">
        <text class="rank-name">{{ item.name }}</text>
        <view class="rank-track"><view class="rank-fill" :style="{ width: item.percent + '%' }" /></view>
        <text class="rank-count">{{ item.count }}</text>
      </view>
      <view v-if="!categoryRank.length" class="ma-empty">暂无数据</view>
    </view>

    <view class="report-block glass-card">
      <text class="block-title">✦ 最新文章</text>
      <view v-for="item in latest" :key="item.id" class="article-row" @tap="openArticle(item.id)">
        <text class="article-title">{{ item.title }}</text>
        <text class="article-arrow">›</text>
      </view>
      <view v-if="!latest.length" class="ma-empty">暂无文章</view>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 小程序阅读报告页
 * @desc 统计全站文章的分类分布、活跃月份与最新文章，点击条目直达详情
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getArticleList } from '@/api'

const articles = ref([])

const categoryRank = computed(() => {
  const map = {}
  for (const item of articles.value) {
    const name = item.categoryName || '未分类'
    map[name] = (map[name] || 0) + 1
  }
  const max = Math.max(1, ...Object.values(map))
  return Object.keys(map).map((name) => ({
    name,
    count: map[name],
    percent: Math.round(map[name] / max * 100)
  })).sort((a, b) => b.count - a.count)
})

const activeMonths = computed(() => new Set(articles.value
  .map((item) => String(item.publishedAt || item.createTime || '').slice(0, 7))
  .filter(Boolean)).size)

const latest = computed(() => [...articles.value]
  .sort((a, b) => String(b.publishedAt || b.createTime || '').localeCompare(String(a.publishedAt || a.createTime || '')))
  .slice(0, 8))

/**
 * 打开文章详情
 * @param {number|string} id 文章 ID
 * @returns {void}
 */
function openArticle(id) {
  uni.navigateTo({ url: `/pages/articles/detail/index?id=${id}` })
}

onLoad(() => {
  getArticleList({ page: 1, pageSize: 100 }).then((res) => {
    if (res?.code == 1) articles.value = res.data?.list || []
  }).catch(() => {})
})
</script>

<style scoped lang="scss">
.report-hero {
  padding: 32rpx;
  margin-bottom: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.report-kicker {
  font-size: 20rpx;
  letter-spacing: 4rpx;
  color: #a5a1ff;
}

.report-title {
  font-size: 44rpx;
  font-weight: 700;
  color: #eef0fb;
}

.report-desc {
  font-size: 24rpx;
  color: #9aa3c4;
  margin-bottom: 16rpx;
}

.report-stats {
  display: flex;
  gap: 16rpx;
}

.stat-box {
  flex: 1;
  padding: 20rpx;
  border-radius: 16rpx;
  background: rgba(255, 255, 255, 0.06);
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.stat-num {
  font-size: 40rpx;
  font-weight: 700;
  color: #b0a4ff;
}

.stat-label {
  font-size: 22rpx;
  color: #7b86b0;
}

.report-block {
  padding: 28rpx;
  margin-bottom: 24rpx;
}

.block-title {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: #eef0fb;
  margin-bottom: 24rpx;
}

.rank-row {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 20rpx;
}

.rank-name {
  width: 150rpx;
  font-size: 24rpx;
  color: #c5cbe0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-track {
  flex: 1;
  height: 14rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.08);
  overflow: hidden;
}

.rank-fill {
  height: 100%;
  border-radius: 999rpx;
  background: linear-gradient(90deg, #7c6bff, #4dd8e6);
}

.rank-count {
  width: 44rpx;
  text-align: right;
  font-size: 22rpx;
  color: #7b86b0;
}

.article-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18rpx 0;
  border-bottom: 1rpx solid rgba(255, 255, 255, 0.06);
}

.article-title {
  flex: 1;
  font-size: 26rpx;
  color: #eef0fb;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.article-arrow {
  font-size: 30rpx;
  color: #7b86b0;
}
</style>

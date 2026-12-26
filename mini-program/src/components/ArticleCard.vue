<template>
  <view class="article-card glass-card" @tap="openDetail">
    <image v-if="item.cover" class="article-cover" :src="item.cover" mode="aspectFill" />
    <view class="article-body">
      <view class="article-top">
        <text class="article-cat">{{ item.categoryName || '未分类' }}</text>
        <text class="article-date">{{ formatDate(item.publishedAt || item.createTime) }}</text>
      </view>
      <text class="article-title">{{ item.title }}</text>
      <text v-if="item.summary" class="article-summary">{{ item.summary }}</text>
      <view class="article-foot">
        <text>👁 {{ item.viewCount || 0 }}</text>
        <text>💬 {{ item.commentCount || 0 }}</text>
        <view class="like-pill" :class="{ 'like-pill--active': liked }" @tap.stop="$emit('toggle', item)">
          ♥ {{ item.likeCount || 0 }}
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 文章卡片
 * @desc 原生 view/image 文章卡片，支持点赞
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { formatDate } from '@/utils/format'

const props = defineProps({
  item: { type: Object, required: true },
  liked: { type: Boolean, default: false }
})

defineEmits(['toggle'])

/**
 * 打开文章详情分包
 * @returns {void}
 */
function openDetail() {
  uni.navigateTo({ url: `/pages/articles/detail/index?id=${props.item.id}` })
}
</script>

<style scoped lang="scss">
.article-card {
  margin-bottom: 24rpx;
  overflow: hidden;
}

.article-cover {
  width: 100%;
  height: 300rpx;
  display: block;
}

.article-body {
  padding: 24rpx;
}

.article-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.article-cat {
  padding: 4rpx 16rpx;
  border-radius: 12rpx;
  font-size: 20rpx;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
}

.article-date {
  font-size: 20rpx;
  color: #7b86b0;
}

.article-title {
  font-size: 30rpx;
  font-weight: 700;
  line-height: 1.45;
  color: #eef1ff;
}

.article-summary {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #7b86b0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.article-foot {
  display: flex;
  align-items: center;
  gap: 22rpx;
  margin-top: 18rpx;
  font-size: 22rpx;
  color: #7b86b0;
}

.like-pill {
  margin-left: auto;
  padding: 4rpx 20rpx;
  border-radius: 999rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.2);
  background: rgba(14, 19, 42, 0.7);
  color: #aeb8dc;
}

.like-pill--active {
  border-color: rgba(255, 110, 199, 0.55);
  background: rgba(255, 110, 199, 0.18);
  color: #ff8ed2;
}
</style>

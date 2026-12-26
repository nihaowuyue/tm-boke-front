<template>
  <view class="page-shell">
    <view class="page-head">
      <view>
        <text class="page-title">{{ title }}</text>
        <text class="page-subtitle">共 {{ list.length }} 条内容</text>
      </view>
    </view>

    <view v-for="item in list" :key="item.id" class="content-card glass-card">
      <image v-if="item.imageUrl" class="content-image" :src="item.imageUrl" mode="aspectFill" />
      <view class="content-body">
        <text class="content-title">{{ item.title }}</text>
        <text class="content-text">{{ item.content }}</text>
        <text v-if="item.createTime" class="content-date">{{ formatDate(item.createTime) }}</text>
      </view>
    </view>
    <view v-if="!list.length" class="glass-card ma-empty">暂无内容</view>
  </view>
</template>

<script setup>
/**
 * @file 展示型内容页（分包）
 * @desc 说说、相册、合集、项目共用页面
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getContent } from '@/api'
import { formatDate } from '@/utils/format'

const type = ref('moment')
const list = ref([])
const TITLES = { moment: '说说动态', gallery: '光影相册', collection: '专栏合集', project: '项目展示' }
const title = computed(() => TITLES[type.value] || '精彩内容')

onLoad((options) => {
  type.value = options.type || 'moment'
  uni.setNavigationBarTitle({ title: title.value })
  getContent(type.value).then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
})
</script>

<style scoped lang="scss">
.content-card {
  overflow: hidden;
  margin-bottom: 24rpx;
}

.content-image {
  width: 100%;
  max-height: 440rpx;
}

.content-body {
  padding: 24rpx;
}

.content-title {
  font-size: 30rpx;
  font-weight: 800;
}

.content-text {
  display: block;
  margin-top: 10rpx;
  font-size: 26rpx;
  color: #aeb8dc;
  white-space: pre-wrap;
}

.content-date {
  display: block;
  margin-top: 14rpx;
  font-size: 20rpx;
  color: #7b86b0;
}
</style>

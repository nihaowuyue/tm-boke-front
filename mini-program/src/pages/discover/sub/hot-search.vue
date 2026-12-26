<template>
  <view class="page-shell">
    <view class="page-head">
      <view>
        <text class="page-title">全网热搜</text>
        <text class="page-subtitle">百度 · 搜狐 · 头条 · 新浪 前 20 排行</text>
      </view>
      <view class="ma-btn-ghost" @tap="fetchData">刷新</view>
    </view>
    <HotTrending :limit="20" />
    <text class="hot-note">公开榜单每 3 小时自动更新 · 点击条目复制原站链接</text>
  </view>
</template>

<script setup>
/**
 * @file 全网热搜完整榜（分包）
 * @desc 四平台前 20 完整排行
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import HotTrending from '@/components/HotTrending.vue'
import { getHotSearch } from '@/api'

/**
 * 校验热搜缓存
 * @returns {void}
 */
function fetchData() {
  getHotSearch().then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || '热搜加载失败', icon: 'none' })
    }
  }).catch(() => {})
}

fetchData()
</script>

<style scoped lang="scss">
.hot-note {
  display: block;
  margin-top: 28rpx;
  text-align: center;
  font-size: 20rpx;
  color: #7b86b0;
}
</style>

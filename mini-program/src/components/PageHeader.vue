<template>
  <view class="page-header" :style="{ paddingTop: statusBarHeight + 'px' }">
    <view class="header-row">
      <view v-if="back" class="header-back" @tap="onBack">‹</view>
      <view class="header-title">{{ title }}</view>
      <view class="header-right"><slot name="right" /></view>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 自定义顶部导航
 * @desc 适配状态栏高度的 view 导航条
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'

defineProps({
  title: { type: String, default: '' },
  back: { type: Boolean, default: true }
})

const statusBarHeight = ref(20)
try {
  statusBarHeight.value = uni.getSystemInfoSync().statusBarHeight || 20
} catch (e) {
  statusBarHeight.value = 20
}

/**
 * 返回上一页
 * @returns {void}
 */
function onBack() {
  const pages = getCurrentPages()
  if (pages.length > 1) uni.navigateBack()
  else uni.switchTab({ url: '/pages/home/index' })
}
</script>

<style scoped lang="scss">
.page-header {
  background: rgba(11, 15, 34, 0.94);
  border-bottom: 1rpx solid rgba(140, 160, 255, 0.16);
}

.header-row {
  height: 92rpx;
  display: flex;
  align-items: center;
  padding: 0 28rpx;
  gap: 18rpx;
}

.header-back {
  width: 60rpx;
  height: 60rpx;
  border-radius: 20rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.22);
  background: rgba(30, 38, 72, 0.68);
  text-align: center;
  line-height: 54rpx;
  font-size: 42rpx;
  color: #eef1ff;
}

.header-title {
  flex: 1;
  font-size: 32rpx;
  font-weight: 700;
  color: #eef1ff;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.header-right {
  flex: none;
}
</style>

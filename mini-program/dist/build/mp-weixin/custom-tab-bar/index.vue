<template>
  <view class="tabbar">
    <view class="tabbar-glow" />
    <view v-for="(item, index) in tabs" :key="item.path" class="tab-item"
      :class="{ 'tab-item--active': active === index, 'tab-item--center': index === 2 }"
      @tap="switchTab(item.path, index)">
      <text class="tab-icon">{{ item.icon }}</text>
      <text class="tab-label">{{ item.label }}</text>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 自定义底部导航栏
 * @desc 使用 view/text 原生组件实现霓虹凸起 TabBar
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'

const active = ref(0)
const tabs = [
  { path: '/pages/home/index', label: '首页', icon: '✦' },
  { path: '/pages/articles/index', label: '文章', icon: '▤' },
  { path: '/pages/discover/index', label: '发现', icon: '◈' },
  { path: '/pages/mine/index', label: '我的', icon: '☺' }
]

onMounted(() => {
  uni.$on('tabChange', (index) => {
    active.value = index
  })
})

/**
 * 切换主 Tab
 * @param {string} path 页面路径
 * @param {number} index 索引
 * @returns {void}
 */
function switchTab(path, index) {
  active.value = index
  uni.switchTab({ url: path })
}
</script>

<style scoped lang="scss">
.tabbar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 999;
  height: calc(120rpx + env(safe-area-inset-bottom));
  padding-bottom: env(safe-area-inset-bottom);
  display: flex;
  align-items: center;
  justify-content: space-around;
  background: rgba(11, 15, 34, 0.94);
  border-top: 1rpx solid rgba(140, 160, 255, 0.18);
}

.tabbar-glow {
  position: absolute;
  top: 0;
  left: 15%;
  right: 15%;
  height: 2rpx;
  background: linear-gradient(90deg, transparent, #7c6bff, #ff6ec7, transparent);
}

.tab-item {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
}

.tab-icon {
  font-size: 40rpx;
  line-height: 1;
  color: #7b86b0;
}

.tab-label {
  font-size: 20rpx;
  font-weight: 600;
  color: #7b86b0;
}

.tab-item--active {
  .tab-icon {
    color: #b0a4ff;
  }

  .tab-label {
    color: #eef1ff;
  }
}

.tab-item--center .tab-icon {
  width: 84rpx;
  height: 84rpx;
  margin-top: -34rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  color: #fff;
  font-size: 42rpx;
  text-align: center;
  line-height: 84rpx;
  border: 6rpx solid #0b0f22;
  box-shadow: 0 10rpx 30rpx rgba(124, 107, 255, 0.55);
}
</style>

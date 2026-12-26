<template>
  <view v-if="platforms.length" class="hot-wrap glass-card">
    <view class="hot-head">
      <view class="hot-title">
        <view class="live-dot" />
        <text>全网热搜</text>
        <text class="hot-sub">每 3 小时更新</text>
      </view>
      <text class="hot-more" @tap="openFull">完整榜 ›</text>
    </view>

    <scroll-view scroll-x class="platform-tabs">
      <view v-for="p in platforms" :key="p.key" class="platform-tab"
        :class="[`platform-tab--${p.key}`, { 'platform-tab--active': activeKey === p.key }]"
        @tap="activeKey = p.key">
        {{ p.name }}
      </view>
    </scroll-view>

    <view class="podium">
      <view v-for="item in topThree" :key="item.rankNo" class="podium-card" :class="`podium-card--rank${item.rankNo}`" @tap="openUrl(item.url)">
        <text class="podium-rank">{{ String(item.rankNo).padStart(2, '0') }}</text>
        <text class="podium-badge">{{ Number(item.rankNo) === 1 ? '✦ TOP 1' : `TOP ${item.rankNo}` }}</text>
        <text class="podium-title">{{ item.title }}</text>
        <text class="podium-hot">🔥 {{ item.hotValue || '热门' }}</text>
      </view>
    </view>

    <view class="rank-list">
      <view v-for="item in restItems" :key="item.rankNo" class="rank-row" @tap="openUrl(item.url)">
        <text class="rank-index" :class="{ 'rank-index--hot': Number(item.rankNo) <= 6 }">{{ String(item.rankNo).padStart(2, '0') }}</text>
        <text class="rank-title">{{ item.title }}</text>
        <text class="rank-hot">{{ item.hotValue || '热' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 移动端热搜榜
 * @desc 原生 view 榜单，Top3 奖牌卡 + 紧凑列表 + 平台切换
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { getHotSearch } from '@/api'

const props = defineProps({
  limit: { type: Number, default: 12 }
})

const allItems = ref([])
const activeKey = ref('baidu')
const PLATFORM_ORDER = ['baidu', 'sohu', 'toutiao', 'sina']
const PLATFORM_NAMES = { baidu: '百度', sohu: '搜狐', toutiao: '头条', sina: '新浪' }

const platforms = computed(() => PLATFORM_ORDER
  .filter((key) => allItems.value.some((item) => item.platform === key))
  .map((key) => ({ key, name: PLATFORM_NAMES[key] })))

const currentItems = computed(() => {
  const list = allItems.value.filter((item) => item.platform === activeKey.value)
  return props.limit > 0 ? list.slice(0, props.limit) : list
})

const topThree = computed(() => [1, 2, 3]
  .map((rank) => currentItems.value.find((item) => Number(item.rankNo) === rank))
  .filter(Boolean))

const restItems = computed(() => currentItems.value.filter((item) => Number(item.rankNo) > 3))

/**
 * 打开完整榜单
 * @returns {void}
 */
function openFull() {
  uni.navigateTo({ url: '/pages/discover/sub/hot-search' })
}

/**
 * 复制或跳转热搜原链接
 * @param {string} url 热搜链接
 * @returns {void}
 */
function openUrl(url) {
  if (!url) return
  uni.setClipboardData({
    data: url,
    success: () => uni.showToast({ title: '链接已复制，可在浏览器打开', icon: 'none' })
  })
}

onMounted(() => {
  getHotSearch().then((res) => {
    if (res?.code != 1) return
    allItems.value = res.data?.items || []
    if (platforms.value.length && !platforms.value.some((p) => p.key === activeKey.value)) {
      activeKey.value = platforms.value[0].key
    }
  }).catch(() => {})
})
</script>

<style scoped lang="scss">
.hot-wrap {
  padding: 28rpx 24rpx;
}

.hot-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.hot-title {
  display: flex;
  align-items: center;
  gap: 12rpx;
  font-size: 30rpx;
  font-weight: 800;
}

.live-dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: #ff5e8a;
  box-shadow: 0 0 14rpx #ff5e8a;
}

.hot-sub {
  font-size: 20rpx;
  font-weight: 400;
  color: #7b86b0;
}

.hot-more {
  font-size: 22rpx;
  color: #a99bff;
}

.platform-tabs {
  width: 100%;
  white-space: nowrap;
  margin-bottom: 20rpx;
}

.platform-tab {
  display: inline-block;
  min-width: 112rpx;
  height: 58rpx;
  line-height: 58rpx;
  margin-right: 12rpx;
  padding: 0 22rpx;
  border-radius: 18rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.18);
  background: rgba(14, 19, 42, 0.7);
  color: #7b86b0;
  font-size: 24rpx;
  text-align: center;
}

.platform-tab--active {
  color: #fff;
  border-color: transparent;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
}

.podium {
  display: flex;
  gap: 12rpx;
  margin-bottom: 18rpx;
}

.podium-card {
  position: relative;
  flex: 1;
  min-height: 200rpx;
  padding: 18rpx 14rpx 14rpx;
  border-radius: 22rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.18);
  background: rgba(16, 22, 48, 0.88);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.podium-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4rpx;
  background: var(--medal, #7c6bff);
}

.podium-card--rank1 { --medal: linear-gradient(90deg, #fbe3a1, #f1b95a); }
.podium-card--rank2 { --medal: linear-gradient(90deg, #dfe8ff, #9fb4dc); }
.podium-card--rank3 { --medal: linear-gradient(90deg, #f0b98d, #c87b4e); }

.podium-rank {
  font-size: 40rpx;
  font-weight: 900;
  line-height: 1;
  background: var(--medal, #f7c86b);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.podium-badge {
  margin-top: 4rpx;
  font-size: 18rpx;
  color: #f7c86b;
  font-weight: 700;
}

.podium-title {
  flex: 1;
  margin-top: 10rpx;
  font-size: 22rpx;
  line-height: 1.4;
  color: #eef1ff;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.podium-hot {
  margin-top: 8rpx;
  font-size: 18rpx;
  color: #7b86b0;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.rank-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  min-height: 70rpx;
  border-bottom: 1rpx solid rgba(140, 160, 255, 0.08);
}

.rank-index {
  width: 46rpx;
  flex: none;
  text-align: center;
  font-size: 26rpx;
  font-weight: 800;
  color: #7b86b0;
}

.rank-index--hot {
  color: #f7c86b;
}

.rank-title {
  flex: 1;
  font-size: 24rpx;
  color: #aeb8dc;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.rank-hot {
  flex: none;
  max-width: 120rpx;
  font-size: 20rpx;
  color: #7b86b0;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
</style>

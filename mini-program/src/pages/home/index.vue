<template>
  <view class="page-shell home-page">
    <view class="hero glass-card">
      <view class="hero-top">
        <view class="hero-logo" :class="{ 'hero-logo--image': isLogoImage }">
          <image v-if="isLogoImage" :src="appStore.siteConfig.logo" mode="aspectFill" />
          <text v-else>✦</text>
        </view>
        <view class="hero-meta">
          <text class="hero-greeting">欢迎来到掌上空间</text>
          <text class="hero-name">{{ appStore.siteConfig.name || '我的博客' }}</text>
        </view>
        <view class="hero-search" @tap="goArticles">⌕</view>
      </view>
      <text class="hero-slogan">{{ appStore.siteConfig.slogan || appStore.siteConfig.signature || '记录技术、生活与灵感，随手可读。' }}</text>
      <view v-if="announcement" class="announcement">
        <text class="announcement-tag">公告</text>
        <text class="announcement-text">{{ announcement }}</text>
      </view>
    </view>

    <view class="quick-grid">
      <view v-for="entry in quickEntries" :key="entry.path" class="quick-item glass-card" @tap="go(entry.path)">
        <view class="quick-icon" :style="{ background: entry.bg }"><text>{{ entry.icon }}</text></view>
        <text class="quick-label">{{ entry.label }}</text>
      </view>
    </view>

    <view class="section-head">
      <text class="section-title">🔥 全网热搜</text>
      <text class="section-more" @tap="go('/pages/discover/sub/hot-search')">更多 ›</text>
    </view>
    <HotTrending :limit="10" />

    <view class="section-head">
      <text class="section-title">✦ 精选文章</text>
      <text class="section-more" @tap="goArticles">更多 ›</text>
    </view>
    <ArticleCard v-for="item in featured" :key="item.id" :item="item" :liked="!!likedMap[item.id]" @toggle="toggleLike" />

    <view class="section-head">
      <text class="section-title">▤ 最新发布</text>
      <text class="section-more" @tap="goArticles">全部文章 ›</text>
    </view>
    <ArticleCard v-for="item in latest" :key="item.id" :item="item" :liked="!!likedMap[item.id]" @toggle="toggleLike" />

    <view v-if="!featured.length && !latest.length" class="glass-card ma-empty">
      <text>还没有发布的文章</text>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 小程序首页
 * @desc 站点 Hero、公告、快捷宫格、热搜与精选/最新文章
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import HotTrending from '@/components/HotTrending.vue'
import ArticleCard from '@/components/ArticleCard.vue'
import { getAnnouncements, getArticleList, getLiked, likeArticle, unlikeArticle } from '@/api'
import { appStore } from '@/store/app'
import { userStore } from '@/store/user'

const featured = ref([])
const latest = ref([])
const announcements = ref([])
const likedMap = reactive({})

const isLogoImage = computed(() => /^(https?:|\/)/.test(String(appStore.siteConfig.logo || '')))
const announcement = computed(() => announcements.value[0]?.title || announcements.value[0]?.content || '')

const quickEntries = [
  { path: '/pages/articles/index', label: '全部文章', icon: '▤', bg: 'linear-gradient(135deg,#7c6bff,#b46bff)' },
  { path: '/pages/discover/sub/hot-search', label: '全网热搜', icon: '🔥', bg: 'linear-gradient(135deg,#ff6ec7,#ff8b6b)' },
  { path: '/pages/discover/fun/calendar', label: '天机历', icon: '☷', bg: 'linear-gradient(135deg,#f1b95a,#d78a3c)' },
  { path: '/pages/discover/fun/games', label: '游戏厅', icon: '🎮', bg: 'linear-gradient(135deg,#48e5ff,#5b8cff)' },
  { path: '/pages/discover/sub/guestbook', label: '留言墙', icon: '✉', bg: 'linear-gradient(135deg,#4be3a0,#3bb8d4)' },
  { path: '/pages/discover/sub/links', label: '友情链接', icon: '🔗', bg: 'linear-gradient(135deg,#a855f7,#7c6bff)' },
  { path: '/pages/discover/sub/about', label: '关于我', icon: '☺', bg: 'linear-gradient(135deg,#ff7eb3,#ff9a68)' },
  { path: '/pages/mine/index', label: '个人中心', icon: '✧', bg: 'linear-gradient(135deg,#6d83ff,#48e5ff)' }
]

/**
 * 跳转页面
 * @param {string} path 路径
 * @returns {void}
 */
function go(path) {
  if (path === '/pages/articles/index' || path === '/pages/mine/index') uni.switchTab({ url: path })
  else uni.navigateTo({ url: path })
}

/**
 * 跳转文章列表
 * @returns {void}
 */
function goArticles() {
  uni.switchTab({ url: '/pages/articles/index' })
}

/**
 * 加载首页数据
 * @returns {void}
 */
function fetchAll() {
  getAnnouncements().then((res) => {
    if (res?.code == 1) announcements.value = res.data || []
  }).catch(() => {})
  getArticleList({ page: 1, pageSize: 4, sort: 'recommend' }).then((res) => {
    if (res?.code == 1) featured.value = res.data?.list || []
  }).catch(() => {})
  getArticleList({ page: 1, pageSize: 6, sort: 'latest' }).then((res) => {
    if (res?.code == 1) {
      latest.value = res.data?.list || []
      syncLikedState()
    }
  }).catch(() => {})
}

/**
 * 同步点赞状态
 * @returns {void}
 */
function syncLikedState() {
  if (!userStore.isLogin) return
  ;[...featured.value, ...latest.value].forEach((item) => {
    getLiked(item.id).then((res) => {
      if (res?.code == 1) likedMap[item.id] = !!res.data
    }).catch(() => {})
  })
}

/**
 * 点赞或取消点赞
 * @param {Object} item 文章对象
 * @returns {void}
 */
function toggleLike(item) {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录后再点赞', icon: 'none' })
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  const nextLiked = !likedMap[item.id]
  const call = nextLiked ? likeArticle(item.id) : unlikeArticle(item.id)
  call.then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '操作失败', icon: 'none' })
      return
    }
    likedMap[item.id] = nextLiked
    item.likeCount = res.data
    uni.showToast({ title: nextLiked ? '已点赞 ♥' : '已取消点赞', icon: 'none' })
  }).catch(() => {})
}

onShow(() => {
  uni.$emit('tabChange', 0)
  fetchAll()
})
</script>

<style scoped lang="scss">
.home-page {
  padding-top: calc(env(safe-area-inset-top) + 24rpx);
}

.hero {
  position: relative;
  padding: 34rpx 32rpx;
  overflow: hidden;
}

.hero-top {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.hero-logo {
  width: 96rpx;
  height: 96rpx;
  flex: none;
  border-radius: 30rpx;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48rpx;
  color: #fff;
  overflow: hidden;
}

.hero-logo--image image {
  width: 100%;
  height: 100%;
}

.hero-meta {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.hero-greeting {
  font-size: 22rpx;
  color: #7b86b0;
}

.hero-name {
  font-size: 40rpx;
  font-weight: 900;
  background: linear-gradient(135deg, #a79bff, #ff9ad9);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hero-search {
  width: 72rpx;
  height: 72rpx;
  border-radius: 22rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.2);
  background: rgba(14, 19, 42, 0.7);
  color: #eef1ff;
  text-align: center;
  line-height: 72rpx;
  font-size: 40rpx;
}

.hero-slogan {
  display: block;
  margin-top: 24rpx;
  font-size: 24rpx;
  color: #aeb8dc;
}

.announcement {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-top: 24rpx;
  padding: 14rpx 20rpx;
  border-radius: 18rpx;
  background: rgba(247, 200, 107, 0.1);
  border: 1rpx solid rgba(247, 200, 107, 0.22);
}

.announcement-tag {
  padding: 2rpx 12rpx;
  border-radius: 10rpx;
  font-size: 20rpx;
  font-weight: 700;
  color: #1a1206;
  background: linear-gradient(135deg, #fbe3a1, #f1b95a);
}

.announcement-text {
  flex: 1;
  font-size: 22rpx;
  color: #f7c86b;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
  margin-top: 28rpx;
}

.quick-item {
  padding: 22rpx 6rpx 18rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
}

.quick-icon {
  width: 76rpx;
  height: 76rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  color: #fff;
}

.quick-label {
  font-size: 20rpx;
  color: #aeb8dc;
}
</style>

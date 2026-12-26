<template>
  <view class="page-shell mine-page">
    <PageHeader title="我的" :back="false">
      <template #right>
        <text v-if="userStore.isLogin" class="logout-text" @tap="onLogout">退出</text>
      </template>
    </PageHeader>

    <view class="profile-hero glass-card">
      <view class="halo-ring" />
      <template v-if="userStore.isLogin">
        <view class="avatar" :class="{ 'avatar--image': isAvatarImage }">
          <image v-if="isAvatarImage" :src="userStore.userInfo.avatar" mode="aspectFill" />
          <text v-else>{{ firstChar }}</text>
        </view>
        <text class="profile-name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '博主' }}</text>
        <view v-if="userStore.verifiedAdmin" class="role-badge"><text>ADMIN</text></view>
        <text class="profile-sub">{{ userStore.userInfo?.email || '欢迎回到掌上空间' }}</text>
        <view class="profile-stats">
          <view class="stat-item"><text class="stat-num">{{ favoriteCount }}</text><text class="stat-label">收藏</text></view>
          <view class="stat-item"><text class="stat-num">{{ commentCount }}</text><text class="stat-label">评论</text></view>
          <view class="stat-item"><text class="stat-num">{{ userStore.userInfo?.identityStatus === 1 ? '已实名' : '未实名' }}</text><text class="stat-label">认证</text></view>
        </view>
      </template>
      <template v-else>
        <view class="avatar avatar--guest"><text>✦</text></view>
        <text class="profile-name">还未登录</text>
        <text class="profile-sub">登录后解锁评论、点赞、收藏与个人设置</text>
        <view class="guest-actions">
          <u-button text="立即登录" :customStyle="primaryBtn" @click="go('/pages/auth/login')" />
          <u-button text="注册账号" :customStyle="ghostBtn" @click="go('/pages/mine/sub/register')" />
        </view>
      </template>
    </view>

    <view class="section-head"><text class="section-title">✦ 账号服务</text></view>
    <u-cell-group :border="false" class="menu-group">
      <u-cell v-for="item in menus" :key="item.path" :title="item.name" :icon="item.uicon" isLink
        :customStyle="cellStyle" @click="go(item.path)" />
    </u-cell-group>

    <view v-if="userStore.verifiedAdmin" class="section-head"><text class="section-title">⚡ 管理</text></view>
    <view v-if="userStore.verifiedAdmin" class="admin-tip glass-card" @tap="copyAdminUrl">
      <text>若依后台已授权 · 点击复制后台地址</text>
    </view>

    <view class="section-head"><text class="section-title">✧ 关于</text></view>
    <u-cell-group :border="false" class="menu-group">
      <u-cell title="关于本站" icon="info-circle" isLink :customStyle="cellStyle" @click="go('/pages/discover/sub/about')" />
      <u-cell title="给我留言" icon="chat" isLink :customStyle="cellStyle" @click="go('/pages/discover/sub/guestbook')" />
    </u-cell-group>
  </view>
</template>

<script setup>
/**
 * @file 个人中心
 * @desc 光环头像卡、uView Plus 账号服务单元格、管理员入口仅后端核实后显示
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import PageHeader from '@/components/PageHeader.vue'
import { getFavorites, getMyComments } from '@/api'
import { userStore } from '@/store/user'

const favoriteCount = ref(0)
const commentCount = ref(0)
const isAvatarImage = computed(() => /^(https?:|\/)/.test(String(userStore.userInfo?.avatar || '')))
const firstChar = computed(() => (userStore.userInfo?.nickname || userStore.userInfo?.username || 'U').slice(0, 1).toUpperCase())

const primaryBtn = { width: '100%', height: '80rpx', borderRadius: '24rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none' }
const ghostBtn = { width: '100%', height: '72rpx', borderRadius: '24rpx', background: 'rgba(30,38,72,0.68)', color: '#eef1ff', border: '1rpx solid rgba(140,160,255,0.32)' }
const cellStyle = { background: 'transparent', color: '#eef1ff' }

const menus = [
  { path: '/pages/mine/sub/profile', name: '个人资料', uicon: 'edit-pen' },
  { path: '/pages/mine/sub/password', name: '修改密码', uicon: 'lock' },
  { path: '/pages/mine/sub/favorites', name: '我的收藏', uicon: 'star' },
  { path: '/pages/mine/sub/comments', name: '我的评论', uicon: 'chat' },
  { path: '/pages/mine/sub/identity', name: '实名认证', uicon: 'account' },
  { path: '/pages/mine/sub/sessions', name: '登录会话', uicon: 'clock' }
]

/**
 * 跳转页面
 * @param {string} path 路径
 * @returns {void}
 */
function go(path) {
  uni.navigateTo({ url: path })
}

/**
 * 加载数据摘要
 * @returns {void}
 */
function fetchSummary() {
  if (!userStore.isLogin) return
  getFavorites().then((res) => {
    if (res?.code == 1) favoriteCount.value = (res.data || []).length
  }).catch(() => {})
  getMyComments().then((res) => {
    if (res?.code == 1) commentCount.value = (res.data || []).length
  }).catch(() => {})
}

/**
 * 退出登录
 * @returns {void}
 */
function onLogout() {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (!res.confirm) return
      userStore.logout().then(() => {
        favoriteCount.value = 0
        commentCount.value = 0
        uni.showToast({ title: '已退出登录', icon: 'success' })
      })
    }
  })
}

/**
 * 复制若依后台地址（小程序内不嵌入 web-view）
 * @returns {void}
 */
function copyAdminUrl() {
  uni.setClipboardData({
    data: 'https://124.71.200.183/admin-console/',
    success: () => uni.showToast({ title: '后台地址已复制', icon: 'none' })
  })
}

onShow(() => {
  uni.$emit('tabChange', 3)
  if (userStore.isLogin) userStore.verifyProfile()
  fetchSummary()
})
</script>

<style scoped lang="scss">
.mine-page {
  padding-top: env(safe-area-inset-top);
}

.logout-text {
  font-size: 26rpx;
  color: #ff9aa8;
}

.profile-hero {
  position: relative;
  padding: 52rpx 32rpx 36rpx;
  text-align: center;
  overflow: hidden;
}

.halo-ring {
  position: absolute;
  top: 24rpx;
  left: 50%;
  width: 200rpx;
  height: 200rpx;
  margin-left: -100rpx;
  border-radius: 50%;
  background: conic-gradient(#7c6bff, #ff6ec7, #48e5ff, #7c6bff);
}

.avatar {
  position: relative;
  width: 168rpx;
  height: 168rpx;
  margin: 0 auto 20rpx;
  border-radius: 50%;
  border: 8rpx solid #0c1026;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64rpx;
  font-weight: 900;
  color: #fff;
  overflow: hidden;
}

.avatar--image image {
  width: 100%;
  height: 100%;
}

.avatar--guest {
  background: linear-gradient(135deg, #2a335c, #4b3a7a);
}

.profile-name {
  display: block;
  font-size: 38rpx;
  font-weight: 900;
}

.role-badge {
  display: inline-block;
  margin-top: 10rpx;
  padding: 2rpx 18rpx;
  border-radius: 10rpx;
  background: linear-gradient(135deg, #fbe3a1, #f1b95a);
  color: #1a1206;
  font-size: 20rpx;
  font-weight: 800;
}

.profile-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #7b86b0;
}

.profile-stats {
  display: flex;
  justify-content: center;
  gap: 60rpx;
  margin-top: 30rpx;
}

.stat-item {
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

.guest-actions {
  margin-top: 32rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.menu-group {
  background: rgba(20, 26, 52, 0.78) !important;
  border-radius: 32rpx !important;
  overflow: hidden;
}

.admin-tip {
  padding: 26rpx;
  text-align: center;
  font-size: 24rpx;
  color: #f7c86b;
}
</style>

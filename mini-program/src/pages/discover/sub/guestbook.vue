<template>
  <view class="page-shell">
    <view class="page-head">
      <view>
        <text class="page-title">时光留言墙</text>
        <text class="page-subtitle">{{ list.length }} 条留言</text>
      </view>
    </view>

    <view class="guest-hero glass-card">
      <text class="guest-kicker">✉ LEAVE A MESSAGE</text>
      <text class="guest-title">把此刻的心情，留在时光里</text>
      <text class="guest-sub">提交后立即上墙 · 敏感词自动静默处理</text>
    </view>

    <view class="guest-form glass-card">
      <scroll-view scroll-x class="mood-row">
        <view v-for="mood in MOODS" :key="mood" class="mood-btn"
          :class="{ 'mood-btn--active': activeMood === mood }" @tap="activeMood = mood">{{ mood }}</view>
      </scroll-view>
      <view v-if="replyTo" class="reply-tip">
        <text>回复 {{ replyTo.nickname || '网友' }}</text>
        <text class="reply-cancel" @tap="replyTo = null">取消</text>
      </view>
      <u-textarea v-model="content" placeholder="写下你想说的话..." :count="true" maxlength="300" :autoHeight="true" border="none" :customStyle="textareaStyle" />
      <view class="submit-btn">
        <u-button text="寄出留言 ✦" :customStyle="primaryBtn" @click="submitMessage" />
      </view>
    </view>

    <view class="section-head"><text class="section-title">✦ 留言时间轴</text></view>
    <view class="timeline">
      <view v-for="item in list" :key="item.id" class="time-node">
        <view class="time-dot" />
        <view class="time-card glass-card">
          <view class="time-head">
            <view class="time-avatar"><text>{{ (item.nickname || 'U').slice(0, 1) }}</text></view>
            <view class="time-user">
              <text class="time-name">{{ item.nickname || '匿名旅人' }}</text>
              <text class="time-date">{{ formatDate(item.createTime) }}</text>
            </view>
            <text v-if="userStore.isLogin" class="time-reply" @tap="replyTo = item">回复</text>
          </view>
          <text class="time-content">{{ item.content }}</text>
        </view>
      </view>
    </view>
    <view v-if="!list.length" class="glass-card ma-empty">还没有留言，来做第一个吧</view>
  </view>
</template>

<script setup>
/**
 * @file 时光留言墙（分包）
 * @desc 心情前缀、回复、时间轴，提交即上墙
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getGuestbook, addGuestbook } from '@/api'
import { formatDate } from '@/utils/format'
import { userStore } from '@/store/user'

const list = ref([])
const content = ref('')
const activeMood = ref('✨')
const replyTo = ref(null)
const MOODS = ['✨', '😊', '💭', '🔥', '🌙', '♥']
const textareaStyle = { padding: '16rpx', borderRadius: '18rpx', background: 'rgba(13,18,40,0.78)', color: '#eef1ff', fontSize: '26rpx' }
const primaryBtn = { width: '100%', height: '78rpx', borderRadius: '22rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none' }

/**
 * 加载留言
 * @returns {void}
 */
function fetchList() {
  getGuestbook().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
}

/**
 * 提交留言
 * @returns {void}
 */
function submitMessage() {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录后再留言', icon: 'none' })
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  const text = content.value.trim()
  if (!text) {
    uni.showToast({ title: '请输入留言内容', icon: 'none' })
    return
  }
  addGuestbook({ content: `${activeMood.value} ${text}`, parentId: replyTo.value?.id || 0 }).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '留言失败', icon: 'none' })
      return
    }
    content.value = ''
    replyTo.value = null
    uni.showToast({ title: '留言已寄出，已上墙 ✦', icon: 'success' })
    fetchList()
  }).catch(() => {})
}

onShow(fetchList)
</script>

<style scoped lang="scss">
.guest-hero {
  padding: 32rpx;
  background: linear-gradient(135deg, rgba(124, 107, 255, 0.22), rgba(255, 110, 199, 0.14));
}

.guest-kicker {
  display: block;
  font-size: 20rpx;
  letter-spacing: 4rpx;
  color: #a99bff;
}

.guest-title {
  display: block;
  margin-top: 12rpx;
  font-size: 36rpx;
  font-weight: 900;
}

.guest-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #7b86b0;
}

.guest-form {
  margin-top: 24rpx;
  padding: 24rpx;
}

.mood-row {
  white-space: nowrap;
  margin-bottom: 20rpx;
}

.mood-btn {
  display: inline-block;
  width: 72rpx;
  height: 64rpx;
  line-height: 64rpx;
  margin-right: 14rpx;
  border-radius: 18rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.18);
  background: rgba(14, 19, 42, 0.7);
  text-align: center;
  font-size: 34rpx;
}

.mood-btn--active {
  border-color: #7c6bff;
  background: rgba(124, 107, 255, 0.22);
}

.reply-tip {
  display: flex;
  justify-content: space-between;
  margin-bottom: 14rpx;
  font-size: 22rpx;
  color: #7b86b0;
}

.reply-cancel {
  color: #a99bff;
}

.submit-btn {
  margin-top: 20rpx;
}

.timeline {
  position: relative;
  padding-left: 40rpx;
}

.timeline::before {
  content: '';
  position: absolute;
  top: 12rpx;
  bottom: 12rpx;
  left: 12rpx;
  width: 4rpx;
  background: linear-gradient(180deg, #7c6bff, #ff6ec7, transparent);
}

.time-node {
  position: relative;
  margin-bottom: 20rpx;
}

.time-dot {
  position: absolute;
  left: -34rpx;
  top: 34rpx;
  width: 20rpx;
  height: 20rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  box-shadow: 0 0 16rpx rgba(124, 107, 255, 0.8);
}

.time-card {
  padding: 24rpx;
}

.time-head {
  display: flex;
  align-items: center;
  gap: 18rpx;
}

.time-avatar {
  width: 60rpx;
  height: 60rpx;
  flex: none;
  border-radius: 50%;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 800;
}

.time-user {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.time-name {
  font-size: 24rpx;
  font-weight: 700;
}

.time-date {
  font-size: 20rpx;
  color: #7b86b0;
}

.time-reply {
  font-size: 22rpx;
  color: #a99bff;
}

.time-content {
  display: block;
  margin-top: 14rpx;
  font-size: 26rpx;
  color: #aeb8dc;
  white-space: pre-wrap;
}
</style>

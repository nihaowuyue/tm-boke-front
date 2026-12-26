<template>
  <view class="page-shell auth-page">
    <view class="auth-hero">
      <view class="auth-logo"><text>✧</text></view>
      <text class="auth-title">创建账号</text>
      <text class="auth-sub">加入博客，收藏与评论更自在</text>
    </view>
    <view class="auth-card glass-card">
      <u-input v-model="form.username" placeholder="用户名（字母数字下划线）" :customStyle="inputStyle" border="none" />
      <u-input v-model="form.nickname" placeholder="展示昵称（可选）" :customStyle="inputStyle" border="none" />
      <u-input v-model="form.email" placeholder="邮箱" :customStyle="inputStyle" border="none" />
      <u-input v-model="form.password" type="password" :password="true" placeholder="密码（至少 6 位）" :customStyle="inputStyle" border="none" />
      <u-input v-model="form.confirmPassword" type="password" :password="true" placeholder="确认密码" :customStyle="inputStyle" border="none" />
      <u-button text="注 册" :customStyle="primaryBtn" @click="onSubmit" />
      <text class="auth-switch" @tap="goLogin">已有账号？去登录</text>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 注册账号（分包）
 * @desc 用户名、昵称、邮箱与密码校验注册
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { reactive } from 'vue'
import { userStore } from '@/store/user'

const form = reactive({ username: '', nickname: '', email: '', password: '', confirmPassword: '' })
const inputStyle = { padding: '18rpx 20rpx', borderRadius: '18rpx', background: 'rgba(13,18,40,0.78)', color: '#eef1ff' }
const primaryBtn = { width: '100%', height: '82rpx', borderRadius: '24rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none', fontSize: '30rpx', fontWeight: 'bold' }

/**
 * 提交注册
 * @returns {void}
 */
function onSubmit() {
  if (!form.username.trim() || !form.email.trim() || !form.password) {
    uni.showToast({ title: '请填写完整注册信息', icon: 'none' })
    return
  }
  if (form.password.length < 6) {
    uni.showToast({ title: '密码至少 6 位', icon: 'none' })
    return
  }
  if (form.password !== form.confirmPassword) {
    uni.showToast({ title: '两次输入的密码不一致', icon: 'none' })
    return
  }
  userStore.register({
    username: form.username.trim(),
    nickname: form.nickname.trim(),
    email: form.email.trim(),
    password: form.password
  }).then((ok) => {
    if (!ok) return
    uni.showToast({ title: '注册成功 ✦', icon: 'success' })
    setTimeout(() => uni.switchTab({ url: '/pages/mine/index' }), 500)
  })
}

/**
 * 返回登录
 * @returns {void}
 */
function goLogin() {
  uni.reLaunch({ url: '/pages/auth/login' })
}
</script>

<style scoped lang="scss">
.auth-page { padding-top: 40rpx; }
.auth-hero { text-align: center; margin: 32rpx 0 48rpx; }
.auth-logo { width: 136rpx; height: 136rpx; margin: 0 auto 28rpx; border-radius: 40rpx; background: linear-gradient(135deg,#7c6bff,#ff6ec7); display: flex; align-items: center; justify-content: center; font-size: 68rpx; color: #fff; }
.auth-title { display: block; font-size: 46rpx; font-weight: 900; background: linear-gradient(135deg,#a79bff,#ff9ad9); -webkit-background-clip: text; background-clip: text; color: transparent; }
.auth-sub { display: block; margin-top: 12rpx; font-size: 24rpx; color: #7b86b0; }
.auth-card { padding: 36rpx; display: flex; flex-direction: column; gap: 22rpx; }
.auth-switch { text-align: center; font-size: 22rpx; color: #a99bff; }
</style>

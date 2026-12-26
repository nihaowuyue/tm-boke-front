<template>
  <view class="page-shell auth-page">
    <view class="auth-hero">
      <view class="auth-logo"><text>⚿</text></view>
      <text class="auth-title">找回密码</text>
      <text class="auth-sub">使用注册邮箱与原密码重置</text>
    </view>
    <view class="auth-card glass-card">
      <u-input v-model="form.email" placeholder="注册邮箱" :customStyle="inputStyle" border="none" />
      <u-input v-model="form.oldPassword" type="password" :password="true" placeholder="原密码" :customStyle="inputStyle" border="none" />
      <u-input v-model="form.newPassword" type="password" :password="true" placeholder="新密码" :customStyle="inputStyle" border="none" />
      <u-input v-model="form.confirmPassword" type="password" :password="true" placeholder="确认新密码" :customStyle="inputStyle" border="none" />
      <u-button text="重置密码" :customStyle="primaryBtn" @click="onSubmit" />
      <text class="auth-switch" @tap="goLogin">记起密码了？去登录</text>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 找回密码（分包）
 * @desc 邮箱与原密码校验后 RSA 加密重置
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { reactive } from 'vue'
import { forgotPassword } from '@/api'
import { encryptPassword } from '@/utils/crypto'

const form = reactive({ email: '', oldPassword: '', newPassword: '', confirmPassword: '' })
const inputStyle = { padding: '18rpx 20rpx', borderRadius: '18rpx', background: 'rgba(13,18,40,0.78)', color: '#eef1ff' }
const primaryBtn = { width: '100%', height: '82rpx', borderRadius: '24rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none', fontSize: '30rpx', fontWeight: 'bold' }

/**
 * 提交重置
 * @returns {void}
 */
function onSubmit() {
  if (!form.email.trim() || !form.oldPassword || !form.newPassword) {
    uni.showToast({ title: '请填写完整信息', icon: 'none' })
    return
  }
  if (form.newPassword !== form.confirmPassword) {
    uni.showToast({ title: '两次输入的密码不一致', icon: 'none' })
    return
  }
  encryptPassword(form.oldPassword).then((oldCipher) => {
    return encryptPassword(form.newPassword).then((newCipher) => {
      return forgotPassword({ email: form.email.trim(), oldPassword: oldCipher, newPassword: newCipher })
    })
  }).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '重置失败', icon: 'none' })
      return
    }
    uni.showToast({ title: '密码已重置', icon: 'success' })
    setTimeout(() => uni.reLaunch({ url: '/pages/auth/login' }), 500)
  }).catch((err) => {
    uni.showToast({ title: err?.message || '重置失败', icon: 'none' })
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

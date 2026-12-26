<template>
  <view class="page-shell auth-page">
    <PageHeader title="登录" />

    <view class="auth-hero">
      <view class="auth-logo"><text>✦</text></view>
      <text class="auth-title">欢迎回来</text>
      <text class="auth-sub">{{ appStore.siteConfig.name || '我的博客' }} · 掌上空间</text>
    </view>

    <view class="auth-card glass-card">
      <u-input v-model="form.username" placeholder="用户名 / 邮箱" :clearable="true" border="none" :customStyle="inputStyle" />
      <u-input v-model="form.password" placeholder="密码" type="password" :password="true" border="none" :customStyle="inputStyle" />
      <view class="captcha-row">
        <u-input v-model="form.captchaCode" placeholder="图形验证码" border="none" :customStyle="inputStyle" />
        <image v-if="captcha.image" class="captcha-img" :src="captcha.image" mode="aspectFill" @tap="loadCaptcha" />
        <view v-else class="captcha-img captcha-placeholder" @tap="loadCaptcha">刷新</view>
      </view>
      <u-button text="登 录" :customStyle="primaryBtn" @click="onSubmit" />
      <view class="auth-links">
        <text @tap="go('/pages/mine/sub/register')">注册账号</text>
        <text @tap="go('/pages/mine/sub/forgot')">忘记密码</text>
        <text @tap="showUnlock">账号解锁</text>
      </view>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 登录页
 * @desc 验证码、RSA 加密登录与解锁申请
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { reactive, ref } from 'vue'
import PageHeader from '@/components/PageHeader.vue'
import { fetchCaptcha, requestUnlock } from '@/api'
import { userStore } from '@/store/user'
import { appStore } from '@/store/app'

const submitting = ref(false)
const captcha = reactive({ image: '' })
const form = reactive({ username: '', password: '', captchaId: '', captchaCode: '' })
const inputStyle = { padding: '18rpx 0' }
const primaryBtn = { width: '100%', height: '84rpx', borderRadius: '24rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none', fontSize: '30rpx', fontWeight: 'bold' }

/**
 * 加载图形验证码
 * @returns {void}
 */
function loadCaptcha() {
  fetchCaptcha().then((res) => {
    if (res?.code != 1) return
    form.captchaId = res.data?.captchaId || ''
    captcha.image = res.data?.image || ''
  }).catch(() => {})
}

/**
 * 提交登录
 * @returns {void}
 */
function onSubmit() {
  if (!form.username.trim() || !form.password || !form.captchaCode.trim()) {
    uni.showToast({ title: '请填写完整登录信息', icon: 'none' })
    return
  }
  submitting.value = true
  userStore.login({
    username: form.username.trim(),
    password: form.password,
    captchaId: form.captchaId,
    captchaCode: form.captchaCode.trim()
  }).then((ok) => {
    if (!ok) {
      loadCaptcha()
      return
    }
    uni.showToast({ title: '登录成功 ✦', icon: 'success' })
    setTimeout(() => uni.switchTab({ url: '/pages/mine/index' }), 500)
  }).finally(() => {
    submitting.value = false
  })
}

/**
 * 弹出账号解锁申请
 * @returns {void}
 */
function showUnlock() {
  uni.showModal({
    title: '账号解锁申请',
    editable: true,
    placeholderText: '请输入被锁定的用户名',
    success: (res) => {
      if (!res.confirm || !res.content) return
      requestUnlock({ username: res.content.trim() }).then((resp) => {
        if (resp?.code != 1) {
          uni.showToast({ title: resp?.message || '提交失败', icon: 'none' })
          return
        }
        uni.showToast({ title: '申请已提交', icon: 'success' })
      }).catch(() => {})
    }
  })
}

/**
 * 跳转页面
 * @param {string} path 路径
 * @returns {void}
 */
function go(path) {
  uni.navigateTo({ url: path })
}

loadCaptcha()
</script>

<style scoped lang="scss">
.auth-page {
  padding-top: env(safe-area-inset-top);
}

.auth-hero {
  text-align: center;
  margin: 48rpx 0 52rpx;
}

.auth-logo {
  width: 136rpx;
  height: 136rpx;
  margin: 0 auto 28rpx;
  border-radius: 40rpx;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  box-shadow: 0 20rpx 60rpx rgba(124, 107, 255, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 68rpx;
  color: #fff;
}

.auth-title {
  display: block;
  font-size: 48rpx;
  font-weight: 900;
  background: linear-gradient(135deg, #a79bff, #ff9ad9);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.auth-sub {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #7b86b0;
}

.auth-card {
  padding: 36rpx;
  display: flex;
  flex-direction: column;
  gap: 22rpx;
}

.captcha-row {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.captcha-img {
  width: 210rpx;
  height: 64rpx;
  flex: none;
  border-radius: 14rpx;
  background: #fff;
}

.captcha-placeholder {
  text-align: center;
  line-height: 64rpx;
  color: #7c6bff;
  font-size: 24rpx;
}

.auth-links {
  display: flex;
  justify-content: space-between;
  font-size: 22rpx;
  color: #a99bff;

  text {
    padding: 10rpx 0;
  }
}
</style>

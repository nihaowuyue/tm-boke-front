<template>
  <view class="page-shell">
    <view class="security-banner glass-card">
      <view class="shield"><text>⚿</text></view>
      <view>
        <text class="banner-title">账号安全守卫</text>
        <text class="banner-sub">密码经 RSA 加密传输，修改后其他会话失效</text>
      </view>
    </view>

    <view class="password-card glass-card">
      <view class="field-block">
        <text class="field-label">当前密码</text>
        <u-input v-model="form.oldPassword" type="password" :password="true" placeholder="请输入当前密码" border="none" :customStyle="inputStyle" />
      </view>
      <view class="field-block">
        <text class="field-label">新密码</text>
        <u-input v-model="form.newPassword" type="password" :password="true" placeholder="至少 6 位，建议含字母与数字" border="none" :customStyle="inputStyle" />
        <view class="strength-bar">
          <view v-for="n in 4" :key="n" class="strength-seg" :class="n <= strength ? 'strength-seg--on' : ''" />
        </view>
        <text class="strength-text">强度：{{ strengthText }}</text>
      </view>
      <view class="field-block">
        <text class="field-label">确认新密码</text>
        <u-input v-model="form.confirmPassword" type="password" :password="true" placeholder="再次输入新密码" border="none" :customStyle="inputStyle" />
      </view>
      <u-button text="确认修改" :customStyle="primaryBtn" @click="onSubmit" />
    </view>
  </view>
</template>

<script setup>
/**
 * @file 修改密码（分包）
 * @desc 密码强度提示与 RSA 加密修改
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, reactive } from 'vue'
import { changePassword } from '@/api'
import { encryptPassword } from '@/utils/crypto'
import { userStore } from '@/store/user'

const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const inputStyle = { padding: '18rpx 20rpx', borderRadius: '18rpx', background: 'rgba(13,18,40,0.78)', color: '#eef1ff' }
const primaryBtn = { width: '100%', height: '80rpx', borderRadius: '24rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none', marginTop: '26rpx' }

const strength = computed(() => {
  const pwd = form.newPassword
  if (!pwd) return 0
  let score = 1
  if (pwd.length >= 8) score += 1
  if (/[A-Za-z]/.test(pwd) && /\d/.test(pwd)) score += 1
  if (/[^A-Za-z0-9]/.test(pwd)) score += 1
  return score
})
const strengthText = computed(() => ['未输入', '弱', '一般', '较强', '极强'][strength.value])

/**
 * 提交修改密码
 * @returns {void}
 */
function onSubmit() {
  if (!form.oldPassword || !form.newPassword) {
    uni.showToast({ title: '请填写当前密码与新密码', icon: 'none' })
    return
  }
  if (form.newPassword.length < 6) {
    uni.showToast({ title: '新密码至少 6 位', icon: 'none' })
    return
  }
  if (form.newPassword !== form.confirmPassword) {
    uni.showToast({ title: '两次输入的新密码不一致', icon: 'none' })
    return
  }
  encryptPassword(form.oldPassword).then((oldCipher) => {
    return encryptPassword(form.newPassword).then((newCipher) => {
      return changePassword({ oldPassword: oldCipher, newPassword: newCipher })
    })
  }).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '修改失败', icon: 'none' })
      return
    }
    userStore.clearAuth()
    uni.showToast({ title: '密码已修改，请重新登录', icon: 'success' })
    setTimeout(() => uni.reLaunch({ url: '/pages/auth/login' }), 600)
  }).catch((err) => {
    uni.showToast({ title: err?.message || '修改失败', icon: 'none' })
  })
}
</script>

<style scoped lang="scss">
.security-banner {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 32rpx;
  border-color: rgba(124, 107, 255, 0.35);
}

.shield {
  width: 84rpx;
  height: 84rpx;
  flex: none;
  border-radius: 26rpx;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 42rpx;
}

.banner-title { display: block; font-size: 30rpx; font-weight: 800; }
.banner-sub { display: block; margin-top: 6rpx; font-size: 22rpx; color: #aeb8dc; }

.password-card {
  margin-top: 24rpx;
  padding: 28rpx;
  display: flex;
  flex-direction: column;
  gap: 28rpx;
}

.field-block { display: flex; flex-direction: column; gap: 12rpx; }
.field-label { font-size: 24rpx; color: #aeb8dc; }

.strength-bar {
  display: flex;
  gap: 10rpx;
  margin-top: 12rpx;
}

.strength-seg {
  flex: 1;
  height: 8rpx;
  border-radius: 6rpx;
  background: rgba(140, 160, 255, 0.16);
}

.strength-seg--on {
  background: linear-gradient(90deg, #4be3a0, #48e5ff, #7c6bff, #ff6ec7);
}

.strength-text { margin-top: 8rpx; font-size: 20rpx; color: #7b86b0; }
</style>

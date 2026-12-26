<template>
  <view class="page-shell">
    <view class="editor-hero glass-card">
      <view class="halo-ring" />
      <view class="avatar" :class="{ 'avatar--image': isAvatarImage }">
        <image v-if="isAvatarImage" :src="form.avatar" mode="aspectFill" />
        <text v-else>{{ firstChar }}</text>
      </view>
      <text class="hero-name">{{ form.nickname || userStore.userInfo?.username || '我' }}</text>
      <text class="hero-sub">{{ form.email || '未绑定邮箱' }}</text>
    </view>

    <view class="editor-card glass-card">
      <text class="section-title">头像上传</text>
      <ImageUploadField v-model="form.avatar" shape="circle" uploadText="点击上传头像" />
      <view class="field-block">
        <text class="field-label">展示昵称</text>
        <u-input v-model="form.nickname" placeholder="给自己起一个好看的昵称" border="none" :customStyle="inputStyle" />
      </view>
      <view class="field-block">
        <text class="field-label">邮箱</text>
        <u-input v-model="form.email" :disabled="true" border="none" :customStyle="inputStyle" />
      </view>
      <u-button text="保存资料" :customStyle="primaryBtn" @click="onSubmit" />
    </view>
  </view>
</template>

<script setup>
/**
 * @file 个人资料（分包）
 * @desc 头像直接上传与昵称修改
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import ImageUploadField from '@/components/ImageUploadField.vue'
import { fetchProfile, updateProfile } from '@/api'
import { userStore } from '@/store/user'

const form = reactive({ nickname: '', email: '', avatar: '' })
const isAvatarImage = computed(() => /^(https?:|\/)/.test(String(form.avatar || '')))
const firstChar = computed(() => (form.nickname || userStore.userInfo?.username || 'U').slice(0, 1).toUpperCase())
const inputStyle = { padding: '18rpx 20rpx', borderRadius: '18rpx', background: 'rgba(13,18,40,0.78)', color: '#eef1ff' }
const primaryBtn = { width: '100%', height: '80rpx', borderRadius: '24rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none', marginTop: '20rpx' }

/**
 * 加载个人资料
 * @returns {void}
 */
function loadData() {
  fetchProfile().then((res) => {
    if (res?.code != 1) return
    form.nickname = res.data?.nickname || ''
    form.email = res.data?.email || ''
    form.avatar = res.data?.avatar || ''
  }).catch(() => {})
}

/**
 * 保存资料
 * @returns {void}
 */
function onSubmit() {
  if (!form.nickname.trim()) {
    uni.showToast({ title: '请输入展示昵称', icon: 'none' })
    return
  }
  updateProfile({ nickname: form.nickname.trim(), avatar: form.avatar }).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '保存失败', icon: 'none' })
      return
    }
    userStore.loadProfile()
    uni.showToast({ title: '资料已保存', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 500)
  }).catch(() => {})
}

onShow(loadData)
</script>

<style scoped lang="scss">
.editor-hero {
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

.avatar--image image { width: 100%; height: 100%; }

.hero-name { display: block; font-size: 36rpx; font-weight: 900; }
.hero-sub { display: block; margin-top: 8rpx; font-size: 22rpx; color: #7b86b0; }

.editor-card {
  margin-top: 24rpx;
  padding: 28rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.field-block {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.field-label {
  font-size: 24rpx;
  color: #aeb8dc;
}
</style>

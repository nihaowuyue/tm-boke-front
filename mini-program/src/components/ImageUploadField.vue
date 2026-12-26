<template>
  <view class="upload-field">
    <view class="upload-preview" :class="[`upload-preview--${shape}`, { 'upload-preview--empty': !modelValue }]" @tap="pickImage">
      <image v-if="modelValue" class="upload-img" :src="modelValue" mode="aspectFill" />
      <view v-else class="upload-placeholder">
        <text class="upload-plus">+</text>
        <text class="upload-text">{{ uploadText }}</text>
      </view>
      <view v-if="uploading" class="upload-mask">上传中...</view>
    </view>
    <view class="upload-actions">
      <u-button :customStyle="btnStyle" text="更换图片" @click="pickImage" />
      <u-button v-if="modelValue" :customStyle="dangerStyle" text="移除" @click="$emit('update:modelValue', '')" />
    </view>
    <text class="upload-tip">jpg / png / gif / webp · ≤ 5MB</text>
  </view>
</template>

<script setup>
/**
 * @file 小程序图片上传字段
 * @desc 通过 uni.chooseMedia 选择本地图片并直接上传，不提供手填 URL
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'
import { uploadImage, validateImagePath } from '@/api'

const props = defineProps({
  modelValue: { type: String, default: '' },
  shape: { type: String, default: 'cover' },
  uploadText: { type: String, default: '点击上传图片' }
})

const emit = defineEmits(['update:modelValue'])
const uploading = ref(false)
const btnStyle = { width: '180rpx', height: '60rpx', borderRadius: '18rpx' }
const dangerStyle = { width: '140rpx', height: '60rpx', borderRadius: '18rpx', color: '#ff8ea8' }

/**
 * 选择并上传图片
 * @returns {void}
 */
function pickImage() {
  uni.chooseMedia({
    count: 1,
    mediaType: ['image'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const file = res.tempFiles?.[0]
      const reason = validateImagePath(file?.tempFilePath, file?.size)
      if (reason) {
        uni.showToast({ title: reason, icon: 'none' })
        return
      }
      uploading.value = true
      uploadImage(file.tempFilePath).then((resp) => {
        if (resp?.code != 1) return
        emit('update:modelValue', resp.data?.url || '')
        uni.showToast({ title: '图片上传成功', icon: 'success' })
      }).catch(() => {}).finally(() => {
        uploading.value = false
      })
    }
  })
}
</script>

<style scoped lang="scss">
.upload-field {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.upload-preview {
  position: relative;
  width: 100%;
  height: 260rpx;
  border-radius: 24rpx;
  border: 2rpx dashed rgba(140, 160, 255, 0.32);
  background: rgba(13, 18, 40, 0.7);
  overflow: hidden;
}

.upload-preview--circle {
  width: 180rpx;
  height: 180rpx;
  border-radius: 50%;
}

.upload-preview--idcard {
  height: 210rpx;
}

.upload-img {
  width: 100%;
  height: 100%;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.upload-plus {
  font-size: 56rpx;
  color: #a99bff;
}

.upload-text {
  font-size: 24rpx;
  color: #7b86b0;
}

.upload-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(6, 9, 22, 0.72);
  color: #fff;
  font-size: 26rpx;
}

.upload-actions {
  display: flex;
  gap: 16rpx;
}

.upload-tip {
  font-size: 20rpx;
  color: #7b86b0;
}
</style>

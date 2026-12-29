<template>
  <view class="page-shell">
    <view class="status-card glass-card">
      <view class="status-badge" :class="`status-badge--${identity?.status || 0}`"><text>{{ statusText }}</text></view>
      <text v-if="identity?.status === 1" class="status-desc">认证通过，姓名：{{ identity.realName }}</text>
      <text v-else-if="identity?.status === 2" class="status-desc">驳回原因：{{ identity.rejectReason || '信息不符合要求' }}</text>
      <text v-else-if="identity" class="status-desc">审核中，请耐心等待</text>
      <text v-else class="status-desc">上传身份证正反面，识别后确认提交审核</text>
    </view>

    <view v-if="!identity || identity.status !== 1" class="form-card glass-card">
      <text class="section-title">证件照上传</text>
      <view class="upload-block">
        <text class="field-label">身份证正面</text>
        <ImageUploadField v-model="form.frontImage" shape="idcard" uploadText="上传身份证正面" />
      </view>
      <view class="upload-block">
        <text class="field-label">身份证反面</text>
        <ImageUploadField v-model="form.backImage" shape="idcard" uploadText="上传身份证反面" />
      </view>
      <u-button v-if="ocrEnabled" text="✦ OCR 自动识别" :customStyle="ghostBtn" @click="onRecognize" />
      <view class="field-block">
        <text class="field-label">真实姓名</text>
        <u-input v-model="form.realName" placeholder="识别后回填或手动填写" border="none" :customStyle="inputStyle" />
      </view>
      <view class="field-block">
        <text class="field-label">身份证号</text>
        <u-input v-model="form.idCard" placeholder="识别后回填或手动填写" border="none" :customStyle="inputStyle" />
      </view>
      <u-button text="提交实名审核" :customStyle="primaryBtn" @click="onSubmit" />
    </view>
  </view>
</template>

<script setup>
/**
 * @file 实名认证（分包）
 * @desc 证件照直接上传、OCR 回填与提交审核
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import ImageUploadField from '@/components/ImageUploadField.vue'
import { getIdentity, recognizeOcr, submitIdentity } from '@/api'
import { appStore } from '@/store/app'

const ocrEnabled = computed(() => appStore.isFeatureOn('ocrEnabled'))
const identity = ref(null)
const form = reactive({ frontImage: '', backImage: '', realName: '', idCard: '', confidence: 0 })
const STATUS_TEXT = { 0: '审核中', 1: '已认证', 2: '已驳回' }
const statusText = computed(() => identity.value ? (STATUS_TEXT[identity.value.status] || '未知') : '未提交')
const inputStyle = { padding: '18rpx 20rpx', borderRadius: '18rpx', background: 'rgba(13,18,40,0.78)', color: '#eef1ff' }
const primaryBtn = { width: '100%', height: '80rpx', borderRadius: '24rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none', marginTop: '20rpx' }
const ghostBtn = { width: '100%', height: '76rpx', borderRadius: '22rpx', background: 'rgba(124,107,255,0.18)', color: '#a99bff', border: '1rpx solid rgba(140,160,255,0.3)' }

/**
 * 加载实名状态
 * @returns {void}
 */
function loadStatus() {
  getIdentity().then((res) => {
    if (res?.code == 1) identity.value = res.data
  }).catch(() => {})
}

/**
 * 执行 OCR 识别
 * @returns {void}
 */
function onRecognize() {
  if (!ocrEnabled.value) return
  if (!form.frontImage || !form.backImage) {
    uni.showToast({ title: '请先上传身份证正反面', icon: 'none' })
    return
  }
  recognizeOcr({ ...form }).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || '识别失败', icon: 'none' })
      return
    }
    form.realName = res.data?.realName || ''
    form.idCard = res.data?.idCard || ''
    form.confidence = res.data?.confidence || 0
    uni.showToast({ title: '识别完成，请核对', icon: 'success' })
  }).catch(() => {})
}

/**
 * 提交审核
 * @returns {void}
 */
function onSubmit() {
  if (!form.frontImage || !form.backImage || !form.realName.trim() || !form.idCard.trim()) {
    uni.showToast({ title: '请完善证件照与身份信息', icon: 'none' })
    return
  }
  submitIdentity({ ...form }).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || '提交失败', icon: 'none' })
      return
    }
    uni.showToast({ title: '已提交审核', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 500)
  }).catch(() => {})
}

onShow(loadStatus)
</script>

<style scoped lang="scss">
.status-card { padding: 36rpx; text-align: center; }
.status-badge { display: inline-block; padding: 8rpx 28rpx; border-radius: 999rpx; background: rgba(124,107,255,0.2); color: #a99bff; font-size: 24rpx; font-weight: 800; }
.status-badge--1 { background: rgba(75,227,160,0.18); color: #4be3a0; }
.status-badge--2 { background: rgba(255,142,168,0.18); color: #ff8ea8; }
.status-desc { display: block; margin-top: 18rpx; font-size: 24rpx; color: #aeb8dc; }
.form-card { margin-top: 24rpx; padding: 28rpx; display: flex; flex-direction: column; gap: 24rpx; }
.upload-block { display: flex; flex-direction: column; gap: 12rpx; }
.field-block { display: flex; flex-direction: column; gap: 12rpx; }
.field-label { font-size: 24rpx; color: #aeb8dc; }
</style>

<template>
  <view class="page-shell">
    <view class="page-head">
      <view>
        <text class="page-title">友情链接</text>
        <text class="page-subtitle">与优秀站点同行</text>
      </view>
      <view class="ma-btn-ghost" @tap="showApply = true">申请友链</view>
    </view>

    <view class="links-grid">
      <view v-for="item in list" :key="item.id" class="link-card glass-card" @tap="copyUrl(item.url)">
        <image v-if="item.logo" class="link-logo" :src="item.logo" mode="aspectFill" />
        <view v-else class="link-logo link-logo--text"><text>{{ (item.name || 'L').slice(0, 1) }}</text></view>
        <view class="link-info">
          <text class="link-name">{{ item.name }}</text>
          <text class="link-desc">{{ item.description || '一起交流技术与生活' }}</text>
        </view>
      </view>
    </view>
    <view v-if="!list.length" class="glass-card ma-empty">暂无友链，欢迎申请</view>

    <u-popup :show="showApply" mode="center" :round="24" @close="showApply = false">
      <view class="apply-popup">
        <text class="popup-title">申请友情链接</text>
        <u-input v-model="form.name" placeholder="站点名称" border="none" :customStyle="inputStyle" />
        <u-input v-model="form.url" placeholder="站点地址 https://..." border="none" :customStyle="inputStyle" />
        <u-textarea v-model="form.description" placeholder="站点简介" border="none" :customStyle="inputStyle" />
        <view class="popup-actions">
          <u-button text="取消" :customStyle="cancelBtn" @click="showApply = false" />
          <u-button text="提交申请" :customStyle="submitBtn" @click="submitApply" />
        </view>
      </view>
    </u-popup>
  </view>
</template>

<script setup>
/**
 * @file 友情链接（分包）
 * @desc 友链卡片展示与友链申请弹窗
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getWebLinks, applyLink } from '@/api'

const list = ref([])
const showApply = ref(false)
const form = reactive({ name: '', url: '', description: '' })
const inputStyle = { padding: '16rpx', borderRadius: '16rpx', background: 'rgba(13,18,40,0.78)', color: '#eef1ff', marginBottom: '14rpx' }
const cancelBtn = { width: '200rpx', height: '72rpx', borderRadius: '20rpx', background: 'rgba(30,38,72,0.68)', color: '#eef1ff', border: '1rpx solid rgba(140,160,255,0.3)' }
const submitBtn = { width: '260rpx', height: '72rpx', borderRadius: '20rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none' }

/**
 * 加载友链
 * @returns {void}
 */
function fetchList() {
  getWebLinks().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
}

/**
 * 复制友链地址
 * @param {string} url 链接
 * @returns {void}
 */
function copyUrl(url) {
  if (!url) return
  uni.setClipboardData({ data: url, success: () => uni.showToast({ title: '链接已复制', icon: 'none' }) })
}

/**
 * 提交友链申请
 * @returns {void}
 */
function submitApply() {
  if (!form.name.trim() || !form.url.trim()) {
    uni.showToast({ title: '请填写站点名称与地址', icon: 'none' })
    return
  }
  applyLink({ ...form }).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || '申请失败', icon: 'none' })
      return
    }
    showApply.value = false
    form.name = ''
    form.url = ''
    form.description = ''
    uni.showToast({ title: '申请已提交，等待审核', icon: 'success' })
  }).catch(() => {})
}

onShow(fetchList)
</script>

<style scoped lang="scss">
.links-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.link-card {
  width: calc(50% - 10rpx);
  padding: 24rpx;
  display: flex;
  align-items: center;
  gap: 18rpx;
}

.link-logo {
  width: 76rpx;
  height: 76rpx;
  flex: none;
  border-radius: 22rpx;
}

.link-logo--text {
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 34rpx;
  font-weight: 900;
}

.link-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.link-name {
  font-size: 24rpx;
  font-weight: 700;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.link-desc {
  margin-top: 4rpx;
  font-size: 20rpx;
  color: #7b86b0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.apply-popup {
  width: 580rpx;
  padding: 36rpx;
  background: #141a34;
}

.popup-title {
  display: block;
  margin-bottom: 24rpx;
  font-size: 32rpx;
  font-weight: 800;
  text-align: center;
}

.popup-actions {
  display: flex;
  justify-content: center;
  gap: 18rpx;
  margin-top: 12rpx;
}
</style>

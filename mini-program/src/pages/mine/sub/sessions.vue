<template>
  <view class="page-shell">
    <view class="page-head">
      <view>
        <text class="page-title">登录会话</text>
        <text class="page-subtitle">{{ list.length }} 台设备</text>
      </view>
    </view>
    <view v-for="item in list" :key="item.id" class="session-card glass-card">
      <view class="session-icon"><text>◷</text></view>
      <view class="session-info">
        <text class="session-device">{{ item.userAgent || item.device || '未知设备' }}</text>
        <text class="session-meta">{{ item.ip || '未知 IP' }} · {{ formatDate(item.createTime || item.loginTime) }}</text>
      </view>
      <view class="session-kill" @tap="onRemove(item)">下线</view>
    </view>
    <view v-if="!list.length" class="glass-card ma-empty">暂无登录会话</view>
  </view>
</template>

<script setup>
/**
 * @file 登录会话（分包）
 * @desc 查看并下线设备会话
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getSessions, deleteSession } from '@/api'
import { formatDate } from '@/utils/format'

const list = ref([])

/**
 * 加载会话
 * @returns {void}
 */
function fetchList() {
  getSessions().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
}

/**
 * 下线会话
 * @param {Object} item 会话对象
 * @returns {void}
 */
function onRemove(item) {
  uni.showModal({
    title: '提示',
    content: '确定下线该设备吗？',
    success: (res) => {
      if (!res.confirm) return
      deleteSession(item.id).then((resp) => {
        if (resp?.code != 1) {
          uni.showToast({ title: resp?.message || '操作失败', icon: 'none' })
          return
        }
        uni.showToast({ title: '已下线', icon: 'success' })
        fetchList()
      }).catch(() => {})
    }
  })
}

onShow(fetchList)
</script>

<style scoped lang="scss">
.session-card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.session-icon {
  width: 72rpx;
  height: 72rpx;
  flex: none;
  border-radius: 22rpx;
  background: rgba(124, 107, 255, 0.2);
  color: #a99bff;
  text-align: center;
  line-height: 72rpx;
  font-size: 36rpx;
}

.session-info { flex: 1; min-width: 0; display: flex; flex-direction: column; }
.session-device { font-size: 24rpx; font-weight: 700; overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
.session-meta { font-size: 20rpx; color: #7b86b0; }
.session-kill { padding: 8rpx 20rpx; border-radius: 14rpx; border: 1rpx solid rgba(255,142,168,0.35); color: #ff8ea8; font-size: 22rpx; }
</style>

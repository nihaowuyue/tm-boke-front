<template>
  <view class="page-shell">
    <view class="page-head">
      <view>
        <text class="page-title">我的评论</text>
        <text class="page-subtitle">{{ list.length }} 条</text>
      </view>
    </view>
    <view v-for="item in list" :key="item.id" class="comment-card glass-card">
      <view class="comment-top">
        <text class="comment-article" @tap="goArticle(item.articleId)">{{ item.articleTitle || '查看文章' }} ›</text>
        <text class="comment-date">{{ formatDate(item.createTime) }}</text>
      </view>
      <text class="comment-content">{{ item.content }}</text>
      <view class="comment-foot">
        <text class="comment-status">{{ item.status === 1 ? '已展示' : item.status === 2 ? '已下架' : '待审核' }}</text>
        <text class="comment-delete" @tap="onDelete(item)">删除</text>
      </view>
    </view>
    <view v-if="!list.length" class="glass-card ma-empty">还没有发表过评论</view>
  </view>
</template>

<script setup>
/**
 * @file 我的评论（分包）
 * @desc 查看本人评论并支持删除
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMyComments, deleteMyComment } from '@/api'
import { formatDate } from '@/utils/format'

const list = ref([])

/**
 * 加载评论
 * @returns {void}
 */
function fetchList() {
  getMyComments().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
}

/**
 * 删除评论
 * @param {Object} item 评论对象
 * @returns {void}
 */
function onDelete(item) {
  uni.showModal({
    title: '提示',
    content: '确定删除这条评论吗？',
    success: (res) => {
      if (!res.confirm) return
      deleteMyComment(item.id).then((resp) => {
        if (resp?.code != 1) {
          uni.showToast({ title: resp?.message || '删除失败', icon: 'none' })
          return
        }
        fetchList()
      }).catch(() => {})
    }
  })
}

/**
 * 跳转文章详情
 * @param {number} id 文章 ID
 * @returns {void}
 */
function goArticle(id) {
  if (id) uni.navigateTo({ url: `/pages/articles/detail/index?id=${id}` })
}

onShow(fetchList)
</script>

<style scoped lang="scss">
.comment-card { padding: 24rpx; margin-bottom: 20rpx; }
.comment-top { display: flex; justify-content: space-between; gap: 16rpx; font-size: 22rpx; }
.comment-article { color: #a99bff; font-weight: 600; }
.comment-date { color: #7b86b0; }
.comment-content { display: block; margin-top: 14rpx; font-size: 26rpx; color: #aeb8dc; white-space: pre-wrap; }
.comment-foot { display: flex; justify-content: space-between; margin-top: 18rpx; font-size: 20rpx; }
.comment-status { color: #4be3a0; }
.comment-delete { color: #ff8ea8; }
</style>

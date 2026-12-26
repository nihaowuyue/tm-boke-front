<template>
  <view class="page-shell">
    <view class="page-head">
      <view>
        <text class="page-title">我的收藏</text>
        <text class="page-subtitle">{{ list.length }} 篇文章</text>
      </view>
    </view>
    <ArticleCard v-for="item in list" :key="item.id" :item="item" />
    <view v-if="!list.length" class="glass-card ma-empty">还没有收藏文章</view>
  </view>
</template>

<script setup>
/**
 * @file 我的收藏（分包）
 * @desc 展示收藏文章列表
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import ArticleCard from '@/components/ArticleCard.vue'
import { getFavorites } from '@/api'

const list = ref([])

onShow(() => {
  getFavorites().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
})
</script>

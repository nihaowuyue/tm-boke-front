<template>
  <view class="page-shell">
    <PageHeader :title="page.title || '独立页面'" />
    <view v-if="page" class="page-card glass-card">
      <text class="page-kicker">PAGE</text>
      <text class="page-title">{{ page.title }}</text>
      <rich-text class="page-content" :nodes="contentHtml" />
    </view>
    <view v-else-if="!loading" class="glass-card ma-empty">页面不存在或已停用</view>
    <view v-else class="ma-empty">加载中...</view>
  </view>
</template>

<script setup>
/**
 * @file 小程序独立页面（分包）
 * @desc 按 slug 读取后台配置的独立页面，用 rich-text 渲染 Markdown 内容
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { marked } from 'marked'
import PageHeader from '@/components/PageHeader.vue'
import { getPageBySlug } from '@/api'

const page = ref(null)
const contentHtml = ref('')
const loading = ref(true)

onLoad((options) => {
  const slug = String(options?.slug || '')
  getPageBySlug(slug).then((res) => {
    if (res?.code == 1 && res.data) {
      page.value = res.data
      const html = marked.parse(res.data.content || '')
      contentHtml.value = String(html).replace(/<script[\s\S]*?<\/script>/gi, '')
    }
  }).catch(() => {}).finally(() => { loading.value = false })
})
</script>

<style scoped lang="scss">
.page-card {
  padding: 32rpx;
}

.page-kicker {
  font-size: 20rpx;
  letter-spacing: 4rpx;
  color: #a5a1ff;
}

.page-title {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
  color: #eef0fb;
  margin: 12rpx 0 28rpx;
}

.page-content {
  font-size: 28rpx;
  line-height: 1.8;
  color: #b7bfd8;
}
</style>

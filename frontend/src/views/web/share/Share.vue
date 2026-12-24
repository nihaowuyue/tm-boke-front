<template>
  <div class="feature-page">
    <h1 class="page-title">分享</h1>
    <p class="page-desc">复制当前文章链接，或通过系统分享与社交平台转发。</p>
    <div class="glass-card share-box">
      <el-select v-model="articleId" placeholder="选择要分享的文章" filterable class="fill-width">
        <el-option v-for="item in articles" :key="item.id" :label="item.title" :value="item.id" />
      </el-select>
      <el-input :model-value="shareUrl" readonly>
        <template #append>
          <el-button @click="copyLink">复制链接</el-button>
        </template>
      </el-input>
      <div class="share-actions">
        <el-button @click="systemShare">系统分享</el-button>
        <el-button v-for="item in channels" :key="item.name" @click="openChannel(item)">{{ item.name }}</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Share 分享
 * @desc 复制链接、系统分享与社交平台分享
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'

const articles = ref([])
const articleId = ref(null)

/** 分享渠道配置 */
const channels = [
  { name: '微博', build: (url, title) => `https://service.weibo.com/share/share.php?url=${encodeURIComponent(url)}&title=${encodeURIComponent(title)}` },
  { name: 'QQ', build: (url, title) => `https://connect.qq.com/widget/shareqq/index.html?url=${encodeURIComponent(url)}&title=${encodeURIComponent(title)}` }
]

/** 当前文章分享地址 */
const shareUrl = computed(() => {
  if (!articleId.value) return ''
  return `${window.location.origin}/article/${articleId.value}`
})

/** 当前文章标题 */
const shareTitle = computed(() => {
  const found = articles.value.find((a) => a.id === articleId.value)
  return found ? found.title : '个人博客文章'
})

onMounted(() => {
  getArticleList({ page: 1, pageSize: 50 }).then((res) => {
    if (res?.code == 1) {
      articles.value = res.data?.list || []
      if (articles.value.length) articleId.value = articles.value[0].id
    }
  }).catch(() => {})
})

/** 复制分享链接 */
function copyLink() {
  if (!shareUrl.value) {
    ElMessage.warning('请先选择文章')
    return
  }
  navigator.clipboard.writeText(shareUrl.value).then(() => {
    ElMessage.success('链接已复制')
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制')
  })
}

/** 调用系统分享 */
function systemShare() {
  if (!shareUrl.value) {
    ElMessage.warning('请先选择文章')
    return
  }
  if (navigator.share) {
    navigator.share({ title: shareTitle.value, url: shareUrl.value }).catch(() => {})
  } else {
    ElMessage.info('当前浏览器不支持系统分享，请使用复制链接')
  }
}

/**
 * 打开社交平台分享窗口
 * @param {Object} channel 渠道配置
 * @returns {void}
 */
function openChannel(channel) {
  if (!shareUrl.value) {
    ElMessage.warning('请先选择文章')
    return
  }
  window.open(channel.build(shareUrl.value, shareTitle.value), '_blank', 'noopener')
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 760px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.share-box { padding: 24px; display: flex; flex-direction: column; gap: 16px; }
.share-actions { display: flex; flex-wrap: wrap; gap: 10px; }
</style>
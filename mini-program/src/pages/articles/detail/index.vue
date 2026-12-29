<template>
  <view class="page-shell detail-page">
    <PageHeader :title="article.title || '文章详情'" />

    <view v-if="article.id" class="detail-hero glass-card">
      <image v-if="article.cover" class="detail-cover" :src="article.cover" mode="aspectFill" />
      <view class="detail-hero-body" :class="{ 'detail-hero-body--overlay': article.cover }">
        <text class="detail-cat">{{ article.categoryName || '未分类' }}</text>
        <text class="detail-title">{{ article.title }}</text>
        <text v-if="article.summary" class="detail-summary">{{ article.summary }}</text>
        <view class="detail-meta">
          <text>{{ formatDate(article.publishedAt || article.createTime) }}</text>
          <text>👁 {{ article.viewCount || 0 }}</text>
          <text>💬 {{ comments.length }}</text>
          <text>♥ {{ article.likeCount || 0 }}</text>
        </view>
      </view>
    </view>

    <view v-if="article.id" class="content-card glass-card">
      <rich-text class="markdown-body" :nodes="contentHtml" />
      <view v-if="article.tagNames?.length" class="tag-row">
        <text v-for="tag in article.tagNames" :key="tag" class="tag-pill"># {{ tag }}</text>
      </view>
      <view class="action-row">
        <view class="action-btn" :class="{ 'action-btn--like': liked }" @tap="toggleLike">
          <text>♥ {{ liked ? '已赞' : '点赞' }} {{ article.likeCount || 0 }}</text>
        </view>
        <view class="action-btn" :class="{ 'action-btn--fav': favorited }" @tap="toggleFavorite">
          <text>{{ favorited ? '★ 已收藏' : '☆ 收藏' }}</text>
        </view>
        <button class="action-btn share-btn" open-type="share"><text>↗ 分享</text></button>
      </view>
    </view>

    <view v-if="neighbors.prev || neighbors.next" class="neighbor-row">
      <view v-if="neighbors.prev" class="neighbor-card glass-card" @tap="goArticle(neighbors.prev.id)">
        <text class="neighbor-label">← 上一篇</text>
        <text class="neighbor-title">{{ neighbors.prev.title }}</text>
      </view>
      <view v-if="neighbors.next" class="neighbor-card glass-card" @tap="goArticle(neighbors.next.id)">
        <text class="neighbor-label">下一篇 →</text>
        <text class="neighbor-title">{{ neighbors.next.title }}</text>
      </view>
    </view>

    <template v-if="related.length">
      <view class="section-head"><text class="section-title">✦ 相关推荐</text></view>
      <view v-for="item in related" :key="item.id" class="related-card glass-card" @tap="goArticle(item.id)">
        <text class="related-title">{{ item.title }}</text>
        <text class="related-meta">{{ item.categoryName || '未分类' }} · {{ formatDate(item.publishedAt || item.createTime) }}</text>
      </view>
    </template>

    <view class="section-head"><text class="section-title">💬 评论 ({{ comments.length }})</text></view>
    <view v-if="!commentEnabled" class="glass-card ma-empty">评论已暂时关闭</view>
    <view v-else class="comment-box glass-card">
      <view v-if="userStore.isLogin">
        <view v-if="replyTarget" class="reply-tip">
          <text>正在回复 {{ replyTarget.nickname || '网友' }}</text>
          <text class="reply-cancel" @tap="replyTarget = null">取消</text>
        </view>
        <u-textarea v-model="commentText" placeholder="说点什么吧..." :count="true" maxlength="500" :autoHeight="true" border="none" :customStyle="textareaStyle" />
        <view class="comment-submit">
          <u-button text="发表评论" :customStyle="primaryBtn" @click="submitComment" />
        </view>
      </view>
      <u-button v-else text="登录后参与评论" :customStyle="primaryBtn" @click="goLogin" />
    </view>

    <view v-for="item in comments" :key="item.id" class="comment-item glass-card">
      <view class="comment-avatar"><text>{{ (item.nickname || 'U').slice(0, 1) }}</text></view>
      <view class="comment-main">
        <view class="comment-head">
          <text class="comment-name">{{ item.nickname || '匿名读者' }}</text>
          <text class="comment-date">{{ formatDate(item.createTime) }}</text>
        </view>
        <text class="comment-content">{{ item.content }}</text>
        <view class="comment-actions">
          <text v-if="userStore.isLogin" @tap="replyTarget = item">回复</text>
          <text v-if="userStore.userInfo?.id === item.userId" class="comment-delete" @tap="removeComment(item)">删除</text>
        </view>
      </view>
    </view>
    <view v-if="!comments.length" class="ma-empty">还没有评论，来抢沙发吧</view>
  </view>
</template>

<script setup>
/**
 * @file 文章详情页（分包）
 * @desc 原生 rich-text 渲染 Markdown、点赞收藏分享、上下篇与评论互动
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, reactive, ref } from 'vue'
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import { marked } from 'marked'
import PageHeader from '@/components/PageHeader.vue'
import { formatDate } from '@/utils/format'
import {
  getArticleDetail,
  getArticleNeighbors,
  getRelatedArticles,
  getComments,
  createComment,
  deleteMyComment,
  reportView,
  getLiked,
  likeArticle,
  unlikeArticle,
  getFavorites,
  favoriteArticle,
  unfavoriteArticle
} from '@/api'
import { userStore } from '@/store/user'
import { appStore } from '@/store/app'

const commentEnabled = computed(() => appStore.isFeatureOn('commentEnabled'))
const articleId = ref('')
const article = ref({})
const contentHtml = ref('')
const comments = ref([])
const related = ref([])
const neighbors = reactive({ prev: null, next: null })
const liked = ref(false)
const favorited = ref(false)
const commentText = ref('')
const replyTarget = ref(null)

const primaryBtn = { width: '100%', height: '78rpx', borderRadius: '22rpx', background: 'linear-gradient(135deg,#7c6bff,#ff6ec7)', color: '#fff', border: 'none' }
const textareaStyle = { padding: '16rpx', borderRadius: '18rpx', background: 'rgba(13,18,40,0.78)', color: '#eef1ff', fontSize: '26rpx' }

/**
 * 清洗 Markdown 转换后的 HTML，移除危险标签与事件属性
 * @param {string} html 原始 HTML
 * @returns {string} 安全 HTML
 */
function cleanHtml(html) {
  return String(html || '')
    .replace(/<script[\s\S]*?<\/script>/gi, '')
    .replace(/<iframe[\s\S]*?<\/iframe>/gi, '')
    .replace(/\son\w+\s*=\s*["'][^"']*["']/gi, '')
    .replace(/javascript:/gi, '')
}

/**
 * 加载文章与关联数据
 * @returns {void}
 */
function fetchDetail() {
  getArticleDetail(articleId.value).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '文章加载失败', icon: 'none' })
      return
    }
    article.value = res.data || {}
    contentHtml.value = cleanHtml(marked.parse(article.value.content || ''))
    reportView(articleId.value).catch(() => {})
    syncInteraction()
  }).catch(() => {})

  getArticleNeighbors(articleId.value).then((res) => {
    if (res?.code == 1) {
      neighbors.prev = res.data?.prev || null
      neighbors.next = res.data?.next || null
    }
  }).catch(() => {})

  getRelatedArticles(articleId.value).then((res) => {
    if (res?.code == 1) related.value = res.data || []
  }).catch(() => {})
  fetchComments()
}

/**
 * 同步点赞收藏状态
 * @returns {void}
 */
function syncInteraction() {
  if (!userStore.isLogin) return
  getLiked(articleId.value).then((res) => {
    if (res?.code == 1) liked.value = !!res.data
  }).catch(() => {})
  getFavorites().then((res) => {
    if (res?.code == 1) {
      favorited.value = (res.data || []).some((item) => String(item.articleId || item.id) === String(articleId.value))
    }
  }).catch(() => {})
}

/**
 * 加载评论
 * @returns {void}
 */
function fetchComments() {
  getComments(articleId.value).then((res) => {
    if (res?.code == 1) comments.value = res.data || []
  }).catch(() => {})
}

/**
 * 点赞或取消点赞
 * @returns {void}
 */
function toggleLike() {
  if (!userStore.isLogin) return goLogin()
  const next = !liked.value
  const call = next ? likeArticle(articleId.value) : unlikeArticle(articleId.value)
  call.then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '操作失败', icon: 'none' })
      return
    }
    liked.value = next
    article.value.likeCount = res.data
  }).catch(() => {})
}

/**
 * 收藏或取消收藏
 * @returns {void}
 */
function toggleFavorite() {
  if (!userStore.isLogin) return goLogin()
  const next = !favorited.value
  const call = next ? favoriteArticle(articleId.value) : unfavoriteArticle(articleId.value)
  call.then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '操作失败', icon: 'none' })
      return
    }
    favorited.value = next
    uni.showToast({ title: next ? '已加入收藏' : '已取消收藏', icon: 'none' })
  }).catch(() => {})
}

/**
 * 发表评论
 * @returns {void}
 */
function submitComment() {
  if (!commentEnabled.value) return
  if (!commentText.value.trim()) {
    uni.showToast({ title: '请输入评论内容', icon: 'none' })
    return
  }
  createComment({
    articleId: Number(articleId.value),
    parentId: replyTarget.value?.id || 0,
    content: commentText.value.trim()
  }).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '评论失败', icon: 'none' })
      return
    }
    commentText.value = ''
    replyTarget.value = null
    uni.showToast({ title: '评论发表成功', icon: 'success' })
    fetchComments()
  }).catch(() => {})
}

/**
 * 删除我的评论
 * @param {Object} item 评论对象
 * @returns {void}
 */
function removeComment(item) {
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
        fetchComments()
      }).catch(() => {})
    }
  })
}

/**
 * 跳转登录
 * @returns {void}
 */
function goLogin() {
  uni.showToast({ title: '请先登录', icon: 'none' })
  uni.navigateTo({ url: '/pages/auth/login' })
}

/**
 * 跳转文章
 * @param {number} id 文章 ID
 * @returns {void}
 */
function goArticle(id) {
  uni.redirectTo({ url: `/pages/articles/detail/index?id=${id}` })
}

onLoad((options) => {
  articleId.value = options.id || ''
  fetchDetail()
})

onShareAppMessage(() => ({
  title: article.value.title || '一篇好文章',
  path: `/pages/articles/detail/index?id=${articleId.value}`
}))
</script>

<style scoped lang="scss">
.detail-hero {
  overflow: hidden;
  margin-bottom: 24rpx;
}

.detail-cover {
  width: 100%;
  height: 380rpx;
}

.detail-hero-body {
  padding: 32rpx;
  display: flex;
  flex-direction: column;
}

.detail-hero-body--overlay {
  margin-top: -200rpx;
  padding-top: 220rpx;
  background: linear-gradient(180deg, transparent, rgba(10, 14, 32, 0.96) 40%);
}

.detail-cat {
  align-self: flex-start;
  padding: 4rpx 20rpx;
  border-radius: 14rpx;
  font-size: 20rpx;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
}

.detail-title {
  margin-top: 16rpx;
  font-size: 40rpx;
  font-weight: 900;
  line-height: 1.4;
}

.detail-summary {
  margin-top: 14rpx;
  font-size: 24rpx;
  color: #aeb8dc;
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 22rpx;
  margin-top: 22rpx;
  font-size: 22rpx;
  color: #7b86b0;
}

.content-card {
  padding: 32rpx;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 32rpx;
}

.tag-pill {
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.2);
  background: rgba(124, 107, 255, 0.1);
  color: #aeb8dc;
  font-size: 22rpx;
}

.action-row {
  display: flex;
  gap: 16rpx;
  margin-top: 32rpx;
  padding-top: 28rpx;
  border-top: 1rpx solid rgba(140, 160, 255, 0.16);
}

.action-btn {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  border-radius: 22rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.2);
  background: rgba(14, 19, 42, 0.7);
  color: #aeb8dc;
  text-align: center;
  font-size: 24rpx;
  padding: 0;
}

.action-btn--like {
  border-color: rgba(255, 110, 199, 0.5);
  background: rgba(255, 110, 199, 0.14);
  color: #ff8ed2;
}

.action-btn--fav {
  border-color: rgba(247, 200, 107, 0.5);
  background: rgba(247, 200, 107, 0.12);
  color: #f7c86b;
}

.share-btn::after {
  border: none;
}

.neighbor-row {
  display: flex;
  gap: 18rpx;
  margin-top: 20rpx;
}

.neighbor-card {
  flex: 1;
  padding: 20rpx 24rpx;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.neighbor-label {
  font-size: 20rpx;
  color: #a99bff;
}

.neighbor-title {
  font-size: 24rpx;
  font-weight: 600;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.related-card {
  padding: 20rpx 24rpx;
  margin-bottom: 14rpx;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.related-title {
  font-size: 26rpx;
  font-weight: 700;
}

.related-meta {
  font-size: 20rpx;
  color: #7b86b0;
}

.comment-box {
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.reply-tip {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12rpx;
  font-size: 22rpx;
  color: #7b86b0;
}

.reply-cancel {
  color: #a99bff;
}

.comment-submit {
  margin-top: 18rpx;
}

.comment-item {
  display: flex;
  gap: 18rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.comment-avatar {
  width: 64rpx;
  height: 64rpx;
  flex: none;
  border-radius: 50%;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 800;
}

.comment-main {
  flex: 1;
}

.comment-head {
  display: flex;
  justify-content: space-between;
}

.comment-name {
  font-size: 24rpx;
  font-weight: 700;
}

.comment-date {
  font-size: 20rpx;
  color: #7b86b0;
}

.comment-content {
  display: block;
  margin-top: 8rpx;
  font-size: 26rpx;
  color: #aeb8dc;
  white-space: pre-wrap;
}

.comment-actions {
  display: flex;
  gap: 28rpx;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: #a99bff;
}

.comment-delete {
  color: #ff8ea8;
}
</style>

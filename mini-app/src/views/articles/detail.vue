<template>
  <div class="page-shell detail-page" @scroll="onScroll">
    <div class="detail-topbar">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <span class="topbar-title">{{ article.title || '文章详情' }}</span>
      <span class="progress-pct">{{ progress }}%</span>
      <div class="progress-bar"><span :style="{ width: `${progress}%` }" /></div>
    </div>

    <article v-if="article.id" class="detail-hero glass-card">
      <img v-if="article.cover" class="detail-cover" :src="article.cover" alt="" />
      <div class="detail-hero-body" :class="{ 'detail-hero-body--overlay': article.cover }">
        <span class="detail-cat">{{ article.categoryName || '未分类' }}</span>
        <h1 class="detail-title">{{ article.title }}</h1>
        <p v-if="article.summary" class="detail-summary">{{ article.summary }}</p>
        <div class="detail-meta">
          <span>{{ formatDate(article.publishedAt || article.createTime) }}</span>
          <span>👁 {{ article.viewCount || 0 }}</span>
          <span>💬 {{ comments.length }}</span>
          <span>♥ {{ article.likeCount || 0 }}</span>
        </div>
      </div>
    </article>

    <section v-if="article.id" class="content-card glass-card">
      <div ref="contentRef" class="markdown-body" v-html="contentHtml" />
      <div v-if="article.tagNames?.length" class="tag-row">
        <span v-for="tag in article.tagNames" :key="tag" class="tag-pill"># {{ tag }}</span>
      </div>

      <div class="action-row">
        <button type="button" class="action-btn" :class="{ 'action-btn--like': liked }" @click="toggleLike">
          <span>♥</span><span>{{ liked ? '已赞' : '点赞' }}</span><span>{{ article.likeCount || 0 }}</span>
        </button>
        <button type="button" class="action-btn" :class="{ 'action-btn--fav': favorited }" @click="toggleFavorite">
          <span>{{ favorited ? '★' : '☆' }}</span><span>{{ favorited ? '已收藏' : '收藏' }}</span>
        </button>
        <button type="button" class="action-btn" @click="shareArticle"><span>↗</span><span>分享</span></button>
      </div>
    </section>

    <div v-if="neighbors.prev || neighbors.next" class="neighbor-row">
      <button v-if="neighbors.prev" type="button" class="neighbor-card glass-card" @click="goArticle(neighbors.prev.id)">
        <span class="neighbor-label">← 上一篇</span>
        <span class="neighbor-title">{{ neighbors.prev.title }}</span>
      </button>
      <button v-if="neighbors.next" type="button" class="neighbor-card glass-card" @click="goArticle(neighbors.next.id)">
        <span class="neighbor-label">下一篇 →</span>
        <span class="neighbor-title">{{ neighbors.next.title }}</span>
      </button>
    </div>

    <template v-if="related.length">
      <div class="section-head"><span class="section-title">✦ 相关推荐</span></div>
      <ArticleCard v-for="item in related" :key="item.id" :item="item" />
    </template>

    <div class="section-head"><span class="section-title">💬 评论 ({{ comments.length }})</span></div>
    <div class="comment-box glass-card">
      <template v-if="userStore.isLogin">
        <p v-if="replyTarget" class="reply-tip">
          正在回复 <b>{{ replyTarget.nickname || '网友' }}</b>
          <span @click="replyTarget = null">取消</span>
        </p>
        <el-input v-model="commentText" type="textarea" :rows="3" resize="none" maxlength="500" show-word-limit placeholder="说点什么吧..." />
        <div class="comment-submit">
          <button type="button" class="ma-btn-primary" :disabled="submitting" @click="submitComment">
            {{ submitting ? '发送中...' : '发表评论' }}
          </button>
        </div>
      </template>
      <button v-else type="button" class="ma-btn-primary" @click="router.push({ path: '/auth/login', query: { redirect: route.fullPath } })">
        登录后参与评论
      </button>
    </div>

    <div v-for="item in comments" :key="item.id" class="comment-item glass-card">
      <div class="comment-avatar">{{ (item.nickname || 'U').slice(0, 1) }}</div>
      <div class="comment-main">
        <div class="comment-head">
          <span class="comment-name">{{ item.nickname || '匿名读者' }}</span>
          <span class="comment-date">{{ formatDate(item.createTime) }}</span>
        </div>
        <p class="comment-content">{{ item.content }}</p>
        <div class="comment-actions">
          <span v-if="userStore.isLogin" @click="replyTarget = item">回复</span>
          <span v-if="userStore.userInfo?.id === item.userId" class="comment-delete" @click="removeComment(item)">删除</span>
        </div>
      </div>
    </div>
    <div v-if="!comments.length" class="ma-empty">还没有评论，来抢沙发吧</div>
  </div>
</template>

<script setup>
/**
 * @file 文章详情页
 * @desc 沉浸式封面、Markdown 正文、阅读进度、点赞收藏分享、上下篇与评论互动
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import ArticleCard from '@/components/ArticleCard.vue'
import { highlightCode } from '@/utils/highlight'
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
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const article = ref({})
const contentHtml = ref('')
const comments = ref([])
const related = ref([])
const neighbors = reactive({ prev: null, next: null })
const liked = ref(false)
const favorited = ref(false)
const commentText = ref('')
const replyTarget = ref(null)
const submitting = ref(false)
const progress = ref(0)
const contentRef = ref(null)

const wordCount = computed(() => String(article.value?.content || '').replace(/<[^>]+>/g, '').length)

/**
 * 加载文章与关联数据
 * @returns {void}
 */
function fetchDetail() {
  const id = route.params.id
  getArticleDetail(id).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '文章加载失败')
      return
    }
    article.value = res.data || {}
    contentHtml.value = DOMPurify.sanitize(marked.parse(article.value.content || ''))
    setTimeout(() => {
      if (contentRef.value) highlightCode(contentRef.value)
    }, 0)
    reportView(id).catch(() => {})
    if (userStore.isLogin) {
      getLiked(id).then((r) => {
        if (r?.code == 1) liked.value = !!r.data
      }).catch(() => {})
      getFavorites().then((r) => {
        if (r?.code == 1) {
          favorited.value = (r.data || []).some((item) => String(item.articleId || item.id) === String(id))
        }
      }).catch(() => {})
    }
  }).catch(() => {})

  getArticleNeighbors(id).then((res) => {
    if (res?.code == 1) {
      neighbors.prev = res.data?.prev || null
      neighbors.next = res.data?.next || null
    }
  }).catch(() => {})

  getRelatedArticles(id).then((res) => {
    if (res?.code == 1) related.value = res.data || []
  }).catch(() => {})

  fetchComments()
}

/**
 * 加载评论
 * @returns {void}
 */
function fetchComments() {
  getComments(route.params.id).then((res) => {
    if (res?.code == 1) comments.value = res.data || []
  }).catch(() => {})
}

/**
 * 点赞或取消点赞
 * @returns {void}
 */
function toggleLike() {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push({ path: '/auth/login', query: { redirect: route.fullPath } })
    return
  }
  const next = !liked.value
  const call = next ? likeArticle(route.params.id) : unlikeArticle(route.params.id)
  call.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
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
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push({ path: '/auth/login', query: { redirect: route.fullPath } })
    return
  }
  const next = !favorited.value
  const call = next ? favoriteArticle(route.params.id) : unfavoriteArticle(route.params.id)
  call.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    favorited.value = next
    ElMessage.success(next ? '已加入收藏' : '已取消收藏')
  }).catch(() => {})
}

/**
 * 分享文章链接
 * @returns {void}
 */
function shareArticle() {
  const url = window.location.href
  if (navigator.share) {
    navigator.share({ title: article.value.title, url }).catch(() => {})
    return
  }
  if (navigator.clipboard) {
    navigator.clipboard.writeText(url).then(() => ElMessage.success('链接已复制')).catch(() => {})
  } else {
    ElMessage.info('请复制浏览器地址栏分享')
  }
}

/**
 * 发表评论
 * @returns {void}
 */
function submitComment() {
  if (!commentText.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  submitting.value = true
  createComment({
    articleId: Number(route.params.id),
    parentId: replyTarget.value?.id || 0,
    content: commentText.value.trim()
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '评论失败')
      return
    }
    commentText.value = ''
    replyTarget.value = null
    ElMessage.success('评论发表成功')
    fetchComments()
  }).catch(() => {}).finally(() => {
    submitting.value = false
  })
}

/**
 * 删除自己的评论
 * @param {Object} item 评论对象
 * @returns {void}
 */
function removeComment(item) {
  ElMessageBox.confirm('确定删除这条评论吗？', '提示', { type: 'warning' }).then(() => {
    return deleteMyComment(item.id)
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '删除失败')
      return
    }
    ElMessage.success('已删除')
    fetchComments()
  }).catch(() => {})
}

/**
 * 计算阅读进度
 * @returns {void}
 */
function onScroll() {
  const total = document.documentElement.scrollHeight - window.innerHeight
  progress.value = total > 0 ? Math.min(100, Math.round((window.scrollY / total) * 100)) : 0
}

/**
 * 跳转相邻文章
 * @param {number} id 文章 ID
 * @returns {void}
 */
function goArticle(id) {
  router.push(`/article/${id}`)
}

watch(() => route.params.id, () => {
  window.scrollTo(0, 0)
  fetchDetail()
})

onMounted(fetchDetail)
</script>

<style scoped lang="scss">
.detail-page {
  padding-top: calc(env(safe-area-inset-top) + 8px);
}

.detail-topbar {
  position: sticky;
  top: 0;
  z-index: 30;
  display: flex;
  align-items: center;
  gap: 10px;
  height: 46px;
  margin: 0 -14px 12px;
  padding: 0 14px;
  background: rgba(9, 12, 28, 0.9);
  backdrop-filter: blur(16px);
  border-bottom: 1px solid var(--ma-border);
}

.back-btn {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  line-height: 1;
  cursor: pointer;
}

.topbar-title {
  flex: 1;
  font-size: 13px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.progress-pct {
  font-size: 10px;
  color: var(--ma-primary);
}

.progress-bar {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: rgba(124, 107, 255, 0.15);
}

.progress-bar span {
  display: block;
  height: 100%;
  background: var(--ma-gradient);
  transition: width 0.1s linear;
}

.detail-hero {
  overflow: hidden;
  margin-bottom: 12px;
}

.detail-cover {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.detail-hero-body {
  padding: 16px;
}

.detail-hero-body--overlay {
  position: relative;
  margin-top: -110px;
  padding-top: 120px;
  background: linear-gradient(180deg, transparent, rgba(10, 14, 32, 0.96) 40%);
}

.detail-cat {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 8px;
  font-size: 10px;
  font-weight: 700;
  color: #fff;
  background: var(--ma-gradient);
}

.detail-title {
  margin-top: 8px;
  font-size: 20px;
  font-weight: 900;
  line-height: 1.4;
}

.detail-summary {
  margin-top: 8px;
  font-size: 12px;
  color: var(--ma-text-sub);
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 12px;
  font-size: 11px;
  color: var(--ma-text-muted);
}

.content-card {
  padding: 16px;
}

.markdown-body {
  font-size: 14px;
  line-height: 1.85;
  color: var(--ma-text-sub);
  word-break: break-word;
}

.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3) {
  color: var(--ma-text);
  margin: 20px 0 10px;
  line-height: 1.4;
}

.markdown-body :deep(h2) {
  font-size: 17px;
  border-left: 3px solid var(--ma-primary);
  padding-left: 10px;
}

.markdown-body :deep(img) {
  border-radius: 10px;
  margin: 10px 0;
}

.markdown-body :deep(pre) {
  padding: 12px;
  border-radius: 10px;
  overflow-x: auto;
  background: rgba(5, 8, 20, 0.85);
  font-size: 12px;
}

.markdown-body :deep(code) {
  color: #a9e8ff;
}

.markdown-body :deep(blockquote) {
  margin: 12px 0;
  padding: 8px 12px;
  border-left: 3px solid var(--ma-primary);
  background: rgba(124, 107, 255, 0.1);
  border-radius: 0 8px 8px 0;
}

.markdown-body :deep(a) {
  color: var(--ma-cyan);
  text-decoration: underline;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 18px;
}

.tag-pill {
  padding: 3px 10px;
  border-radius: 999px;
  border: 1px solid var(--ma-border);
  background: rgba(124, 107, 255, 0.1);
  color: var(--ma-text-sub);
  font-size: 11px;
}

.action-row {
  display: flex;
  gap: 8px;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid var(--ma-border);
}

.action-btn {
  flex: 1;
  height: 38px;
  border-radius: 12px;
  border: 1px solid var(--ma-border);
  background: rgba(14, 19, 42, 0.7);
  color: var(--ma-text-sub);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  font-size: 12px;
  cursor: pointer;
}

.action-btn--like {
  border-color: rgba(255, 110, 199, 0.5);
  color: #ff8ed2;
  background: rgba(255, 110, 199, 0.14);
}

.action-btn--fav {
  border-color: rgba(247, 200, 107, 0.5);
  color: var(--ma-gold);
  background: rgba(247, 200, 107, 0.12);
}

.neighbor-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: 12px;
}

.neighbor-card {
  padding: 10px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  text-align: left;
  cursor: pointer;
}

.neighbor-label {
  font-size: 10px;
  color: var(--ma-primary);
}

.neighbor-title {
  font-size: 12px;
  font-weight: 600;
  color: var(--ma-text);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.comment-box {
  padding: 12px;
  margin-bottom: 12px;
}

.reply-tip {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 11px;
  color: var(--ma-text-muted);
}

.reply-tip span {
  color: var(--ma-primary);
  cursor: pointer;
}

.comment-submit {
  margin-top: 10px;
}

.comment-item {
  display: flex;
  gap: 10px;
  padding: 12px;
  margin-bottom: 9px;
}

.comment-avatar {
  width: 32px;
  height: 32px;
  flex: none;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 13px;
  color: #fff;
  background: var(--ma-gradient);
}

.comment-main {
  flex: 1;
  min-width: 0;
}

.comment-head {
  display: flex;
  justify-content: space-between;
  gap: 8px;
}

.comment-name {
  font-size: 12px;
  font-weight: 700;
}

.comment-date {
  font-size: 10px;
  color: var(--ma-text-muted);
}

.comment-content {
  margin-top: 4px;
  font-size: 13px;
  color: var(--ma-text-sub);
  white-space: pre-wrap;
}

.comment-actions {
  display: flex;
  gap: 14px;
  margin-top: 6px;
  font-size: 11px;
  color: var(--ma-primary);
}

.comment-delete {
  color: #ff8ea8;
}

.comment-actions span {
  cursor: pointer;
}
</style>

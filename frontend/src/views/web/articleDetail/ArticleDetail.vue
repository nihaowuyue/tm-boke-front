<template>
  <div class="article-detail-page">
    <BaseSkeleton v-if="loading" :rows="6" />
    <template v-else-if="article">
      <div class="detail-hero">
        <div class="detail-aurora" />
        <span class="detail-category">{{ article.categoryName || '未分类' }}</span>
        <h1 class="article-title">{{ article.title }}</h1>
        <div class="article-meta">
          <span>{{ formatDate(article.publishedAt || article.createTime) }}</span>
          <span>👁 {{ article.viewCount || 0 }} 阅读</span>
          <span>💬 {{ article.commentCount || 0 }} 评论</span>
          <span>♥ {{ article.likeCount || 0 }} 赞</span>
        </div>
      </div>

      <div class="article-layout">
        <!-- 移动端折叠目录 -->
        <details class="article-toc">
          <summary>文章目录</summary>
          <a v-for="item in toc" :key="item.id" :href="`#${item.id}`" :class="['toc-item', `level-${item.level}`]">{{ item.text }}</a>
        </details>

        <div class="article-content-wrap glass-card">
          <!-- v-html 内容已用 DOMPurify 白名单过滤 -->
          <div class="article-content" v-html="contentHtml" />
          <p class="copyright">✦ 本文为原创文章，转载请注明出处。</p>

          <!-- 互动操作栏：点赞、收藏、分享 -->
          <div class="article-action-bar">
            <LikeButton :liked="liked" :count="article.likeCount || 0" @toggle="toggleLike" />
            <el-button class="action-ghost" :class="{ 'action-ghost--active': favorited }" round @click="toggleFavorite">
              {{ favorited ? '★ 已收藏' : '☆ 收藏文章' }}
            </el-button>
            <el-button class="action-ghost" round @click="copyLink">复制链接</el-button>
            <el-button v-if="canSystemShare" class="action-ghost" round @click="systemShare">系统分享</el-button>
          </div>

          <div class="article-neighbors">
            <router-link v-if="neighbors.prev" :to="`/article/${neighbors.prev.id}`">上一篇：{{ neighbors.prev.title }}</router-link>
            <router-link v-if="neighbors.next" :to="`/article/${neighbors.next.id}`">下一篇：{{ neighbors.next.title }}</router-link>
          </div>

          <section v-if="related.length" class="related-section">
            <h3>相关推荐</h3>
            <router-link v-for="item in related" :key="item.id" :to="`/article/${item.id}`">{{ item.title }}</router-link>
          </section>

          <section class="comment-section">
            <h3>评论</h3>
            <div v-if="userStore.isLogin" class="comment-form">
              <el-input v-model="commentText" type="textarea" :rows="3" maxlength="500" placeholder="友善发言，敏感词将自动打码后展示" />
              <el-button type="primary" @click="submitComment">提交评论</el-button>
            </div>
            <p v-else>请先 <router-link to="/login">登录</router-link> 后评论</p>

            <div v-for="item in mergedComments" :key="'m' + item.id" class="comment-item">
              <div class="comment-head">
                <strong>{{ item.nickname }}</strong>
                <span>{{ formatDate(item.createTime) }}</span>
                <el-tag v-if="item.status === 2" :type="commentStatusTag(item.status)">{{ commentStatusText(item.status) }}</el-tag>
                <el-button v-if="isMine(item)" text @click="openHistory(item)">详情</el-button>
                <el-button
                  v-if="isMine(item) && (item.status === 1 || item.status === 2)"
                  text
                  type="danger"
                  @click="handleDelete(item)"
                >删除</el-button>
              </div>
              <p>{{ item.content }}</p>
              <p v-if="item.status === 2 && item.rejectReason" class="reject-reason">下架原因：{{ item.rejectReason }}</p>
            </div>
            <BaseEmptyState v-if="mergedComments.length === 0" description="暂无评论" />
          </section>
        </div>
      </div>
    </template>
    <CommentHistoryDialog v-model="historyVisible" :comment-id="historyId" />
  </div>
</template>

<script setup>
/**
 * @file ArticleDetail 文章详情
 * @desc Markdown 渲染、XSS 过滤、代码高亮、目录、相关推荐、评论展示与提交
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, nextTick, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { highlightCode } from '@/utils/highlight'
import { getArticleDetail, getArticleNeighbors, getRelatedArticles } from '@/api/articleApi'
import { createComment, getComments, getMyComments } from '@/api/commentApi'
import { deleteMyComment } from '@/api/accountApi'
import {
  favoriteArticle,
  getFavorites,
  getLiked,
  likeArticle,
  reportView,
  unfavoriteArticle,
  unlikeArticle
} from '@/api/portalApi'
import { commentStatusText, commentStatusTag } from '@/utils/commentStatus'
import { useUserStore } from '@/store/user'
import { formatDate } from '@/utils/format'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import CommentHistoryDialog from '@/components/CommentHistoryDialog.vue'
import LikeButton from '@/components/LikeButton.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

/** 当前浏览器是否支持系统原生分享 */
const canSystemShare = typeof navigator !== 'undefined' && typeof navigator.share === 'function'

const article = ref(null)
const contentHtml = ref('')
const toc = ref([])
const neighbors = ref({})
const related = ref([])
const comments = ref([])
const myComments = ref([])
const commentText = ref('')
const loading = ref(false)
const historyVisible = ref(false)
const historyId = ref(null)
const liked = ref(false)
const favorited = ref(false)

const mergedComments = computed(() => {
  const mine = myComments.value.filter((item) => item.status !== 3 && item.status !== 4)
  const mineIds = mine.map((item) => item.id)
  return [...mine, ...comments.value.filter((item) => !mineIds.includes(item.id))]
})

// 同一组件复用，路由参数变化时需重新加载，避免点击上下篇只改 URL 不刷新内容
watch(() => route.params.id, () => {
  commentText.value = ''
  liked.value = false
  favorited.value = false
  loadDetail()
  loadNeighbors()
  loadRelated()
  loadComments()
  loadInteractionState()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}, { immediate: true })

/**
 * 加载文章详情并渲染正文，成功后去重上报一次阅读量
 * @returns {void}
 */
function loadDetail() {
  loading.value = true
  return getArticleDetail(route.params.id).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取文章详情失败')
      return
    }
    article.value = res.data || {}
    document.title = `${article.value.title || '文章详情'} - 个人博客`
    renderMarkdown(article.value.content)
    reportView(route.params.id).catch(() => {})
  }).catch(() => {
    ElMessage.error('获取文章详情失败')
  }).finally(() => {
    loading.value = false
  })
}

/** 登录后同步当前文章的点赞与收藏状态 */
function loadInteractionState() {
  if (!userStore.isLogin) return
  getLiked(route.params.id).then((res) => {
    if (res?.code == 1) liked.value = !!res.data
  }).catch(() => {})
  getFavorites().then((res) => {
    if (res?.code != 1) return
    const list = res.data || []
    favorited.value = list.some((item) => Number(item.id) === Number(route.params.id))
  }).catch(() => {})
}

/** 未登录用户点击互动时跳转登录并携带回跳地址 */
function requireLogin(message) {
  if (userStore.isLogin) return true
  ElMessage.info(message)
  router.push({ path: '/login', query: { redirect: route.fullPath } })
  return false
}

/** 切换文章点赞状态 */
function toggleLike() {
  if (!requireLogin('登录后即可点赞')) return
  const nextLiked = !liked.value
  const call = nextLiked ? likeArticle(route.params.id) : unlikeArticle(route.params.id)
  call.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    liked.value = nextLiked
    if (article.value) article.value.likeCount = res.data
    ElMessage.success(nextLiked ? '点赞成功，感谢支持 ❤' : '已取消点赞')
  }).catch(() => {
    ElMessage.error('操作失败，请稍后重试')
  })
}

/** 切换文章收藏状态 */
function toggleFavorite() {
  if (!requireLogin('登录后即可收藏文章')) return
  const nextFavorited = !favorited.value
  const call = nextFavorited ? favoriteArticle(route.params.id) : unfavoriteArticle(route.params.id)
  call.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    favorited.value = nextFavorited
    ElMessage.success(nextFavorited ? '收藏成功' : '已取消收藏')
  }).catch(() => {
    ElMessage.error('操作失败，请稍后重试')
  })
}

/** 复制当前文章链接到剪贴板 */
function copyLink() {
  navigator.clipboard.writeText(window.location.href).then(() => {
    ElMessage.success('文章链接已复制')
  }).catch(() => {
    ElMessage.warning('复制失败，请手动复制浏览器地址栏链接')
  })
}

/** 调用浏览器系统分享面板 */
function systemShare() {
  navigator.share({
    title: article.value?.title || '个人博客',
    text: article.value?.summary || '',
    url: window.location.href
  }).catch(() => {})
}

/**
 * 渲染 Markdown 并生成目录
 * @param {string} content Markdown 正文
 * @returns {void}
 */
function renderMarkdown(content) {
  let index = 0
  const items = []
  const rawHtml = marked.parse(content || '').replace(/<h([23])>(.*?)<\/h\1>/g, (full, level, text) => {
    const id = 'toc-' + index++
    items.push({ level: Number(level), text, id })
    return `<h${level} id="${id}">${text}</h${level}>`
  })
  contentHtml.value = DOMPurify.sanitize(rawHtml)
  toc.value = items
  nextTick(() => {
    highlightCode(document.querySelector('.article-content'))
  })
}

/**
 * 加载上一篇下一篇
 * @returns {void}
 */
function loadNeighbors() {
  getArticleNeighbors(route.params.id).then((res) => {
    if (res?.code == 1) {
      neighbors.value = res.data || {}
    }
  }).catch(() => {})
}

/**
 * 加载相关推荐
 * @returns {void}
 */
function loadRelated() {
  getRelatedArticles(route.params.id).then((res) => {
    if (res?.code == 1) {
      related.value = res.data || []
    }
  }).catch(() => {})
}

/**
 * 加载已通过评论与本人评论
 * @returns {void}
 */
function loadComments() {
  getComments(route.params.id).then((res) => {
    if (res?.code == 1) {
      comments.value = res.data || []
    }
  }).catch(() => {})

  if (userStore.isLogin) {
    getMyComments(route.params.id).then((res) => {
      if (res?.code == 1) {
        myComments.value = res.data || []
      }
    }).catch(() => {})
  }
}

/**
 * 提交评论
 * @returns {void}
 */
function submitComment() {
  const content = commentText.value.trim()
  if (!content) {
    ElMessage.warning('请输入评论内容')
    return
  }
  return createComment({ articleId: Number(route.params.id), parentId: 0, content }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '评论提交失败')
      return
    }
    commentText.value = ''
    ElMessage.success('评论已发布')
    loadComments()
  }).catch(() => {
    ElMessage.error('评论提交失败')
  })
}

/**
 * 判断是否为本人评论
 * @param {Object} item 评论项
 * @returns {boolean} 是否本人
 */
function isMine(item) {
  return myComments.value.some((m) => m.id === item.id)
}

/**
 * 删除或撤回本人评论，由后端按状态分流
 * @param {Object} item 评论项
 * @returns {void}
 */
function handleDelete(item) {
  if (!isMine(item)) return
  deleteMyComment(item.id).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    ElMessage.success('已删除')
    loadComments()
  }).catch(() => {
    ElMessage.error('操作失败')
  })
}

/**
 * 打开历史详情弹窗
 * @param {Object} item 评论项
 * @returns {void}
 */
function openHistory(item) {
  if (!isMine(item)) return
  historyId.value = item.id
  historyVisible.value = true
}
</script>

<style lang="scss" scoped>
.article-detail-page {
  max-width: 960px;
  margin: 0 auto;
  animation: fade-up 0.6s var(--blog-ease) both;
}

/* 详情页头图区：极光背景 + 渐变标题 */
.detail-hero {
  position: relative;
  padding: 40px 0 32px;
  margin-bottom: 28px;
  overflow: hidden;
}

.detail-aurora {
  position: absolute;
  top: -60px;
  left: -80px;
  width: 340px;
  height: 220px;
  border-radius: 50%;
  background: var(--blog-aurora-1);
  filter: blur(60px);
  z-index: -1;
  animation: aurora-float 16s ease-in-out infinite;
}

.detail-category {
  display: inline-block;
  padding: 5px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  color: var(--blog-primary);
  background: var(--blog-primary-soft);
}

.article-title {
  margin: 16px 0;
  font-size: clamp(26px, 4vw, 38px);
  line-height: 1.3;
  font-weight: 800;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  color: var(--blog-text-secondary);
  font-size: 13px;
}

/* 悬浮目录 */
.article-toc {
  float: right;
  width: 220px;
  margin: 0 0 20px 24px;
  padding: 18px;
  border: 1px solid var(--blog-glass-border);
  border-radius: var(--blog-radius);
  background: var(--blog-glass-bg);
  backdrop-filter: blur(18px);
  box-shadow: var(--blog-shadow-md);
}

.article-toc summary {
  cursor: pointer;
  font-weight: 700;
  color: var(--blog-primary);
  margin-bottom: 8px;
}

.toc-item {
  display: block;
  padding: 5px 0;
  font-size: 13px;
  color: var(--blog-text-secondary);
  transition: color 0.3s var(--blog-ease);
}

.toc-item:hover {
  color: var(--blog-primary);
}

.toc-item.level-3 {
  padding-left: 16px;
}

/* 正文玻璃卡片 */
.article-content-wrap {
  padding: 32px;
}

.article-content {
  line-height: 1.9;
  font-size: 15px;
}

.article-content :deep(img) {
  max-width: 100%;
  border-radius: 12px;
}

.article-content :deep(h2),
.article-content :deep(h3) {
  margin-top: 1.6em;
}

.article-content :deep(pre) {
  overflow-x: auto;
}

.copyright {
  margin-top: 36px;
  padding: 16px 20px;
  border-left: 3px solid var(--blog-primary);
  border-radius: 0 10px 10px 0;
  background: var(--blog-primary-soft);
  color: var(--blog-text-secondary);
  font-size: 13px;
}

.article-action-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-top: 20px;
}

.action-ghost {
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-glass-bg);
  color: var(--blog-text-secondary);
  font-weight: 600;
  transition: transform 0.25s var(--blog-ease), border-color 0.25s var(--blog-ease), color 0.25s var(--blog-ease);
}

.action-ghost:hover {
  transform: translateY(-3px);
  border-color: var(--blog-primary);
  color: var(--blog-primary);
}

.action-ghost--active {
  border-color: var(--blog-border-strong);
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
}

.article-neighbors,
.related-section,
.comment-section {
  margin-top: 28px;
  padding: 24px;
  border: 1px solid var(--blog-glass-border);
  border-radius: var(--blog-radius);
  background: var(--blog-glass-bg);
  backdrop-filter: blur(18px);
  box-shadow: var(--blog-shadow-sm);
}

.article-neighbors h3,
.related-section h3,
.comment-section h3 {
  margin-top: 0;
  font-size: 18px;
  font-weight: 700;
}

.article-neighbors h3::before,
.related-section h3::before,
.comment-section h3::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 18px;
  margin-right: 10px;
  vertical-align: -2px;
  border-radius: 2px;
  background: var(--blog-gradient);
}

.article-neighbors a,
.related-section a {
  display: block;
  padding: 8px 0;
  color: var(--blog-primary);
  transition: transform 0.3s var(--blog-ease);
}

.article-neighbors a:hover,
.related-section a:hover {
  transform: translateX(5px);
}

.comment-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 16px;
}

.comment-item {
  padding: 14px 0;
  border-bottom: 1px solid var(--blog-border);
}

.comment-head {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--blog-text-secondary);
  font-size: 12px;
}

.reject-reason {
  color: var(--blog-danger);
  font-size: 12px;
}

@media (max-width: 768px) {
  .article-toc {
    float: none;
    width: 100%;
    margin: 0 0 20px;
  }

  .article-content-wrap {
    padding: 20px;
  }
}
</style>
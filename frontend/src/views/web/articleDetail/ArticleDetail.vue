<template>
  <div class="article-detail-page">
    <BaseSkeleton v-if="loading" :rows="6" />
    <template v-else-if="article">
      <!-- 沉浸式封面 Hero -->
      <header class="article-hero" :class="{ 'article-hero--cover': article.cover }">
        <img v-if="article.cover" class="hero-cover-img" :src="article.cover" alt="" />
        <div class="hero-veil" />
        <div class="hero-aurora" />
        <div class="hero-inner">
          <span class="detail-category">{{ article.categoryName || '未分类' }}</span>
          <h1 class="article-title">{{ article.title }}</h1>
          <p v-if="article.summary" class="article-summary">{{ article.summary }}</p>
          <div class="article-meta">
            <span>◷ {{ formatDate(article.publishedAt || article.createTime) }}</span>
            <span>👁 {{ article.viewCount || 0 }} 阅读</span>
            <span>💬 {{ article.commentCount || 0 }} 评论</span>
            <span>♥ {{ article.likeCount || 0 }} 赞</span>
            <span>✎ {{ readMinutes }} 分钟读完</span>
          </div>
        </div>
      </header>

      <div class="detail-layout">
        <!-- 主内容 -->
        <div class="detail-main">
          <!-- 移动端折叠目录 -->
          <details class="article-toc">
            <summary>文章目录</summary>
            <a v-for="item in toc" :key="item.id" :href="`#${item.id}`" :class="['toc-item', `level-${item.level}`]">{{ item.text }}</a>
          </details>

          <div class="article-content-wrap glass-card">
            <div class="article-content" v-html="contentHtml" />
            <p class="copyright">✦ 本文为原创文章，转载请注明出处。</p>

            <!-- 互动操作栏：点赞、收藏、分享 -->
            <div class="article-action-bar">
              <LikeButton :liked="liked" :count="article.likeCount || 0" @toggle="toggleLike" />
              <el-button class="action-ghost" :class="{ 'action-ghost--active': favorited }" round @click="toggleFavorite">
                {{ favorited ? '★ 已收藏' : '☆ 收藏文章' }}
              </el-button>
              <el-button class="action-ghost" round @click="copyLink">复制链接</el-button>
              <el-button class="action-ghost" round @click="generatePoster">生成海报</el-button>
              <el-button v-if="canSystemShare" class="action-ghost" round @click="systemShare">系统分享</el-button>
            </div>

            <div class="article-neighbors">
              <router-link v-if="neighbors.prev" :to="`/article/${neighbors.prev.id}`">← 上一篇：{{ neighbors.prev.title }}</router-link>
              <router-link v-if="neighbors.next" :to="`/article/${neighbors.next.id}`">下一篇：{{ neighbors.next.title }} →</router-link>
            </div>

            <section v-if="related.length" class="related-section">
              <h3>相关推荐</h3>
              <router-link v-for="item in related" :key="item.id" :to="`/article/${item.id}`">{{ item.title }}</router-link>
            </section>

            <section class="comment-section">
              <h3>评论 <span class="comment-count">{{ mergedComments.length }}</span></h3>
              <p v-if="!commentEnabled" class="comment-login">评论已暂时关闭</p>
              <div v-else-if="userStore.isLogin" class="comment-form">
                <el-input v-model="commentText" type="textarea" :rows="3" maxlength="500" placeholder="友善发言，敏感词将自动打码后展示" />
                <el-button type="primary" @click="submitComment">提交评论</el-button>
              </div>
              <p v-else class="comment-login">请先 <router-link to="/login">登录</router-link> 后评论</p>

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
              <BaseEmptyState v-if="mergedComments.length === 0" description="暂无评论，来抢沙发吧" />
            </section>
          </div>
        </div>

        <!-- 粘性阅读侧栏 -->
        <aside class="detail-side">
          <div v-if="toc.length" class="side-card toc-card glass-card">
            <span class="side-eyebrow">CONTENTS</span>
            <h3>文章目录</h3>
            <a v-for="item in toc" :key="item.id" :href="`#${item.id}`" :class="['toc-link', `level-${item.level}`]">{{ item.text }}</a>
          </div>

          <div class="side-card author-card glass-card">
            <div class="author-halo"><span class="author-glyph">✦</span></div>
            <strong>{{ siteName }}</strong>
            <p>{{ signature }}</p>
            <button type="button" class="author-btn" @click="router.push('/guestbook')">✉ 给我留言</button>
          </div>

          <div class="side-card meta-card glass-card">
            <span class="side-eyebrow">ARTICLE INFO</span>
            <div class="meta-row"><span>分类</span><strong>{{ article.categoryName || '未分类' }}</strong></div>
            <div class="meta-row"><span>字数</span><strong>{{ wordCount }} 字</strong></div>
            <div class="meta-row"><span>预计阅读</span><strong>{{ readMinutes }} 分钟</strong></div>
            <div v-if="article.tagNames && article.tagNames.length" class="meta-tags">
              <span v-for="tag in article.tagNames" :key="tag"># {{ tag }}</span>
            </div>
          </div>
        </aside>
      </div>
    </template>
    <CommentHistoryDialog v-model="historyVisible" :comment-id="historyId" />
    <el-dialog v-model="posterVisible" title="文章分享海报" width="380px" align-center>
      <img v-if="posterUrl" class="poster-img" :src="posterUrl" alt="文章分享海报" />
      <template #footer>
        <el-button @click="posterVisible = false">关闭</el-button>
        <el-button type="primary" @click="downloadPoster">下载海报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * @file ArticleDetail 文章详情
 * @desc 沉浸式封面 Hero、主内容 + 粘性阅读侧栏、Markdown 渲染、XSS 过滤、代码高亮、点赞收藏、分享海报、阅读足迹与评论
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.1.0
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
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'
import { formatDate } from '@/utils/format'
import { createArticlePoster } from '@/utils/sharePoster'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'
import CommentHistoryDialog from '@/components/CommentHistoryDialog.vue'
import LikeButton from '@/components/LikeButton.vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

/** 当前浏览器是否支持系统原生分享 */
const canSystemShare = typeof navigator !== 'undefined' && typeof navigator.share === 'function'
/** 评论总开关是否开启 */
const commentEnabled = computed(() => appStore.isFeatureOn('commentEnabled'))
const posterVisible = ref(false)
const posterUrl = ref('')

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

const siteName = computed(() => appStore.siteConfig.name || '个人博客')
const signature = computed(() => appStore.siteConfig.description || '记录思考，沉淀热爱 · 让每一行文字都成为时间的注脚')
const wordCount = computed(() => String(article.value?.content || '').replace(/<[^>]+>/g, '').length)
const readMinutes = computed(() => Math.max(1, Math.ceil(wordCount.value / 400)))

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
    recordFootprint(article.value)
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

/** 生成本地分享海报并弹窗预览 */
function generatePoster() {
  createArticlePoster(article.value).then((blob) => {
    if (posterUrl.value) URL.revokeObjectURL(posterUrl.value)
    posterUrl.value = URL.createObjectURL(blob)
    posterVisible.value = true
  }).catch(() => {
    ElMessage.warning('海报生成失败，请稍后重试')
  })
}

/** 下载当前预览的分享海报 */
function downloadPoster() {
  const link = document.createElement('a')
  link.href = posterUrl.value
  link.download = `分享海报-${article.value?.id || 'article'}.png`
  link.click()
}

/** 把当前文章记入本地阅读足迹，供阅读报告页统计 */
function recordFootprint(item) {
  if (!item?.id) return
  try {
    const data = JSON.parse(localStorage.getItem('blogReadingFootprint') || '{}')
    const key = String(item.id)
    const prev = data[key] || { count: 0 }
    data[key] = {
      id: item.id,
      title: item.title || '',
      categoryName: item.categoryName || '',
      lastRead: new Date().toISOString().slice(0, 10),
      count: Number(prev.count) + 1
    }
    localStorage.setItem('blogReadingFootprint', JSON.stringify(data))
  } catch (e) {
    // 隐私模式禁用本地存储时忽略
  }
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
  if (!commentEnabled.value) return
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
  max-width: 1180px;
  margin: 0 auto;
  animation: fade-up 0.6s var(--blog-ease) both;
}

/* 沉浸式封面 Hero */
.article-hero {
  position: relative;
  padding: 52px 44px 44px;
  margin-bottom: 24px;
  border-radius: var(--blog-radius-lg);
  border: 1px solid var(--blog-border-strong);
  background:
    radial-gradient(circle at 15% 0%, rgba(124, 108, 255, 0.22), transparent 55%),
    radial-gradient(circle at 85% 100%, rgba(236, 72, 153, 0.14), transparent 50%),
    var(--blog-glass-bg);
  box-shadow: var(--blog-shadow-md), var(--blog-inset-hl);
  overflow: hidden;
  isolation: isolate;
}

.hero-cover-img {
  position: absolute;
  inset: 0;
  z-index: -2;
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: saturate(1.1);
}

.hero-veil {
  position: absolute;
  inset: 0;
  z-index: -1;
  background: linear-gradient(180deg, rgba(11, 13, 26, 0.55), rgba(11, 13, 26, 0.88));
}

.article-hero--cover .article-title,
.article-hero--cover .article-summary,
.article-hero--cover .article-meta {
  color: #fff7e8;
}

.hero-aurora {
  position: absolute;
  z-index: -1;
  top: -80px;
  right: -60px;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  background: var(--blog-aurora-1);
  filter: blur(70px);
  pointer-events: none;
  animation: aurora-float 16s ease-in-out infinite;
}

.hero-inner {
  position: relative;
  max-width: 820px;
}

.detail-category {
  display: inline-block;
  padding: 5px 16px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  color: var(--blog-primary);
  background: var(--blog-primary-soft);
  border: 1px solid var(--blog-border-strong);
}

.article-title {
  margin: 16px 0 12px;
  font-size: clamp(28px, 4.2vw, 44px);
  line-height: 1.28;
  font-weight: 900;
  letter-spacing: -0.5px;
  color: var(--blog-text);
}

.article-summary {
  margin: 0 0 20px;
  font-size: 15px;
  line-height: 1.8;
  color: var(--blog-text-secondary);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  color: var(--blog-text-secondary);
  font-size: 12px;
}

/* 双栏布局 */
.detail-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 270px;
  gap: 22px;
  align-items: start;
}

.detail-main {
  min-width: 0;
}

.article-toc {
  display: none;
}

.article-content-wrap {
  padding: 36px 40px;
}

.article-content {
  line-height: 1.95;
  font-size: 15px;
}

.article-content :deep(img) {
  max-width: 100%;
  border-radius: 12px;
  box-shadow: var(--blog-shadow-sm);
}

.article-content :deep(h2),
.article-content :deep(h3) {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 1.7em;
  color: var(--blog-text);
}

.article-content :deep(h2::before) {
  content: '◆';
  font-size: 11px;
  color: var(--blog-primary);
}

.article-content :deep(h3::before) {
  content: '◇';
  font-size: 12px;
  color: var(--blog-primary);
}

.article-content :deep(blockquote) {
  margin: 20px 0;
  padding: 12px 18px;
  border-left: 3px solid var(--blog-primary);
  border-radius: 0 12px 12px 0;
  background: var(--blog-primary-soft);
}

.article-content :deep(pre) {
  overflow-x: auto;
  border-radius: 12px;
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
  margin-top: 24px;
  padding: 24px;
  border: 1px solid var(--blog-glass-border);
  border-radius: var(--blog-radius);
  background: var(--blog-glass-bg);
  backdrop-filter: blur(18px);
  box-shadow: var(--blog-shadow-sm);
}

.article-neighbors {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 12px;
}

.article-neighbors h3,
.related-section h3,
.comment-section h3 {
  margin-top: 0;
  font-size: 18px;
  font-weight: 700;
  color: var(--blog-text);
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
  color: var(--blog-primary);
  font-size: 13px;
  transition: transform 0.3s var(--blog-ease);
}

.article-neighbors a:hover,
.related-section a:hover {
  transform: translateX(4px);
}

.comment-count {
  margin-left: 6px;
  padding: 2px 8px;
  border-radius: 999px;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-size: 12px;
}

.comment-login {
  font-size: 13px;
  color: var(--blog-text-secondary);
}

.comment-login a {
  color: var(--blog-primary);
  font-weight: 700;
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

/* 粘性侧栏 */
.detail-side {
  position: sticky;
  top: 86px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.side-card {
  padding: 20px;
  border-radius: var(--blog-radius);
}

.side-eyebrow {
  display: block;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--blog-primary);
}

.side-card h3 {
  margin: 6px 0 12px;
  font-size: 16px;
  font-weight: 800;
  color: var(--blog-text);
}

.toc-link {
  display: block;
  padding: 6px 0;
  font-size: 12px;
  line-height: 1.5;
  color: var(--blog-text-secondary);
  transition: color 0.25s var(--blog-ease), transform 0.25s var(--blog-ease);
}

.toc-link:hover {
  color: var(--blog-primary);
  transform: translateX(3px);
}

.toc-link.level-3 {
  padding-left: 14px;
}

.author-card {
  text-align: center;
  overflow: hidden;
}

.author-halo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 66px;
  height: 66px;
  border-radius: 50%;
  background: conic-gradient(from 0deg, #5b5bd6, #8b5cf6, #ec4899, #0ea5b7, #5b5bd6);
  animation: halo-spin 9s linear infinite;
  margin-bottom: 10px;
}

.author-glyph {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 58px;
  height: 58px;
  border-radius: 50%;
  background: var(--blog-gradient);
  color: #fff;
  font-size: 26px;
}

.author-card strong {
  display: block;
  font-size: 16px;
  color: var(--blog-text);
}

.author-card p {
  margin: 8px 0 14px;
  font-size: 11px;
  line-height: 1.7;
  color: var(--blog-text-muted);
}

.author-btn {
  width: 100%;
  padding: 9px 14px;
  border: 1px solid var(--blog-border-strong);
  border-radius: 999px;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-family: inherit;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  transition: transform 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease);
}

.author-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--blog-shadow-glow);
}

.meta-row {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px solid var(--blog-border);
  font-size: 12px;
}

.meta-row span {
  color: var(--blog-text-muted);
}

.meta-row strong {
  color: var(--blog-text);
}

.meta-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 12px;
}

.meta-tags span {
  padding: 3px 9px;
  border-radius: 999px;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-size: 11px;
}

@keyframes aurora-float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(24px, 18px) scale(1.1); }
}

@keyframes halo-spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@media (max-width: 980px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .detail-side {
    display: none;
  }

  .article-toc {
    display: block;
    padding: 16px 20px;
    margin-bottom: 16px;
    border: 1px solid var(--blog-glass-border);
    border-radius: var(--blog-radius);
    background: var(--blog-glass-bg);
    box-shadow: var(--blog-shadow-sm);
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
  }

  .toc-item.level-3 {
    padding-left: 16px;
  }
}

.poster-img {
  display: block;
  width: 100%;
  border-radius: 12px;
}

@media (max-width: 768px) {
  .article-hero { padding: 32px 20px; }
  .article-content-wrap { padding: 22px 18px; }
}
</style>

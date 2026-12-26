<template>
  <div class="page-shell home-page">
    <header class="hero glass-card">
      <div class="hero-top">
        <div class="hero-logo" :class="{ 'hero-logo--image': isLogoImage }">
          <img v-if="isLogoImage" :src="appStore.siteConfig.logo" alt="站点 Logo" />
          <span v-else>✦</span>
        </div>
        <div class="hero-meta">
          <p class="hero-greeting">欢迎来到掌上空间</p>
          <h1 class="hero-name">{{ appStore.siteConfig.name || '我的博客' }}</h1>
        </div>
        <button type="button" class="hero-search" title="搜索" @click="router.push('/articles?focus=1')">⌕</button>
      </div>
      <p class="hero-slogan">{{ appStore.siteConfig.slogan || appStore.siteConfig.signature || '记录技术、生活与灵感，随手可读。' }}</p>
      <div v-if="announcement" class="announcement">
        <span class="announcement-tag">公告</span>
        <span class="announcement-text">{{ announcement }}</span>
      </div>
    </header>

    <div class="quick-grid">
      <button v-for="entry in quickEntries" :key="entry.path" type="button" class="quick-item glass-card" @click="router.push(entry.path)">
        <span class="quick-icon" :style="{ background: entry.bg }">{{ entry.icon }}</span>
        <span class="quick-label">{{ entry.label }}</span>
      </button>
    </div>

    <div class="section-head">
      <span class="section-title">🔥 全网热搜</span>
      <span class="section-more" @click="router.push('/discover/hot-search')">更多 ›</span>
    </div>
    <HotTrending :limit="10" />

    <div class="section-head">
      <span class="section-title">✦ 精选文章</span>
      <span class="section-more" @click="router.push('/articles?sort=recommend')">更多 ›</span>
    </div>
    <ArticleCard v-for="item in featured" :key="item.id" :item="item" :liked="!!likedMap[item.id]" @toggle="toggleLike" />

    <div class="section-head">
      <span class="section-title">▤ 最新发布</span>
      <span class="section-more" @click="router.push('/articles')">全部文章 ›</span>
    </div>
    <ArticleCard v-for="item in latest" :key="item.id" :item="item" :liked="!!likedMap[item.id]" @toggle="toggleLike" />
    <div v-if="!featured.length && !latest.length" class="glass-card ma-empty">
      <span class="ma-empty-icon">✎</span>
      还没有发布的文章
    </div>
  </div>
</template>

<script setup>
/**
 * @file 小程序首页
 * @desc 站点 Hero、公告、快捷宫格、热搜榜与精选/最新文章
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import HotTrending from '@/components/HotTrending.vue'
import ArticleCard from '@/components/ArticleCard.vue'
import { getAnnouncements, getArticleList, getLiked, likeArticle, unlikeArticle } from '@/api'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'

const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()
const featured = ref([])
const latest = ref([])
const announcements = ref([])
const likedMap = reactive({})

const isLogoImage = computed(() => /^(https?:|\/)/.test(String(appStore.siteConfig.logo || '')))
const announcement = computed(() => announcements.value[0]?.title || announcements.value[0]?.content || '')

const quickEntries = [
  { path: '/articles', label: '全部文章', icon: '▤', bg: 'linear-gradient(135deg,#7c6bff,#b46bff)' },
  { path: '/discover/hot-search', label: '全网热搜', icon: '🔥', bg: 'linear-gradient(135deg,#ff6ec7,#ff8b6b)' },
  { path: '/discover/calendar', label: '天机历', icon: '☷', bg: 'linear-gradient(135deg,#f1b95a,#d78a3c)' },
  { path: '/discover/games', label: '游戏厅', icon: '🎮', bg: 'linear-gradient(135deg,#48e5ff,#5b8cff)' },
  { path: '/discover/guestbook', label: '留言墙', icon: '✉', bg: 'linear-gradient(135deg,#4be3a0,#3bb8d4)' },
  { path: '/discover/links', label: '友情链接', icon: '🔗', bg: 'linear-gradient(135deg,#a855f7,#7c6bff)' },
  { path: '/discover/about', label: '关于我', icon: '☺', bg: 'linear-gradient(135deg,#ff7eb3,#ff9a68)' },
  { path: '/mine', label: '个人中心', icon: '✧', bg: 'linear-gradient(135deg,#6d83ff,#48e5ff)' }
]

/**
 * 加载公告与文章列表
 * @returns {void}
 */
function fetchAll() {
  getAnnouncements().then((res) => {
    if (res?.code == 1) announcements.value = res.data || []
  }).catch(() => {})

  getArticleList({ page: 1, pageSize: 4, sort: 'recommend' }).then((res) => {
    if (res?.code == 1) featured.value = res.data?.list || []
  }).catch(() => {})

  getArticleList({ page: 1, pageSize: 6, sort: 'latest' }).then((res) => {
    if (res?.code == 1) {
      latest.value = res.data?.list || []
      syncLikedState()
    }
  }).catch(() => {})
}

/**
 * 同步当前登录用户点赞状态
 * @returns {void}
 */
function syncLikedState() {
  if (!userStore.isLogin) return
  const all = [...featured.value, ...latest.value]
  all.forEach((item) => {
    getLiked(item.id).then((res) => {
      if (res?.code == 1) likedMap[item.id] = !!res.data
    }).catch(() => {})
  })
}

/**
 * 点赞或取消点赞
 * @param {Object} item 文章对象
 * @returns {void}
 */
function toggleLike(item) {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录后再点赞')
    router.push({ path: '/auth/login', query: { redirect: '/' } })
    return
  }
  const nextLiked = !likedMap[item.id]
  const call = nextLiked ? likeArticle(item.id) : unlikeArticle(item.id)
  call.then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    likedMap[item.id] = nextLiked
    item.likeCount = res.data
    ElMessage.success(nextLiked ? '已点赞 ♥' : '已取消点赞')
  }).catch(() => {})
}

onMounted(fetchAll)
</script>

<style scoped lang="scss">
.home-page {
  padding-top: calc(env(safe-area-inset-top) + 12px);
}

.hero {
  position: relative;
  padding: 18px 16px;
  overflow: hidden;
}

.hero::after {
  content: '';
  position: absolute;
  top: -50px;
  right: -40px;
  width: 150px;
  height: 150px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(124, 107, 255, 0.45), transparent 70%);
  pointer-events: none;
}

.hero-top {
  display: flex;
  align-items: center;
  gap: 12px;
}

.hero-logo {
  width: 48px;
  height: 48px;
  flex: none;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  background: var(--ma-gradient);
  box-shadow: 0 6px 20px rgba(124, 107, 255, 0.45);
  overflow: hidden;
}

.hero-logo--image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-meta {
  flex: 1;
  min-width: 0;
}

.hero-greeting {
  font-size: 11px;
  color: var(--ma-text-muted);
}

.hero-name {
  font-size: 20px;
  font-weight: 900;
  background: var(--ma-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.hero-search {
  width: 36px;
  height: 36px;
  flex: none;
  border-radius: 12px;
  border: 1px solid var(--ma-border);
  background: rgba(14, 19, 42, 0.7);
  color: var(--ma-text);
  font-size: 20px;
  cursor: pointer;
}

.hero-slogan {
  margin-top: 12px;
  font-size: 12px;
  color: var(--ma-text-sub);
}

.announcement {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  padding: 7px 10px;
  border-radius: 10px;
  background: rgba(247, 200, 107, 0.1);
  border: 1px solid rgba(247, 200, 107, 0.22);
}

.announcement-tag {
  flex: none;
  padding: 1px 6px;
  border-radius: 6px;
  font-size: 10px;
  font-weight: 700;
  color: #1a1206;
  background: var(--ma-gold-gradient);
}

.announcement-text {
  flex: 1;
  font-size: 11px;
  color: var(--ma-gold);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 9px;
  margin-top: 14px;
}

.quick-item {
  padding: 11px 4px 9px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.quick-icon {
  width: 38px;
  height: 38px;
  border-radius: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #fff;
  box-shadow: 0 5px 14px rgba(0, 0, 0, 0.25);
}

.quick-label {
  font-size: 10px;
  color: var(--ma-text-sub);
  white-space: nowrap;
}
</style>

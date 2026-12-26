/**
 * @file 路由表
 * @desc 移动端四个主 Tab 与子页面，全部路由懒加载以实现分包
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const routes = [
  { path: '/', name: 'Home', component: () => import('@/views/home/index.vue'), meta: { title: '首页', public: true, tab: true } },
  { path: '/articles', name: 'Articles', component: () => import('@/views/articles/index.vue'), meta: { title: '文章', public: true, tab: true } },
  { path: '/article/:id', name: 'ArticleDetail', component: () => import('@/views/articles/detail.vue'), meta: { title: '文章详情', public: true } },
  { path: '/discover', name: 'Discover', component: () => import('@/views/discover/index.vue'), meta: { title: '发现', public: true, tab: true } },
  { path: '/discover/hot-search', name: 'HotSearch', component: () => import('@/views/discover/hotSearch.vue'), meta: { title: '全网热搜', public: true } },
  { path: '/discover/calendar', name: 'Calendar', component: () => import('@/views/discover/calendar/index.vue'), meta: { title: '天机历', public: true } },
  { path: '/discover/games', name: 'Games', component: () => import('@/views/discover/games/index.vue'), meta: { title: '轻趣游戏厅', public: true } },
  { path: '/discover/guestbook', name: 'Guestbook', component: () => import('@/views/discover/guestbook.vue'), meta: { title: '时光留言墙', public: true } },
  { path: '/discover/links', name: 'Links', component: () => import('@/views/discover/links.vue'), meta: { title: '友情链接', public: true } },
  { path: '/discover/about', name: 'About', component: () => import('@/views/discover/about.vue'), meta: { title: '关于我', public: true } },
  { path: '/discover/content/:type', name: 'ContentPage', component: () => import('@/views/discover/content.vue'), meta: { title: '精彩合集', public: true } },
  { path: '/mine', name: 'Mine', component: () => import('@/views/mine/index.vue'), meta: { title: '我的', public: true, tab: true } },
  { path: '/auth/login', name: 'Login', component: () => import('@/views/auth/login.vue'), meta: { title: '登录', public: true } },
  { path: '/auth/register', name: 'Register', component: () => import('@/views/auth/register.vue'), meta: { title: '注册', public: true } },
  { path: '/auth/forgot', name: 'Forgot', component: () => import('@/views/auth/forgot.vue'), meta: { title: '找回密码', public: true } },
  { path: '/mine/profile', name: 'Profile', component: () => import('@/views/mine/profile.vue'), meta: { title: '个人资料', requiresAuth: true } },
  { path: '/mine/password', name: 'Password', component: () => import('@/views/mine/password.vue'), meta: { title: '修改密码', requiresAuth: true } },
  { path: '/mine/favorites', name: 'Favorites', component: () => import('@/views/mine/favorites.vue'), meta: { title: '我的收藏', requiresAuth: true } },
  { path: '/mine/comments', name: 'MyComments', component: () => import('@/views/mine/comments.vue'), meta: { title: '我的评论', requiresAuth: true } },
  { path: '/mine/sessions', name: 'Sessions', component: () => import('@/views/mine/sessions.vue'), meta: { title: '登录会话', requiresAuth: true } },
  { path: '/mine/identity', name: 'Identity', component: () => import('@/views/mine/identity.vue'), meta: { title: '实名认证', requiresAuth: true } },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory('/miniapp/'),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || '掌上空间'} · 博客`
  if (to.meta.requiresAuth && !useUserStore().isLogin) {
    ElMessage.warning('请先登录')
    next({ path: '/auth/login', query: { redirect: to.fullPath } })
    return
  }
  next()
})

export default router

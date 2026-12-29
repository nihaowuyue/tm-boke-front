<template>
  <AdminLayout v-if="isAdminRoute" />
  <div v-else class="app-layout">
    <!-- 全局极光背景，随主题切换 -->
    <div class="app-aurora aurora-a" />
    <div class="app-aurora aurora-b" />
    <!-- 全局轻量粒子背景 -->
    <canvas ref="particlesRef" class="app-particles" />

    <!-- 阅读进度条 -->
    <div class="read-progress" :class="`read-progress--${progress}`" />

    <header class="app-header">
      <router-link class="brand" to="/">
        <span class="brand-mark">✦</span>
        <span class="brand-text">个人博客</span>
      </router-link>

      <nav class="nav-desktop">
        <template v-for="item in navItems" :key="item.path">
          <a v-if="item.path.startsWith('http')" :href="item.path" target="_blank" rel="noopener">{{ item.title }}</a>
          <router-link v-else :to="item.path">{{ item.title }}</router-link>
        </template>
        <router-link v-if="showAdminEntry" to="/admin/dashboard">后台</router-link>
      </nav>

      <HeaderClockWeather class="header-clock-weather" />

      <div class="header-actions">
        <el-button text class="icon-action galaxy-action" title="文章星系" @click="router.push('/galaxy')">✧</el-button>
        <el-button text class="icon-action game-action" title="轻趣游戏厅" @click="router.push('/games')">🎮</el-button>
        <el-button text class="icon-action calendar-action" title="天机历 · 黄历命理" @click="router.push('/calendar')">☷</el-button>
        <el-button text class="icon-action" title="快捷搜索 (Ctrl+K)" @click="paletteRef?.open()">⌕</el-button>
        <el-button text class="icon-action theme-toggle" :title="appStore.darkMode ? '切换亮色' : '切换暗色'" @click="appStore.toggleDarkMode()">
          <span class="theme-symbol">{{ appStore.darkMode ? '☀' : '☾' }}</span>
        </el-button>
        <el-button text class="icon-action menu-action" title="菜单" @click="drawerVisible = true">☰</el-button>
        <UserAvatarMenu v-if="userStore.isLogin" />
        <el-button v-else class="login-btn" round @click="router.push('/login')">登录</el-button>
      </div>
    </header>

    <!-- 生效公告轮播 -->
    <AnnouncementBar v-if="!maintenanceActive" />

    <!-- 移动端抽屉导航 -->
    <el-drawer v-model="drawerVisible" title="导航" direction="rtl" size="260px">
      <div class="drawer-links">
        <template v-for="item in navItems" :key="item.path">
          <a v-if="item.path.startsWith('http')" :href="item.path" target="_blank" rel="noopener" @click="drawerVisible = false">{{ item.title }}</a>
          <router-link v-else :to="item.path" @click="drawerVisible = false">{{ item.title }}</router-link>
        </template>
        <router-link v-if="showAdminEntry" to="/admin/dashboard" @click="drawerVisible = false">后台</router-link>
        <router-link to="/calendar" @click="drawerVisible = false">☷ 天机历</router-link>
        <router-link to="/games" @click="drawerVisible = false">🎮 小游戏</router-link>
        <router-link to="/galaxy" @click="drawerVisible = false">✧ 文章星系</router-link>
      </div>
    </el-drawer>

    <main class="app-main">
      <div v-if="maintenanceActive" class="maintenance-card glass-card">
        <span class="maintenance-icon">✦</span>
        <h2>站点维护中</h2>
        <p>系统正在升级维护，请稍后再来。</p>
        <el-button round @click="refreshConfig">刷新状态</el-button>
      </div>
      <router-view v-else />
    </main>

    <footer class="app-footer">
      <span class="footer-brand">✦ {{ appStore.siteConfig.name }}</span>
      <span class="footer-divider" />
      <span>© 2026 个人博客</span>
      <span>{{ appStore.siteConfig.icp }}</span>
      <a :href="appStore.siteConfig.rss || '/api/web/rss'" target="_blank" rel="noopener">RSS</a>
      <router-link to="/about">关于</router-link>
    </footer>

    <!-- 回到顶部，移动端悬浮展示 -->
    <el-button class="back-top" circle @click="backToTop">↑</el-button>

    <!-- 全局命令面板与 PWA 安装提示 -->
    <CommandPalette ref="paletteRef" />
    <PwaInstallPrompt />
  </div>
</template>

<script setup>
/**
 * @file 全局布局
 * @desc 导航、公告栏、头部时间天气与星系/天机历/游戏厅入口、命令面板、维护模式、明暗主题切换、真实阅读进度、页脚、回到顶部
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.5.0
 */
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'
import { getSiteConfigs } from '@/api/portalApi'
import { startParticles } from '@/utils/particles'
import { startScrollReveal } from '@/utils/scrollReveal'
import { startClickParticles } from '@/utils/clickParticles'
import { startPerfGovernor, detectTier } from '@/utils/perfGovernor'
import { installRoutePrefetch } from '@/utils/routePrefetch'
import AdminLayout from '@/components/AdminLayout.vue'
import UserAvatarMenu from '@/components/UserAvatarMenu.vue'
import HeaderClockWeather from '@/components/HeaderClockWeather.vue'
import CommandPalette from '@/components/CommandPalette.vue'
import AnnouncementBar from '@/components/AnnouncementBar.vue'
import PwaInstallPrompt from '@/components/PwaInstallPrompt.vue'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const drawerVisible = ref(false)
const paletteRef = ref(null)
const progress = ref(0)
const particlesRef = ref(null)
let particlesAnim = null
let scrollReveal = null
let clickParticles = null
let perfGovernor = null
let stopPrefetch = null

const isAdminRoute = computed(() => route.path.startsWith('/admin'))

/** 默认导航项，后台未配置或配置损坏时使用 */
const DEFAULT_NAV = [
  { title: '首页', path: '/', visible: true },
  { title: '文章', path: '/articles', visible: true },
  { title: '分类', path: '/categories', visible: true },
  { title: '归档', path: '/archive', visible: true },
  { title: '搜索', path: '/search', visible: true },
  { title: '关于', path: '/about', visible: true }
]

/** 解析后台下发的导航配置，兼容旧版「标题=路径」文本格式 */
function parseNavItems(raw) {
  if (!raw) return DEFAULT_NAV
  try {
    const list = JSON.parse(raw)
    if (Array.isArray(list) && list.length) {
      return list.filter((item) => item?.title && item?.path && item.visible !== false)
    }
  } catch (e) {
    const lines = String(raw).split(/\r?\n/)
    const list = lines.map((line) => {
      const idx = line.indexOf('=')
      return idx > 0 ? { title: line.slice(0, idx).trim(), path: line.slice(idx + 1).trim(), visible: true } : null
    }).filter((item) => item && item.title && item.path)
    if (list.length) return list
  }
  return DEFAULT_NAV
}

/** 后台入口只对后端核实过的管理员开放，普通用户连导航配置里的 /admin 项也一并过滤 */
const showAdminEntry = computed(() => userStore.verifiedAdmin)

/** 维护模式开启时，普通访客看到维护提示，核实过的管理员不受影响 */
const maintenanceActive = computed(() => appStore.isMaintenanceOn() && !userStore.verifiedAdmin)

/** 拉取站点公开配置，决定功能开关与维护模式状态 */
function loadSiteConfig() {
  return getSiteConfigs().then((res) => {
    if (res?.code == 1) appStore.setSiteConfig(res.data || {})
  }).catch(() => {})
}

/** 维护页手动刷新配置 */
function refreshConfig() {
  loadSiteConfig()
}

const navItems = computed(() => {
  const items = parseNavItems(appStore.siteConfig.navigation)
  return showAdminEntry.value ? items : items.filter((item) => !String(item.path).startsWith('/admin'))
})

/** 启动前台粒子背景、滚动渐显与点击特效，按设备档位自适应 */
function startEffects() {
  const tier = perfGovernor?.metrics.tier ?? detectTier()
  particlesAnim = startParticles(particlesRef.value, tier)
  scrollReveal = tier === 0 ? { stop() {} } : startScrollReveal(document.querySelector('.app-main'))
  clickParticles = tier === 0 ? { stop() {} } : startClickParticles()
}

/** 停止前台动效并释放监听 */
function stopEffects() {
  particlesAnim?.stop()
  scrollReveal?.stop()
  clickParticles?.stop()
  particlesAnim = null
  scrollReveal = null
  clickParticles = null
}

/** 按真实滚动位置更新阅读进度，量化为 5% 档位以避免动态行内样式 */
function updateProgress() {
  const maxScroll = document.documentElement.scrollHeight - window.innerHeight
  const ratio = maxScroll > 0 ? Math.min(Math.max(window.scrollY / maxScroll, 0), 1) : 0
  progress.value = Math.round(ratio * 20) * 5
}

onMounted(() => {
  perfGovernor = startPerfGovernor((tier) => {
    particlesAnim?.setTier(tier)
  })
  stopPrefetch = installRoutePrefetch(router)
  if (!isAdminRoute.value) startEffects()
  // 已登录用户静默向后端核实角色，避免本地缓存角色被篡改后出现管理入口
  if (userStore.isLogin && !userStore.verifiedAdmin) userStore.verifyProfile()
  loadSiteConfig()
  window.addEventListener('scroll', updateProgress, { passive: true })
  window.addEventListener('resize', updateProgress)
  updateProgress()
})

onUnmounted(() => {
  stopEffects()
  perfGovernor?.stop()
  stopPrefetch?.()
  window.removeEventListener('scroll', updateProgress)
  window.removeEventListener('resize', updateProgress)
})

watch(isAdminRoute, (admin) => {
  if (admin) {
    stopEffects()
  } else {
    nextTick(startEffects)
  }
})

watch(() => route.fullPath, () => {
  nextTick(updateProgress)
})

watch(() => appStore.darkMode, (dark) => {
  document.documentElement.classList.toggle('dark', dark)
}, { immediate: true })

// 首次访问无持久化记录时，跟随系统偏好初始化主题
if (!localStorage.getItem('app')) {
  appStore.darkMode = window.matchMedia('(prefers-color-scheme: dark)').matches
}

function backToTop() {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}
</script>

<style lang="scss" scoped>
.app-layout {
  position: relative;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  isolation: isolate;
}

/* 全局背景光斑，固定在视口，随主题变色 */
.app-aurora {
  position: fixed;
  z-index: -1;
  border-radius: 50%;
  filter: blur(90px);
  pointer-events: none;
  animation: aurora-float 18s ease-in-out infinite;
}

.aurora-a {
  top: -160px;
  left: -120px;
  width: 480px;
  height: 480px;
  background: var(--blog-aurora-1);
}

.aurora-b {
  top: 320px;
  right: -180px;
  width: 520px;
  height: 520px;
  background: var(--blog-aurora-3);
  animation-delay: -7s;
}

/* 全局粒子画布，固定在视口底层，不拦截交互 */
.app-particles {
  position: fixed;
  inset: 0;
  z-index: -1;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.read-progress {
  --progress: 0;
  position: fixed;
  top: 0;
  left: 0;
  height: 3px;
  width: var(--progress);
  background: var(--blog-gradient);
  box-shadow: 0 0 14px 2px var(--blog-primary);
  z-index: 2000;
  transition: width 0.12s linear;

  /* 真实滚动进度按 5% 一档映射，共 21 档 */
  @for $step from 0 through 20 {
    &--#{$step * 5} { --progress: #{$step * 5}%; }
  }
}

/* 玻璃态导航 */
.app-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  gap: 28px;
  padding: 0 24px;
  height: 66px;
  background: var(--blog-header);
  border-bottom: 1px solid var(--blog-border);
  backdrop-filter: blur(20px) saturate(160%);
  -webkit-backdrop-filter: blur(20px) saturate(140%);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
}

.brand-mark {
  font-size: 20px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  filter: drop-shadow(0 0 8px var(--blog-primary));
}

.brand-text {
  font-size: 19px;
  font-weight: 800;
  letter-spacing: 0.5px;
}

.nav-desktop,
.header-actions {
  display: flex;
  align-items: center;
  gap: 6px;
}

.nav-desktop {
  flex: 1;
  height: 100%;
}

.nav-desktop a {
  position: relative;
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 14px;
  font-size: 14px;
  color: var(--blog-text-secondary);
  transition: color 0.3s var(--blog-ease);
}

.nav-desktop a::after {
  content: '';
  position: absolute;
  left: 14px;
  right: 14px;
  bottom: 0;
  height: 2px;
  border-radius: 2px;
  background: var(--blog-gradient);
  transform: scaleX(0);
  transition: transform 0.35s var(--blog-ease);
}

.nav-desktop a:hover {
  color: var(--blog-text);
}

.nav-desktop a.router-link-active {
  color: var(--blog-primary);
  font-weight: 600;
}

.nav-desktop a.router-link-active::after {
  transform: scaleX(1);
}

/* 图标按钮与主题切换 */
.icon-action {
  width: 36px;
  height: 36px;
  font-size: 18px;
  color: var(--blog-text-secondary);
}

.calendar-action {
  font-size: 20px;
  background: linear-gradient(120deg, #c99a4b, #ffe6ae 50%, #d8ab60);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.game-action {
  font-size: 17px;
}

.galaxy-action {
  font-size: 19px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.theme-toggle {
  border: 1px solid var(--blog-border);
  border-radius: 50%;
  background: var(--blog-glass-bg);
}

.theme-toggle:hover {
  border-color: var(--blog-border-strong);
}

.theme-symbol {
  display: inline-block;
  font-size: 17px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.login-btn {
  margin-left: 6px;
  padding: 20px;
  font-weight: 600;
  color: #fff;
  background: var(--blog-gradient);
  border: none;
  box-shadow: var(--blog-shadow-glow);
  transition: transform 0.3s var(--blog-ease);
}

.login-btn:hover {
  transform: translateY(-2px);
}

.app-main {
  flex: 1;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 16px;
}

.maintenance-card {
  max-width: 520px;
  margin: 80px auto;
  padding: 48px 32px;
  text-align: center;
}

.maintenance-icon {
  font-size: 48px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.maintenance-card h2 {
  margin: 16px 0 8px;
}

.maintenance-card p {
  margin: 0 0 24px;
  color: var(--blog-text-secondary);
}

.app-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 20px;
  padding: 28px 16px;
  border-top: 1px solid var(--blog-border);
  color: var(--blog-text-muted);
  font-size: 13px;
}

.footer-brand {
  font-weight: 700;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.footer-divider {
  width: 1px;
  height: 14px;
  background: var(--blog-border);
}

.app-footer a:hover {
  color: var(--blog-primary);
}

.drawer-links {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.drawer-links a {
  padding: 12px 14px;
  border-radius: 10px;
  color: var(--blog-text-secondary);
  transition: background 0.3s var(--blog-ease), color 0.3s var(--blog-ease);
}

.drawer-links a:hover {
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
}

.back-top {
  position: fixed;
  right: 20px;
  bottom: 20px;
  width: 44px;
  height: 44px;
  font-size: 18px;
  color: #fff;
  background: var(--blog-gradient);
  border: none;
  box-shadow: var(--blog-shadow-glow);
  transition: transform 0.3s var(--blog-ease);
}

.back-top:hover {
  transform: translateY(-4px);
}

/* 平板与移动端隐藏桌面导航，使用抽屉 */
@media (max-width: 768px) {
  .nav-desktop {
    display: none;
  }

  .app-header {
    padding: 0 12px;
    gap: 12px;
  }

  .menu-action {
    display: inline-flex;
  }

  .calendar-action,
  .game-action,
  .galaxy-action {
    display: none;
  }

  .back-top {
    display: none;
  }
}
</style>

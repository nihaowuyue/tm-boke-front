<template>
  <div class="admin-layout">
    <!-- 左侧分组菜单 -->
    <aside class="admin-sidebar" :class="{ 'is-open': drawerVisible }">
      <div class="sidebar-brand">
        <span class="brand-mark">✦</span>
        <span>博客管理后台</span>
      </div>
      <el-menu
        :key="route.path"
        :default-active="route.path"
        :default-openeds="openGroups"
        router
        class="admin-menu"
      >
        <el-sub-menu v-for="group in menuGroups" :key="group.title" :index="group.title">
          <template #title>{{ group.title }}</template>
          <el-menu-item v-for="item in group.items" :key="item.path" :index="item.path">
            {{ item.label }}
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </aside>
    <div v-if="drawerVisible" class="sidebar-mask" @click="drawerVisible = false" />

    <!-- 右侧顶栏与内容 -->
    <div class="admin-body">
      <header class="admin-header">
        <el-button text class="drawer-toggle" title="菜单" @click="drawerVisible = !drawerVisible">☰</el-button>
        <span class="admin-title">{{ currentTitle }}</span>
        <div class="admin-actions">
          <el-button text title="返回前台" @click="router.push('/')">返回前台</el-button>
          <el-button text class="theme-toggle" :title="appStore.darkMode ? '切换亮色' : '切换暗色'" @click="appStore.toggleDarkMode()">
            {{ appStore.darkMode ? '☀' : '☾' }}
          </el-button>
          <span class="admin-user">{{ userStore.userInfo?.username || '管理员' }}</span>
          <el-button text title="退出登录" @click="handleLogout">退出</el-button>
        </div>
      </header>
      <main class="admin-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 后台管理布局
 * @desc 左侧分组菜单 + 顶栏，承载已有 30 个后台页面，前台布局不受影响
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const drawerVisible = ref(false)

/** 后台菜单分组，覆盖全部 30 个后台页面 */
const menuGroups = [
  { title: '概览', items: [
    { path: '/admin/dashboard', label: '数据看板' },
    { path: '/admin/monitor', label: '服务器监控' },
    { path: '/admin/login-map', label: '登录地点分布' },
    { path: '/admin/overload-guard', label: '过载熔断保护' }
  ] },
  { title: '内容管理', items: [
    { path: '/admin/articles', label: '文章列表' },
    { path: '/admin/articles/edit', label: '新建/编辑文章' },
    { path: '/admin/draft-auto-save', label: '草稿自动保存' },
    { path: '/admin/version-history', label: '版本历史' },
    { path: '/admin/publish-control', label: '发布控制' },
    { path: '/admin/articles/trash', label: '回收站' },
    { path: '/admin/article-features', label: '置顶与推荐' },
    { path: '/admin/article-import-export', label: '文章导入导出' }
  ] },
  { title: '分类与页面', items: [
    { path: '/admin/categories', label: '分类管理' },
    { path: '/admin/tags', label: '标签管理' },
    { path: '/admin/pages', label: '独立页面管理' },
    { path: '/admin/nav-menu-config', label: '导航菜单配置' }
  ] },
  { title: '互动管理', items: [
    { path: '/admin/comments', label: '评论列表' },
    { path: '/admin/comment-audit', label: '评论审核' },
    { path: '/admin/comment-reply', label: '回复评论' },
    { path: '/admin/sensitive-words', label: '敏感词管理' }
  ] },
  { title: '用户与认证', items: [
    { path: '/admin/users', label: '用户列表' },
    { path: '/admin/unlock-requests', label: '账号解锁申请' },
    { path: '/admin/user-manage', label: '启停与重置密码' },
    { path: '/admin/identity-audits', label: '实名审核列表' },
    { path: '/admin/identity-image-viewer', label: '实名图片查看' },
    { path: '/admin/audit-record-viewer', label: '审核记录' }
  ] },
  { title: '系统设置', items: [
    { path: '/admin/site-config', label: '站点配置' },
    { path: '/admin/feature-switch-config', label: '功能开关' },
    { path: '/admin/mail-config', label: '邮件配置' },
    { path: '/admin/storage-config', label: '存储配置' },
    { path: '/admin/announcements', label: '公告管理' },
    { path: '/admin/links', label: '友链管理' },
    { path: '/admin/logs', label: '日志查看' },
    { path: '/admin/backup-health-check', label: '备份与健康检查' }
  ] }
]

/** 当前路由所属分组与概览，默认展开 */
const openGroups = computed(() => {
  const active = menuGroups.filter((g) => g.items.some((i) => i.path === route.path)).map((g) => g.title)
  return ['概览', ...active.filter((t) => t !== '概览')]
})

/** 顶栏标题，取菜单短名，找不到则回退路由标题 */
const currentTitle = computed(() => {
  for (const group of menuGroups) {
    const hit = group.items.find((item) => item.path === route.path)
    if (hit) return hit.label
  }
  return route.meta.title || '后台管理'
})

watch(() => route.path, () => {
  drawerVisible.value = false
})

/** 退出登录并返回前台 */
function handleLogout() {
  userStore.logout()
  router.push('/')
}
</script>

<style lang="scss" scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: var(--blog-bg);
}

.admin-sidebar {
  width: 220px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  background: var(--blog-surface);
  border-right: 1px solid var(--blog-border);
  position: sticky;
  top: 0;
  height: 100vh;
  overflow-y: auto;
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 66px;
  padding: 0 20px;
  font-size: 16px;
  font-weight: 800;
  border-bottom: 1px solid var(--blog-border);
  white-space: nowrap;
}

.brand-mark {
  font-size: 20px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.admin-menu {
  border-right: none;
  background: transparent;
}

.admin-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.admin-header {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 66px;
  padding: 0 24px;
  background: var(--blog-header);
  border-bottom: 1px solid var(--blog-border);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
}

.admin-title {
  font-size: 16px;
  font-weight: 700;
}

.admin-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 8px;
}

.admin-user {
  font-size: 13px;
  color: var(--blog-text-secondary);
  padding: 0 6px;
}

.theme-toggle {
  border: 1px solid var(--blog-border);
  border-radius: 50%;
  width: 36px;
  height: 36px;
  font-size: 17px;
}

.admin-main {
  flex: 1;
  width: 100%;
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px;
}

.drawer-toggle {
  display: none;
  font-size: 18px;
}

.sidebar-mask {
  display: none;
}

@media (max-width: 900px) {
  .drawer-toggle {
    display: inline-flex;
  }

  .admin-sidebar {
    position: fixed;
    left: 0;
    top: 0;
    z-index: 1100;
    transform: translateX(-100%);
    transition: transform 0.3s var(--blog-ease);
    box-shadow: var(--blog-shadow-lg);
  }

  .admin-sidebar.is-open {
    transform: translateX(0);
  }

  .sidebar-mask {
    display: block;
    position: fixed;
    inset: 0;
    z-index: 1050;
    background: rgba(0, 0, 0, 0.4);
  }

  .admin-main {
    padding: 16px;
  }
}
</style>
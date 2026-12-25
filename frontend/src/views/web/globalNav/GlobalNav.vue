<template>
  <div class="feature-page">
    <h1 class="page-title">全局导航</h1>
    <p class="page-desc">桌面导航与移动端抽屉共用站点路由，后台入口仅对管理员可见。</p>
    <div class="glass-card nav-box">
      <div class="nav-group">
        <span class="nav-label">桌面导航项</span>
        <div class="nav-links">
          <router-link v-for="item in navItems" :key="item.path" :to="item.path">{{ item.label }}</router-link>
        </div>
      </div>
      <div class="nav-group">
        <span class="nav-label">管理员入口</span>
        <div class="nav-links">
          <router-link v-if="userStore.verifiedAdmin" to="/admin/dashboard">后台管理</router-link>
          <span v-else class="nav-hint">当前账号非管理员，入口隐藏</span>
        </div>
      </div>
      <div class="nav-group">
        <span class="nav-label">移动端抽屉</span>
        <el-button @click="drawerVisible = true">打开抽屉导航</el-button>
      </div>
    </div>
    <el-drawer v-model="drawerVisible" title="导航" direction="rtl" size="260px">
      <div class="drawer-links">
        <router-link v-for="item in navItems" :key="item.path" :to="item.path" @click="drawerVisible = false">{{ item.label }}</router-link>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
/**
 * @file GlobalNav 全局导航
 * @desc 展示桌面导航、移动端抽屉与管理员入口权限控制
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { ref } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const drawerVisible = ref(false)

/** 导航项配置 */
const navItems = [
  { label: '首页', path: '/' },
  { label: '文章', path: '/articles' },
  { label: '归档', path: '/archive' },
  { label: '搜索', path: '/search' },
  { label: '关于', path: '/about' }
]
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.nav-box { padding: 24px; display: flex; flex-direction: column; gap: 24px; }
.nav-group { display: flex; flex-direction: column; gap: 10px; }
.nav-label { font-size: 13px; color: var(--blog-text-muted); }
.nav-links { display: flex; flex-wrap: wrap; gap: 12px; }
.nav-links a { color: var(--blog-primary); padding: 6px 12px; border-radius: 8px; background: var(--blog-primary-soft); }
.nav-hint { font-size: 13px; color: var(--blog-text-muted); }
.drawer-links { display: flex; flex-direction: column; gap: 8px; }
.drawer-links a { padding: 10px 12px; border-radius: 8px; color: var(--blog-text-secondary); }
</style>
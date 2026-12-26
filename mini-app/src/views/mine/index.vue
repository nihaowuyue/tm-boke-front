<template>
  <div class="page-shell mine-page">
    <header class="page-head">
      <div>
        <h1 class="page-title">我的</h1>
        <p class="page-subtitle">掌上个人空间</p>
      </div>
      <button v-if="userStore.isLogin" type="button" class="ma-btn-ghost" @click="onLogout">退出登录</button>
    </header>

    <div class="profile-hero glass-card">
      <div class="halo-ring" />
      <template v-if="userStore.isLogin">
        <div class="avatar" :class="{ 'avatar--image': isAvatarImage }">
          <img v-if="isAvatarImage" :src="userStore.userInfo?.avatar" alt="头像" />
          <span v-else>{{ firstChar }}</span>
        </div>
        <div class="profile-name">
          {{ userStore.userInfo?.nickname || userStore.userInfo?.username || '博主' }}
          <span v-if="userStore.verifiedAdmin" class="role-badge">ADMIN</span>
        </div>
        <p class="profile-sub">{{ userStore.userInfo?.email || '欢迎回到掌上空间' }}</p>
        <div class="profile-stats">
          <div><b>{{ favoriteCount }}</b><span>收藏</span></div>
          <div><b>{{ commentCount }}</b><span>评论</span></div>
          <div><b>{{ userStore.userInfo?.identityStatus === 1 ? '已实名' : '未实名' }}</b><span>认证</span></div>
        </div>
      </template>
      <template v-else>
        <div class="avatar avatar--guest"><span>✦</span></div>
        <div class="profile-name">还未登录</div>
        <p class="profile-sub">登录后解锁评论、点赞、收藏与个人设置</p>
        <div class="guest-actions">
          <button type="button" class="ma-btn-primary" @click="router.push('/auth/login')">立即登录</button>
          <button type="button" class="ma-btn-ghost" @click="router.push('/auth/register')">注册账号</button>
        </div>
      </template>
    </div>

    <div class="section-head"><span class="section-title">✦ 账号服务</span></div>
    <div class="menu-list glass-card">
      <button v-for="item in menus" :key="item.path" type="button" class="menu-row" @click="router.push(item.path)">
        <span class="menu-icon">{{ item.icon }}</span>
        <span class="menu-name">{{ item.name }}</span>
        <span class="menu-arrow">›</span>
      </button>
    </div>

    <div v-if="userStore.verifiedAdmin" class="section-head"><span class="section-title">⚡ 管理</span></div>
    <div v-if="userStore.verifiedAdmin" class="menu-list glass-card">
      <button type="button" class="menu-row" @click="goAdmin">
        <span class="menu-icon">⚡</span>
        <span class="menu-name">进入若依后台</span>
        <span class="menu-arrow">↗</span>
      </button>
    </div>

    <div class="section-head"><span class="section-title">✧ 关于</span></div>
    <div class="menu-list glass-card">
      <button type="button" class="menu-row" @click="router.push('/discover/about')">
        <span class="menu-icon">☺</span><span class="menu-name">关于本站</span><span class="menu-arrow">›</span>
      </button>
      <button type="button" class="menu-row" @click="router.push('/discover/guestbook')">
        <span class="menu-icon">✉</span><span class="menu-name">给我留言</span><span class="menu-arrow">›</span>
      </button>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 个人中心
 * @desc 光环头像卡、账号服务入口、管理员入口仅后端核实 ADMIN 后显示
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFavorites, getMyComments } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const favoriteCount = ref(0)
const commentCount = ref(0)

const isAvatarImage = computed(() => /^(https?:|\/)/.test(String(userStore.userInfo?.avatar || '')))
const firstChar = computed(() => (userStore.userInfo?.nickname || userStore.userInfo?.username || 'U').slice(0, 1).toUpperCase())

const menus = [
  { path: '/mine/profile', name: '个人资料', icon: '✎' },
  { path: '/mine/password', name: '修改密码', icon: '⚿' },
  { path: '/mine/favorites', name: '我的收藏', icon: '★' },
  { path: '/mine/comments', name: '我的评论', icon: '💬' },
  { path: '/mine/identity', name: '实名认证', icon: '🪪' },
  { path: '/mine/sessions', name: '登录会话', icon: '◷' }
]

/**
 * 加载个人数据摘要
 * @returns {void}
 */
function fetchSummary() {
  if (!userStore.isLogin) return
  getFavorites().then((res) => {
    if (res?.code == 1) favoriteCount.value = (res.data || []).length
  }).catch(() => {})
  getMyComments().then((res) => {
    if (res?.code == 1) commentCount.value = (res.data || []).length
  }).catch(() => {})
}

/**
 * 退出登录
 * @returns {void}
 */
function onLogout() {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' }).then(() => {
    return userStore.logout()
  }).then(() => {
    ElMessage.success('已退出登录')
    favoriteCount.value = 0
    commentCount.value = 0
  }).catch(() => {})
}

/**
 * 跳转若依管理后台
 * @returns {void}
 */
function goAdmin() {
  window.location.href = '/admin-console/'
}

onMounted(() => {
  if (userStore.isLogin) userStore.verifyProfile()
  fetchSummary()
})
</script>

<style scoped lang="scss">
.mine-page {
  padding-top: calc(env(safe-area-inset-top) + 12px);
}

.profile-hero {
  position: relative;
  padding: 28px 16px 20px;
  text-align: center;
  overflow: hidden;
}

.halo-ring {
  position: absolute;
  top: 14px;
  left: 50%;
  width: 104px;
  height: 104px;
  margin-left: -52px;
  border-radius: 50%;
  background: conic-gradient(#7c6bff, #ff6ec7, #48e5ff, #7c6bff);
  animation: ma-spin 8s linear infinite;
}

.avatar {
  position: relative;
  width: 88px;
  height: 88px;
  margin: 0 auto 12px;
  border-radius: 50%;
  border: 4px solid #0c1026;
  background: var(--ma-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 34px;
  font-weight: 900;
  color: #fff;
  overflow: hidden;
}

.avatar--image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar--guest {
  background: linear-gradient(135deg, #2a335c, #4b3a7a);
}

.profile-name {
  font-size: 19px;
  font-weight: 900;
}

.role-badge {
  margin-left: 6px;
  padding: 2px 7px;
  border-radius: 6px;
  font-size: 10px;
  vertical-align: middle;
  color: #1a1206;
  background: var(--ma-gold-gradient);
}

.profile-sub {
  margin-top: 4px;
  font-size: 11px;
  color: var(--ma-text-muted);
}

.profile-stats {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-top: 16px;

  div {
    display: flex;
    flex-direction: column;
  }

  b {
    font-size: 16px;
    background: var(--ma-gradient);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }

  span {
    font-size: 10px;
    color: var(--ma-text-muted);
  }
}

.guest-actions {
  display: flex;
  flex-direction: column;
  gap: 9px;
  margin-top: 16px;
}

.menu-list {
  padding: 2px 12px;
}

.menu-row {
  width: 100%;
  height: 48px;
  border: none;
  border-bottom: 1px solid var(--ma-border);
  background: transparent;
  color: var(--ma-text);
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.menu-row:last-child {
  border-bottom: none;
}

.menu-icon {
  font-size: 17px;
  width: 24px;
  text-align: center;
}

.menu-name {
  flex: 1;
  text-align: left;
  font-size: 13px;
}

.menu-arrow {
  font-size: 18px;
  color: var(--ma-text-muted);
}
</style>

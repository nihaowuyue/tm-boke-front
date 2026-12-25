<template>
  <div class="account-page">
    <div class="page-hero">
      <div class="hero-orb hero-orb-a" />
      <div class="hero-orb hero-orb-b" />
      <div class="hero-grid" />
      <div class="hero-left">
        <span class="hero-kicker">✦ ACCOUNT STUDIO · 个人空间</span>
        <h1 class="hero-title">你好，<span>{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '博客用户' }}</span></h1>
        <p class="hero-desc">在这里管理你的展示身份、头像与账号安全，让每一次互动都带着专属印记。</p>
        <div class="hero-chips">
          <span class="hero-chip">@{{ userStore.userInfo?.username || 'user' }}</span>
          <span class="hero-chip hero-chip--role" :class="{ 'hero-chip--admin': userStore.verifiedAdmin }">
            {{ userStore.verifiedAdmin ? '管理员' : '博客会员' }}
          </span>
          <span v-if="userStore.userInfo?.email" class="hero-chip">{{ userStore.userInfo.email }}</span>
        </div>
      </div>
      <div class="hero-sigil" aria-hidden="true">
        <span class="sigil-ring sigil-ring-outer" />
        <span class="sigil-ring sigil-ring-inner" />
        <span class="sigil-star">✦</span>
      </div>
    </div>

    <div class="account-grid">
      <section class="panel panel-main">
        <div class="panel-head">
          <span class="panel-index">01</span>
          <div>
            <h2>身份资料</h2>
            <p>修改昵称与头像，保存后同步更新站点内所有互动显示</p>
          </div>
        </div>
        <ProfileEditor @saved="onSaved" />
      </section>

      <aside class="panel panel-side">
        <div class="panel-head">
          <span class="panel-index">02</span>
          <div>
            <h2>安全与快捷入口</h2>
            <p>常用账号设置一键直达</p>
          </div>
        </div>

        <div class="shortcut-list">
          <router-link v-for="item in shortcuts" :key="item.path" :to="item.path" class="shortcut-item">
            <span class="shortcut-icon">{{ item.icon }}</span>
            <span class="shortcut-body">
              <strong>{{ item.title }}</strong>
              <small>{{ item.desc }}</small>
            </span>
            <span class="shortcut-arrow">→</span>
          </router-link>
        </div>

        <div class="security-note">
          <span class="note-title">◈ 安全小贴士</span>
          <p>建议定期更换密码，并在「会话管理」中清理不常用设备的登录状态。头像仅支持 jpg / png / gif / webp，单张不超过 5MB。</p>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Profile 个人资料
 * @desc 炫酷个人空间布局，组合 ProfileEditor 与账号安全快捷入口
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import ProfileEditor from '@/components/ProfileEditor.vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const shortcuts = [
  { path: '/user/password', icon: '⚿', title: '修改密码', desc: 'RSA 加密保护，定期更新更安全' },
  { path: '/user/sessions', icon: '◈', title: '会话管理', desc: '查看并下线其他设备登录' },
  { path: '/user/identity', icon: '❖', title: '实名认证', desc: '查看认证状态与提交资料' },
  { path: '/user/favorites', icon: '★', title: '我的收藏', desc: '回看收藏的好文章' },
  { path: '/user/comments', icon: '✉', title: '我的评论', desc: '管理你发表过的互动' }
]

function onSaved() {
  userStore.loadProfile()
}
</script>

<style lang="scss" scoped>
.account-page {
  max-width: 1080px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.page-hero {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 36px 40px;
  border-radius: var(--blog-radius-lg);
  overflow: hidden;
  background: linear-gradient(125deg, rgba(91, 91, 214, 0.16), rgba(236, 72, 153, 0.1) 52%, rgba(14, 165, 183, 0.14));
  border: 1px solid var(--blog-border-strong);
  box-shadow: var(--blog-shadow-md);
}

.hero-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(46px);
  pointer-events: none;
}

.hero-orb-a {
  top: -90px;
  left: -50px;
  width: 280px;
  height: 280px;
  background: var(--blog-aurora-1);
}

.hero-orb-b {
  right: 60px;
  bottom: -120px;
  width: 260px;
  height: 260px;
  background: var(--blog-aurora-2);
}

.hero-grid {
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: 0.55;
  background-image:
    linear-gradient(var(--blog-grid-line) 1px, transparent 1px),
    linear-gradient(90deg, var(--blog-grid-line) 1px, transparent 1px);
  background-size: 32px 32px;
}

.hero-left {
  position: relative;
  z-index: 1;
  max-width: 640px;
}

.hero-kicker {
  display: inline-block;
  margin-bottom: 12px;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 1.6px;
  color: var(--blog-primary);
}

.hero-title {
  margin: 0 0 10px;
  font-size: 32px;
  font-weight: 800;
  line-height: 1.3;
}

.hero-title span {
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hero-desc {
  margin: 0 0 18px;
  font-size: 14px;
  line-height: 1.7;
  color: var(--blog-text-secondary);
}

.hero-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.hero-chip {
  padding: 5px 12px;
  border-radius: 99px;
  font-size: 12px;
  color: var(--blog-text-secondary);
  background: var(--blog-glass-bg);
  border: 1px solid var(--blog-border);
}

.hero-chip--role {
  color: var(--blog-primary);
  background: var(--blog-primary-soft);
  border-color: var(--blog-border-strong);
  font-weight: 700;
}

.hero-chip--admin {
  color: #fff;
  border-color: transparent;
  background: linear-gradient(120deg, #f59e0b, #ec4899);
}

.hero-sigil {
  position: relative;
  flex: none;
  width: 128px;
  height: 128px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sigil-ring {
  position: absolute;
  border-radius: 50%;
  border: 1px dashed var(--blog-border-strong);
}

.sigil-ring-outer {
  inset: 0;
  animation: sigil-spin 24s linear infinite;
}

.sigil-ring-inner {
  inset: 18px;
  border-style: solid;
  border-color: var(--blog-border);
  animation: sigil-spin 16s linear infinite reverse;
}

.sigil-star {
  font-size: 38px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  filter: drop-shadow(0 0 14px var(--blog-primary));
}

.account-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.55fr) minmax(0, 1fr);
  gap: 22px;
  align-items: start;
}

.panel {
  padding: 26px;
  border-radius: var(--blog-radius-lg);
  background: var(--blog-glass-bg);
  border: 1px solid var(--blog-glass-border);
  box-shadow: var(--blog-shadow-md), var(--blog-inset-hl);
  backdrop-filter: blur(16px);
}

.panel-head {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding-bottom: 18px;
  margin-bottom: 20px;
  border-bottom: 1px solid var(--blog-border);
}

.panel-index {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: var(--blog-gradient);
  color: #fff;
  font-size: 12px;
  font-weight: 800;
}

.panel-head h2 {
  margin: 0 0 4px;
  font-size: 17px;
  font-weight: 800;
}

.panel-head p {
  margin: 0;
  font-size: 12px;
  color: var(--blog-text-muted);
}

.shortcut-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.shortcut-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 14px;
  background: var(--blog-surface-2);
  border: 1px solid var(--blog-border);
  color: var(--blog-text);
  transition: transform 0.25s var(--blog-ease), border-color 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease);
}

.shortcut-item:hover {
  transform: translateX(4px);
  border-color: var(--blog-border-strong);
  box-shadow: var(--blog-shadow-sm);
}

.shortcut-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: none;
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-size: 16px;
}

.shortcut-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.shortcut-body strong {
  font-size: 13px;
}

.shortcut-body small {
  font-size: 11px;
  color: var(--blog-text-muted);
}

.shortcut-arrow {
  color: var(--blog-text-muted);
  transition: transform 0.25s var(--blog-ease), color 0.25s var(--blog-ease);
}

.shortcut-item:hover .shortcut-arrow {
  color: var(--blog-primary);
  transform: translateX(2px);
}

.security-note {
  margin-top: 18px;
  padding: 16px;
  border-radius: 14px;
  background: linear-gradient(135deg, rgba(14, 165, 183, 0.1), rgba(91, 91, 214, 0.08));
  border: 1px solid var(--blog-border);
}

.note-title {
  font-size: 12px;
  font-weight: 700;
  color: var(--blog-primary);
}

.security-note p {
  margin: 6px 0 0;
  font-size: 11px;
  line-height: 1.7;
  color: var(--blog-text-secondary);
}

@keyframes sigil-spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 900px) {
  .account-grid {
    grid-template-columns: 1fr;
  }

  .page-hero {
    padding: 28px 24px;
  }

  .hero-sigil {
    display: none;
  }

  .hero-title {
    font-size: 26px;
  }
}
</style>

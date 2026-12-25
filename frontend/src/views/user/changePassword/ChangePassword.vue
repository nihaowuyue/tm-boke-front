<template>
  <div class="account-page">
    <div class="page-hero">
      <div class="hero-orb hero-orb-a" />
      <div class="hero-orb hero-orb-b" />
      <div class="hero-grid" />
      <div class="hero-left">
        <span class="hero-kicker">✦ SECURITY CENTER · 账号安全</span>
        <h1 class="hero-title">为你的账号<span>加一道锁</span></h1>
        <p class="hero-desc">定期更新密码是保护创作与互动记录最简单有效的方式。全程 RSA 加密传输，修改后其他设备需重新登录。</p>
        <div class="hero-chips">
          <span class="hero-chip">RSA 密文传输</span>
          <span class="hero-chip">新密码 ≥ 6 位</span>
          <span class="hero-chip">实时强度评估</span>
        </div>
      </div>
      <div class="hero-sigil" aria-hidden="true">
        <span class="sigil-ring sigil-ring-outer" />
        <span class="sigil-ring sigil-ring-inner" />
        <span class="sigil-star">⚿</span>
      </div>
    </div>

    <div class="account-grid">
      <section class="panel panel-main">
        <div class="panel-head">
          <span class="panel-index">01</span>
          <div>
            <h2>修改登录密码</h2>
            <p>按步骤填写原密码、新密码与确认密码</p>
          </div>
        </div>
        <PasswordEditor />
      </section>

      <aside class="panel panel-side">
        <div class="panel-head">
          <span class="panel-index">02</span>
          <div>
            <h2>安全建议</h2>
            <p>让账号更稳妥的几个小习惯</p>
          </div>
        </div>

        <ul class="advice-list">
          <li v-for="item in advices" :key="item.title">
            <span class="advice-icon">{{ item.icon }}</span>
            <span class="advice-body">
              <strong>{{ item.title }}</strong>
              <small>{{ item.desc }}</small>
            </span>
          </li>
        </ul>

        <div class="side-links">
          <router-link to="/user/sessions" class="side-link">◈ 管理登录会话 <span>→</span></router-link>
          <router-link to="/user/profile" class="side-link">✎ 编辑个人资料 <span>→</span></router-link>
          <router-link to="/forgot-password" class="side-link">↺ 忘记原密码？ <span>→</span></router-link>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
/**
 * @file ChangePassword 修改密码
 * @desc 账号安全中心式布局，组合 PasswordEditor 与安全建议侧栏
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import PasswordEditor from '@/components/PasswordEditor.vue'

const advices = [
  { icon: '✦', title: '避免重复使用', desc: '不要在多个站点使用同一组密码，降低撞库风险' },
  { icon: '◈', title: '混合字符组合', desc: '建议 10 位以上，混合大小写字母、数字与符号' },
  { icon: '⚿', title: '定期清理会话', desc: '改密后顺手检查并下线不常用设备的登录状态' },
  { icon: '✉', title: '妥善保管邮箱', desc: '邮箱用于找回密码与解锁通知，请保持可用' }
]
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
  background: linear-gradient(125deg, rgba(14, 165, 183, 0.16), rgba(91, 91, 214, 0.14) 52%, rgba(236, 72, 153, 0.1));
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
  background: var(--blog-aurora-3);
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
  color: var(--blog-primary);
  background: var(--blog-glass-bg);
  border: 1px solid var(--blog-border-strong);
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

.advice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.advice-list li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.advice-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: none;
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-size: 14px;
}

.advice-body {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.advice-body strong {
  font-size: 13px;
}

.advice-body small {
  font-size: 11px;
  line-height: 1.5;
  color: var(--blog-text-muted);
}

.side-links {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px solid var(--blog-border);
}

.side-link {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  border-radius: 12px;
  background: var(--blog-surface-2);
  border: 1px solid var(--blog-border);
  color: var(--blog-text-secondary);
  font-size: 12px;
  transition: all 0.25s var(--blog-ease);
}

.side-link:hover {
  color: var(--blog-primary);
  border-color: var(--blog-border-strong);
  transform: translateX(3px);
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

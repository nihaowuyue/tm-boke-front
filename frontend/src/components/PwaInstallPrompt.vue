<template>
  <div v-if="visible && deferredPrompt" class="pwa-prompt glass-card">
    <span class="pwa-icon">✦</span>
    <div class="pwa-text">
      <strong>安装到主屏幕</strong>
      <small>离线可打开，像 App 一样使用</small>
    </div>
    <el-button round @click="install">安装</el-button>
    <button class="pwa-close" title="暂不安装" @click="dismiss">✕</button>
  </div>
</template>

<script setup>
/**
 * @file PWA 安装提示
 * @desc 捕获浏览器 beforeinstallprompt 事件，引导用户把博客添加到桌面或主屏幕
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */
import { onMounted, onUnmounted, ref } from 'vue'

const visible = ref(false)
let deferredPrompt = null

/** 响应浏览器安装事件 */
function onBeforeInstall(event) {
  event.preventDefault()
  deferredPrompt = event
  visible.value = sessionStorage.getItem('pwaInstallDismissed') !== '1'
}

/** 触发系统安装弹窗 */
function install() {
  if (!deferredPrompt) return
  deferredPrompt.prompt()
  deferredPrompt.userChoice.finally(() => {
    deferredPrompt = null
    visible.value = false
  })
}

/** 本次会话内不再提示 */
function dismiss() {
  visible.value = false
  sessionStorage.setItem('pwaInstallDismissed', '1')
}

/** 安装完成隐藏提示 */
function onInstalled() {
  visible.value = false
  deferredPrompt = null
}

onMounted(() => {
  window.addEventListener('beforeinstallprompt', onBeforeInstall)
  window.addEventListener('appinstalled', onInstalled)
})

onUnmounted(() => {
  window.removeEventListener('beforeinstallprompt', onBeforeInstall)
  window.removeEventListener('appinstalled', onInstalled)
})
</script>

<style lang="scss" scoped>
.pwa-prompt {
  position: fixed;
  right: 20px;
  bottom: 76px;
  z-index: 1500;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border: 1px solid var(--blog-border-strong);
  border-radius: var(--blog-radius);
  box-shadow: var(--blog-shadow-md);
}

.pwa-icon {
  font-size: 20px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.pwa-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.pwa-text strong {
  font-size: 13px;
}

.pwa-text small {
  font-size: 11px;
  color: var(--blog-text-muted);
}

.pwa-close {
  border: none;
  background: transparent;
  color: var(--blog-text-muted);
  cursor: pointer;
}

@media (max-width: 768px) {
  .pwa-prompt {
    right: 12px;
    left: 12px;
    bottom: 16px;
  }
}
</style>

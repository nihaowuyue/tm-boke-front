<template>
  <nav class="tabbar">
    <div class="tabbar-glow" />
    <button v-for="item in tabs" :key="item.path" type="button" class="tab-item"
      :class="{ 'tab-item--active': isActive(item.path), 'tab-item--center': item.center }"
      @click="go(item.path)">
      <span class="tab-icon">{{ item.icon }}</span>
      <span class="tab-label">{{ item.label }}</span>
    </button>
  </nav>
</template>

<script setup>
/**
 * @file 底部导航栏
 * @desc 四个主 Tab，中间发现入口带霓虹凸起效果
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const tabs = [
  { path: '/', label: '首页', icon: '✦' },
  { path: '/articles', label: '文章', icon: '▤' },
  { path: '/discover', label: '发现', icon: '◈', center: true },
  { path: '/mine', label: '我的', icon: '☺' }
]

/**
 * 判断当前 Tab 是否激活
 * @param {string} path 路由路径
 * @returns {boolean} 是否激活
 */
function isActive(path) {
  if (path === '/') return route.path === '/'
  return route.path === path || route.path.startsWith(`${path}/`)
}

/**
 * 切换主 Tab
 * @param {string} path 目标路径
 * @returns {void}
 */
function go(path) {
  if (route.path !== path) router.push(path)
}
</script>

<style scoped lang="scss">
.tabbar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 50;
  height: calc(var(--ma-tabbar-h) + env(safe-area-inset-bottom));
  padding-bottom: env(safe-area-inset-bottom);
  display: flex;
  align-items: center;
  justify-content: space-around;
  background: rgba(11, 15, 34, 0.88);
  border-top: 1px solid var(--ma-border);
  backdrop-filter: blur(22px);
  -webkit-backdrop-filter: blur(22px);
}

.tabbar-glow {
  position: absolute;
  top: -1px;
  left: 15%;
  right: 15%;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(124, 107, 255, 0.85), rgba(255, 110, 199, 0.85), transparent);
}

.tab-item {
  position: relative;
  flex: 1;
  height: 100%;
  border: none;
  background: transparent;
  color: var(--ma-text-muted);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  cursor: pointer;
}

.tab-icon {
  font-size: 20px;
  line-height: 1;
  transition: transform 0.2s ease;
}

.tab-label {
  font-size: 10px;
  font-weight: 600;
}

.tab-item--active {
  color: var(--ma-text);

  .tab-icon {
    transform: translateY(-2px) scale(1.12);
    background: var(--ma-gradient);
    -webkit-background-clip: text;
    background-clip: text;
    color: transparent;
  }
}

.tab-item--center {
  .tab-icon {
    width: 44px;
    height: 44px;
    margin-top: -18px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: var(--ma-gradient);
    color: #fff;
    font-size: 22px;
    box-shadow: 0 6px 22px rgba(124, 107, 255, 0.55);
    border: 3px solid #0b0f22;
  }

  .tab-label {
    margin-top: 2px;
  }
}
</style>

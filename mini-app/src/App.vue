<template>
  <div class="ma-app">
    <div class="aurora-layer">
      <span class="aurora-orb aurora-orb--1" />
      <span class="aurora-orb aurora-orb--2" />
      <span class="aurora-orb aurora-orb--3" />
    </div>
    <router-view v-slot="{ Component }">
      <transition name="ma-fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
    <AppTabBar v-if="showTabBar" />
  </div>
</template>

<script setup>
/**
 * @file 应用根组件
 * @desc 极光背景、页面切换过渡与底部 TabBar
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import AppTabBar from '@/components/AppTabBar.vue'
import { getSiteConfigs } from '@/api'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'

const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()

const showTabBar = computed(() => Boolean(route.meta.tab))

onMounted(() => {
  getSiteConfigs().then((res) => {
    if (res?.code == 1) appStore.setSiteConfig(res.data || {})
  }).catch(() => {})
  if (userStore.isLogin) {
    userStore.verifyProfile()
  }
})
</script>

<style scoped lang="scss">
.ma-app {
  position: relative;
  min-height: 100vh;
}

.aurora-layer {
  position: fixed;
  inset: 0;
  z-index: -1;
  overflow: hidden;
  pointer-events: none;
}

.aurora-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.35;
  animation: ma-float 9s ease-in-out infinite;
}

.aurora-orb--1 {
  width: 260px;
  height: 260px;
  top: -80px;
  left: -90px;
  background: #7c6bff;
}

.aurora-orb--2 {
  width: 220px;
  height: 220px;
  top: 24%;
  right: -110px;
  background: #ff6ec7;
  animation-delay: -3s;
}

.aurora-orb--3 {
  width: 300px;
  height: 300px;
  bottom: 12%;
  left: -120px;
  background: #48e5ff;
  opacity: 0.2;
  animation-delay: -6s;
}

.ma-fade-enter-active,
.ma-fade-leave-active {
  transition: opacity 0.18s ease;
}

.ma-fade-enter-from,
.ma-fade-leave-to {
  opacity: 0;
}
</style>

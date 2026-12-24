<template>
  <div class="feature-page">
    <h1 class="page-title">维护模式</h1>
    <p class="page-desc">后台开启维护模式后，普通访客看到维护提示，管理员仍可正常访问后台。</p>
    <div v-if="maintenance && !userStore.isAdmin" class="glass-card maintenance-box">
      <div class="maintenance-icon">✦</div>
      <h2>站点维护中</h2>
      <p>{{ message || '系统正在升级维护，请稍后再来。' }}</p>
    </div>
    <div v-else class="glass-card status-box">
      <el-tag :type="maintenance ? 'warning' : 'success'" effect="plain" round>
        {{ maintenance ? '维护模式已开启' : '站点正常运行' }}
      </el-tag>
      <p>当前角色：{{ userStore.isAdmin ? '管理员（不受维护模式影响）' : '普通用户' }}</p>
      <p v-if="message">维护公告：{{ message }}</p>
    </div>
  </div>
</template>

<script setup>
/**
 * @file MaintenanceMode 维护模式
 * @desc 根据站点配置展示维护提示，管理员豁免
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { getSiteConfigs } from '@/api/portalApi'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const maintenance = ref(false)
const message = ref('')

onMounted(() => {
  getSiteConfigs().then((res) => {
    if (res?.code != 1) return
    const configs = res.data || {}
    maintenance.value = configs.maintenance === 'true' || configs.maintenance === '1'
    message.value = configs.maintenanceMessage || ''
  }).catch(() => {})
})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 820px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.maintenance-box, .status-box { padding: 40px; text-align: center; }
.maintenance-icon { font-size: 48px; color: var(--blog-primary); }
.maintenance-box h2 { margin: 12px 0; }
.maintenance-box p, .status-box p { color: var(--blog-text-secondary); }
</style>
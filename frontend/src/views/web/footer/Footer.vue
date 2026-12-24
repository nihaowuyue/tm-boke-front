<template>
  <div class="feature-page">
    <h1 class="page-title">页脚</h1>
    <p class="page-desc">展示站点版权、备案号、社交链接与隐私政策，内容来自站点配置。</p>
    <div class="glass-card footer-box">
      <div class="footer-brand">✦ {{ config.name || '个人博客' }}</div>
      <div class="footer-meta">© 2026 {{ config.name || '个人博客' }} · {{ config.icp || '未设置备案号' }}</div>
      <p v-if="config.description" class="footer-desc">{{ config.description }}</p>
      <div class="footer-links">
        <a :href="config.rss || '#'" target="_blank" rel="noopener">RSS</a>
        <router-link to="/about">关于</router-link>
        <router-link to="/links">友情链接</router-link>
        <span class="footer-policy">{{ config.privacy || '隐私政策：本站仅收集必要的账号信息' }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Footer 页脚
 * @desc 读取站点配置渲染版权、备案、社交链接与隐私政策
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive } from 'vue'
import { getSiteConfigs } from '@/api/portalApi'

const config = reactive({ name: '', icp: '', rss: '', description: '', privacy: '' })

onMounted(() => {
  getSiteConfigs().then((res) => {
    if (res?.code == 1) {
      Object.assign(config, res.data || {})
    }
  }).catch(() => {})
})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.footer-box { padding: 28px; text-align: center; display: flex; flex-direction: column; gap: 10px; }
.footer-brand { font-size: 20px; font-weight: 700; color: var(--blog-primary); }
.footer-meta, .footer-desc { font-size: 13px; color: var(--blog-text-secondary); margin: 0; }
.footer-links { display: flex; flex-wrap: wrap; justify-content: center; gap: 16px; font-size: 13px; }
.footer-links a { color: var(--blog-primary); }
.footer-policy { color: var(--blog-text-muted); }
</style>
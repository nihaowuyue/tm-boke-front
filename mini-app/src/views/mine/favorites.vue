<template>
  <div class="page-shell">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">我的收藏</h1>
      <span class="page-subtitle">{{ list.length }} 篇</span>
    </header>
    <ArticleCard v-for="item in list" :key="item.id" :item="item" />
    <div v-if="!list.length" class="glass-card ma-empty">
      <span class="ma-empty-icon">★</span>
      还没有收藏文章
    </div>
  </div>
</template>

<script setup>
/**
 * @file 我的收藏页
 * @desc 展示当前用户的收藏文章
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import ArticleCard from '@/components/ArticleCard.vue'
import { getFavorites } from '@/api'

const router = useRouter()
const list = ref([])

onMounted(() => {
  getFavorites().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
})
</script>

<style scoped lang="scss">
.back-btn {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}
</style>

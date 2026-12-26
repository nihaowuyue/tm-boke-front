<template>
  <div class="page-shell">
    <header class="page-head">
      <div>
        <h1 class="page-title">{{ title }}</h1>
        <p class="page-subtitle">共 {{ list.length }} 条内容</p>
      </div>
      <button type="button" class="back-btn" @click="router.back()">‹</button>
    </header>

    <div v-for="item in list" :key="item.id" class="content-card glass-card">
      <img v-if="item.imageUrl" class="content-image" :src="item.imageUrl" alt="" loading="lazy" />
      <div class="content-body">
        <h3 class="content-title">{{ item.title }}</h3>
        <p class="content-text">{{ item.content }}</p>
        <span v-if="item.createTime" class="content-date">{{ formatDate(item.createTime) }}</span>
      </div>
    </div>
    <div v-if="!list.length" class="glass-card ma-empty">
      <span class="ma-empty-icon">✧</span>
      暂无内容
    </div>
  </div>
</template>

<script setup>
/**
 * @file 展示型内容页
 * @desc 说说、相册、合集、项目共用页面，按路由 type 加载数据
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getContent } from '@/api'
import { formatDate } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const list = ref([])
const TITLES = { moment: '说说动态', gallery: '光影相册', collection: '专栏合集', project: '项目展示' }
const title = computed(() => TITLES[route.params.type] || '精彩内容')

onMounted(() => {
  getContent(route.params.type).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '内容加载失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {})
})
</script>

<style scoped lang="scss">
.back-btn {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}

.content-card {
  overflow: hidden;
  margin-bottom: 12px;
}

.content-image {
  width: 100%;
  max-height: 220px;
  object-fit: cover;
}

.content-body {
  padding: 12px;
}

.content-title {
  font-size: 15px;
  font-weight: 800;
}

.content-text {
  margin-top: 6px;
  font-size: 13px;
  color: var(--ma-text-sub);
  white-space: pre-wrap;
}

.content-date {
  display: block;
  margin-top: 8px;
  font-size: 10px;
  color: var(--ma-text-muted);
}
</style>

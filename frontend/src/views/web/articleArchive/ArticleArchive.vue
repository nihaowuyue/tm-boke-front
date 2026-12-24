<template>
  <div class="archive-page">
    <h2>文章归档</h2>
    <div class="year-nav">
      <a v-for="group in groups" :key="group.year" :href="`#year-${group.year}`">{{ group.year }}</a>
    </div>
    <section v-for="group in groups" :key="group.year" :id="`year-${group.year}`" class="year-block">
      <h3>{{ group.year }} 年</h3>
      <router-link v-for="item in group.items" :key="item.id" :to="`/article/${item.id}`" class="archive-item">
        <span>{{ (item.publishedAt || '').slice(5, 10) }}</span>
        <span>{{ item.title }}</span>
      </router-link>
    </section>
    <BaseEmptyState v-if="groups.length === 0" description="暂无归档文章" />
  </div>
</template>

<script setup>
/**
 * @file ArticleArchive 文章归档
 * @desc 按年月分组展示，年份快速跳转
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArchiveList } from '@/api/articleApi'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const list = ref([])
const groups = computed(() => {
  const map = {}
  list.value.forEach((item) => {
    const year = (item.publishedAt || '').slice(0, 4) || '未知'
    if (!map[year]) {
      map[year] = []
    }
    map[year].push(item)
  })
  return Object.keys(map).sort().reverse().map((year) => ({ year, items: map[year] }))
})

onMounted(() => {
  getArchiveList().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取归档失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取归档失败')
  })
})
</script>

<style lang="scss" scoped>
.archive-page {
  max-width: 800px;
  margin: 0 auto;
}

.year-nav {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 24px;
  color: var(--blog-primary);
}

.year-block {
  margin-bottom: 24px;
}

.archive-item {
  display: flex;
  gap: 16px;
  padding: 6px 0;
}

.archive-item span:first-child {
  color: var(--blog-text-secondary);
}
</style>
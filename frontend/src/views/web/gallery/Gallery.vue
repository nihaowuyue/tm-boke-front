<template>
  <div class="feature-page">
    <h1 class="page-title">相册</h1>
    <p class="page-desc">图片网格瀑布流展示，点击图片可打开灯箱大图预览。</p>
    <BaseSkeleton v-if="loading" :rows="4" />
    <BaseEmptyState v-else-if="list.length === 0" description="暂无相册图片" />
    <div v-else class="gallery-grid">
      <el-image
        v-for="item in list"
        :key="item.id"
        class="gallery-card"
        :src="item.imageUrl"
        :preview-src-list="previewImages"
        :initial-index="previewImages.indexOf(item.imageUrl)"
        fit="cover"
        loading="lazy"
      />
    </div>
    <div v-if="list.length" class="gallery-titles">
      <span v-for="item in list" :key="item.id">{{ item.title }}</span>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Gallery 相册
 * @desc 图片网格懒加载展示与多图灯箱预览
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getContent } from '@/api/portalApi'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const list = ref([])
const loading = ref(false)

/** 灯箱预览图片地址数组 */
const previewImages = computed(() => list.value.map((item) => item.imageUrl).filter(Boolean))

onMounted(() => {
  loading.value = true
  getContent('gallery').then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '加载相册失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('加载相册失败')
  }).finally(() => {
    loading.value = false
  })
})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.gallery-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 14px; }
.gallery-card { width: 100%; height: 160px; border-radius: var(--blog-radius); cursor: pointer; }
.gallery-titles { display: flex; flex-wrap: wrap; gap: 12px; margin-top: 12px; font-size: 12px; color: var(--blog-text-muted); }
</style>
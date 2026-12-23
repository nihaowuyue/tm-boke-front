<template>
  <div class="image-lightbox">
    <el-image :src="src" :preview-src-list="[src]" fit="cover" loading="lazy" />
  </div>
</template>

<script setup>
/**
 * @file 图片灯箱
 * @desc 点击图片全屏预览，首屏外图片懒加载
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
defineProps({
  src: { type: String, required: true }
})
</script>

<style scoped>
.image-lightbox :deep(.el-image) {
  width: 100%;
  height: 100%;
}
</style>

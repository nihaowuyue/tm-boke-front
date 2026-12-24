<template>
  <span class="search-highlight">
    <template v-for="(part, index) in parts" :key="index">
      <mark v-if="part.hit">{{ part.text }}</mark>
      <span v-else>{{ part.text }}</span>
    </template>
  </span>
</template>

<script setup>
/**
 * @file 搜索关键词高亮
 * @desc 按关键词拆分文本并高亮命中片段
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed } from 'vue'

const props = defineProps({
  text: { type: String, default: '' },
  keyword: { type: String, default: '' }
})

const parts = computed(() => {
  const source = props.text || ''
  const word = props.keyword || ''
  if (!word) {
    return [{ text: source, hit: false }]
  }
  const result = []
  let cursor = 0
  let index = source.toLowerCase().indexOf(word.toLowerCase(), cursor)
  while (index !== -1) {
    if (index > cursor) {
      result.push({ text: source.slice(cursor, index), hit: false })
    }
    result.push({ text: source.slice(index, index + word.length), hit: true })
    cursor = index + word.length
    index = source.toLowerCase().indexOf(word.toLowerCase(), cursor)
  }
  if (cursor < source.length) {
    result.push({ text: source.slice(cursor), hit: false })
  }
  return result
})
</script>

<style lang="scss" scoped>
mark {
  background: var(--blog-danger-bg);
  color: var(--blog-danger);
  padding: 0 2px;
}
</style>

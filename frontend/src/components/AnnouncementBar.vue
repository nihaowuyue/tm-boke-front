<template>
  <div v-if="visible && list.length" class="announcement-bar">
    <span class="announcement-icon">📢</span>
    <div class="announcement-body">
      <strong class="announcement-title">{{ current.title }}</strong>
      <span v-if="current.content" class="announcement-content">{{ current.content }}</span>
    </div>
    <div v-if="list.length > 1" class="announcement-nav">
      <button class="announcement-btn" title="上一条" @click="prev">‹</button>
      <span class="announcement-index">{{ index + 1 }}/{{ list.length }}</span>
      <button class="announcement-btn" title="下一条" @click="next">›</button>
    </div>
    <button class="announcement-btn announcement-close" title="关闭公告" @click="visible = false">✕</button>
  </div>
</template>

<script setup>
/**
 * @file 前台公告栏
 * @desc 拉取后台生效公告并轮播展示，支持手动切换与关闭
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { getAnnouncements } from '@/api/portalApi'

const list = ref([])
const index = ref(0)
const visible = ref(true)
let timer = null

const current = computed(() => list.value[index.value] || {})

/** 切换下一条公告 */
function next() {
  index.value = (index.value + 1) % list.value.length
}

/** 切换上一条公告 */
function prev() {
  index.value = (index.value - 1 + list.value.length) % list.value.length
}

onMounted(() => {
  getAnnouncements().then((res) => {
    if (res?.code == 1) list.value = res.data || []
    if (list.value.length > 1) timer = setInterval(next, 6000)
  }).catch(() => {})
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.announcement-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 9px 24px;
  background: linear-gradient(90deg, rgba(91, 91, 214, 0.14), rgba(14, 165, 183, 0.12));
  border-bottom: 1px solid var(--blog-border);
  color: var(--blog-text);
  font-size: 13px;
}

.announcement-icon {
  font-size: 15px;
}

.announcement-body {
  display: flex;
  flex: 1;
  align-items: baseline;
  gap: 10px;
  min-width: 0;
}

.announcement-title {
  white-space: nowrap;
  color: var(--blog-primary);
}

.announcement-content {
  color: var(--blog-text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.announcement-nav {
  display: flex;
  align-items: center;
  gap: 4px;
}

.announcement-index {
  color: var(--blog-text-muted);
  font-size: 11px;
}

.announcement-btn {
  padding: 2px 7px;
  border: none;
  border-radius: 6px;
  background: transparent;
  color: var(--blog-text-secondary);
  cursor: pointer;

  &:hover {
    background: var(--blog-primary-soft);
    color: var(--blog-primary);
  }
}

@media (max-width: 768px) {
  .announcement-content,
  .announcement-nav {
    display: none;
  }
}
</style>

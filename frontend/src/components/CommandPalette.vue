<template>
  <Teleport to="body">
    <div v-if="visible" class="palette-mask" @click.self="close">
      <div class="palette-panel glass-card">
        <div class="palette-input-row" @keydown="onInputKeydown">
          <span class="palette-icon">⌕</span>
          <el-input
            ref="inputRef"
            v-model="keyword"
            class="palette-input"
            placeholder="搜索文章，或输入页面名称快速跳转..."
            @input="activeIndex = 0"
          />
          <span class="palette-esc" @click="close">ESC</span>
        </div>

        <div class="palette-result-list">
          <template v-if="filteredShortcuts.length">
            <div class="palette-group-title">快捷跳转</div>
            <button
              v-for="(item, index) in filteredShortcuts"
              :key="item.path || item.title"
              :class="['palette-item', { 'palette-item--active': activeIndex === index }]"
              @mouseenter="activeIndex = index"
              @click="runItem({ ...item, kind: 'shortcut' })"
            >
              <span class="palette-item-icon">{{ item.icon }}</span>
              <span class="palette-item-main">
                <strong>{{ item.title }}</strong>
                <small>{{ item.subtitle }}</small>
              </span>
              <span class="palette-item-arrow">↵</span>
            </button>
          </template>

          <template v-if="filteredArticles.length">
            <div class="palette-group-title">文章</div>
            <button
              v-for="(item, index) in filteredArticles"
              :key="item.id"
              :class="['palette-item', { 'palette-item--active': activeIndex === filteredShortcuts.length + index }]"
              @mouseenter="activeIndex = filteredShortcuts.length + index"
              @click="runItem({ ...item, kind: 'article' })"
            >
              <span class="palette-item-icon">✦</span>
              <span class="palette-item-main">
                <strong>{{ item.title }}</strong>
                <small>{{ item.categoryName || '未分类' }} · {{ formatDate(item.publishedAt || item.createTime) }}</small>
              </span>
              <span class="palette-item-arrow">↵</span>
            </button>
          </template>

          <div v-if="!filteredShortcuts.length && !filteredArticles.length" class="palette-empty">
            没有找到相关内容，按 ESC 关闭
          </div>
        </div>

        <div class="palette-footer">
          <span>↑ ↓ 选择</span>
          <span>↵ 打开</span>
          <span>ESC 关闭</span>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup>
/**
 * @file 全局命令面板
 * @desc Ctrl/Cmd+K 唤起，支持全站快捷跳转、主题切换与文章实时检索，键盘上下选择并回车执行
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/store/app'
import { getArticleList } from '@/api/articleApi'
import { formatDate } from '@/utils/format'

/** 全站快捷入口，action 为路径或主题切换标记 */
const SHORTCUTS = [
  { title: '首页', subtitle: '回到博客首页', icon: '⌂', path: '/' },
  { title: '文章列表', subtitle: '浏览全部文章', icon: '✎', path: '/articles' },
  { title: '文章星系', subtitle: '在星图中探索文章', icon: '✧', path: '/galaxy' },
  { title: '阅读报告', subtitle: '我的阅读足迹与内容图谱', icon: '▤', path: '/reading-report' },
  { title: '分类与标签', subtitle: '按主题发现内容', icon: '◇', path: '/categories' },
  { title: '时间归档', subtitle: '按时间线回顾', icon: '◷', path: '/archive' },
  { title: '天机历', subtitle: '黄历、命理与风水', icon: '☷', path: '/calendar' },
  { title: '轻趣游戏厅', subtitle: '四款小游戏随时玩', icon: '🎮', path: '/games' },
  { title: '留言板', subtitle: '留下你的想法', icon: '✉', path: '/guestbook' },
  { title: '相册', subtitle: '看看生活片段', icon: '▣', path: '/gallery' },
  { title: '友链', subtitle: '发现更多有趣站点', icon: '⚯', path: '/links' },
  { title: '关于我', subtitle: '了解博主与站点', icon: '✦', path: '/about' },
  { title: '完整搜索页', subtitle: '打开站内全文搜索', icon: '⌕', path: '/search' },
  { title: '切换明暗主题', subtitle: '亮色 / 暗色一键切换', icon: '☾', action: 'theme' }
]

/** 无关键字时最多展示的文章数 */
const DEFAULT_ARTICLE_LIMIT = 5

const router = useRouter()
const appStore = useAppStore()
const visible = ref(false)
const keyword = ref('')
const activeIndex = ref(0)
const articles = ref([])
const inputRef = ref(null)
let articlesLoaded = false

const filteredShortcuts = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  if (!text) return SHORTCUTS
  return SHORTCUTS.filter((item) => `${item.title} ${item.subtitle}`.toLowerCase().includes(text))
})

const filteredArticles = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  const limit = text ? articles.value.length : DEFAULT_ARTICLE_LIMIT
  return articles.value.filter((item) => {
    if (!text) return true
    return `${item.title} ${item.categoryName || ''} ${item.summary || ''}`.toLowerCase().includes(text)
  }).slice(0, limit)
})

const allItems = computed(() => [
  ...filteredShortcuts.value.map((item) => ({ ...item, kind: 'shortcut' })),
  ...filteredArticles.value.map((item) => ({ ...item, kind: 'article' }))
])

/** 打开面板并按需加载文章列表 */
function open() {
  visible.value = true
  keyword.value = ''
  activeIndex.value = 0
  nextTick(() => inputRef.value?.focus())
  if (!articlesLoaded) {
    articlesLoaded = true
    getArticleList({ page: 1, pageSize: 100 }).then((res) => {
      if (res?.code == 1) articles.value = res.data?.list || []
    }).catch(() => {})
  }
}

/** 关闭面板 */
function close() {
  visible.value = false
}

/** 执行选中的快捷入口或文章 */
function runItem(item) {
  close()
  if (item.kind === 'article') {
    router.push(`/article/${item.id}`)
  } else if (item.action === 'theme') {
    appStore.toggleDarkMode()
  } else if (item.path) {
    router.push(item.path)
  }
}

/**
 * 处理输入框方向键与回车
 * @param {KeyboardEvent} event 键盘事件
 */
function onInputKeydown(event) {
  const total = allItems.value.length
  if (event.key === 'ArrowDown') {
    event.preventDefault()
    activeIndex.value = total ? (activeIndex.value + 1) % total : 0
  } else if (event.key === 'ArrowUp') {
    event.preventDefault()
    activeIndex.value = total ? (activeIndex.value - 1 + total) % total : 0
  } else if (event.key === 'Enter') {
    event.preventDefault()
    const item = allItems.value[activeIndex.value]
    if (item) runItem(item)
  }
}

/**
 * 全局快捷键监听：Ctrl/Cmd+K 打开，Esc 关闭
 * @param {KeyboardEvent} event 键盘事件
 */
function onGlobalKeydown(event) {
  if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    visible.value ? close() : open()
  } else if (event.key === 'Escape' && visible.value) {
    close()
  }
}

watch(activeIndex, (index) => {
  const total = allItems.value.length
  if (total && index >= total) activeIndex.value = 0
})

onMounted(() => window.addEventListener('keydown', onGlobalKeydown))
onUnmounted(() => window.removeEventListener('keydown', onGlobalKeydown))

defineExpose({ open, close })
</script>

<style lang="scss" scoped>
.palette-mask {
  position: fixed;
  inset: 0;
  z-index: 3000;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding: 12vh 16px 24px;
  background: rgba(8, 10, 22, 0.62);
  backdrop-filter: blur(8px);
}

.palette-panel {
  width: 100%;
  max-width: 620px;
  border-radius: var(--blog-radius-lg);
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-surface);
  box-shadow: var(--blog-shadow-lg), var(--blog-shadow-glow);
  overflow: hidden;
}

.palette-input-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 18px;
  border-bottom: 1px solid var(--blog-border);
}

.palette-icon {
  font-size: 22px;
  color: var(--blog-primary);
}

.palette-input {
  flex: 1;
}

.palette-esc {
  padding: 3px 8px;
  border: 1px solid var(--blog-border);
  border-radius: 6px;
  color: var(--blog-text-muted);
  font-size: 11px;
  cursor: pointer;
}

.palette-result-list {
  max-height: 52vh;
  overflow-y: auto;
  padding: 8px;
}

.palette-group-title {
  padding: 8px 12px 6px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 1.5px;
  color: var(--blog-text-muted);
}

.palette-item {
  display: flex;
  align-items: center;
  width: 100%;
  gap: 12px;
  padding: 10px 12px;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: var(--blog-text);
  text-align: left;
  cursor: pointer;
}

.palette-item--active {
  background: var(--blog-primary-soft);
}

.palette-item-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 8px;
  background: var(--blog-surface-2);
  color: var(--blog-primary);
  font-size: 15px;
}

.palette-item-main {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.palette-item-main strong {
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.palette-item-main small {
  font-size: 12px;
  color: var(--blog-text-muted);
}

.palette-item-arrow {
  color: var(--blog-text-muted);
  font-size: 13px;
}

.palette-empty {
  padding: 36px 0;
  text-align: center;
  font-size: 14px;
  color: var(--blog-text-muted);
}

.palette-footer {
  display: flex;
  gap: 18px;
  padding: 10px 18px;
  border-top: 1px solid var(--blog-border);
  color: var(--blog-text-muted);
  font-size: 11px;
}
</style>

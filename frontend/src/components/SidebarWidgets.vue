<template>
  <!-- 紧凑挂件卡片区：时钟、访客来源、现在在做什么 -->
  <section class="widget-row">
    <!-- 个性时钟 -->
    <div class="widget-card glass-card">
      <div class="widget-head">
        <span class="widget-icon">◷</span>
        <span class="widget-title">此刻</span>
        <span class="widget-greet">{{ greeting }}</span>
      </div>
      <div class="clock-time">{{ clockTime }}</div>
      <div class="clock-date">{{ clockDate }} · {{ weekText }}</div>
    </div>

    <!-- 访客来源 -->
    <div class="widget-card glass-card">
      <div class="widget-head">
        <span class="widget-icon">◎</span>
        <span class="widget-title">访客来源</span>
      </div>
      <div class="widget-main">{{ sourceText }}</div>
      <div class="widget-sub">{{ deviceText }}</div>
    </div>

    <!-- 现在在做什么 -->
    <div class="widget-card glass-card">
      <div class="widget-head">
        <span class="widget-icon">✦</span>
        <span class="widget-title">现在在做什么</span>
      </div>
      <div class="doing-line"><span class="doing-label">在学</span>{{ learningText }}</div>
      <div class="doing-line"><span class="doing-label">在读</span>{{ readingText }}</div>
    </div>
  </section>
</template>

<script setup>
/**
 * @file 侧栏挂件卡片
 * @desc 个性时钟、访客来源与「现在在做什么」展示，纯前端零依赖
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
import { computed, onMounted, onUnmounted, ref } from 'vue'

/** 当前正在学习的技术，按需修改此数组即可 */
const LEARNING = ['Vue 3', 'Spring Boot', 'Canvas 动效']
/** 当前正在读的书，按需修改此数组即可 */
const READING = ['《代码整洁之道》', '《设计数据密集型应用》']
/** 星期文案 */
const WEEKDAYS = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
/** 常见搜索引擎来源识别 */
const SEARCH_ENGINES = [
  { key: 'baidu', name: '百度' },
  { key: 'google', name: 'Google' },
  { key: 'bing', name: 'Bing' },
  { key: 'sogou', name: '搜狗' },
  { key: 'so.com', name: '360 搜索' }
]
/** 时钟刷新间隔（毫秒） */
const CLOCK_INTERVAL = 1000

const now = ref(new Date())
let clockTimer = 0

const clockTime = computed(() =>
  now.value.toLocaleTimeString('zh-CN', { hour12: false })
)
const clockDate = computed(() =>
  now.value.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
)
const weekText = computed(() => WEEKDAYS[now.value.getDay()])
const greeting = computed(() => {
  const hour = now.value.getHours()
  if (hour < 6) return '夜深了'
  if (hour < 11) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

/** 纯前端解析 document.referrer，识别搜索引擎或来源域名 */
const sourceText = computed(() => {
  const referrer = document.referrer
  if (!referrer) return '直接访问'
  try {
    const host = new URL(referrer).hostname.toLowerCase()
    const engine = SEARCH_ENGINES.find((item) => host.includes(item.key))
    return engine ? `来自 ${engine.name}` : `来自 ${host}`
  } catch {
    return '直接访问'
  }
})

/** 纯前端解析 User-Agent，展示设备与浏览器大类 */
const deviceText = computed(() => {
  const ua = navigator.userAgent
  const device = /Mobile|Android|iPhone|iPad/i.test(ua) ? '移动设备' : '桌面设备'
  let browser = '浏览器'
  if (/Edg\//.test(ua)) browser = 'Edge'
  else if (/Chrome\//.test(ua)) browser = 'Chrome'
  else if (/Firefox\//.test(ua)) browser = 'Firefox'
  else if (/Safari\//.test(ua)) browser = 'Safari'
  return `${device} · ${browser}`
})

const learningText = computed(() => LEARNING.join(' · '))
const readingText = computed(() => READING.join(' · '))

onMounted(() => {
  clockTimer = setInterval(() => {
    now.value = new Date()
  }, CLOCK_INTERVAL)
})

onUnmounted(() => {
  clearInterval(clockTimer)
})
</script>

<style lang="scss" scoped>
.widget-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 28px;
}

.widget-card {
  padding: 18px 20px;
  border-radius: var(--blog-radius);
  border: 1px solid var(--blog-border);
  background: var(--blog-glass-bg);
  box-shadow: var(--blog-shadow-sm), var(--blog-inset-hl);
}

.widget-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 12px;
  color: var(--blog-text-muted);
}

.widget-icon {
  font-size: 15px;
  color: var(--blog-primary);
}

.widget-title {
  font-weight: 600;
  letter-spacing: 0.5px;
}

.widget-greet {
  margin-left: auto;
  color: var(--blog-accent);
}

.clock-time {
  font-size: 30px;
  font-weight: 800;
  letter-spacing: 1px;
  line-height: 1.2;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.clock-date,
.widget-main,
.widget-sub,
.doing-line {
  margin-top: 6px;
  font-size: 13px;
  color: var(--blog-text-secondary);
}

.widget-main {
  font-size: 15px;
  font-weight: 600;
  color: var(--blog-text);
}

.widget-sub {
  font-size: 12px;
  color: var(--blog-text-muted);
}

.doing-line {
  display: flex;
  align-items: baseline;
  gap: 8px;
  line-height: 1.6;
}

.doing-label {
  flex: none;
  padding: 1px 7px;
  border-radius: 999px;
  font-size: 11px;
  color: var(--blog-primary);
  background: var(--blog-primary-soft);
}

@media (max-width: 768px) {
  .widget-row {
    grid-template-columns: 1fr;
    gap: 12px;
  }
}
</style>

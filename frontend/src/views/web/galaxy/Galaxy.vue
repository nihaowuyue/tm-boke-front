<template>
  <div class="galaxy-page">
    <!-- 顶部标题与筛选 -->
    <section class="galaxy-head">
      <div>
        <span class="galaxy-eyebrow">ARTICLE UNIVERSE</span>
        <h1 class="galaxy-title">文章星系</h1>
        <p class="galaxy-desc">每一篇文章都是一颗星，按分类聚成星座。悬停探索，点击抵达。</p>
      </div>
      <div class="galaxy-controls">
        <button
          :class="['filter-chip', { 'filter-chip--active': selectedCategory === 0 }]"
          @click="selectedCategory = 0"
        >
          全部星团
        </button>
        <button
          v-for="item in categories"
          :key="item.id"
          :class="['filter-chip', { 'filter-chip--active': selectedCategory === item.id }]"
          @click="selectedCategory = item.id"
        >
          {{ item.name }}
        </button>
      </div>
    </section>

    <!-- 星图画布 -->
    <section ref="stageRef" class="galaxy-stage">
      <canvas
        ref="canvasRef"
        :class="['galaxy-canvas', { 'galaxy-canvas--pointer': hovered }]"
        @mousemove="onMouseMove"
        @mouseleave="onMouseLeave"
        @click="onClick"
      />
      <div v-if="loading" class="galaxy-overlay">正在点亮星图...</div>
      <div v-else-if="!stars.length" class="galaxy-overlay">还没有文章，先去发布第一篇吧</div>
      <div v-else class="star-detail glass-card">
        <template v-if="hovered">
          <span class="star-detail-tag">{{ hovered.categoryName || '未分类' }}</span>
          <strong class="star-detail-title">{{ hovered.title }}</strong>
          <span class="star-detail-meta">{{ formatDate(hovered.publishedAt || hovered.createTime) }} · 👁 {{ hovered.viewCount || 0 }}</span>
          <span class="star-detail-tip">点击星点进入文章 →</span>
        </template>
        <template v-else>
          <span class="star-detail-empty">移动鼠标发现星辰 · 约 {{ visibleCount }} 颗</span>
        </template>
      </div>
    </section>
  </div>
</template>

<script setup>
/**
 * @file 文章星系页面
 * @desc 用 Canvas 将文章按分类聚成星团，支持公转动画、星座连线、悬停预览、点击跳转与分类筛选
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getArticleList } from '@/api/articleApi'
import { getCategories } from '@/api/metaApi'
import { formatDate } from '@/utils/format'
import { detectTier } from '@/utils/perfGovernor'

/** 星团配色，按分类循环取用 */
const CLUSTER_COLORS = ['#a5a1ff', '#4dd8e6', '#ff87b8', '#ffd166', '#7ee7a0', '#ff9f68', '#82aaff']

const router = useRouter()
const stageRef = ref(null)
const canvasRef = ref(null)
const stars = ref([])
const categories = ref([])
const selectedCategory = ref(0)
const hovered = ref(null)
const loading = ref(true)

let bgStars = []
let width = 0
let height = 0
let mouseX = -999
let mouseY = -999
let frameId = 0
let observer = null
let lastTime = 0
let frameCount = 0
const tier = detectTier()

const visibleCount = computed(() => {
  if (!selectedCategory.value) return stars.value.length
  return stars.value.filter((item) => item.categoryId === selectedCategory.value).length
})

/** 加载文章与分类并生成星点，接口失败时不渲染星图 */
function loadData() {
  Promise.all([getArticleList({ page: 1, pageSize: 100 }), getCategories()])
    .then(([articleRes, categoryRes]) => {
      if (articleRes?.code != 1) return
      const list = articleRes.data?.list || []
      if (categoryRes?.code == 1) categories.value = categoryRes.data || []
      stars.value = buildStars(list)
      loading.value = false
    })
    .catch(() => {
      loading.value = false
    })
}

/**
 * 依据分类把文章分配到各个星团，生成初始轨道参数
 * @param {Array} list 文章列表
 * @returns {Array} 星点数组
 */
function buildStars(list) {
  const groups = {}
  for (const item of list) {
    const key = item.categoryId || 0
    if (!groups[key]) groups[key] = []
    groups[key].push(item)
  }
  const keys = Object.keys(groups)
  const result = []
  keys.forEach((key, clusterIndex) => {
    const group = groups[key]
    group.forEach((item, index) => {
      const angle = (index / group.length) * Math.PI * 2 + clusterIndex * 0.4
      result.push({
        id: item.id,
        title: item.title,
        categoryId: Number(key),
        categoryName: item.categoryName || findCategoryName(key),
        viewCount: Number(item.viewCount) || 0,
        publishedAt: item.publishedAt || item.createTime,
        clusterIndex,
        angle,
        orbit: 34 + (index % 4) * 22,
        speed: (0.00016 + ((index * 7) % 5) * 0.00004) * (clusterIndex % 2 ? -1 : 1),
        radius: 3 + Math.min(Math.floor(Math.sqrt(Number(item.viewCount) || 0)), 4),
        color: CLUSTER_COLORS[clusterIndex % CLUSTER_COLORS.length],
        x: 0,
        y: 0
      })
    })
  })
  return result
}

/**
 * 按分类 ID 查找分类名称，兼容文章未返回 categoryName 的情况
 * @param {string|number} id 分类 ID
 * @returns {string} 分类名称
 */
function findCategoryName(id) {
  const found = categories.value.find((item) => String(item.id) === String(id))
  return found ? found.name : '未分类'
}

/** 生成背景微星 */
function buildBgStars() {
  const count = tier === 0 ? 40 : tier === 1 ? 80 : 130
  bgStars = Array.from({ length: count }, () => ({
    x: Math.random(),
    y: Math.random(),
    size: 0.5 + Math.random() * 1.2,
    phase: Math.random() * Math.PI * 2
  }))
}

/** 计算每个星团的中心坐标 */
function getClusterCenters() {
  const keys = [...new Set(stars.value.map((item) => item.clusterIndex))]
  const total = keys.length
  const rx = Math.min(width * 0.3, 300)
  const ry = Math.min(height * 0.28, 190)
  const centers = {}
  keys.forEach((index, i) => {
    if (total === 1) {
      centers[index] = { x: width / 2, y: height / 2 }
    } else {
      const angle = (i / total) * Math.PI * 2 - Math.PI / 2
      centers[index] = { x: width / 2 + Math.cos(angle) * rx, y: height / 2 + Math.sin(angle) * ry }
    }
  })
  return centers
}

/** 同步画布尺寸与容器尺寸 */
function resizeCanvas() {
  const rect = stageRef.value?.getBoundingClientRect()
  if (!rect) return
  width = rect.width
  height = rect.height
  const dpr = Math.min(window.devicePixelRatio || 1, 2)
  canvasRef.value.width = Math.floor(width * dpr)
  canvasRef.value.height = Math.floor(height * dpr)
  canvasRef.value.getContext('2d').setTransform(dpr, 0, 0, dpr, 0, 0)
}

/** 绘制一帧星图 */
function draw(now) {
  frameId = requestAnimationFrame(draw)
  if (document.hidden) return
  // 低档位设备每 3 帧绘制一次，降低功耗
  frameCount += 1
  if (tier === 0 && frameCount % 3 !== 0) return
  const delta = lastTime ? Math.min(now - lastTime, 50) : 16
  lastTime = now
  const ctx = canvasRef.value?.getContext('2d')
  if (!ctx) return

  ctx.clearRect(0, 0, width, height)
  drawBackground(ctx, now)
  const centers = getClusterCenters()
  updatePositions(delta, centers)
  drawClusterLines(ctx, centers)
  drawConstellations(ctx)
  drawStars(ctx, now)
}

/**
 * 绘制深空背景与微星
 * @param {CanvasRenderingContext2D} ctx 画布上下文
 * @param {number} now 当前时间戳
 */
function drawBackground(ctx, now) {
  const bg = ctx.createRadialGradient(width / 2, height / 2, 20, width / 2, height / 2, Math.max(width, height) * 0.7)
  bg.addColorStop(0, '#161a33')
  bg.addColorStop(1, '#080a16')
  ctx.fillStyle = bg
  ctx.fillRect(0, 0, width, height)

  for (const star of bgStars) {
    const alpha = 0.25 + 0.35 * (0.5 + 0.5 * Math.sin(now * 0.001 + star.phase))
    ctx.fillStyle = `rgba(226, 232, 255, ${alpha})`
    ctx.beginPath()
    ctx.arc(star.x * width, star.y * height, star.size, 0, Math.PI * 2)
    ctx.fill()
  }
}

/**
 * 按帧推进公转并计算星点屏幕坐标
 * @param {number} delta 帧间隔毫秒
 * @param {Object} centers 星团中心映射
 */
function updatePositions(delta, centers) {
  for (const star of stars.value) {
    const center = centers[star.clusterIndex]
    star.angle += star.speed * delta
    star.x = center.x + Math.cos(star.angle) * star.orbit
    star.y = center.y + Math.sin(star.angle) * star.orbit * 0.72
  }
}

/**
 * 绘制星团核心与分类名称
 * @param {CanvasRenderingContext2D} ctx 画布上下文
 * @param {Object} centers 星团中心映射
 */
function drawClusterLines(ctx, centers) {
  const groups = {}
  for (const star of stars.value) {
    if (!groups[star.clusterIndex]) groups[star.clusterIndex] = []
    groups[star.clusterIndex].push(star)
  }
  Object.keys(groups).forEach((key) => {
    const list = groups[key]
    const color = list[0].color
    const active = !selectedCategory.value || selectedCategory.value === list[0].categoryId
    const alpha = active ? 0.55 : 0.12
    const center = centers[list[0].clusterIndex]
    ctx.strokeStyle = color
    ctx.globalAlpha = alpha * 0.35
    ctx.lineWidth = 1
    for (const star of list) {
      ctx.beginPath()
      ctx.moveTo(center.x, center.y)
      ctx.lineTo(star.x, star.y)
      ctx.stroke()
    }
    ctx.fillStyle = color
    ctx.globalAlpha = alpha
    ctx.beginPath()
    ctx.arc(center.x, center.y, 4, 0, Math.PI * 2)
    ctx.fill()
    ctx.font = '600 13px sans-serif'
    ctx.textAlign = 'center'
    ctx.fillText(list[0].categoryName, center.x, center.y - 14)
    ctx.globalAlpha = 1
  })
}

/** 绘制同星团内相邻星点之间的星座连线 */
function drawConstellations(ctx) {
  const groups = {}
  for (const star of stars.value) {
    if (!groups[star.clusterIndex]) groups[star.clusterIndex] = []
    groups[star.clusterIndex].push(star)
  }
  Object.values(groups).forEach((list) => {
    const sorted = [...list].sort((a, b) => a.angle - b.angle)
    const active = !selectedCategory.value || selectedCategory.value === list[0].categoryId
    ctx.strokeStyle = active ? 'rgba(190, 200, 255, 0.25)' : 'rgba(190, 200, 255, 0.05)'
    ctx.lineWidth = 1
    for (let i = 0; i < sorted.length; i += 1) {
      const a = sorted[i]
      const b = sorted[(i + 1) % sorted.length]
      ctx.beginPath()
      ctx.moveTo(a.x, a.y)
      ctx.lineTo(b.x, b.y)
      ctx.stroke()
    }
  })
}

/**
 * 绘制文章星点与悬停高亮
 * @param {CanvasRenderingContext2D} ctx 画布上下文
 * @param {number} now 当前时间戳
 */
function drawStars(ctx, now) {
  for (const star of stars.value) {
    const active = !selectedCategory.value || selectedCategory.value === star.categoryId
    const isHover = hovered.value?.id === star.id
    const pulse = 0.8 + 0.2 * Math.sin(now * 0.003 + star.angle * 4)
    ctx.globalAlpha = active ? pulse : 0.15

    const glow = ctx.createRadialGradient(star.x, star.y, 0, star.x, star.y, star.radius * (isHover ? 6 : 4))
    glow.addColorStop(0, star.color)
    glow.addColorStop(1, 'rgba(0, 0, 0, 0)')
    ctx.fillStyle = glow
    ctx.beginPath()
    ctx.arc(star.x, star.y, star.radius * (isHover ? 6 : 4), 0, Math.PI * 2)
    ctx.fill()

    ctx.fillStyle = '#ffffff'
    ctx.beginPath()
    ctx.arc(star.x, star.y, star.radius * (isHover ? 1.4 : 1), 0, Math.PI * 2)
    ctx.fill()

    if (active && (isHover || tier === 2)) {
      ctx.font = isHover ? '600 13px sans-serif' : '11px sans-serif'
      ctx.textAlign = 'center'
      ctx.fillStyle = isHover ? '#ffffff' : 'rgba(226, 232, 255, 0.65)'
      const label = star.title.length > 16 ? `${star.title.slice(0, 16)}…` : star.title
      ctx.fillText(label, star.x, star.y + star.radius + 16)
    }
    if (isHover) {
      ctx.strokeStyle = star.color
      ctx.lineWidth = 1.5
      ctx.globalAlpha = 0.9
      ctx.beginPath()
      ctx.arc(star.x, star.y, star.radius + 8, 0, Math.PI * 2)
      ctx.stroke()
    }
    ctx.globalAlpha = 1
  }
}

/**
 * 查找鼠标命中的文章星点
 * @param {number} x 鼠标 X 坐标
 * @param {number} y 鼠标 Y 坐标
 * @returns {Object|null} 命中的星点
 */
function findStar(x, y) {
  let nearest = null
  let minDist = Infinity
  for (const star of stars.value) {
    if (selectedCategory.value && star.categoryId !== selectedCategory.value) continue
    const dist = Math.hypot(star.x - x, star.y - y)
    if (dist < star.radius + 14 && dist < minDist) {
      nearest = star
      minDist = dist
    }
  }
  return nearest
}

/**
 * 鼠标移动时更新悬停星点与指针样式
 * @param {MouseEvent} event 鼠标事件
 */
function onMouseMove(event) {
  const rect = canvasRef.value.getBoundingClientRect()
  mouseX = event.clientX - rect.left
  mouseY = event.clientY - rect.top
  hovered.value = findStar(mouseX, mouseY)
}

/** 鼠标离开画布时清空悬停 */
function onMouseLeave() {
  mouseX = -999
  mouseY = -999
  hovered.value = null
}

/** 点击星点进入对应文章详情 */
function onClick() {
  if (hovered.value) router.push(`/article/${hovered.value.id}`)
}

onMounted(() => {
  buildBgStars()
  loadData()
  resizeCanvas()
  observer = new ResizeObserver(resizeCanvas)
  observer.observe(stageRef.value)
  frameId = requestAnimationFrame(draw)
})

onUnmounted(() => {
  cancelAnimationFrame(frameId)
  observer?.disconnect()
})
</script>

<style lang="scss" scoped>
.galaxy-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.galaxy-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
}

.galaxy-eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--blog-primary);
}

.galaxy-title {
  margin: 6px 0 4px;
  font-size: 30px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.galaxy-desc {
  margin: 0;
  font-size: 14px;
  color: var(--blog-text-secondary);
}

.galaxy-controls {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.filter-chip {
  padding: 7px 14px;
  border: 1px solid var(--blog-border);
  border-radius: 999px;
  background: var(--blog-glass-bg);
  color: var(--blog-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.25s var(--blog-ease);

  &:hover {
    border-color: var(--blog-border-strong);
    color: var(--blog-primary);
  }
}

.filter-chip--active {
  color: #fff;
  border-color: transparent;
  background: var(--blog-gradient);
  box-shadow: var(--blog-shadow-glow);
}

.galaxy-stage {
  position: relative;
  height: calc(100vh - 230px);
  min-height: 500px;
  border: 1px solid var(--blog-border);
  border-radius: var(--blog-radius-lg);
  overflow: hidden;
  box-shadow: var(--blog-shadow-md);
}

.galaxy-canvas {
  display: block;
  width: 100%;
  height: 100%;
}

.galaxy-canvas--pointer {
  cursor: pointer;
}

.galaxy-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(226, 232, 255, 0.75);
  font-size: 14px;
  letter-spacing: 1px;
}

.star-detail {
  position: absolute;
  left: 20px;
  bottom: 20px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 260px;
  max-width: 360px;
  padding: 14px 18px;
  border-radius: var(--blog-radius);
  background: rgba(23, 26, 43, 0.78);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: #eef0fb;
  backdrop-filter: blur(16px);
}

.star-detail-tag {
  align-self: flex-start;
  padding: 2px 8px;
  border-radius: 999px;
  background: rgba(165, 161, 255, 0.18);
  color: #c4c0ff;
  font-size: 11px;
}

.star-detail-title {
  font-size: 15px;
  line-height: 1.45;
}

.star-detail-meta,
.star-detail-empty {
  font-size: 12px;
  color: #a5abc4;
}

.star-detail-tip {
  font-size: 12px;
  color: #7ee7a0;
}
</style>

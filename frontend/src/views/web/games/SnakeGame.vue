<template>
  <div class="game-box">
    <div class="game-bar">
      <div class="game-score">得分 <strong>{{ score }}</strong></div>
      <div class="game-score">最高 <strong>{{ best }}</strong></div>
      <button type="button" class="game-btn" @click="start">{{ running ? '重新开始' : '开始游戏' }}</button>
      <button v-if="running && !over" type="button" class="game-btn" @click="togglePause">{{ paused ? '继续' : '暂停' }}</button>
    </div>
    <div class="snake-board">
      <div v-for="index in GRID * GRID" :key="index" class="snake-cell" :class="cellClass(index - 1)" />
    </div>
    <p class="game-tip">方向键控制，空格暂停/继续</p>
    <p v-if="over" class="game-over">撞到了，点「开始游戏」再来一局</p>
  </div>
</template>

<script setup>
/**
 * @file 贪吃蛇小游戏
 * @desc 16x16 网格贪吃蛇，方向键控制，空格暂停，最高分持久化
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { onMounted, onUnmounted, ref } from 'vue'

const GRID = 16
const STEP_MS = 150
const BEST_KEY = 'game_snake_best'

const snake = ref([])
const food = ref({ x: 0, y: 0 })
const score = ref(0)
const best = ref(Number(localStorage.getItem(BEST_KEY)) || 0)
const running = ref(false)
const paused = ref(false)
const over = ref(false)
let dir = { x: 1, y: 0 }
let nextDir = { x: 1, y: 0 }
let timer = 0

/**
 * 在空格中随机生成食物
 * @returns {Object} 食物坐标
 */
function randomFood() {
  const occupied = new Set(snake.value.map((p) => `${p.x},${p.y}`))
  const empty = []
  for (let x = 0; x < GRID; x++) {
    for (let y = 0; y < GRID; y++) {
      if (!occupied.has(`${x},${y}`)) empty.push({ x, y })
    }
  }
  return empty[Math.floor(Math.random() * empty.length)] || { x: 0, y: 0 }
}

/**
 * 返回指定格子的样式类名
 * @param {number} index 格子序号 0~255
 * @returns {string} 格子类名
 */
function cellClass(index) {
  const x = index % GRID
  const y = Math.floor(index / GRID)
  if (snake.value[0] && snake.value[0].x === x && snake.value[0].y === y) return 'snake-cell--head'
  if (snake.value.some((p, i) => i > 0 && p.x === x && p.y === y)) return 'snake-cell--body'
  if (food.value.x === x && food.value.y === y) return 'snake-cell--food'
  return ''
}

/** 推进一帧 */
function tick() {
  dir = nextDir
  const head = snake.value[0]
  const target = { x: head.x + dir.x, y: head.y + dir.y }
  const ate = target.x === food.value.x && target.y === food.value.y
  const body = ate ? snake.value : snake.value.slice(0, -1)
  if (target.x < 0 || target.x >= GRID || target.y < 0 || target.y >= GRID
    || body.some((p) => p.x === target.x && p.y === target.y)) {
    stop()
    over.value = true
    return
  }
  snake.value = [target].concat(body)
  if (ate) {
    score.value += 10
    if (score.value > best.value) {
      best.value = score.value
      localStorage.setItem(BEST_KEY, String(best.value))
    }
    food.value = randomFood()
  }
}

/** 清除定时器 */
function stop() {
  clearInterval(timer)
  timer = 0
  running.value = false
}

/** 开始或重开一局 */
function start() {
  stop()
  snake.value = [{ x: 8, y: 8 }, { x: 7, y: 8 }, { x: 6, y: 8 }]
  dir = { x: 1, y: 0 }
  nextDir = { x: 1, y: 0 }
  score.value = 0
  over.value = false
  paused.value = false
  running.value = true
  food.value = randomFood()
  timer = setInterval(tick, STEP_MS)
}

/** 暂停与继续切换 */
function togglePause() {
  paused.value = !paused.value
  if (paused.value) {
    clearInterval(timer)
    timer = 0
  } else {
    timer = setInterval(tick, STEP_MS)
  }
}

/**
 * 键盘控制
 * @param {KeyboardEvent} event 键盘事件
 * @returns {void}
 */
function onKeydown(event) {
  if (event.key === ' ' && running.value && !over.value) {
    event.preventDefault()
    togglePause()
    return
  }
  const map = {
    ArrowLeft: { x: -1, y: 0 }, ArrowRight: { x: 1, y: 0 },
    ArrowUp: { x: 0, y: -1 }, ArrowDown: { x: 0, y: 1 }
  }
  const target = map[event.key]
  if (!target) return
  event.preventDefault()
  if (target.x === -dir.x && target.y === -dir.y) return
  nextDir = target
}

onMounted(() => {
  window.addEventListener('keydown', onKeydown)
})
onUnmounted(() => {
  stop()
  window.removeEventListener('keydown', onKeydown)
})
</script>

<style lang="scss" scoped>
.snake-board {
  display: grid;
  grid-template-columns: repeat(16, 1fr);
  gap: 2px;
  max-width: 340px;
  margin: 0 auto;
  padding: 8px;
  border-radius: 14px;
  background: rgba(8, 10, 22, 0.9);
  border: 1px solid var(--game-border);
}

.snake-cell {
  aspect-ratio: 1;
  border-radius: 3px;
  background: rgba(255, 255, 255, 0.03);

  &--head { background: #ffe6ae; box-shadow: 0 0 8px rgba(255, 230, 174, 0.7); }
  &--body { background: #8b5cf6; }
  &--food { background: #ff6b8b; border-radius: 50%; box-shadow: 0 0 8px rgba(255, 107, 139, 0.8); }
}
</style>

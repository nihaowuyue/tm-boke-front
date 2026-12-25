<template>
  <div class="game-box">
    <div class="game-bar">
      <div class="game-score">得分 <strong>{{ score }}</strong></div>
      <div class="game-score">最高 <strong>{{ best }}</strong></div>
      <button type="button" class="game-btn" @click="start">重新开始</button>
    </div>
    <div class="board-2048" @touchstart="onTouchStart" @touchend="onTouchEnd">
      <div v-for="(value, index) in board" :key="index" class="tile-2048" :class="`tile-2048--${value}`">
        {{ value || '' }}
      </div>
    </div>
    <p class="game-tip">方向键或滑动合并数字，凑出 2048</p>
    <p v-if="gameOver" class="game-over">无路可走，点「重新开始」再来一局</p>
  </div>
</template>

<script setup>
/**
 * @file 2048 小游戏
 * @desc 4x4 数字合并，键盘与触屏滑动操作，最高分持久化
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { onMounted, onUnmounted, ref } from 'vue'

const SIZE = 4
const BEST_KEY = 'game_2048_best'

const board = ref(Array(SIZE * SIZE).fill(0))
const score = ref(0)
const best = ref(Number(localStorage.getItem(BEST_KEY)) || 0)
const gameOver = ref(false)
let touchStart = null

/**
 * 在空位随机生成一个 2 或 4
 * @returns {void}
 */
function spawnTile() {
  const empty = board.value.map((v, i) => (v === 0 ? i : -1)).filter((i) => i >= 0)
  if (!empty.length) return
  const index = empty[Math.floor(Math.random() * empty.length)]
  board.value[index] = Math.random() < 0.9 ? 2 : 4
}

/**
 * 压缩并合并一行数字，返回新行与本行得分
 * @param {Array<number>} line 长度 4 的一行数字
 * @returns {{ line: Array<number>, gain: number }} 合并后的行与得分
 */
function mergeLine(line) {
  const nums = line.filter((v) => v > 0)
  const result = []
  let gain = 0
  for (let i = 0; i < nums.length; i++) {
    if (nums[i] === nums[i + 1]) {
      result.push(nums[i] * 2)
      gain += nums[i] * 2
      i++
    } else {
      result.push(nums[i])
    }
  }
  while (result.length < SIZE) result.push(0)
  return { line: result, gain }
}

/**
 * 按指定方向移动棋盘
 * @param {string} dir left/right/up/down
 * @returns {void}
 */
function move(dir) {
  if (gameOver.value) return
  const before = board.value.slice()
  const next = Array(SIZE * SIZE).fill(0)
  let gain = 0
  for (let lineIndex = 0; lineIndex < SIZE; lineIndex++) {
    const indexes = []
    for (let pos = 0; pos < SIZE; pos++) {
      let row = lineIndex
      let col = pos
      if (dir === 'right') col = SIZE - 1 - pos
      if (dir === 'up') { row = pos; col = lineIndex }
      if (dir === 'down') { row = SIZE - 1 - pos; col = lineIndex }
      indexes.push(row * SIZE + col)
    }
    const merged = mergeLine(indexes.map((i) => before[i]))
    merged.line.forEach((val, pos) => { next[indexes[pos]] = val })
    gain += merged.gain
  }
  if (next.every((v, i) => v === before[i])) return
  board.value = next
  score.value += gain
  if (score.value > best.value) {
    best.value = score.value
    localStorage.setItem(BEST_KEY, String(best.value))
  }
  spawnTile()
  checkGameOver()
}

/** 判断是否已无可行走法 */
function checkGameOver() {
  const b = board.value
  for (let i = 0; i < SIZE * SIZE; i++) {
    if (b[i] === 0) return
    if (i % SIZE < SIZE - 1 && b[i] === b[i + 1]) return
    if (i < SIZE * (SIZE - 1) && b[i] === b[i + SIZE]) return
  }
  gameOver.value = true
}

/** 新开一局 */
function start() {
  board.value = Array(SIZE * SIZE).fill(0)
  score.value = 0
  gameOver.value = false
  spawnTile()
  spawnTile()
}

/**
 * 键盘方向键处理
 * @param {KeyboardEvent} event 键盘事件
 * @returns {void}
 */
function onKeydown(event) {
  const map = { ArrowLeft: 'left', ArrowRight: 'right', ArrowUp: 'up', ArrowDown: 'down' }
  const dir = map[event.key]
  if (!dir) return
  event.preventDefault()
  move(dir)
}

/**
 * 记录触屏起点
 * @param {TouchEvent} event 触摸事件
 * @returns {void}
 */
function onTouchStart(event) {
  touchStart = { x: event.touches[0].clientX, y: event.touches[0].clientY }
}

/**
 * 根据滑动方向移动
 * @param {TouchEvent} event 触摸事件
 * @returns {void}
 */
function onTouchEnd(event) {
  if (!touchStart) return
  const dx = event.changedTouches[0].clientX - touchStart.x
  const dy = event.changedTouches[0].clientY - touchStart.y
  if (Math.max(Math.abs(dx), Math.abs(dy)) < 30) return
  move(Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'right' : 'left') : (dy > 0 ? 'down' : 'up'))
  touchStart = null
}

onMounted(() => {
  start()
  window.addEventListener('keydown', onKeydown)
})
onUnmounted(() => window.removeEventListener('keydown', onKeydown))
</script>

<style lang="scss" scoped>
.board-2048 {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  max-width: 340px;
  margin: 0 auto;
  padding: 10px;
  border-radius: 16px;
  background: rgba(8, 10, 22, 0.9);
  border: 1px solid var(--game-border);
  touch-action: none;
}

.tile-2048 {
  display: flex;
  align-items: center;
  justify-content: center;
  aspect-ratio: 1;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.05);
  color: #fff4dd;
  font-size: 24px;
  font-weight: 900;
  font-variant-numeric: tabular-nums;
  transition: background 0.15s;

  &--2 { background: #3a3f63; }
  &--4 { background: #4b4f80; }
  &--8 { background: #7c6cff; }
  &--16 { background: #8b5cf6; }
  &--32 { background: #c026d3; }
  &--64 { background: #db2777; }
  &--128 { background: #e11d48; font-size: 21px; }
  &--256 { background: #ea580c; font-size: 21px; }
  &--512 { background: #d97706; font-size: 21px; }
  &--1024 { background: #ca8a04; font-size: 18px; }
  &--2048 { background: linear-gradient(135deg, #e6c47a, #f59e0b); color: #1a1408; font-size: 18px; }
}
</style>

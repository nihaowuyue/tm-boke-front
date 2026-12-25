<template>
  <div class="game-box">
    <div class="game-bar">
      <div class="game-score">剩余雷 <strong>{{ MINES - flags }}</strong></div>
      <div class="game-score">用时 <strong>{{ seconds }}s</strong></div>
      <button type="button" class="game-btn" @click="init">重新开始</button>
    </div>
    <div class="mine-board">
      <button
        v-for="(cell, index) in cells"
        :key="index"
        type="button"
        class="mine-cell"
        :class="[
          cell.revealed ? 'mine-cell--open' : 'mine-cell--closed',
          cell.flagged ? 'mine-cell--flag' : '',
          cell.revealed && cell.mine ? 'mine-cell--boom' : '',
          cell.revealed && !cell.mine && cell.count ? `mine-cell--${cell.count}` : ''
        ]"
        @click="open(index)"
        @contextmenu.prevent="toggleFlag(index)"
      >{{ cellText(cell) }}</button>
    </div>
    <p class="game-tip">左键翻开，右键插旗，首次点击保证安全</p>
    <p v-if="over" class="game-over">踩到雷了，点「重新开始」再试</p>
    <p v-if="won" class="game-win">✦ 全部排完，用时 {{ seconds }} 秒！</p>
  </div>
</template>

<script setup>
/**
 * @file 扫雷小游戏
 * @desc 9x9 经典扫雷，首次点击布雷且保证安全，支持左键翻开与右键插旗
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { onMounted, onUnmounted, ref } from 'vue'

const SIZE = 9
const MINES = 10

const cells = ref([])
const flags = ref(0)
const seconds = ref(0)
const started = ref(false)
const over = ref(false)
const won = ref(false)
let timer = 0

/**
 * 获取指定格子的相邻格子序号
 * @param {number} index 格子序号
 * @returns {Array<number>} 相邻格子序号列表
 */
function neighbors(index) {
  const x = index % SIZE
  const y = Math.floor(index / SIZE)
  const list = []
  for (let dx = -1; dx <= 1; dx++) {
    for (let dy = -1; dy <= 1; dy++) {
      if (dx === 0 && dy === 0) continue
      const nx = x + dx
      const ny = y + dy
      if (nx >= 0 && nx < SIZE && ny >= 0 && ny < SIZE) list.push(ny * SIZE + nx)
    }
  }
  return list
}

/**
 * 返回格子显示文本
 * @param {Object} cell 格子状态
 * @returns {string} 显示字符
 */
function cellText(cell) {
  if (cell.flagged) return '⚑'
  if (!cell.revealed) return ''
  if (cell.mine) return '💥'
  return cell.count ? String(cell.count) : ''
}

/** 重置棋盘 */
function init() {
  clearInterval(timer)
  timer = 0
  cells.value = Array.from({ length: SIZE * SIZE }, () => ({ mine: false, revealed: false, flagged: false, count: 0 }))
  flags.value = 0
  seconds.value = 0
  started.value = false
  over.value = false
  won.value = false
}

/**
 * 首次点击后布雷并计算周围雷数
 * @param {number} safeIndex 首次点击的安全格
 * @returns {void}
 */
function placeMines(safeIndex) {
  const forbidden = new Set([safeIndex, ...neighbors(safeIndex)])
  const pool = cells.value.map((_, i) => i).filter((i) => !forbidden.has(i))
  for (let i = pool.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    const tmp = pool[i]
    pool[i] = pool[j]
    pool[j] = tmp
  }
  pool.slice(0, MINES).forEach((index) => { cells.value[index].mine = true })
  cells.value.forEach((cell, index) => {
    cell.count = neighbors(index).filter((n) => cells.value[n].mine).length
  })
}

/**
 * 翻开格子，空白区域自动展开
 * @param {number} index 格子序号
 * @returns {void}
 */
function open(index) {
  if (over.value || won.value) return
  const cell = cells.value[index]
  if (cell.revealed || cell.flagged) return
  if (!started.value) {
    placeMines(index)
    started.value = true
    timer = setInterval(() => { seconds.value += 1 }, 1000)
  }
  if (cell.mine) {
    cell.revealed = true
    over.value = true
    clearInterval(timer)
    return
  }
  const stack = [index]
  while (stack.length) {
    const current = stack.pop()
    const item = cells.value[current]
    if (item.revealed || item.flagged) continue
    item.revealed = true
    if (item.count === 0) stack.push(...neighbors(current))
  }
  if (cells.value.every((item) => item.mine || item.revealed)) {
    won.value = true
    clearInterval(timer)
  }
}

/**
 * 右键插旗或取消
 * @param {number} index 格子序号
 * @returns {void}
 */
function toggleFlag(index) {
  if (over.value || won.value) return
  const cell = cells.value[index]
  if (cell.revealed) return
  cell.flagged = !cell.flagged
  flags.value += cell.flagged ? 1 : -1
}

onMounted(init)
onUnmounted(() => clearInterval(timer))
</script>

<style lang="scss" scoped>
.mine-board {
  display: grid;
  grid-template-columns: repeat(9, 1fr);
  gap: 3px;
  max-width: 324px;
  margin: 0 auto;
  padding: 8px;
  border-radius: 14px;
  background: rgba(8, 10, 22, 0.9);
  border: 1px solid var(--game-border);
}

.mine-cell {
  aspect-ratio: 1;
  border: 1px solid rgba(230, 196, 122, 0.18);
  border-radius: 5px;
  font-family: inherit;
  font-size: 14px;
  font-weight: 800;
  cursor: pointer;
  transition: background 0.15s;

  &--closed {
    background: linear-gradient(160deg, rgba(230, 196, 122, 0.18), rgba(230, 196, 122, 0.06));
    color: var(--game-gold);
  }

  &--closed:hover { background: rgba(230, 196, 122, 0.3); }
  &--open { background: rgba(255, 255, 255, 0.04); border-color: rgba(255, 255, 255, 0.06); cursor: default; }
  &--flag { color: #ff8fa3; }
  &--boom { background: rgba(225, 29, 72, 0.4); }
  &--1 { color: #7dd3fc; }
  &--2 { color: #86efac; }
  &--3 { color: #fca5a5; }
  &--4 { color: #c4b5fd; }
  &--5 { color: #fcd34d; }
  &--6 { color: #67e8f9; }
  &--7 { color: #f9a8d4; }
  &--8 { color: #e2e8f0; }
}
</style>

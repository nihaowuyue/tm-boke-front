<template>
  <view class="mine-game">
    <view class="game-bar">
      <view class="score-pill"><text>剩余雷 {{ mines - flags }}</text></view>
      <view class="score-pill"><text>用时 {{ seconds }}s</text></view>
      <view class="reset-btn" @tap="reset"><text>重开</text></view>
    </view>
    <view class="mine-board">
      <view v-for="(cell, index) in cells" :key="index" class="mine-cell"
        :class="{ 'mine-cell--open': cell.open, 'mine-cell--flag': cell.flag, 'mine-cell--boom': cell.boom }"
        @tap="openCell(index)" @longpress="toggleFlag(index)">
        <text v-if="cell.flag">🚩</text>
        <text v-else-if="cell.open && cell.mine">💣</text>
        <text v-else-if="cell.open && cell.near">{{ cell.near }}</text>
      </view>
    </view>
    <text class="game-tip">点击翻开 · 长按插旗 · 首次点击必安全</text>
  </view>
</template>

<script setup>
/**
 * @file 扫雷（小程序原生 view）
 * @desc 9×9 10 雷，首次点击安全，点击翻开、长按插旗
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onUnmounted, ref } from 'vue'

const SIDE = 9
const mines = 10
const cells = ref([])
const flags = ref(0)
const seconds = ref(0)
const started = ref(false)
let timer = null

/**
 * 生成雷区
 * @param {number} safeIndex 首次点击的安全格
 * @returns {Array} 81 个格子对象
 */
function buildBoard(safeIndex) {
  const board = Array.from({ length: SIDE * SIDE }, () => ({ mine: false, near: 0, open: false, flag: false, boom: false }))
  const forbidden = [safeIndex]
  const sx = safeIndex % SIDE
  const sy = Math.floor(safeIndex / SIDE)
  for (let dy = -1; dy <= 1; dy++) {
    for (let dx = -1; dx <= 1; dx++) {
      const x = sx + dx
      const y = sy + dy
      if (x >= 0 && x < SIDE && y >= 0 && y < SIDE) forbidden.push(y * SIDE + x)
    }
  }
  let placed = 0
  while (placed < mines) {
    const idx = Math.floor(Math.random() * SIDE * SIDE)
    if (!board[idx].mine && !forbidden.includes(idx)) {
      board[idx].mine = true
      placed += 1
    }
  }
  board.forEach((cell, idx) => {
    const x = idx % SIDE
    const y = Math.floor(idx / SIDE)
    let count = 0
    for (let dy = -1; dy <= 1; dy++) {
      for (let dx = -1; dx <= 1; dx++) {
        const nx = x + dx
        const ny = y + dy
        if (nx >= 0 && nx < SIDE && ny >= 0 && ny < SIDE && board[ny * SIDE + nx].mine) count += 1
      }
    }
    cell.near = count
  })
  return board
}

/**
 * 开始计时
 * @returns {void}
 */
function startTimer() {
  started.value = true
  timer = setInterval(() => { seconds.value += 1 }, 1000)
}

/**
 * 自动展开空白区域
 * @param {number} index 起始索引
 * @returns {void}
 */
function expandBlank(index) {
  const x = index % SIDE
  const y = Math.floor(index / SIDE)
  for (let dy = -1; dy <= 1; dy++) {
    for (let dx = -1; dx <= 1; dx++) {
      const nx = x + dx
      const ny = y + dy
      if (nx < 0 || nx >= SIDE || ny < 0 || ny >= SIDE) continue
      const i = ny * SIDE + nx
      const cell = cells.value[i]
      if (!cell.open && !cell.flag && !cell.mine) {
        cell.open = true
        if (cell.near === 0) expandBlank(i)
      }
    }
  }
}

/**
 * 翻开格子
 * @param {number} index 格子索引
 * @returns {void}
 */
function openCell(index) {
  const cell = cells.value[index]
  if (cell.open || cell.flag) return
  if (!started.value) {
    cells.value = buildBoard(index)
    startTimer()
  }
  const target = cells.value[index]
  if (target.mine) {
    target.open = true
    target.boom = true
    clearInterval(timer)
    uni.showToast({ title: '踩雷了，再来一局', icon: 'none' })
    return
  }
  target.open = true
  if (target.near === 0) expandBlank(index)
  if (cells.value.every((item) => item.mine || item.open)) {
    clearInterval(timer)
    uni.showToast({ title: `排雷成功！${seconds.value}s`, icon: 'success' })
  }
}

/**
 * 插旗或取消插旗
 * @param {number} index 格子索引
 * @returns {void}
 */
function toggleFlag(index) {
  const cell = cells.value[index]
  if (cell.open) return
  cell.flag = !cell.flag
  flags.value += cell.flag ? 1 : -1
}

/**
 * 重新开局
 * @returns {void}
 */
function reset() {
  clearInterval(timer)
  timer = null
  started.value = false
  seconds.value = 0
  flags.value = 0
  cells.value = Array.from({ length: SIDE * SIDE }, () => ({ mine: false, near: 0, open: false, flag: false, boom: false }))
}

reset()

onUnmounted(() => {
  clearInterval(timer)
})
</script>

<style scoped lang="scss">
.mine-game { padding: 10rpx; }

.game-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.score-pill {
  flex: 1;
  padding: 12rpx 18rpx;
  border-radius: 16rpx;
  background: rgba(124, 107, 255, 0.16);
  color: #eef1ff;
  font-size: 24rpx;
  text-align: center;
}

.reset-btn {
  padding: 12rpx 24rpx;
  border-radius: 16rpx;
  background: linear-gradient(135deg, #ff6ec7, #ff8b6b);
  color: #fff;
  font-size: 24rpx;
}

.mine-board {
  display: flex;
  flex-wrap: wrap;
  padding: 10rpx;
  background: rgba(8, 12, 30, 0.9);
  border: 1rpx solid rgba(140, 160, 255, 0.22);
  border-radius: 20rpx;
}

.mine-cell {
  width: 11.111%;
  height: 66rpx;
  border-radius: 10rpx;
  background: rgba(124, 107, 255, 0.22);
  border: 1rpx solid rgba(140, 160, 255, 0.16);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 800;
  color: #48e5ff;
}

.mine-cell--open {
  background: rgba(14, 19, 42, 0.8);
}

.mine-cell--boom {
  background: rgba(255, 110, 150, 0.35);
}

.game-tip {
  display: block;
  margin-top: 24rpx;
  text-align: center;
  font-size: 22rpx;
  color: #7b86b0;
}
</style>

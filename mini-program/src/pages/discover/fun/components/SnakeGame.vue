<template>
  <view class="snake-game">
    <view class="game-bar">
      <view class="score-pill"><text>得分 {{ score }}</text></view>
      <view class="score-pill"><text>最高 {{ best }}</text></view>
      <view class="reset-btn" @tap="toggleGame"><text>{{ running ? '暂停' : '开始' }}</text></view>
    </view>
    <view class="snake-board">
      <view v-for="(cell, index) in cells" :key="index" class="snake-cell" :class="cellClass(cell)" />
    </view>
    <view class="dpad">
      <view class="dpad-btn dpad-up" @tap="turn('up')">↑</view>
      <view class="dpad-row">
        <view class="dpad-btn" @tap="turn('left')">←</view>
        <view class="dpad-btn" @tap="turn('down')">↓</view>
        <view class="dpad-btn" @tap="turn('right')">→</view>
      </view>
    </view>
  </view>
</template>

<script setup>
/**
 * @file 贪吃蛇（小程序原生 view）
 * @desc 16×16 方格，方向按钮操控，定时推进并在卸载时清理
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onUnmounted, ref } from 'vue'

const SIZE = 16
const cells = ref([])
const score = ref(0)
const best = ref(Number(uni.getStorageSync('mp_snake_best') || 0))
const running = ref(false)
let snake = []
let food = 0
let direction = 'right'
let nextDirection = 'right'
let timer = null

/**
 * 生成食物位置
 * @returns {number} 食物索引
 */
function spawnFood() {
  const free = []
  for (let i = 0; i < SIZE * SIZE; i++) {
    if (!snake.includes(i)) free.push(i)
  }
  return free.length ? free[Math.floor(Math.random() * free.length)] : -1
}

/**
 * 渲染格子
 * @returns {void}
 */
function render() {
  cells.value = Array.from({ length: SIZE * SIZE }, (_, i) => {
    if (i === food) return 'food'
    if (i === snake[0]) return 'head'
    if (snake.includes(i)) return 'body'
    return ''
  })
}

/**
 * 单元格样式类
 * @param {string} cell 单元格类型
 * @returns {string} 样式类
 */
function cellClass(cell) {
  if (cell === 'head') return 'snake-cell--head'
  if (cell === 'body') return 'snake-cell--body'
  if (cell === 'food') return 'snake-cell--food'
  return ''
}

/**
 * 游戏单步推进
 * @returns {void}
 */
function step() {
  direction = nextDirection
  const head = snake[0]
  const x = head % SIZE
  const y = Math.floor(head / SIZE)
  let nx = x
  let ny = y
  if (direction === 'up') ny -= 1
  if (direction === 'down') ny += 1
  if (direction === 'left') nx -= 1
  if (direction === 'right') nx += 1
  if (nx < 0 || nx >= SIZE || ny < 0 || ny >= SIZE) {
    stopGame('撞墙了！')
    return
  }
  const newHead = ny * SIZE + nx
  const ate = newHead === food
  const body = ate ? snake : snake.slice(0, -1)
  if (body.includes(newHead)) {
    stopGame('撞到自己了！')
    return
  }
  snake = [newHead].concat(body)
  if (ate) {
    score.value += 10
    if (score.value > best.value) {
      best.value = score.value
      uni.setStorageSync('mp_snake_best', best.value)
    }
    food = spawnFood()
  }
  render()
}

/**
 * 开始或暂停
 * @returns {void}
 */
function toggleGame() {
  if (running.value) {
    clearInterval(timer)
    timer = null
    running.value = false
    return
  }
  if (!snake.length) reset()
  running.value = true
  timer = setInterval(step, 180)
}

/**
 * 结束游戏
 * @param {string} msg 结束提示
 * @returns {void}
 */
function stopGame(msg) {
  clearInterval(timer)
  timer = null
  running.value = false
  uni.showToast({ title: `${msg} 得分 ${score.value}`, icon: 'none' })
}

/**
 * 改变方向
 * @param {string} dir 方向
 * @returns {void}
 */
function turn(dir) {
  const opposite = { up: 'down', down: 'up', left: 'right', right: 'left' }
  if (opposite[dir] !== direction) nextDirection = dir
}

/**
 * 重置棋盘
 * @returns {void}
 */
function reset() {
  snake = [8 * SIZE + 7, 8 * SIZE + 6, 8 * SIZE + 5]
  direction = 'right'
  nextDirection = 'right'
  score.value = 0
  food = spawnFood()
  render()
}

reset()

onUnmounted(() => {
  clearInterval(timer)
})
</script>

<style scoped lang="scss">
.snake-game { padding: 10rpx; }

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
  background: linear-gradient(135deg, #4be3a0, #3bb8d4);
  color: #062218;
  font-weight: 700;
  font-size: 24rpx;
}

.snake-board {
  display: flex;
  flex-wrap: wrap;
  padding: 10rpx;
  background: rgba(8, 12, 30, 0.9);
  border: 1rpx solid rgba(140, 160, 255, 0.22);
  border-radius: 20rpx;
}

.snake-cell {
  width: 6.25%;
  height: 38rpx;
  background: rgba(255, 255, 255, 0.02);
}

.snake-cell--head { background: #4be3a0; }
.snake-cell--body { background: #2fa87b; }
.snake-cell--food { background: #ff6ec7; border-radius: 50%; }

.dpad {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  margin-top: 28rpx;
}

.dpad-row {
  display: flex;
  gap: 12rpx;
}

.dpad-btn {
  width: 88rpx;
  height: 72rpx;
  line-height: 72rpx;
  text-align: center;
  border-radius: 18rpx;
  background: rgba(124, 107, 255, 0.2);
  border: 1rpx solid rgba(140, 160, 255, 0.3);
  color: #eef1ff;
  font-size: 34rpx;
}
</style>

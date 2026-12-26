<template>
  <view class="game-box">
    <view class="game-bar">
      <view class="score-pill"><text>得分 {{ score }}</text></view>
      <view class="score-pill"><text>最高 {{ best }}</text></view>
      <view class="reset-btn" @tap="reset"><text>重开</text></view>
    </view>
    <view class="board-2048" @touchstart="onTouchStart" @touchend="onTouchEnd">
      <view v-for="(row, r) in grid" :key="r" class="row-2048">
        <view v-for="(cell, c) in row" :key="c" class="cell-2048" :class="`cell-v-${cell}`">
          <text v-if="cell">{{ cell }}</text>
        </view>
      </view>
    </view>
    <text class="game-tip">滑动屏幕合并相同数字，冲击 2048</text>
  </view>
</template>

<script setup>
/**
 * @file 2048 小游戏（小程序原生 view）
 * @desc 4×4 数字合并，触屏滑动操控，最高分本地保存
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'

const grid = ref([])
const score = ref(0)
const best = ref(Number(uni.getStorageSync('mp_2048_best') || 0))
let startX = 0
let startY = 0

/**
 * 合并一行数字
 * @param {Array<number>} line 原始行
 * @returns {{out: Array<number>, gained: number}} 合并结果
 */
function mergeLine(line) {
  const nums = line.filter((n) => n > 0)
  const out = []
  let gained = 0
  for (let i = 0; i < nums.length; i++) {
    if (nums[i] === nums[i + 1]) {
      const value = nums[i] * 2
      out.push(value)
      gained += value
      i += 1
    } else {
      out.push(nums[i])
    }
  }
  while (out.length < 4) out.push(0)
  return { out, gained }
}

/**
 * 随机生成一个新数字
 * @returns {void}
 */
function addRandom() {
  const empty = []
  grid.value.forEach((row, r) => row.forEach((v, c) => {
    if (!v) empty.push([r, c])
  }))
  if (!empty.length) return
  const [r, c] = empty[Math.floor(Math.random() * empty.length)]
  grid.value[r][c] = Math.random() < 0.9 ? 2 : 4
}

/**
 * 按方向移动
 * @param {string} dir left/right/up/down
 * @returns {void}
 */
function move(dir) {
  const old = grid.value.map((row) => row.slice())
  const next = [[0, 0, 0, 0], [0, 0, 0, 0], [0, 0, 0, 0], [0, 0, 0, 0]]
  let gained = 0
  for (let i = 0; i < 4; i++) {
    let line = []
    if (dir === 'left') line = old[i]
    if (dir === 'right') line = old[i].slice().reverse()
    if (dir === 'up') line = old.map((r) => r[i])
    if (dir === 'down') line = old.map((r) => r[i]).reverse()
    const merged = mergeLine(line)
    gained += merged.gained
    for (let j = 0; j < 4; j++) {
      if (dir === 'left') next[i][j] = merged.out[j]
      if (dir === 'right') next[i][3 - j] = merged.out[j]
      if (dir === 'up') next[j][i] = merged.out[j]
      if (dir === 'down') next[3 - j][i] = merged.out[j]
    }
  }
  if (JSON.stringify(next) === JSON.stringify(old)) return
  grid.value = next
  score.value += gained
  if (score.value > best.value) {
    best.value = score.value
    uni.setStorageSync('mp_2048_best', best.value)
  }
  addRandom()
}

/**
 * 记录触摸起点
 * @param {Object} e 触摸事件
 * @returns {void}
 */
function onTouchStart(e) {
  startX = e.touches[0].clientX
  startY = e.touches[0].clientY
}

/**
 * 根据滑动方向执行移动
 * @param {Object} e 触摸事件
 * @returns {void}
 */
function onTouchEnd(e) {
  const dx = e.changedTouches[0].clientX - startX
  const dy = e.changedTouches[0].clientY - startY
  if (Math.max(Math.abs(dx), Math.abs(dy)) < 24) return
  move(Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'right' : 'left') : (dy > 0 ? 'down' : 'up'))
}

/**
 * 重新开局
 * @returns {void}
 */
function reset() {
  grid.value = [[0, 0, 0, 0], [0, 0, 0, 0], [0, 0, 0, 0], [0, 0, 0, 0]]
  score.value = 0
  addRandom()
  addRandom()
}

reset()
</script>

<style scoped lang="scss">
.game-box {
  padding: 10rpx;
}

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
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  color: #fff;
  font-size: 24rpx;
}

.board-2048 {
  width: 100%;
  padding: 14rpx;
  border-radius: 24rpx;
  background: rgba(8, 12, 30, 0.9);
  border: 1rpx solid rgba(140, 160, 255, 0.22);
}

.row-2048 {
  display: flex;
  gap: 12rpx;
  margin-bottom: 12rpx;
}

.row-2048:last-child {
  margin-bottom: 0;
}

.cell-2048 {
  flex: 1;
  height: 130rpx;
  border-radius: 16rpx;
  background: rgba(30, 38, 72, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  font-weight: 900;
  color: #eef1ff;
}

.cell-v-2 { background: #3b4378; }
.cell-v-4 { background: #4f5ba8; }
.cell-v-8 { background: #7c6bff; }
.cell-v-16 { background: #9b6bff; }
.cell-v-32 { background: #c86bff; }
.cell-v-64 { background: #ff6ec7; }
.cell-v-128 { background: #ff8b6b; }
.cell-v-256 { background: #f1b95a; color: #231404; }
.cell-v-512 { background: #fbe3a1; color: #231404; }
.cell-v-1024,
.cell-v-2048 { background: #4be3a0; color: #05251a; }

.game-tip {
  display: block;
  margin-top: 20rpx;
  text-align: center;
  font-size: 22rpx;
  color: #7b86b0;
}
</style>

<template>
  <view class="game-box">
    <view class="game-bar">
      <view class="score-pill"><text>步数 {{ steps }}</text></view>
      <view class="score-pill"><text>最佳 {{ best || '—' }}</text></view>
      <view class="reset-btn" @tap="reset"><text>重开</text></view>
    </view>
    <view class="memory-grid">
      <view v-for="(card, index) in cards" :key="index" class="memory-card"
        :class="{ 'memory-card--open': card.open || card.matched, 'memory-card--matched': card.matched }"
        @tap="flip(index)">
        <text>{{ card.open || card.matched ? card.icon : '?' }}</text>
      </view>
    </view>
    <text class="game-tip">翻开两张相同图案即可消除，用最少步数完成</text>
  </view>
</template>

<script setup>
/**
 * @file 记忆翻牌（小程序原生 view）
 * @desc 8 对图案，翻牌配对，最少步数本地保存
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'

const cards = ref([])
const steps = ref(0)
const best = ref(Number(uni.getStorageSync('mp_memory_best') || 0))
const ICONS = ['✦', '🌙', '🔥', '💎', '🍀', '🎵', '⚡', '🦋']
let first = -1
let locked = false

/**
 * 洗牌
 * @param {Array} list 原数组
 * @returns {Array} 洗牌结果
 */
function shuffle(list) {
  const arr = list.slice()
  for (let i = arr.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    const tmp = arr[i]
    arr[i] = arr[j]
    arr[j] = tmp
  }
  return arr
}

/**
 * 重新开局
 * @returns {void}
 */
function reset() {
  const deck = ICONS.concat(ICONS).map((icon) => ({ icon, open: false, matched: false }))
  cards.value = shuffle(deck)
  steps.value = 0
  first = -1
  locked = false
}

/**
 * 翻牌
 * @param {number} index 卡牌索引
 * @returns {void}
 */
function flip(index) {
  if (locked) return
  const card = cards.value[index]
  if (card.open || card.matched) return
  card.open = true
  if (first === -1) {
    first = index
    return
  }
  steps.value += 1
  const prev = cards.value[first]
  if (prev.icon === card.icon) {
    prev.matched = true
    card.matched = true
    first = -1
    if (cards.value.every((item) => item.matched)) {
      if (!best.value || steps.value < best.value) {
        best.value = steps.value
        uni.setStorageSync('mp_memory_best', best.value)
      }
      uni.showToast({ title: `全部配对！${steps.value} 步`, icon: 'success' })
    }
    return
  }
  locked = true
  setTimeout(() => {
    prev.open = false
    card.open = false
    first = -1
    locked = false
  }, 650)
}

reset()
</script>

<style scoped lang="scss">
.game-box { padding: 10rpx; }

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

.memory-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 14rpx;
}

.memory-card {
  width: calc(25% - 11rpx);
  height: 150rpx;
  border-radius: 20rpx;
  background: linear-gradient(135deg, #2b3464, #1a2144);
  border: 1rpx solid rgba(140, 160, 255, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 46rpx;
  color: #a99bff;
}

.memory-card--open {
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  color: #fff;
}

.memory-card--matched {
  background: rgba(75, 227, 160, 0.2);
  border-color: rgba(75, 227, 160, 0.55);
}

.game-tip {
  display: block;
  margin-top: 24rpx;
  text-align: center;
  font-size: 22rpx;
  color: #7b86b0;
}
</style>

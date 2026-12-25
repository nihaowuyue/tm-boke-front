<template>
  <div class="game-box">
    <div class="game-bar">
      <div class="game-score">步数 <strong>{{ steps }}</strong></div>
      <div class="game-score">用时 <strong>{{ seconds }}s</strong></div>
      <div class="game-score">最佳 <strong>{{ best || '—' }}</strong></div>
      <button type="button" class="game-btn" @click="init">重新开始</button>
    </div>
    <div class="memory-board">
      <button
        v-for="(card, index) in cards"
        :key="card.id"
        type="button"
        class="memory-card"
        :class="{ 'memory-card--flip': card.flipped || card.matched, 'memory-card--match': card.matched }"
        @click="flip(index)"
      >{{ card.flipped || card.matched ? card.symbol : '✧' }}</button>
    </div>
    <p class="game-tip">翻开两张相同的图案完成配对，用最少步数通关</p>
    <p v-if="won" class="game-win">✦ 全部配对完成，共 {{ steps }} 步！</p>
  </div>
</template>

<script setup>
/**
 * @file 记忆翻牌小游戏
 * @desc 4x4 共 8 对图案记忆配对，计步计时并记录最少步数
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { onMounted, onUnmounted, ref } from 'vue'

const SYMBOLS = ['✦', '◈', '☾', '☀', '❄', '🔥', '🍀', '⚡']
const BEST_KEY = 'game_memory_best'

const cards = ref([])
const steps = ref(0)
const seconds = ref(0)
const best = ref(Number(localStorage.getItem(BEST_KEY)) || 0)
const won = ref(false)
let first = -1
let second = -1
let locked = false
let flipTimer = 0
let clockTimer = 0

/** 重置牌局 */
function init() {
  clearTimeout(flipTimer)
  clearInterval(clockTimer)
  const deck = SYMBOLS.concat(SYMBOLS).map((symbol, id) => ({ id, symbol, flipped: false, matched: false }))
  for (let i = deck.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    const tmp = deck[i]
    deck[i] = deck[j]
    deck[j] = tmp
  }
  cards.value = deck
  steps.value = 0
  seconds.value = 0
  won.value = false
  first = -1
  second = -1
  locked = false
}

/**
 * 翻牌并处理配对
 * @param {number} index 卡牌序号
 * @returns {void}
 */
function flip(index) {
  const card = cards.value[index]
  if (locked || won.value || card.flipped || card.matched) return
  if (!clockTimer) clockTimer = setInterval(() => { seconds.value += 1 }, 1000)
  card.flipped = true
  if (first === -1) {
    first = index
    return
  }
  second = index
  steps.value += 1
  if (cards.value[first].symbol === card.symbol) {
    cards.value[first].matched = true
    card.matched = true
    first = -1
    second = -1
    if (cards.value.every((item) => item.matched)) {
      won.value = true
      clearInterval(clockTimer)
      clockTimer = 0
      if (!best.value || steps.value < best.value) {
        best.value = steps.value
        localStorage.setItem(BEST_KEY, String(best.value))
      }
    }
  } else {
    locked = true
    const a = first
    const b = second
    flipTimer = setTimeout(() => {
      cards.value[a].flipped = false
      cards.value[b].flipped = false
      first = -1
      second = -1
      locked = false
    }, 700)
  }
}

onMounted(init)
onUnmounted(() => {
  clearTimeout(flipTimer)
  clearInterval(clockTimer)
})
</script>

<style lang="scss" scoped>
.memory-board {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  max-width: 320px;
  margin: 0 auto;
  padding: 10px;
  border-radius: 16px;
  background: rgba(8, 10, 22, 0.9);
  border: 1px solid var(--game-border);
}

.memory-card {
  aspect-ratio: 1;
  border-radius: 10px;
  border: 1px solid var(--game-border);
  background: linear-gradient(145deg, rgba(124, 108, 255, 0.28), rgba(236, 72, 153, 0.14));
  color: var(--game-gold);
  font-family: inherit;
  font-size: 28px;
  cursor: pointer;
  transition: transform 0.25s, background 0.25s, box-shadow 0.25s;

  &:hover { transform: translateY(-2px); }
  &--flip {
    background: rgba(255, 255, 255, 0.08);
    color: #fff4dd;
    box-shadow: inset 0 0 18px rgba(230, 196, 122, 0.14);
  }
  &--match {
    border-color: rgba(124, 224, 195, 0.6);
    background: rgba(124, 224, 195, 0.14);
    color: #7ce0c3;
  }
}
</style>

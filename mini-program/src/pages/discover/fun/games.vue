<template>
  <view class="page-shell">
    <view class="page-head">
      <view>
        <text class="page-title">轻趣游戏厅</text>
        <text class="page-subtitle">纯前端 · 零依赖 · 不占内存</text>
      </view>
      <view v-if="activeGame" class="ma-btn-ghost" @tap="activeGame = ''">返回列表</view>
    </view>

    <view v-if="!activeGame" class="game-grid">
      <view v-for="game in GAMES" :key="game.key" class="game-card glass-card" @tap="activeGame = game.key">
        <view class="game-icon" :style="{ background: game.bg }"><text>{{ game.icon }}</text></view>
        <text class="game-name">{{ game.name }}</text>
        <text class="game-desc">{{ game.desc }}</text>
        <text class="game-start">开始游戏 ›</text>
      </view>
    </view>

    <view v-else class="game-stage glass-card">
      <Game2048 v-if="activeGame === '2048'" />
      <SnakeGame v-else-if="activeGame === 'snake'" />
      <Minesweeper v-else-if="activeGame === 'minesweeper'" />
      <MemoryMatch v-else-if="activeGame === 'memory'" />
    </view>
  </view>
</template>

<script setup>
/**
 * @file 轻趣游戏厅（分包）
 * @desc 四款原生 view 小游戏按需挂载，切换即销毁并清理定时器
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'
import Game2048 from './components/Game2048.vue'
import SnakeGame from './components/SnakeGame.vue'
import Minesweeper from './components/Minesweeper.vue'
import MemoryMatch from './components/MemoryMatch.vue'

const activeGame = ref('')
const GAMES = [
  { key: '2048', icon: '🔢', name: '2048', desc: '合并数字，冲击 2048', bg: 'linear-gradient(135deg,#f1b95a,#ff8b6b)' },
  { key: 'snake', icon: '🐍', name: '贪吃蛇', desc: '方向键操控，别撞墙', bg: 'linear-gradient(135deg,#4be3a0,#3bb8d4)' },
  { key: 'minesweeper', icon: '💣', name: '扫雷', desc: '9×9 排雷，首次必安全', bg: 'linear-gradient(135deg,#ff6ec7,#7c6bff)' },
  { key: 'memory', icon: '🃏', name: '记忆翻牌', desc: '8 对图案，比拼记忆', bg: 'linear-gradient(135deg,#48e5ff,#5b8cff)' }
]
</script>

<style scoped lang="scss">
.game-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.game-card {
  width: calc(50% - 10rpx);
  padding: 28rpx;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.game-icon {
  width: 88rpx;
  height: 88rpx;
  border-radius: 26rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 46rpx;
  color: #fff;
  margin-bottom: 8rpx;
}

.game-name { font-size: 30rpx; font-weight: 800; }
.game-desc { font-size: 22rpx; color: #7b86b0; }
.game-start { margin-top: 8rpx; font-size: 22rpx; color: #a99bff; font-weight: 700; }
.game-stage { padding: 16rpx; }
</style>

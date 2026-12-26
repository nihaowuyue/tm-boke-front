<template>
  <div class="page-shell games-page">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">轻趣游戏厅</h1>
      <span class="games-badge">零依赖 · 不占内存</span>
    </header>

    <div v-if="!activeGame" class="game-grid">
      <button v-for="game in GAMES" :key="game.key" type="button" class="game-card glass-card" @click="activeGame = game.key">
        <span class="game-icon" :style="{ background: game.bg }">{{ game.icon }}</span>
        <span class="game-name">{{ game.name }}</span>
        <span class="game-desc">{{ game.desc }}</span>
        <span class="game-start">开始游戏 ›</span>
      </button>
    </div>

    <template v-else>
      <button type="button" class="ma-btn-ghost back-list" @click="activeGame = ''">‹ 返回游戏列表</button>
      <div class="game-stage glass-card">
        <Game2048 v-if="activeGame === '2048'" />
        <SnakeGame v-else-if="activeGame === 'snake'" />
        <Minesweeper v-else-if="activeGame === 'minesweeper'" />
        <MemoryMatch v-else-if="activeGame === 'memory'" />
      </div>
    </template>
  </div>
</template>

<script setup>
/**
 * @file 移动端游戏厅
 * @desc 四款纯前端小游戏按需挂载，切换即销毁并清理定时器
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import Game2048 from './Game2048.vue'
import SnakeGame from './SnakeGame.vue'
import Minesweeper from './Minesweeper.vue'
import MemoryMatch from './MemoryMatch.vue'

const router = useRouter()
const activeGame = ref('')

const GAMES = [
  { key: '2048', icon: '🔢', name: '2048', desc: '合并数字，冲击 2048', bg: 'linear-gradient(135deg,#f1b95a,#ff8b6b)' },
  { key: 'snake', icon: '🐍', name: '贪吃蛇', desc: '方向键操控，别撞墙', bg: 'linear-gradient(135deg,#4be3a0,#3bb8d4)' },
  { key: 'minesweeper', icon: '💣', name: '扫雷', desc: '9×9 排雷，首次必安全', bg: 'linear-gradient(135deg,#ff6ec7,#7c6bff)' },
  { key: 'memory', icon: '🃏', name: '记忆翻牌', desc: '8 对图案，比拼记忆', bg: 'linear-gradient(135deg,#48e5ff,#5b8cff)' }
]
</script>

<style scoped lang="scss">
.games-page {
  padding-top: calc(env(safe-area-inset-top) + 10px);
}

.back-btn {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}

.games-badge {
  font-size: 10px;
  color: var(--ma-cyan);
  border: 1px solid rgba(72, 229, 255, 0.3);
  border-radius: 999px;
  padding: 3px 9px;
}

.game-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 11px;
}

.game-card {
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  cursor: pointer;
}

.game-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-bottom: 4px;
}

.game-name {
  font-size: 15px;
  font-weight: 800;
}

.game-desc {
  font-size: 11px;
  color: var(--ma-text-muted);
}

.game-start {
  margin-top: 6px;
  font-size: 11px;
  color: var(--ma-primary);
  font-weight: 700;
}

.back-list {
  margin-bottom: 12px;
}

.game-stage {
  padding: 10px;
  overflow-x: auto;
}
</style>

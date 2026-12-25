<template>
  <div class="games-page">
    <header class="games-hero">
      <span class="games-eyebrow">✦ MINI ARCADE · 轻趣一刻 ✦</span>
      <h1 class="games-title">轻趣<span>游戏厅</span></h1>
      <p class="games-sub">四款零依赖小游戏 · 即开即玩 · 切换即释放，不给浏览器添负担</p>
    </header>

    <div class="game-tabs">
      <button
        v-for="game in GAMES"
        :key="game.key"
        type="button"
        class="game-tab"
        :class="{ 'game-tab--active': activeKey === game.key }"
        @click="activeKey = game.key"
      >
        <span class="game-tab-icon">{{ game.icon }}</span>
        <span class="game-tab-text"><strong>{{ game.name }}</strong><small>{{ game.desc }}</small></span>
      </button>
    </div>

    <section class="game-panel">
      <Game2048 v-if="activeKey === '2048'" />
      <SnakeGame v-else-if="activeKey === 'snake'" />
      <Minesweeper v-else-if="activeKey === 'minesweeper'" />
      <MemoryMatch v-else />
    </section>
  </div>
</template>

<script setup>
/**
 * @file 轻趣游戏厅页面
 * @desc 聚合 2048、贪吃蛇、扫雷、记忆翻牌四款纯前端小游戏，按需挂载、零外部依赖
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { ref } from 'vue'
import Game2048 from './Game2048.vue'
import SnakeGame from './SnakeGame.vue'
import Minesweeper from './Minesweeper.vue'
import MemoryMatch from './MemoryMatch.vue'

/** 游戏清单 */
const GAMES = [
  { key: '2048', icon: '🔢', name: '2048', desc: '合并数字，冲击 2048' },
  { key: 'snake', icon: '🐍', name: '贪吃蛇', desc: '经典操控，别撞墙' },
  { key: 'minesweeper', icon: '💣', name: '扫雷', desc: '9×9 排雷，首次必安全' },
  { key: 'memory', icon: '🃏', name: '记忆翻牌', desc: '8 对图案，比拼记忆力' }
]

const activeKey = ref('2048')
</script>

<style lang="scss" scoped>
.games-page {
  --game-border: rgba(165, 161, 255, 0.28);
  --game-gold: #ffe6ae;
  --game-text: var(--blog-text-secondary);
  max-width: 900px;
  margin: 0 auto;
  padding: 12px 0 40px;
}

.games-hero {
  text-align: center;
  padding: 30px 20px 26px;
  margin-bottom: 22px;
  border-radius: var(--blog-radius-lg);
  border: 1px solid var(--blog-border);
  background:
    radial-gradient(circle at 20% 0%, rgba(124, 108, 255, 0.2), transparent 55%),
    radial-gradient(circle at 85% 100%, rgba(236, 72, 153, 0.14), transparent 50%),
    var(--blog-glass-bg);
  box-shadow: var(--blog-shadow-md), var(--blog-inset-hl);
}

.games-eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--blog-primary);
}

.games-title {
  margin: 10px 0 8px;
  font-size: clamp(30px, 5vw, 44px);
  font-weight: 900;
  color: var(--blog-text);
}

.games-title span {
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.games-sub {
  margin: 0;
  font-size: 13px;
  color: var(--blog-text-secondary);
}

.game-tabs {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 20px;
}

.game-tab {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px;
  border-radius: 16px;
  border: 1px solid var(--blog-border);
  background: var(--blog-glass-bg);
  box-shadow: var(--blog-shadow-sm), var(--blog-inset-hl);
  color: var(--blog-text);
  font-family: inherit;
  text-align: left;
  cursor: pointer;
  transition: transform 0.25s var(--blog-ease), border-color 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease);
}

.game-tab:hover {
  transform: translateY(-3px);
  border-color: var(--blog-border-strong);
}

.game-tab--active {
  border-color: var(--blog-border-strong);
  background: var(--blog-primary-soft);
  box-shadow: 0 8px 26px rgba(124, 108, 255, 0.2);
}

.game-tab-icon {
  font-size: 26px;
  line-height: 1;
}

.game-tab-text {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.game-tab-text strong {
  font-size: 14px;
}

.game-tab-text small {
  font-size: 11px;
  color: var(--blog-text-muted);
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.game-panel {
  padding: 24px;
  border-radius: var(--blog-radius-lg);
  border: 1px solid var(--blog-border);
  background: var(--blog-glass-bg);
  box-shadow: var(--blog-shadow-md), var(--blog-inset-hl);
}

@media (max-width: 720px) {
  .game-tabs { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .game-panel { padding: 16px 12px; }
}
</style>

<style lang="scss">
/* 四款小游戏共用的面板与按钮样式 */
.game-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
}

.game-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 12px;
  width: 100%;
  padding: 10px 14px;
  border-radius: 12px;
  border: 1px solid var(--game-border);
  background: rgba(8, 10, 22, 0.55);
}

.game-score {
  font-size: 12px;
  color: var(--game-text);

  strong {
    margin-left: 4px;
    font-size: 16px;
    font-variant-numeric: tabular-nums;
    color: var(--game-gold);
  }
}

.game-btn {
  padding: 7px 16px;
  border-radius: 999px;
  border: 1px solid var(--game-border);
  background: var(--blog-gradient);
  color: #fff;
  font-family: inherit;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--blog-shadow-glow);
  }
}

.game-tip {
  margin: 0;
  font-size: 12px;
  color: var(--game-text);
  text-align: center;
}

.game-over,
.game-win {
  margin: 0;
  font-size: 13px;
  font-weight: 700;
  text-align: center;
}

.game-over { color: #ff8fa3; }
.game-win { color: #7ce0c3; }
</style>

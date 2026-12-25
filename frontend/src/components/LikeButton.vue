<template>
  <button
    type="button"
    class="like-btn"
    :class="{ 'like-btn--active': liked, 'like-btn--compact': compact }"
    :title="liked ? '取消点赞' : '点赞这篇文章'"
    @click.stop="$emit('toggle')"
  >
    <span class="like-heart">♥</span>
    <span v-if="!compact" class="like-label">{{ liked ? '已点赞' : '点赞' }}</span>
    <span class="like-count">{{ count || 0 }}</span>
    <span v-if="liked" class="like-spark like-spark--a" />
    <span v-if="liked" class="like-spark like-spark--b" />
  </button>
</template>

<script setup>
/**
 * @file 炫酷点赞按钮
 * @desc 心形渐变发光点赞控件，已赞时心跳与光粒动效，支持详情页与列表紧凑两种形态
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
defineProps({
  /** 是否已点赞 */
  liked: { type: Boolean, default: false },
  /** 当前点赞数 */
  count: { type: [Number, String], default: 0 },
  /** 紧凑模式，用于列表卡片 */
  compact: { type: Boolean, default: false }
})

defineEmits(['toggle'])
</script>

<style lang="scss" scoped>
.like-btn {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 22px;
  border-radius: 999px;
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-glass-bg);
  color: var(--blog-text-secondary);
  font-family: inherit;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: var(--blog-shadow-sm), var(--blog-inset-hl);
  transition: transform 0.25s var(--blog-ease), border-color 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease), color 0.25s var(--blog-ease);
}

.like-btn:hover {
  transform: translateY(-3px);
  border-color: #f43f5e;
  color: #f43f5e;
}

.like-heart {
  font-size: 19px;
  line-height: 1;
  transition: transform 0.25s var(--blog-ease);
}

.like-count {
  padding: 2px 9px;
  border-radius: 999px;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-size: 12px;
  font-variant-numeric: tabular-nums;
  transition: background 0.25s, color 0.25s;
}

.like-btn--active {
  border-color: transparent;
  background: linear-gradient(120deg, #f43f5e, #ec4899 55%, #a855f7);
  color: #fff;
  box-shadow: 0 10px 30px rgba(244, 63, 94, 0.38);
}

.like-btn--active:hover {
  color: #fff;
  box-shadow: 0 14px 36px rgba(244, 63, 94, 0.5);
}

.like-btn--active .like-heart {
  animation: heart-pop 0.45s var(--blog-ease);
}

.like-btn--active .like-count {
  background: rgba(255, 255, 255, 0.22);
  color: #fff;
}

.like-spark {
  position: absolute;
  top: 50%;
  left: 18%;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #ffe6ae;
  pointer-events: none;
  animation: spark-fly 0.7s var(--blog-ease) forwards;
}

.like-spark--b {
  left: 26%;
  background: #ff9aa8;
  animation-delay: 0.08s;
}

.like-btn--compact {
  gap: 5px;
  padding: 5px 12px;
  font-size: 12px;
  box-shadow: none;
}

.like-btn--compact .like-heart {
  font-size: 14px;
}

.like-btn--compact .like-count {
  padding: 1px 6px;
  font-size: 11px;
}

@keyframes heart-pop {
  0% { transform: scale(1); }
  40% { transform: scale(1.45); }
  70% { transform: scale(0.9); }
  100% { transform: scale(1); }
}

@keyframes spark-fly {
  0% { opacity: 1; transform: translate(0, 0) scale(1); }
  100% { opacity: 0; transform: translate(10px, -18px) scale(0.2); }
}
</style>

<template>
  <article class="article-card glass-card" @click="router.push(`/article/${item.id}`)">
    <img v-if="item.cover" class="article-cover" :src="item.cover" alt="" loading="lazy" />
    <div class="article-body">
      <div class="article-top">
        <span class="article-cat">{{ item.categoryName || '未分类' }}</span>
        <span class="article-date">{{ formatDate(item.publishedAt || item.createTime) }}</span>
      </div>
      <h3 class="article-title">{{ item.title }}</h3>
      <p v-if="item.summary" class="article-summary">{{ item.summary }}</p>
      <div class="article-foot">
        <span>👁 {{ item.viewCount || 0 }}</span>
        <span>💬 {{ item.commentCount || 0 }}</span>
        <button type="button" class="like-pill" :class="{ 'like-pill--active': liked }" @click.stop="$emit('toggle', item)">
          ♥ {{ item.likeCount || 0 }}
        </button>
      </div>
    </div>
  </article>
</template>

<script setup>
/**
 * @file 文章卡片
 * @desc 列表与首页复用的文章卡片，支持点赞状态与紧凑展示
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { useRouter } from 'vue-router'
import { formatDate } from '@/utils/format'

defineProps({
  item: { type: Object, required: true },
  liked: { type: Boolean, default: false }
})

defineEmits(['toggle'])

const router = useRouter()
</script>

<style scoped lang="scss">
.article-card {
  overflow: hidden;
  margin-bottom: 12px;
  cursor: pointer;
  transition: transform 0.18s ease;
}

.article-card:active {
  transform: scale(0.99);
}

.article-cover {
  width: 100%;
  height: 150px;
  object-fit: cover;
}

.article-body {
  padding: 12px;
}

.article-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.article-cat {
  font-size: 10px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 8px;
  color: #fff;
  background: var(--ma-gradient);
}

.article-date {
  font-size: 10px;
  color: var(--ma-text-muted);
}

.article-title {
  font-size: 15px;
  font-weight: 700;
  line-height: 1.45;
  color: var(--ma-text);
}

.article-summary {
  margin-top: 5px;
  font-size: 12px;
  color: var(--ma-text-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-foot {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 10px;
  font-size: 11px;
  color: var(--ma-text-muted);
}

.like-pill {
  margin-left: auto;
  padding: 2px 10px;
  border-radius: 999px;
  border: 1px solid var(--ma-border);
  background: rgba(14, 19, 42, 0.7);
  color: var(--ma-text-sub);
  font-size: 11px;
  cursor: pointer;
}

.like-pill--active {
  border-color: rgba(255, 110, 199, 0.6);
  background: linear-gradient(135deg, rgba(255, 110, 199, 0.25), rgba(124, 107, 255, 0.25));
  color: #ff8ed2;
}
</style>

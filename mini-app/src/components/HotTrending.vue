<template>
  <section v-if="platforms.length" class="hot-wrap glass-card">
    <div class="hot-head">
      <div class="hot-title">
        <span class="live-dot" />
        <span>全网热搜</span>
        <span class="hot-sub">每 3 小时更新</span>
      </div>
      <span class="hot-more" @click="router.push('/discover/hot-search')">完整榜 ›</span>
    </div>

    <div class="platform-tabs">
      <button v-for="p in platforms" :key="p.key" type="button" class="platform-tab"
        :class="[`platform-tab--${p.key}`, { 'platform-tab--active': activeKey === p.key }]"
        @click="activeKey = p.key">
        {{ p.name }}
      </button>
    </div>

    <div class="podium">
      <a v-for="item in topThree" :key="item.rankNo" :href="item.url" target="_blank" rel="noopener noreferrer"
        class="podium-card" :class="`podium-card--rank${item.rankNo}`">
        <span class="podium-rank">{{ String(item.rankNo).padStart(2, '0') }}</span>
        <span class="podium-badge">{{ Number(item.rankNo) === 1 ? '✦ TOP 1' : `TOP ${item.rankNo}` }}</span>
        <p class="podium-title">{{ item.title }}</p>
        <span class="podium-hot">🔥 {{ item.hotValue || '热门' }}</span>
      </a>
    </div>

    <div class="rank-list">
      <a v-for="item in restItems" :key="item.rankNo" :href="item.url" target="_blank" rel="noopener noreferrer"
        class="rank-row">
        <span class="rank-index" :class="{ 'rank-index--hot': Number(item.rankNo) <= 6 }">{{ String(item.rankNo).padStart(2, '0') }}</span>
        <span class="rank-title">{{ item.title }}</span>
        <span class="rank-hot">{{ item.hotValue || '热' }}</span>
      </a>
    </div>
  </section>
</template>

<script setup>
/**
 * @file 移动端热搜榜
 * @desc Top3 奖牌卡 + 紧凑榜单 + 平台切换
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getHotSearch } from '@/api'

const props = defineProps({
  limit: { type: Number, default: 12 }
})

const router = useRouter()
const allItems = ref([])
const activeKey = ref('baidu')

const PLATFORM_ORDER = ['baidu', 'sohu', 'toutiao', 'sina']
const PLATFORM_NAMES = { baidu: '百度', sohu: '搜狐', toutiao: '头条', sina: '新浪' }

const platforms = computed(() => PLATFORM_ORDER
  .filter((key) => allItems.value.some((item) => item.platform === key))
  .map((key) => ({ key, name: PLATFORM_NAMES[key] })))

const currentItems = computed(() => {
  const list = allItems.value.filter((item) => item.platform === activeKey.value)
  return props.limit > 0 ? list.slice(0, props.limit) : list
})

const topThree = computed(() => [1, 2, 3]
  .map((rank) => currentItems.value.find((item) => Number(item.rankNo) === rank))
  .filter(Boolean))

const restItems = computed(() => currentItems.value.filter((item) => Number(item.rankNo) > 3))

onMounted(() => {
  getHotSearch().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '热搜加载失败')
      return
    }
    allItems.value = res.data?.items || []
    if (platforms.value.length && !platforms.value.some((p) => p.key === activeKey.value)) {
      activeKey.value = platforms.value[0].key
    }
  }).catch(() => {})
})
</script>

<style scoped lang="scss">
.hot-wrap {
  padding: 14px 12px;
  overflow: hidden;
}

.hot-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.hot-title {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 15px;
  font-weight: 800;
}

.live-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #ff5e8a;
  box-shadow: 0 0 10px #ff5e8a;
  animation: ma-pulse 1.6s infinite;
}

.hot-sub {
  font-size: 10px;
  font-weight: 500;
  color: var(--ma-text-muted);
}

.hot-more {
  font-size: 11px;
  color: var(--ma-primary);
  cursor: pointer;
}

.platform-tabs {
  display: flex;
  gap: 6px;
  margin-bottom: 12px;
  overflow-x: auto;
  scrollbar-width: none;
}

.platform-tabs::-webkit-scrollbar {
  display: none;
}

.platform-tab {
  flex: 1;
  min-width: 56px;
  height: 30px;
  border-radius: 10px;
  border: 1px solid var(--ma-border);
  background: rgba(14, 19, 42, 0.7);
  color: var(--ma-text-muted);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.platform-tab--baidu { --tab-color: #4f9dff; }
.platform-tab--sohu { --tab-color: #ff914d; }
.platform-tab--toutiao { --tab-color: #ff5c5c; }
.platform-tab--sina { --tab-color: #b46bff; }

.platform-tab--active {
  color: #fff;
  border-color: var(--tab-color, var(--ma-primary));
  background: linear-gradient(135deg, var(--tab-color, var(--ma-primary)), rgba(124, 107, 255, 0.6));
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.25);
}

.podium {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 7px;
  margin-bottom: 12px;
}

.podium-card {
  position: relative;
  min-height: 106px;
  padding: 10px 8px 8px;
  border-radius: 12px;
  border: 1px solid var(--ma-border);
  background: rgba(16, 22, 48, 0.85);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.podium-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--medal, linear-gradient(90deg, #7c6bff, #ff6ec7));
}

.podium-card--rank1 { --medal: linear-gradient(90deg, #fbe3a1, #f1b95a); }
.podium-card--rank2 { --medal: linear-gradient(90deg, #dfe8ff, #9fb4dc); }
.podium-card--rank3 { --medal: linear-gradient(90deg, #f0b98d, #c87b4e); }

.podium-rank {
  font-size: 20px;
  font-weight: 900;
  line-height: 1;
  background: var(--medal);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.podium-badge {
  font-size: 9px;
  font-weight: 700;
  color: var(--ma-gold);
  margin-top: 2px;
}

.podium-title {
  flex: 1;
  margin-top: 6px;
  font-size: 11px;
  line-height: 1.4;
  color: var(--ma-text);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.podium-hot {
  font-size: 9px;
  color: var(--ma-text-muted);
  margin-top: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-list {
  display: flex;
  flex-direction: column;
}

.rank-row {
  display: flex;
  align-items: center;
  gap: 9px;
  min-height: 36px;
  padding: 5px 2px;
  border-bottom: 1px solid rgba(140, 160, 255, 0.08);
}

.rank-row:last-child {
  border-bottom: none;
}

.rank-index {
  width: 24px;
  flex: none;
  font-size: 13px;
  font-weight: 800;
  color: var(--ma-text-muted);
  text-align: center;
}

.rank-index--hot {
  color: var(--ma-gold);
}

.rank-title {
  flex: 1;
  font-size: 12px;
  color: var(--ma-text-sub);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-hot {
  flex: none;
  font-size: 10px;
  color: var(--ma-text-muted);
  max-width: 64px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>

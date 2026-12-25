<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon
      title="仅采集各平台公开榜单前20条，每3小时自动更新一次；不登录、不绕过鉴权、不抓取用户隐私数据。" />

    <div class="toolbar-row">
      <el-button icon="Refresh" @click="loadData">刷新缓存</el-button>
    </div>

    <el-tabs v-model="activePlatform" class="platform-tabs">
      <el-tab-pane v-for="p in platforms" :key="p.key" :name="p.key">
        <template #label>
          <span>{{ p.name }}</span>
          <span v-if="fetchTimes[p.key]" class="tab-time">{{ fetchTimes[p.key] }}</span>
        </template>
      </el-tab-pane>
    </el-tabs>

    <el-table v-loading="loading" :data="currentItems" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="排名" width="80" align="center">
        <template #default="scope">
          <span class="rank-no" :class="rankClass(scope.$index + 1)">{{ scope.$index + 1 }}</span>
        </template>
      </el-table-column>
      <el-table-column label="标题" min-width="420" align="left">
        <template #default="scope">
          <a v-if="scope.row.url" :href="scope.row.url" target="_blank" rel="noopener" class="hot-link">{{ scope.row.title }}</a>
          <span v-else>{{ scope.row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column label="热度" min-width="120" align="center">
        <template #default="scope">{{ scope.row.hotValue || '-' }}</template>
      </el-table-column>
      <el-table-column label="采集时间" prop="fetchTime" min-width="170" align="center" />
    </el-table>
  </div>
</template>

<script setup name="BlogHotSearch">
/**
 * @file 公开热搜榜单
 * @desc 按平台展示后端每3小时缓存的公开热搜前20排行
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { getHotSearchList } from '@/api/blog/hotSearch'

/** 平台顺序与标识（与后端采集源一致） */
const platforms = [
  { key: 'baidu', name: '百度热搜' },
  { key: 'sohu', name: '搜狐热点' },
  { key: 'toutiao', name: '今日头条热榜' },
  { key: 'sina', name: '新浪新闻排行' }
]

const loading = ref(false)
const activePlatform = ref('baidu')
const allItems = ref([])
const fetchTimes = ref({})

const currentItems = computed(() => allItems.value.filter((item) => item.platform === activePlatform.value))

/** 加载后端缓存的热搜数据（不触发外部采集） */
function loadData() {
  loading.value = true
  getHotSearchList().then((res) => {
    allItems.value = res.data?.items || []
    fetchTimes.value = res.data?.fetchTimes || {}
  }).catch(() => {}).finally(() => {
    loading.value = false
  })
}

/** 前三名排名高亮样式类 */
function rankClass(rank) {
  if (rank <= 3) return 'rank-no--top' + rank
  return ''
}

onMounted(loadData)
</script>

<style lang="scss" scoped>
.toolbar-row {
  margin: 14px 0;
}

.platform-tabs {
  margin-bottom: 8px;
}

.tab-time {
  margin-left: 8px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.rank-no {
  display: inline-block;
  min-width: 24px;
  font-weight: 600;
}

.rank-no--top1 { color: #e14938; }
.rank-no--top2 { color: #e8872a; }
.rank-no--top3 { color: #d9a520; }

.hot-link {
  color: var(--el-color-primary);
  text-decoration: none;
}

.hot-link:hover {
  text-decoration: underline;
}
</style>

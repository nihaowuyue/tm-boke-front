<template>
  <div class="app-container dashboard-page">
    <div class="page-header">
      <div>
        <h3 class="page-title">博客数据看板</h3>
        <p class="page-desc">汇总门户实时业务数据，点击卡片下方快捷入口可直接进入对应管理页面</p>
      </div>
      <div class="header-actions">
        <el-button icon="Refresh" @click="loadSummary">刷新数据</el-button>
        <el-button type="primary" icon="EditPen" @click="goWrite" v-hasPermi="['blog:article:add']">写文章</el-button>
      </div>
    </div>

    <el-row :gutter="16" v-loading="loading">
      <el-col v-for="card in cards" :key="card.label" :xs="12" :sm="8" :md="6" class="stat-col">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :class="card.colorClass">{{ card.value }}</div>
          <div class="stat-tip">{{ card.tip }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="trend-card">
      <template #header>
        <div class="card-header">
          <span>近 7 日文章访问量趋势</span>
          <span class="trend-hint">仅统计去重后已发布文章的阅读上报</span>
        </div>
      </template>
      <svg v-if="trend.length" class="trend-svg" viewBox="0 0 700 220" role="img" aria-label="近7日访问趋势">
        <line x1="40" y1="180" x2="680" y2="180" class="axis-line" />
        <g v-for="(item, index) in trend" :key="item.day">
          <rect
            :x="60 + index * 90"
            :y="180 - barHeight(item.count)"
            width="48"
            :height="barHeight(item.count)"
            rx="4"
            class="bar-rect"
          />
          <text :x="84 + index * 90" :y="172 - barHeight(item.count)" text-anchor="middle" class="bar-value">{{ item.count }}</text>
          <text :x="84 + index * 90" :y="200" text-anchor="middle" class="axis-label">{{ shortDay(item.day) }}</text>
        </g>
      </svg>
      <el-empty v-else description="近 7 日暂无访问记录" :image-size="80" />
    </el-card>

    <div class="quick-links">
      <el-button @click="goPath('/blog/comment')">评论管理</el-button>
      <el-button @click="goPath('/blog/identity')">实名审核</el-button>
      <el-button @click="goPath('/blog/guestbook')">留言审核</el-button>
      <el-button @click="goPath('/blog/member')">会员管理</el-button>
      <el-button @click="goPath('/blog/config')">站点设置</el-button>
    </div>
  </div>
</template>

<script setup name="BlogDashboard">
/**
 * @file 博客数据看板
 * @desc 展示文章、会员、评论、实名与阅读量核心指标及近7日访问趋势图
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getDashboardSummary } from '@/api/blog/system'

const router = useRouter()
const loading = ref(false)
const summary = ref({})
const trend = ref([])

const cards = computed(() => {
  const s = summary.value || {}
  return [
    { label: '已发布文章', value: s.publishedCount ?? 0, tip: `共 ${s.articleCount ?? 0} 篇（含草稿/下线）`, colorClass: 'text-primary' },
    { label: '草稿文章', value: s.draftCount ?? 0, tip: '待编辑发布的草稿', colorClass: 'text-warning' },
    { label: '博客会员', value: s.userCount ?? 0, tip: '门户注册用户数', colorClass: 'text-primary' },
    { label: '累计阅读量', value: s.totalViews ?? 0, tip: '全部文章阅读数总和', colorClass: 'text-success' },
    { label: '有效评论数', value: s.commentCount ?? 0, tip: `其中已下架 ${s.takedownCommentCount ?? 0} 条`, colorClass: 'text-primary' },
    { label: '待审实名申请', value: s.pendingIdentityCount ?? 0, tip: '等待人工审核的实名认证', colorClass: 'text-danger' },
    { label: '待审留言', value: s.pendingGuestbookCount ?? 0, tip: '留言板待审核留言', colorClass: 'text-danger' },
    { label: '访问统计口径', value: '按日去重', tip: '同一访客当日阅读同篇计1次', colorClass: 'text-info' }
  ]
})

/**
 * 计算柱状图高度（最大映射到 140px）
 * @param {number|string} count 当日访问量
 * @returns {number} 像素高度
 */
function barHeight(count) {
  const maxCount = Math.max(...trend.value.map((item) => Number(item.count) || 0), 1)
  return Math.round(((Number(count) || 0) / maxCount) * 140)
}

/**
 * 截取日期字符串中的 MM-dd 显示
 * @param {string} day yyyy-MM-dd
 * @returns {string} 短日期
 */
function shortDay(day) {
  return day ? String(day).slice(5) : ''
}

/**
 * 加载看板数据
 * @returns {void}
 */
function loadSummary() {
  loading.value = true
  getDashboardSummary().then((res) => {
    summary.value = res.data?.summary || {}
    trend.value = res.data?.trend || []
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/**
 * 跳转到指定菜单页面
 * @param {string} path 目标路由
 * @returns {void}
 */
function goPath(path) {
  router.push(path)
}

/**
 * 跳转到新写文章页面
 * @returns {void}
 */
function goWrite() {
  router.push('/blog/article-edit/edit')
}

onMounted(loadSummary)
</script>

<style lang="scss" scoped>
.dashboard-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }
  .page-title {
    margin: 0 0 6px;
    font-size: 20px;
  }
  .page-desc {
    margin: 0;
    color: var(--el-text-color-secondary);
    font-size: 13px;
  }
  .stat-col {
    margin-bottom: 16px;
  }
  .stat-label {
    color: var(--el-text-color-secondary);
    font-size: 13px;
  }
  .stat-value {
    font-size: 28px;
    font-weight: 600;
    margin: 10px 0 6px;
  }
  .stat-tip {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }
  .text-primary { color: var(--el-color-primary); }
  .text-success { color: var(--el-color-success); }
  .text-warning { color: var(--el-color-warning); }
  .text-danger { color: var(--el-color-danger); }
  .text-info { color: var(--el-text-color-regular); }
  .trend-card {
    margin-bottom: 16px;
  }
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .trend-hint {
    font-size: 12px;
    color: var(--el-text-color-secondary);
  }
  .trend-svg {
    width: 100%;
    max-height: 230px;
    display: block;
  }
  .axis-line {
    stroke: var(--el-border-color);
    stroke-width: 1;
  }
  .bar-rect {
    fill: var(--el-color-primary);
    opacity: 0.82;
  }
  .bar-value {
    font-size: 13px;
    fill: var(--el-text-color-primary);
  }
  .axis-label {
    font-size: 12px;
    fill: var(--el-text-color-secondary);
  }
}
</style>

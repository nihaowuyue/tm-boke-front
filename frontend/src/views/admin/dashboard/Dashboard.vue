<template>
  <div class="admin-page">
    <h1 class="page-title">数据看板</h1>
    <p class="page-desc">文章、评论、用户、已下架数量、近期访问趋势与最近登录用户。</p>
    <div class="metric-grid">
      <div class="metric-card"><span>文章总数</span><strong>{{ data.articleCount || 0 }}</strong></div>
      <div class="metric-card"><span>已发布</span><strong>{{ data.publishedCount || 0 }}</strong></div>
      <div class="metric-card"><span>评论总数</span><strong>{{ data.commentCount || 0 }}</strong></div>
      <div class="metric-card"><span>已下架评论</span><strong>{{ data.pendingCommentCount || 0 }}</strong></div>
      <div class="metric-card"><span>用户总数</span><strong>{{ data.userCount || 0 }}</strong></div>
      <div class="metric-card"><span>待审实名</span><strong>{{ data.pendingIdentityCount || 0 }}</strong></div>
      <div class="metric-card"><span>累计阅读</span><strong>{{ data.totalViews || 0 }}</strong></div>
    </div>
    <div class="glass-card trend-box">
      <h3>近 7 日访问趋势</h3>
      <el-table :data="data.trend || []" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="day" label="日期" min-width="160" />
        <el-table-column prop="count" label="访问次数" min-width="120" />
      </el-table>
      <BaseEmptyState v-if="!(data.trend || []).length" description="暂无访问记录" />
    </div>
    <div class="glass-card trend-box">
      <h3>最近登录用户</h3>
      <el-table :data="loginLogs" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="username" label="用户名" min-width="140" />
        <el-table-column prop="ip" label="登录 IP" min-width="150" />
        <el-table-column prop="createTime" label="登录时间" min-width="170" />
        <el-table-column prop="status" label="结果" min-width="90">
          <template #default="{ row }">{{ row.status === 1 ? '成功' : '失败' }}</template>
        </el-table-column>
        <el-table-column prop="ua" label="设备信息" min-width="220" show-overflow-tooltip />
        <el-table-column prop="message" label="说明" min-width="160" show-overflow-tooltip />
      </el-table>
      <BaseEmptyState v-if="!loading && loginLogs.length === 0" description="暂无登录记录" />
    </div>
  </div>
</template>

<script setup>
/**
 * @file Dashboard 数据看板
 * @desc 展示站点核心指标与访问趋势
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getDashboard, getLogs } from '@/api/manageApi'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const data = reactive({})
const loginLogs = ref([])
const loading = ref(false)

onMounted(() => {
  loading.value = true
  getDashboard().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '加载看板失败'); return }
    Object.assign(data, res.data || {})
  }).catch(() => { ElMessage.error('加载看板失败') })

  getLogs('login').then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '加载登录记录失败'); return }
    loginLogs.value = res.data || []
  }).catch(() => { ElMessage.error('加载登录记录失败') }).finally(() => { loading.value = false })
})
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.metric-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); gap: 12px; margin-bottom: 20px; }
.metric-card { background: var(--muted, var(--blog-surface-2)); border-radius: 12px; padding: 16px; display: flex; flex-direction: column; gap: 6px; }
.metric-card span { font-size: 13px; color: var(--blog-text-secondary); }
.metric-card strong { font-size: 26px; font-weight: 500; color: var(--blog-primary); }
.trend-box { padding: 20px; }
.trend-box h3 { margin: 0 0 12px; }
</style>
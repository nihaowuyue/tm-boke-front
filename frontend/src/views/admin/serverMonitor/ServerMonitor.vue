<template>
  <div class="admin-page">
    <h1 class="page-title">服务器监控</h1>
    <p class="page-desc">实时查看页面访问流量与服务器 CPU、内存、磁盘、负载等性能信息。</p>

    <div class="toolbar glass-card">
      <div class="toolbar-left">
        <el-switch v-model="autoRefresh" active-text="自动刷新（5 秒）" @change="toggleAutoRefresh" />
        <span v-if="lastTime" class="last-time">上次更新：{{ formatDate(lastTime) }}</span>
      </div>
      <el-button :loading="loading" @click="fetchData">立即刷新</el-button>
    </div>

    <h3 class="section-title">访问流量</h3>
    <div class="metric-grid">
      <div class="metric-card"><span>今日 PV</span><strong>{{ traffic.todayPv || 0 }}</strong></div>
      <div class="metric-card"><span>今日 UV</span><strong>{{ traffic.todayUv || 0 }}</strong></div>
      <div class="metric-card"><span>近 1 小时访问</span><strong>{{ traffic.recentPv || 0 }}</strong></div>
      <div class="metric-card"><span>累计访问</span><strong>{{ traffic.totalPv || 0 }}</strong></div>
    </div>

    <h3 class="section-title">服务器性能</h3>
    <div class="perf-grid">
      <div class="glass-card perf-card">
        <div class="perf-label">CPU 使用率</div>
        <el-progress :percentage="system.cpuUsage || 0" :status="progressStatus(system.cpuUsage)" />
        <div class="perf-sub">{{ system.cpuCores || 0 }} 核 · 系统负载 {{ system.loadAverage || 0 }}</div>
      </div>
      <div class="glass-card perf-card">
        <div class="perf-label">内存使用率</div>
        <el-progress :percentage="system.memUsage || 0" :status="progressStatus(system.memUsage)" />
        <div class="perf-sub">{{ system.memUsedGb || 0 }} GB / {{ system.memTotalGb || 0 }} GB</div>
      </div>
      <div class="glass-card perf-card">
        <div class="perf-label">磁盘使用率（根分区）</div>
        <el-progress :percentage="system.diskUsage || 0" :status="progressStatus(system.diskUsage)" />
        <div class="perf-sub">{{ system.diskUsedGb || 0 }} GB / {{ system.diskTotalGb || 0 }} GB</div>
      </div>
      <div class="glass-card perf-card">
        <div class="perf-label">JVM 堆内存</div>
        <div class="jvm-value">{{ system.jvmUsedMb || 0 }} MB <span>/ {{ system.jvmMaxMb || 0 }} MB</span></div>
        <div class="perf-sub">运行 {{ uptimeText(system.uptimeSeconds) }}</div>
      </div>
    </div>

    <div class="glass-card info-box">
      <div class="info-item"><span>主机名</span><strong>{{ system.hostName || '—' }}</strong></div>
      <div class="info-item"><span>操作系统</span><strong>{{ system.osName || '—' }} {{ system.osArch || '' }}</strong></div>
      <div class="info-item"><span>时区</span><strong>{{ system.timeZone || '—' }}</strong></div>
      <div class="info-item"><span>启动时间</span><strong>{{ formatDate(system.startTime) || '—' }}</strong></div>
      <div class="info-item"><span>服务器时间</span><strong>{{ formatDate(system.serverTime) || '—' }}</strong></div>
    </div>

    <div class="glass-card table-box">
      <h3>近 7 日访问趋势</h3>
      <el-table :data="traffic.trend || []" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="day" label="日期" min-width="150" />
        <el-table-column prop="pv" label="访问量 PV" min-width="120" />
        <el-table-column prop="uv" label="访客数 UV" min-width="120" />
      </el-table>
      <BaseEmptyState v-if="!(traffic.trend || []).length" description="暂无访问趋势数据" />
    </div>

    <div class="glass-card table-box">
      <h3>热门页面 Top 10</h3>
      <el-table :data="traffic.topPaths || []" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="path" label="页面路径" min-width="220" />
        <el-table-column prop="pv" label="访问次数" min-width="120" />
      </el-table>
      <BaseEmptyState v-if="!(traffic.topPaths || []).length" description="暂无热门页面数据" />
    </div>

    <div class="glass-card table-box">
      <h3>最近访问记录</h3>
      <el-table :data="traffic.recentVisits || []" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="path" label="页面路径" min-width="200" />
        <el-table-column prop="ipHash" label="访客标识" min-width="140" show-overflow-tooltip />
        <el-table-column prop="ua" label="设备信息" min-width="240" show-overflow-tooltip />
        <el-table-column prop="createTime" label="访问时间" min-width="170">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
      </el-table>
      <BaseEmptyState v-if="!(traffic.recentVisits || []).length" description="暂无访问记录" />
    </div>
  </div>
</template>

<script setup>
/**
 * @file ServerMonitor 服务器监控
 * @desc 展示页面访问流量与服务器 CPU、内存、磁盘、负载等性能信息，支持自动刷新
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
import { onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getServerMonitor } from '@/api/manageApi'
import { formatDate } from '@/utils/format'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 自动刷新间隔，毫秒 */
const REFRESH_INTERVAL = 5000
/** 进度条告警阈值 */
const WARN_PERCENT = 60
const DANGER_PERCENT = 85

const traffic = reactive({})
const system = reactive({})
const loading = ref(false)
const autoRefresh = ref(true)
const lastTime = ref('')
let timer = null

onMounted(() => {
  fetchData()
  toggleAutoRefresh(true)
})

onUnmounted(() => {
  clearInterval(timer)
})

/** 拉取监控数据 */
function fetchData() {
  loading.value = true
  return getServerMonitor().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取监控数据失败')
      return
    }
    Object.assign(traffic, res.data?.traffic || {})
    Object.assign(system, res.data?.system || {})
    lastTime.value = new Date()
  }).catch(() => {
    ElMessage.error('获取监控数据失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 根据使用率返回进度条状态
 * @param {number} percent 使用率
 * @returns {string} el-progress status
 */
function progressStatus(percent) {
  if (percent >= DANGER_PERCENT) return 'exception'
  if (percent >= WARN_PERCENT) return 'warning'
  return 'success'
}

/**
 * 运行秒数转为可读文本
 * @param {number} seconds 运行秒数
 * @returns {string} 如「3 天 2 小时 10 分」
 */
function uptimeText(seconds) {
  if (!seconds) return '0 分'
  const days = Math.floor(seconds / 86400)
  const hours = Math.floor((seconds % 86400) / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const parts = []
  if (days) parts.push(`${days} 天`)
  if (hours) parts.push(`${hours} 小时`)
  parts.push(`${minutes} 分`)
  return parts.join(' ')
}

/**
 * 开关自动刷新
 * @param {boolean} enabled 是否开启
 * @returns {void}
 */
function toggleAutoRefresh(enabled) {
  clearInterval(timer)
  timer = null
  if (enabled) {
    timer = setInterval(fetchData, REFRESH_INTERVAL)
  }
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.toolbar { display: flex; align-items: center; justify-content: space-between; padding: 14px 20px; margin-bottom: 20px; }
.toolbar-left { display: flex; align-items: center; gap: 16px; }
.last-time { font-size: 12px; color: var(--blog-text-muted); }
.section-title { margin: 20px 0 12px; font-size: 16px; }
.metric-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); gap: 12px; }
.metric-card { background: var(--muted, var(--blog-surface-2)); border-radius: 12px; padding: 16px; display: flex; flex-direction: column; gap: 6px; }
.metric-card span { font-size: 13px; color: var(--blog-text-secondary); }
.metric-card strong { font-size: 26px; font-weight: 500; color: var(--blog-primary); }
.perf-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(230px, 1fr)); gap: 12px; }
.perf-card { padding: 16px 20px; }
.perf-label { font-size: 13px; color: var(--blog-text-secondary); margin-bottom: 10px; }
.perf-sub { font-size: 12px; color: var(--blog-text-muted); margin-top: 8px; }
.jvm-value { font-size: 22px; font-weight: 600; color: var(--blog-primary); }
.jvm-value span { font-size: 13px; font-weight: 400; color: var(--blog-text-muted); }
.info-box { display: flex; flex-wrap: wrap; gap: 24px; padding: 16px 20px; margin-top: 12px; }
.info-item { display: flex; flex-direction: column; gap: 4px; }
.info-item span { font-size: 12px; color: var(--blog-text-muted); }
.info-item strong { font-size: 13px; font-weight: 500; }
.table-box { padding: 20px; margin-top: 16px; }
.table-box h3 { margin: 0 0 12px; font-size: 16px; }
</style>
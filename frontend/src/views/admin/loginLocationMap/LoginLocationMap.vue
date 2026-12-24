<template>
  <div class="admin-page">
    <h1 class="page-title">登录地点分布</h1>
    <p class="page-desc">基于本地离线 IP 库解析登录 IP 的省市，在天地图上标记大概位置（市级中心坐标）。</p>

    <div class="toolbar glass-card">
      <el-alert
        v-if="!data.configured"
        class="toolbar-alert"
        title="未配置天地图 Key，地图暂不可显示"
        description="请在服务器环境变量 TIANDITU_TK 中配置天地图 Key（创建浏览器端应用，配置 Referer 白名单），重启后端后即可显示地图。下方 IP 列表仍可查看。"
        type="warning"
        :closable="false"
        show-icon
      />
      <span v-else class="configured-tip">已启用天地图底图，IP 省市由本地离线库解析</span>
      <el-button :loading="loading" @click="fetchData">刷新</el-button>
    </div>

    <div class="glass-card map-box">
      <div ref="mapRef" class="map-canvas" />
      <BaseEmptyState v-if="!data.configured" description="配置 Key 后显示地图" />
    </div>

    <div class="glass-card table-box">
      <h3>登录 IP 明细</h3>
      <el-table :data="data.items || []" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="ip" label="登录 IP" min-width="150" />
        <el-table-column label="大概位置" min-width="180">
          <template #default="{ row }">{{ locationText(row) }}</template>
        </el-table-column>
        <el-table-column prop="loginCount" label="登录次数" min-width="100" align="center" />
        <el-table-column prop="lastLoginTime" label="最后登录" min-width="170" />
        <el-table-column label="状态" min-width="130" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row)" effect="plain" round>{{ statusText(row) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <BaseEmptyState v-if="!loading && !(data.items || []).length" description="暂无登录记录" />
    </div>
  </div>
</template>

<script setup>
/**
 * @file LoginLocationMap 登录地点分布
 * @desc 基于本地离线 IP 库解析登录 IP，在天地图上标记市级大概位置并展示登录 IP 明细
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 2.0.0
 */
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getLoginLocations } from '@/api/manageApi'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 默认地图中心（中国中部）与缩放级别 */
const DEFAULT_CENTER = [105.0, 35.0]
const DEFAULT_ZOOM = 4

const data = reactive({ configured: false, mapKey: '', items: [] })
const loading = ref(false)
const mapRef = ref(null)
let map = null

onMounted(fetchData)
onBeforeUnmount(destroyMap)

/** 拉取登录地点数据并渲染地图 */
function fetchData() {
  loading.value = true
  return getLoginLocations().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取登录地点失败')
      return
    }
    Object.assign(data, res.data || {})
    if (data.configured) {
      nextTick(() => renderMap())
    } else {
      destroyMap()
    }
  }).catch(() => {
    ElMessage.error('获取登录地点失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 动态加载天地图 JS API 4.0，Key 由后端下发，前端不内置任何密钥
 * @param {string} key 天地图 Key
 * @returns {Promise<Object>} T 全局对象
 */
function loadMapSdk(key) {
  if (window.T) return Promise.resolve(window.T)
  return new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.src = `https://api.tianditu.gov.cn/api?v=4.0&tk=${encodeURIComponent(key)}`
    script.onload = () => window.T ? resolve(window.T) : reject(new Error('地图 SDK 初始化失败'))
    script.onerror = () => reject(new Error('地图 SDK 加载失败'))
    document.head.appendChild(script)
  })
}

/** 初始化或刷新地图与标记 */
function renderMap() {
  if (!mapRef.value) return
  loadMapSdk(data.mapKey).then((T) => {
    destroyMap()
    const key = encodeURIComponent(data.mapKey)
    const vecLayer = new T.TileLayer(`https://t{0-7}.tianditu.gov.cn/vec_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=vec&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${key}`, { minZoom: 1, maxZoom: 18 })
    const cvaLayer = new T.TileLayer(`https://t{0-7}.tianditu.gov.cn/cva_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=cva&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${key}`, { minZoom: 1, maxZoom: 18 })

    map = new T.Map(mapRef.value)
    map.addLayer(vecLayer)
    map.addLayer(cvaLayer)

    const points = (data.items || []).filter((item) => item.located && item.lat != null && item.lng != null)
    const first = points[0]
    map.centerAndZoom(
      new T.LngLat(first ? first.lng : DEFAULT_CENTER[0], first ? first.lat : DEFAULT_CENTER[1]),
      DEFAULT_ZOOM
    )

    points.forEach((item) => {
      const marker = new T.Marker(new T.LngLat(item.lng, item.lat))
      map.addOverLay(marker)
      const infoWin = new T.InfoWindow(buildInfoHtml(item))
      marker.addEventListener('click', () => {
        marker.openInfoWindow(infoWin)
      })
    })
  }).catch(() => {
    ElMessage.error('地图加载失败，请检查天地图 Key 与 Referer 白名单配置')
  })
}

/** 清空地图覆盖物与实例 */
function destroyMap() {
  if (map) {
    try {
      map.clearOverLays()
    } catch (e) {
      // 忽略清理异常
    }
    map = null
  }
  if (mapRef.value) {
    mapRef.value.innerHTML = ''
  }
}

/**
 * 拼接位置文案
 * @param {Object} row 登录记录
 * @returns {string} 省市区或原因
 */
function locationText(row) {
  if (!row.located) return row.reason || '未定位'
  return [row.nation, row.province, row.city].filter(Boolean).join(' / ')
}

/**
 * 状态标签类型
 * @param {Object} row 登录记录
 * @returns {string} el-tag type
 */
function statusTag(row) {
  if (row.located) return 'success'
  if (row.reason === '本地或内网地址') return 'info'
  if (row.reason === '未配置天地图 Key') return 'warning'
  return 'danger'
}

/**
 * 状态文案
 * @param {Object} row 登录记录
 * @returns {string} 文案
 */
function statusText(row) {
  if (row.located) return '已定位'
  if (row.reason === '本地或内网地址') return '本地/内网'
  if (row.reason === '未配置天地图 Key') return '未配置 Key'
  return '暂无坐标'
}

/**
 * 构造 InfoWindow 内容，对展示字段做 HTML 转义
 * @param {Object} item 登录记录
 * @returns {string} HTML 字符串
 */
function buildInfoHtml(item) {
  const escape = (v) => String(v == null ? '' : v).replace(/[&<>"']/g, (c) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[c]))
  return '<div class="map-info-window">'
    + '<div><b>' + escape(item.username || '未知用户') + '</b> · ' + escape(item.ip || '') + '</div>'
    + '<div>' + escape(locationText(item)) + '</div>'
    + '<div>登录 ' + escape(item.loginCount || 0) + ' 次 · ' + escape(item.lastLoginTime || '') + '</div>'
    + '</div>'
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.toolbar { display: flex; align-items: center; justify-content: space-between; gap: 16px; padding: 14px 20px; margin-bottom: 16px; }
.toolbar-alert { flex: 1; }
.configured-tip { font-size: 13px; color: var(--blog-text-secondary); }
.map-box { padding: 12px; position: relative; }
.map-canvas { width: 100%; height: 460px; border-radius: 8px; overflow: hidden; }
.table-box { padding: 20px; margin-top: 16px; }
.table-box h3 { margin: 0 0 12px; font-size: 16px; }
</style>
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

    <div class="stat-row">
      <div class="stat-card glass-card">
        <span class="stat-label">覆盖城市</span>
        <div class="stat-num">{{ stats.cityCount }}<small>个</small></div>
      </div>
      <div class="stat-card glass-card">
        <span class="stat-label">定位 IP</span>
        <div class="stat-num">{{ stats.ipCount }}<small>个</small></div>
      </div>
      <div class="stat-card glass-card">
        <span class="stat-label">累计登录</span>
        <div class="stat-num">{{ stats.totalLogins }}<small>次</small></div>
      </div>
      <div class="stat-card glass-card">
        <span class="stat-label">最近登录</span>
        <div class="stat-num stat-num-time">{{ stats.latest }}</div>
      </div>
    </div>

    <div class="glass-card map-box">
      <div class="map-head">
        <span class="map-live"><i class="live-dot" />LIVE 登录监控</span>
        <div class="map-switch">
          <button type="button" :class="['switch-btn', { active: baseLayer === 'vec' }]" @click="switchBase('vec')">矢量</button>
          <button type="button" :class="['switch-btn', { active: baseLayer === 'img' }]" @click="switchBase('img')">影像</button>
        </div>
      </div>
      <div :class="['map-stage', { 'is-dark': appStore.darkMode, 'is-vector': baseLayer === 'vec' }]">
        <div ref="mapRef" class="map-canvas" />
        <span class="map-corner tl" /><span class="map-corner tr" />
        <span class="map-corner bl" /><span class="map-corner br" />
        <div class="map-scan" />
        <BaseEmptyState v-if="!data.configured" description="配置 Key 后显示地图" />
      </div>
      <div class="map-legend">
        <span><i class="legend-dot tier-0" />1 次以内</span>
        <span><i class="legend-dot tier-1" />2~4 次</span>
        <span><i class="legend-dot tier-2" />5 次及以上</span>
        <span class="legend-hint">点击标记或表格行查看位置</span>
      </div>
    </div>

    <div class="glass-card table-box">
      <h3>登录 IP 明细</h3>
      <el-table :data="data.items || []" v-loading="loading" :header-cell-style="{ textAlign: 'center' }" @row-click="focusRow">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="ip" label="登录 IP" min-width="150" />
        <el-table-column label="大概位置" min-width="240">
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
 * @desc 基于本地离线 IP 库解析登录 IP，在天地图上以脉冲光点标记市级大概位置并展示登录 IP 明细
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 3.0.0
 */
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getLoginLocations } from '@/api/manageApi'
import { useAppStore } from '@/store/app'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const appStore = useAppStore()

/** 默认地图中心（中国中部）与缩放级别 */
const DEFAULT_CENTER = [105.0, 35.0]
const DEFAULT_ZOOM = 4
/** 三个活跃度档位的配色，对应登录次数 1 / 2~4 / 5+ */
const TIER_COLORS = ['#4dd8e6', '#a5a1ff', '#ff6bab']
/** 标记图标尺寸与锚点 */
const ICON_SIZE = 60

const data = reactive({ configured: false, mapKey: '', items: [] })
const loading = ref(false)
const baseLayer = ref('vec')
const mapRef = ref(null)
let map = null
/** 按 IP 保存标记与信息窗，供表格行点击联动 */
const markerByIp = new Map()

/** 统计卡片数据，由登录 IP 明细实时汇总 */
const stats = computed(() => {
  const cities = new Set()
  let ipCount = 0
  let totalLogins = 0
  let latest = ''
  for (const item of data.items || []) {
    if (!item.located) continue
    ipCount++
    const city = [item.province, item.city].filter(Boolean).join('/')
    if (city) cities.add(city)
    totalLogins += Number(item.loginCount) || 0
    if (item.lastLoginTime && item.lastLoginTime > latest) latest = item.lastLoginTime
  }
  return { cityCount: cities.size, ipCount, totalLogins, latest: latest || '--' }
})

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

/** 切换矢量 / 影像底图 */
function switchBase(layer) {
  if (baseLayer.value === layer) return
  baseLayer.value = layer
  if (data.configured) renderMap()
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

/**
 * 拼接天地图 WMTS 瓦片地址
 * @param {string} layerCode 图层编码 vec / cva / img / cia
 * @param {string} key 天地图 Key
 * @returns {string} 瓦片 URL 模板
 */
function tileUrl(layerCode, key) {
  const k = encodeURIComponent(key)
  return `https://t{0-7}.tianditu.gov.cn/${layerCode}_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=${layerCode}&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${k}`
}

/**
 * 按登录次数返回活跃度档位 0 / 1 / 2
 * @param {number} count 登录次数
 * @returns {number} 档位
 */
function tierOf(count) {
  if (count >= 5) return 2
  if (count >= 2) return 1
  return 0
}

/**
 * 生成带呼吸扩散光圈的脉冲标记图标，纯 SVG 动画无需外部依赖
 * @param {number} count 登录次数
 * @returns {string} SVG data URI
 */
function pulseIcon(count) {
  const tier = tierOf(count)
  const color = TIER_COLORS[tier]
  const half = ICON_SIZE / 2
  const maxR = 16 + tier * 5
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${ICON_SIZE}" height="${ICON_SIZE}" viewBox="0 0 ${ICON_SIZE} ${ICON_SIZE}">`
    + `<circle cx="${half}" cy="${half}" r="${maxR}" fill="${color}" opacity="0.18"/>`
    + `<circle cx="${half}" cy="${half}" r="6" fill="none" stroke="${color}" stroke-width="2">`
    + `<animate attributeName="r" values="6;${maxR}" dur="2.2s" repeatCount="indefinite"/>`
    + `<animate attributeName="opacity" values="0.9;0" dur="2.2s" repeatCount="indefinite"/>`
    + `</circle>`
    + `<circle cx="${half}" cy="${half}" r="6" fill="${color}"/>`
    + `<circle cx="${half}" cy="${half}" r="2.5" fill="#fff"/>`
    + '</svg>'
  return 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(svg)
}

/** 初始化或刷新地图、辐射连线、活跃度光圈与脉冲标记 */
function renderMap() {
  if (!mapRef.value) return
  loadMapSdk(data.mapKey).then((T) => {
    destroyMap()
    const key = data.mapKey
    const isImage = baseLayer.value === 'img'
    const base = new T.TileLayer(tileUrl(isImage ? 'img' : 'vec', key), { minZoom: 1, maxZoom: 18 })
    const label = new T.TileLayer(tileUrl(isImage ? 'cia' : 'cva', key), { minZoom: 1, maxZoom: 18 })

    map = new T.Map(mapRef.value)
    map.addLayer(base)
    map.addLayer(label)

    const points = (data.items || []).filter((item) => item.located && item.lat != null && item.lng != null)
    const first = points[0]
    map.centerAndZoom(
      new T.LngLat(first ? first.lng : DEFAULT_CENTER[0], first ? first.lat : DEFAULT_CENTER[1]),
      DEFAULT_ZOOM
    )

    const anchor = new T.LngLat(DEFAULT_CENTER[0], DEFAULT_CENTER[1])
    points.forEach((item) => {
      const pos = new T.LngLat(item.lng, item.lat)
      const tier = tierOf(item.loginCount || 0)
      const color = TIER_COLORS[tier]
      map.addOverLay(new T.Polyline([anchor, pos], { color, weight: 1, opacity: 0.45, lineStyle: 'dashed' }))
      map.addOverLay(new T.Circle(pos, 22000 + tier * 14000, {
        color, weight: 1, opacity: 0.5, fillColor: color, fillOpacity: 0.12
      }))

      const icon = new T.Icon({
        iconUrl: pulseIcon(item.loginCount || 0),
        iconSize: new T.Point(ICON_SIZE, ICON_SIZE),
        iconAnchor: new T.Point(ICON_SIZE / 2, ICON_SIZE / 2)
      })
      const marker = new T.Marker(pos, { icon })
      const infoWin = new T.InfoWindow(buildInfoHtml(item))
      marker.addEventListener('click', () => marker.openInfoWindow(infoWin))
      map.addOverLay(marker)
      markerByIp.set(item.ip, { marker, infoWin, pos })
    })
  }).catch(() => {
    ElMessage.error('地图加载失败，请检查天地图 Key 与 Referer 白名单配置')
  })
}

/** 点击表格行，地图定位到该登录点并弹出信息窗 */
function focusRow(row) {
  if (!map || !row.located || row.lat == null || row.lng == null) return
  const entry = markerByIp.get(row.ip)
  if (!entry) return
  map.panTo(entry.pos)
  entry.marker.openInfoWindow(entry.infoWin)
}

/** 清空地图覆盖物与实例 */
function destroyMap() {
  markerByIp.clear()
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
 * 拼接完整中文地址，直辖市不重复省市，附运营商
 * @param {Object} row 登录记录
 * @returns {string} 中文地址或原因
 */
function locationText(row) {
  if (!row.located) return row.reason || '未定位'
  const parts = [row.nation, row.province]
  if (row.city && row.city !== row.province) parts.push(row.city)
  const addr = parts.filter(Boolean).join('')
  return row.isp ? addr + ' · ' + row.isp : addr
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

.stat-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 16px; }
.stat-card { padding: 16px 20px; position: relative; overflow: hidden; }
.stat-card::after {
  content: ''; position: absolute; inset: 0 0 auto 0; height: 2px;
  background: var(--blog-gradient-cool); opacity: 0.8;
}
.stat-label { font-size: 12px; color: var(--blog-text-secondary); letter-spacing: 0.5px; }
.stat-num { font-size: 26px; font-weight: 700; margin-top: 6px; line-height: 1.2; }
.stat-num small { font-size: 12px; font-weight: 400; color: var(--blog-text-secondary); margin-left: 4px; }
.stat-num-time { font-size: 15px; line-height: 34px; }

.map-box { padding: 14px; }
.map-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.map-live {
  display: inline-flex; align-items: center; gap: 8px; font-size: 12px; font-weight: 600;
  letter-spacing: 1px; color: var(--blog-accent);
}
.live-dot {
  width: 8px; height: 8px; border-radius: 50%; background: var(--blog-accent);
  box-shadow: 0 0 0 0 rgba(77, 216, 230, 0.7); animation: live-pulse 2s infinite;
}
@keyframes live-pulse {
  70% { box-shadow: 0 0 0 10px rgba(77, 216, 230, 0); }
  100% { box-shadow: 0 0 0 0 rgba(77, 216, 230, 0); }
}
.map-switch { display: inline-flex; gap: 4px; padding: 3px; border-radius: 8px; background: var(--blog-surface-2); }
.switch-btn {
  border: 0; background: transparent; color: var(--blog-text-secondary);
  padding: 4px 14px; font-size: 12px; border-radius: 6px; cursor: pointer;
}
.switch-btn.active { background: var(--blog-primary); color: #fff; font-weight: 600; }

.map-stage { position: relative; height: 460px; border-radius: 10px; overflow: hidden; }
.map-canvas { width: 100%; height: 100%; }
/* 暗色主题仅对天地图瓦片施加滤镜，脉冲标记、光圈与连线不受影响 */
.map-stage.is-dark.is-vector :deep(.tdt-tile) {
  filter: invert(1) hue-rotate(180deg) brightness(0.85) contrast(0.9);
}
.map-stage.is-dark:not(.is-vector) :deep(.tdt-tile) {
  filter: brightness(0.62) contrast(1.05);
}
.map-corner { position: absolute; width: 16px; height: 16px; border-color: var(--blog-accent); opacity: 0.8; pointer-events: none; }
.map-corner.tl { top: 8px; left: 8px; border-top: 2px solid; border-left: 2px solid; }
.map-corner.tr { top: 8px; right: 8px; border-top: 2px solid; border-right: 2px solid; }
.map-corner.bl { bottom: 8px; left: 8px; border-bottom: 2px solid; border-left: 2px solid; }
.map-corner.br { bottom: 8px; right: 8px; border-bottom: 2px solid; border-right: 2px solid; }
.map-scan {
  position: absolute; top: 0; left: 0; right: 0; height: 60px; pointer-events: none;
  background: linear-gradient(180deg, rgba(77, 216, 230, 0.16), transparent);
  animation: map-scan 6s linear infinite;
}
@keyframes map-scan {
  0% { transform: translateY(-60px); }
  100% { transform: translateY(520px); }
}

.map-legend { display: flex; align-items: center; gap: 18px; margin-top: 10px; font-size: 12px; color: var(--blog-text-secondary); }
.legend-dot { display: inline-block; width: 8px; height: 8px; border-radius: 50%; margin-right: 6px; }
.legend-dot.tier-0 { background: #4dd8e6; box-shadow: 0 0 8px #4dd8e6; }
.legend-dot.tier-1 { background: #a5a1ff; box-shadow: 0 0 8px #a5a1ff; }
.legend-dot.tier-2 { background: #ff6bab; box-shadow: 0 0 8px #ff6bab; }
.legend-hint { margin-left: auto; opacity: 0.75; }

.table-box { padding: 20px; margin-top: 16px; }
.table-box h3 { margin: 0 0 12px; font-size: 16px; }
:deep(.el-table__row) { cursor: pointer; }
</style>

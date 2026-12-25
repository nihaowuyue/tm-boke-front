<template>
  <div class="app-container login-map-page">
    <el-alert
      v-if="!data.configured"
      class="map-tip-alert"
      title="未配置天地图 Key，地图暂不可显示"
      description="请在若依后端环境变量 TIANDITU_TK 中配置天地图 Key（浏览器端应用，Referer 白名单加入当前站点域名），重启后刷新即可。下方 IP 列表仍可查看。"
      type="warning"
      :closable="false"
      show-icon
    />

    <div class="stat-row">
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">覆盖城市</div>
        <div class="stat-num">{{ stats.cityCount }}<span class="stat-unit">个</span></div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">定位 IP</div>
        <div class="stat-num">{{ stats.ipCount }}<span class="stat-unit">个</span></div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">累计登录</div>
        <div class="stat-num">{{ stats.totalLogins }}<span class="stat-unit">次</span></div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">最近登录</div>
        <div class="stat-time">{{ stats.latest }}</div>
      </el-card>
    </div>

    <el-card shadow="never" class="map-card">
      <template #header>
        <div class="map-head">
          <span class="map-live"><i class="live-dot" />LIVE 登录地点分布监控</span>
          <div class="map-actions">
            <span class="legend-inline"><i class="legend-dot tier-0" />1 次以内</span>
            <span class="legend-inline"><i class="legend-dot tier-1" />2~4 次</span>
            <span class="legend-inline"><i class="legend-dot tier-2" />5 次及以上</span>
            <div class="map-switch">
              <button type="button" :class="['switch-btn', { active: baseLayer === 'vec' }]" @click="switchBase('vec')">矢量</button>
              <button type="button" :class="['switch-btn', { active: baseLayer === 'img' }]" @click="switchBase('img')">影像</button>
            </div>
            <el-button :loading="loading" icon="Refresh" @click="fetchData">刷新</el-button>
          </div>
        </div>
      </template>
      <div :class="['map-stage', { 'is-dark': settingsStore.isDark, 'is-vector': baseLayer === 'vec' }]">
        <div ref="mapRef" class="map-canvas" />
        <div v-if="!data.configured" class="map-empty">
          <el-empty description="配置天地图 Key 后显示地图" :image-size="100" />
        </div>
      </div>
      <div class="map-legend">
        <span>基于本地离线 IP 库解析省市中心坐标</span>
        <span class="legend-hint">点击地图脉冲点或下方表格行可定位查看详情</span>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <template #header>
        <span>登录 IP 明细</span>
      </template>
      <el-table
        v-loading="loading"
        :data="data.items"
        :header-cell-style="{ textAlign: 'center' }"
        @row-click="focusRow"
      >
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="ip" label="登录 IP" min-width="150" />
        <el-table-column label="大概位置" min-width="240">
          <template #default="{ row }">{{ locationText(row) }}</template>
        </el-table-column>
        <el-table-column prop="loginCount" label="登录次数" min-width="100" align="center" />
        <el-table-column prop="lastLoginTime" label="最后登录" min-width="170" />
        <el-table-column label="状态" min-width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row)" effect="plain" round>{{ statusText(row) }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !data.items.length" description="暂无登录记录" :image-size="80" />
    </el-card>
  </div>
</template>

<script setup name="BlogLoginMap">
/**
 * @file BlogLoginMap 登录地点分布
 * @desc 基于门户本地离线 IP 库解析登录 IP 省市，在天地图上以脉冲光点、辐射虚线与光圈标记并联动 IP 明细表
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import useSettingsStore from '@/store/modules/settings'
import { getLoginLocations } from '@/api/blog/system'

const settingsStore = useSettingsStore()

/** 默认地图中心（中国中部）与缩放级别 */
const DEFAULT_CENTER = [105.0, 35.0]
const DEFAULT_ZOOM = 4
/** 三个活跃度档位配色：1 次 / 2~4 次 / 5 次及以上 */
const TIER_COLORS = ['#4dd8e6', '#a5a1ff', '#ff6bab']
/** 脉冲标记图标尺寸与锚点 */
const ICON_SIZE = 60

const data = reactive({ configured: false, mapKey: '', items: [] })
const loading = ref(false)
const baseLayer = ref('vec')
const mapRef = ref(null)
let map = null
/** 按 IP 缓存标记与信息窗，供表格行点击定位联动 */
const markerByIp = new Map()

/** 顶部统计卡片数据，由当前 IP 明细实时汇总 */
const stats = computed(() => {
  const cities = new Set()
  let ipCount = 0
  let totalLogins = 0
  let latest = ''
  for (const item of data.items) {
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

/**
 * 拉取登录地点数据并渲染地图
 * @returns {Promise}
 */
function fetchData() {
  loading.value = true
  return getLoginLocations().then((res) => {
    Object.assign(data, res.data || {})
    if (data.configured) {
      nextTick(() => renderMap())
    } else {
      destroyMap()
    }
  }).catch(() => {
    ElMessage.error('获取登录地点数据失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 切换矢量 / 影像底图
 * @param {string} layer vec 或 img
 */
function switchBase(layer) {
  if (baseLayer.value === layer) return
  baseLayer.value = layer
  if (data.configured) renderMap()
}

/**
 * 动态加载天地图 JS API 4.0，Key 由后端接口下发，前端不内置密钥
 * @param {string} key 天地图 Key
 * @returns {Promise<Object>} 天地图全局 T 对象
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
 * 按登录次数划分活跃度档位 0 / 1 / 2
 * @param {number} count 登录次数
 * @returns {number} 档位序号
 */
function tierOf(count) {
  if (count >= 5) return 2
  if (count >= 2) return 1
  return 0
}

/**
 * 生成带呼吸扩散光圈的 SVG 脉冲标记图标，不依赖外部图片资源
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

/** 初始化或刷新天地图、辐射虚线、光圈与脉冲标记 */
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

    const points = data.items.filter((item) => item.located && item.lat != null && item.lng != null)
    map.centerAndZoom(new T.LngLat(DEFAULT_CENTER[0], DEFAULT_CENTER[1]), DEFAULT_ZOOM)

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
    ElMessage.error('天地图加载失败，请检查 Key 与 Referer 白名单配置')
  })
}

/**
 * 点击表格行，地图定位到该登录点并弹出信息窗
 * @param {object} row 登录记录
 */
function focusRow(row) {
  if (!map || !row.located || row.lat == null || row.lng == null) return
  const entry = markerByIp.get(row.ip)
  if (!entry) return
  map.panTo(entry.pos)
  entry.marker.openInfoWindow(entry.infoWin)
}

/** 清空地图覆盖物与实例引用 */
function destroyMap() {
  markerByIp.clear()
  if (map) {
    try {
      map.clearOverLays()
    } catch (e) {
      // 清理旧地图实例时忽略覆盖物异常
    }
    map = null
  }
  if (mapRef.value) {
    mapRef.value.innerHTML = ''
  }
}

/**
 * 拼接完整中文地址，直辖市不重复省市并附运营商
 * @param {object} row 登录记录
 * @returns {string} 中文地址或未定位原因
 */
function locationText(row) {
  if (!row.located) return row.reason || '未定位'
  const parts = [row.nation, row.province]
  if (row.city && row.city !== row.province) parts.push(row.city)
  const addr = parts.filter(Boolean).join('')
  return row.isp ? addr + ' · ' + row.isp : addr
}

/**
 * 定位状态标签类型
 * @param {object} row 登录记录
 * @returns {string} el-tag type
 */
function statusTag(row) {
  if (row.located) return 'success'
  if (row.reason === '本地或内网地址') return 'info'
  if (row.reason === '未配置天地图 Key') return 'warning'
  return 'danger'
}

/**
 * 定位状态文案
 * @param {object} row 登录记录
 * @returns {string} 状态文案
 */
function statusText(row) {
  if (row.located) return '已定位'
  if (row.reason === '本地或内网地址') return '本地/内网'
  if (row.reason === '未配置天地图 Key') return '未配置 Key'
  return '暂无坐标'
}

/**
 * 构造地图信息窗 HTML，对字段做 HTML 转义防注入
 * @param {object} item 登录记录
 * @returns {string} 信息窗 HTML 字符串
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
.login-map-page {
  background: var(--el-bg-color-page);
}

.map-tip-alert {
  margin-bottom: 14px;
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 14px;
}

.stat-card {
  border-radius: 8px;
}

.stat-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.stat-num {
  margin-top: 8px;
  font-size: 26px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.stat-unit {
  margin-left: 4px;
  font-size: 12px;
  font-weight: 400;
  color: var(--el-text-color-secondary);
}

.stat-time {
  margin-top: 14px;
  font-size: 17px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.map-card,
.table-card {
  border-radius: 8px;
  margin-bottom: 14px;
}

.map-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
}

.map-live {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  color: var(--el-color-primary);
}

.live-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--el-color-primary);
  box-shadow: 0 0 0 0 rgba(64, 158, 255, 0.6);
  animation: live-pulse 2s infinite;
}

@keyframes live-pulse {
  70% { box-shadow: 0 0 0 10px rgba(64, 158, 255, 0); }
  100% { box-shadow: 0 0 0 0 rgba(64, 158, 255, 0); }
}

.map-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 14px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.legend-inline {
  display: inline-flex;
  align-items: center;
}

.map-switch {
  display: inline-flex;
  gap: 2px;
  padding: 3px;
  border-radius: 6px;
  background: var(--el-fill-color-light);
}

.switch-btn {
  border: 0;
  background: transparent;
  color: var(--el-text-color-secondary);
  padding: 4px 14px;
  font-size: 12px;
  border-radius: 4px;
  cursor: pointer;
}

.switch-btn.active {
  background: var(--el-color-primary);
  color: #fff;
  font-weight: 600;
}

.map-stage {
  position: relative;
  height: 480px;
  border-radius: 8px;
  overflow: hidden;
  background: var(--el-fill-color-lighter);
}

.map-canvas {
  width: 100%;
  height: 100%;
}

.map-empty {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--el-bg-color);
}

/* 暗色主题仅给天地图瓦片加滤镜，不影响脉冲标记与光圈 */
.map-stage.is-dark.is-vector :deep(.tdt-tile) {
  filter: invert(1) hue-rotate(180deg) brightness(0.85) contrast(0.9);
}

.map-stage.is-dark:not(.is-vector) :deep(.tdt-tile) {
  filter: brightness(0.62) contrast(1.05);
}

.map-legend {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.legend-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 6px;
}

.legend-dot.tier-0 { background: #4dd8e6; box-shadow: 0 0 8px #4dd8e6; }
.legend-dot.tier-1 { background: #a5a1ff; box-shadow: 0 0 8px #a5a1ff; }
.legend-dot.tier-2 { background: #ff6bab; box-shadow: 0 0 8px #ff6bab; }

.legend-hint {
  opacity: 0.8;
}

.table-card :deep(.el-table__row) {
  cursor: pointer;
}

@media (max-width: 992px) {
  .stat-row {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>

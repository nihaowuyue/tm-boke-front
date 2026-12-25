<template>
  <div ref="rootRef" class="header-weather" @mouseenter="panelVisible = true" @mouseleave="panelVisible = false">
    <button type="button" class="header-info" @click="panelVisible = true">
      <span v-if="weather" class="weather-part" :title="`${weather.city} · ${weather.text}`">
        <WeatherIcon :code="weather.iconCode" :is-day="weather.isDay === 1" class="header-weather-icon" />
        <span class="weather-temp">{{ weather.temp }}°</span>
        <span class="weather-text">{{ weather.text }}</span>
      </span>
      <span v-if="weather" class="info-divider" />
      <span class="clock-part">
        <span class="clock-time">{{ clockTime }}</span>
        <span class="clock-date">{{ clockDate }}</span>
      </span>
    </button>

    <div v-if="panelVisible && weather" class="weather-panel">
      <div class="panel-glow panel-glow-a" />
      <div class="panel-glow panel-glow-b" />

      <div class="panel-head">
        <div class="panel-location">
          <WeatherIcon :code="weather.iconCode" :is-day="weather.isDay === 1" class="panel-weather-icon" />
          <div>
            <strong class="panel-city">{{ weather.city }} · {{ weather.text }}</strong>
            <div class="panel-metrics">
              <span class="metric-pill">体感 {{ weather.feelsLike }}°</span>
              <span class="metric-pill">湿度 {{ weather.humidity }}%</span>
              <span class="metric-pill">风速 {{ weather.wind }} km/h</span>
            </div>
          </div>
        </div>
        <span class="panel-temp">{{ weather.temp }}°</span>
      </div>

      <div class="panel-title">未来 24 小时</div>
      <div class="hourly-grid">
        <div v-for="hour in weather.hourly" :key="hour.time" class="hourly-cell">
          <span class="hourly-time">{{ hour.time }}</span>
          <WeatherIcon :code="hour.code" />
          <span class="hourly-temp">{{ hour.temp }}°</span>
          <span class="hourly-pop">{{ hour.pop > 20 ? `${hour.pop}%` : '' }}</span>
        </div>
      </div>

      <div class="panel-title">未来 7 天</div>
      <div class="daily-list">
        <div v-for="day in weather.daily" :key="day.label" class="daily-row">
          <span class="daily-day">{{ day.label }}</span>
          <WeatherIcon :code="day.code" />
          <span class="daily-pop">{{ day.pop > 0 ? `${day.pop}%` : '' }}</span>
          <span class="daily-min">{{ day.min }}°</span>
          <span class="daily-max">{{ day.max }}°</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 头部时间与天气组件
 * @desc 展示实时时钟与天气图片，悬浮或点击弹出面板展示未来24小时与未来7天预报，天气缓存并每小时更新
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 2.0.0
 */
import { computed, onMounted, onUnmounted, ref } from 'vue'
import WeatherIcon from '@/components/WeatherIcon.vue'

/** 天气展示城市，修改经纬度即可切换城市 */
const CITY = { name: '北京', latitude: 39.9042, longitude: 116.4074 }
/** 天气接口地址，公开免费、无需密钥，一次返回当前、逐小时与七天预报 */
const WEATHER_API = `https://api.open-meteo.com/v1/forecast?latitude=${CITY.latitude}&longitude=${CITY.longitude}`
  + '&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,is_day,wind_speed_10m'
  + '&hourly=temperature_2m,weather_code,precipitation_probability'
  + '&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max'
  + '&forecast_days=7&timezone=Asia%2FShanghai'
/** 天气缓存键 */
const WEATHER_CACHE_KEY = 'blog_header_weather'
/** 天气刷新间隔：1 小时（毫秒） */
const WEATHER_REFRESH_MS = 60 * 60 * 1000
/** 时钟刷新间隔：1 秒（毫秒） */
const CLOCK_REFRESH_MS = 1000
/** WMO 天气代码到中文描述的映射 */
const WEATHER_CODES = {
  0: '晴', 1: '晴间多云', 2: '多云', 3: '阴',
  45: '雾', 48: '雾凇',
  51: '小毛毛雨', 53: '毛毛雨', 55: '大毛毛雨', 56: '冻毛毛雨', 57: '强冻毛毛雨',
  61: '小雨', 63: '中雨', 65: '大雨', 66: '冻雨', 67: '强冻雨',
  71: '小雪', 73: '中雪', 75: '大雪', 77: '雪粒',
  80: '阵雨', 81: '强阵雨', 82: '暴雨', 85: '阵雪', 86: '强阵雪',
  95: '雷阵雨', 96: '雷阵雨伴冰雹', 99: '强雷暴冰雹'
}

const rootRef = ref(null)
const now = ref(new Date())
const weather = ref(null)
const panelVisible = ref(false)
let clockTimer = 0
let weatherTimer = 0

const clockTime = computed(() =>
  now.value.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', hour12: false })
)
const clockDate = computed(() => {
  const monthDay = now.value.toLocaleDateString('zh-CN', { month: 'numeric', day: 'numeric' })
  const weekday = now.value.toLocaleDateString('zh-CN', { weekday: 'short' })
  return `${monthDay} ${weekday}`
})

/**
 * 将 WMO 天气码转换为中文描述
 * @param {number} code WMO 天气代码
 * @returns {string} 天气中文描述
 * @example weatherText(0) // '晴'
 */
function weatherText(code) {
  return WEATHER_CODES[Number(code)] || '多云'
}

/**
 * 读取 1 小时内的本地天气缓存
 * @returns {Object|null} 未过期缓存，无缓存或已过期返回 null
 */
function readWeatherCache() {
  try {
    const raw = localStorage.getItem(WEATHER_CACHE_KEY)
    if (!raw) return null
    const cached = JSON.parse(raw)
    if (Date.now() - cached.time < WEATHER_REFRESH_MS && cached.hourly && cached.daily) return cached
  } catch {
    return null
  }
  return null
}

/**
 * 从接口响应组装当前天气、24 小时逐时与 7 天预报
 * @param {Object} data Open-Meteo 响应数据
 * @returns {Object} 组件展示用的天气对象
 */
function buildWeather(data) {
  const cur = data.current
  const hourly = data.hourly
  const daily = data.daily
  const start = Math.max(0, hourly.time.findIndex((time) => time >= cur.time.slice(0, 13)))
  const hours = hourly.time.slice(start, start + 24).map((time, index) => ({
    time: time.slice(11, 16),
    code: hourly.weather_code[start + index],
    temp: Math.round(hourly.temperature_2m[start + index]),
    pop: hourly.precipitation_probability[start + index] || 0
  }))
  const days = daily.time.map((date, index) => ({
    label: index === 0 ? '今天' : new Date(`${date}T00:00:00`).toLocaleDateString('zh-CN', { weekday: 'short' }),
    code: daily.weather_code[index],
    min: Math.round(daily.temperature_2m_min[index]),
    max: Math.round(daily.temperature_2m_max[index]),
    pop: daily.precipitation_probability_max[index] || 0
  }))
  return {
    city: CITY.name,
    temp: Math.round(cur.temperature_2m),
    feelsLike: Math.round(cur.apparent_temperature),
    humidity: cur.relative_humidity_2m,
    wind: Math.round(cur.wind_speed_10m),
    iconCode: cur.weather_code,
    isDay: cur.is_day,
    text: weatherText(cur.weather_code),
    time: Date.now(),
    hourly: hours,
    daily: days
  }
}

/** 请求并缓存当前天气与预报，失败时保留已有展示 */
function loadWeather() {
  const cached = readWeatherCache()
  if (cached) {
    weather.value = cached
    return
  }
  fetch(WEATHER_API).then((res) => res.json()).then((data) => {
    if (!data?.current || !data?.hourly || !data?.daily) return
    weather.value = buildWeather(data)
    localStorage.setItem(WEATHER_CACHE_KEY, JSON.stringify(weather.value))
  }).catch(() => {})
}

/** 点击头部组件外部时关闭面板 */
function onDocumentClick(event) {
  if (rootRef.value && !rootRef.value.contains(event.target)) {
    panelVisible.value = false
  }
}

onMounted(() => {
  loadWeather()
  clockTimer = setInterval(() => {
    now.value = new Date()
  }, CLOCK_REFRESH_MS)
  weatherTimer = setInterval(loadWeather, WEATHER_REFRESH_MS)
  document.addEventListener('click', onDocumentClick)
})

onUnmounted(() => {
  clearInterval(clockTimer)
  clearInterval(weatherTimer)
  document.removeEventListener('click', onDocumentClick)
})
</script>

<style lang="scss" scoped>
.header-weather {
  position: relative;
}

.header-info {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 6px 14px;
  border: 1px solid var(--blog-border);
  border-radius: 999px;
  background: var(--blog-glass-bg);
  box-shadow: 0 2px 14px rgba(91, 91, 214, 0.1), var(--blog-inset-hl);
  color: var(--blog-text-secondary);
  font-family: inherit;
  font-size: 12px;
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
  cursor: pointer;
  transition: border-color 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease), transform 0.25s var(--blog-ease);
}

.header-info::before {
  content: '';
  position: absolute;
  inset: 0 18px auto;
  height: 1px;
  border-radius: 999px;
  background: var(--blog-gradient);
  opacity: 0.65;
}

.header-info:hover {
  transform: translateY(-1px);
  border-color: var(--blog-border-strong);
  box-shadow: 0 6px 22px rgba(91, 91, 214, 0.22), var(--blog-inset-hl);
}

.header-weather-icon {
  width: 22px;
  height: 22px;
  filter: drop-shadow(0 0 6px rgba(245, 158, 11, 0.35));
}

.weather-part,
.clock-part {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.weather-temp {
  font-weight: 800;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.clock-time {
  font-weight: 700;
  color: var(--blog-text);
}

.weather-text,
.clock-date {
  color: var(--blog-text-muted);
}

.info-divider {
  width: 1px;
  height: 13px;
  background: var(--blog-border);
}

/* 悬浮/点击详情面板：极光光晕 + 网格底纹 + 渐变卡片 */
.weather-panel {
  position: absolute;
  top: calc(100% + 12px);
  right: 0;
  z-index: 1200;
  width: 440px;
  padding: 20px;
  border-radius: var(--blog-radius-lg);
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-surface);
  box-shadow: var(--blog-shadow-lg), var(--blog-inset-hl);
  backdrop-filter: blur(20px);
  overflow: hidden;
  isolation: isolate;
  animation: panel-in 0.25s var(--blog-ease) both;
}

.weather-panel::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: -2;
  background-image:
    linear-gradient(var(--blog-grid-line) 1px, transparent 1px),
    linear-gradient(90deg, var(--blog-grid-line) 1px, transparent 1px);
  background-size: 28px 28px;
  mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.7), transparent 80%);
  pointer-events: none;
}

.panel-glow {
  position: absolute;
  z-index: -1;
  width: 220px;
  height: 220px;
  border-radius: 50%;
  filter: blur(50px);
  opacity: 0.7;
  pointer-events: none;
  animation: panel-float 10s ease-in-out infinite;
}

.panel-glow-a {
  top: -120px;
  left: -70px;
  background: var(--blog-aurora-1);
}

.panel-glow-b {
  bottom: -140px;
  right: -60px;
  background: var(--blog-aurora-2);
  animation-delay: -5s;
}

.panel-head {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 16px 18px;
  border-radius: 16px;
  border: 1px solid var(--blog-border);
  background: linear-gradient(120deg, rgba(91, 91, 214, 0.12), rgba(236, 72, 153, 0.07) 55%, rgba(14, 165, 183, 0.1));
  box-shadow: var(--blog-inset-hl);
}

.panel-location {
  display: flex;
  align-items: center;
  gap: 12px;
}

.panel-weather-icon {
  width: 44px;
  height: 44px;
  filter: drop-shadow(0 0 12px rgba(245, 158, 11, 0.45));
  animation: icon-float 3.6s ease-in-out infinite;
}

.panel-city {
  display: block;
  font-size: 15px;
  font-weight: 700;
  color: var(--blog-text);
}

.panel-metrics {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 7px;
}

.metric-pill {
  padding: 2px 8px;
  border-radius: 999px;
  border: 1px solid var(--blog-border);
  background: var(--blog-glass-bg);
  font-size: 10px;
  font-variant-numeric: tabular-nums;
  color: var(--blog-text-secondary);
}

.panel-temp {
  font-size: 38px;
  font-weight: 900;
  line-height: 1;
  letter-spacing: -1px;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  filter: drop-shadow(0 4px 16px rgba(91, 91, 214, 0.25));
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 18px 0 10px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 1.5px;
  color: var(--blog-primary);
}

.panel-title::before {
  content: '';
  width: 3px;
  height: 12px;
  border-radius: 3px;
  background: var(--blog-gradient);
}

.panel-title::after {
  content: '';
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, var(--blog-border-strong), transparent);
}

.hourly-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 6px;
}

.hourly-cell {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 8px 2px;
  border-radius: 10px;
  border: 1px solid transparent;
  background: var(--blog-glass-bg);
  box-shadow: var(--blog-inset-hl);
  transition: transform 0.25s var(--blog-ease), border-color 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease);
}

.hourly-cell:first-child {
  border-color: var(--blog-border-strong);
  background: var(--blog-primary-soft);
}

.hourly-cell:hover {
  transform: translateY(-3px);
  border-color: var(--blog-border-strong);
  box-shadow: 0 6px 18px rgba(91, 91, 214, 0.16);
}

.hourly-cell :deep(.weather-icon) {
  width: 22px;
  height: 22px;
}

.hourly-time {
  font-size: 10px;
  color: var(--blog-text-muted);
  font-variant-numeric: tabular-nums;
}

.hourly-temp {
  font-size: 12px;
  font-weight: 700;
  color: var(--blog-text);
  font-variant-numeric: tabular-nums;
}

.hourly-pop {
  min-height: 12px;
  font-size: 9px;
  color: #3b82f6;
  font-variant-numeric: tabular-nums;
}

.daily-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.daily-row {
  position: relative;
  display: grid;
  grid-template-columns: 52px 26px 1fr 40px 40px;
  align-items: center;
  gap: 8px;
  padding: 7px 10px;
  border-radius: 10px;
  border: 1px solid transparent;
  background: var(--blog-glass-bg);
  font-size: 12px;
  font-variant-numeric: tabular-nums;
  transition: transform 0.25s var(--blog-ease), border-color 0.25s var(--blog-ease), background 0.25s var(--blog-ease);
}

.daily-row:first-child {
  border-color: var(--blog-border-strong);
  background: var(--blog-primary-soft);
}

.daily-row:hover {
  transform: translateX(3px);
  border-color: var(--blog-border-strong);
}

.daily-row :deep(.weather-icon) {
  width: 20px;
  height: 20px;
}

.daily-day {
  font-weight: 600;
  color: var(--blog-text);
}

.daily-pop {
  text-align: right;
  font-size: 11px;
  color: #3b82f6;
}

.daily-min {
  text-align: right;
  color: var(--blog-text-muted);
}

.daily-max {
  text-align: right;
  font-weight: 700;
  color: var(--blog-primary);
}

@keyframes panel-in {
  from { opacity: 0; transform: translateY(-8px) scale(0.97); }
  to { opacity: 1; transform: translateY(0) scale(1); }
}

@keyframes panel-float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(18px, 14px) scale(1.12); }
}

@keyframes icon-float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-3px); }
}

@media (max-width: 1100px) {
  .clock-part,
  .info-divider {
    display: none;
  }
}

@media (max-width: 768px) {
  .header-weather {
    display: none;
  }
}
</style>

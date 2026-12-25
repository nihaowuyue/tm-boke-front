<template>
  <svg class="weather-icon" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
    <template v-if="kind === 'sun'">
      <circle cx="24" cy="24" r="9" fill="#f59e0b" />
      <g stroke="#f59e0b" stroke-width="2.6" stroke-linecap="round">
        <path d="M24 5v5M24 38v5M5 24h5M38 24h5M10.6 10.6l3.5 3.5M33.9 33.9l3.5 3.5M37.4 10.6l-3.5 3.5M14.1 33.9l-3.5 3.5" />
      </g>
    </template>

    <template v-else-if="kind === 'moon'">
      <path d="M32 34a13 13 0 0 1-16-16 13 13 0 1 0 16 16Z" fill="#818cf8" />
      <path d="M34 10l1.2 3.2L38.5 14.4l-3.3 1.2L34 18.8l-1.2-3.2-3.3-1.2 3.3-1.2L34 10Z" fill="#fbbf24" />
    </template>

    <template v-else-if="kind === 'partly'">
      <circle cx="18" cy="17" r="6.5" :fill="isDay ? '#f59e0b' : '#818cf8'" />
      <path d="M16 37h20a7.5 7.5 0 0 0 1-14.9A10 10 0 0 0 18.2 24 6.5 6.5 0 0 0 16 37Z" fill="#cbd5e1" />
    </template>

    <template v-else-if="kind === 'cloud'">
      <path d="M12 36h24a8 8 0 0 0 1.1-15.9A11 11 0 0 0 16.3 22 7 7 0 0 0 12 36Z" fill="#94a3b8" />
    </template>

    <template v-else-if="kind === 'fog'">
      <path d="M13 30h22a7 7 0 0 0 .9-13.9A9.5 9.5 0 0 0 17.4 18 6 6 0 0 0 13 30Z" fill="#cbd5e1" />
      <g stroke="#94a3b8" stroke-width="2.4" stroke-linecap="round">
        <path d="M10 35h28M14 40h20" />
      </g>
    </template>

    <template v-else-if="kind === 'rain'">
      <path d="M13 29h22a7 7 0 0 0 .9-13.9A9.5 9.5 0 0 0 17.4 17 6 6 0 0 0 13 29Z" fill="#94a3b8" />
      <g stroke="#3b82f6" stroke-width="2.6" stroke-linecap="round">
        <path d="M17 34l-2 6M25 34l-2 7M33 34l-2 6" />
      </g>
    </template>

    <template v-else-if="kind === 'snow'">
      <path d="M13 29h22a7 7 0 0 0 .9-13.9A9.5 9.5 0 0 0 17.4 17 6 6 0 0 0 13 29Z" fill="#cbd5e1" />
      <g fill="#38bdf8">
        <circle cx="17" cy="37" r="2" />
        <circle cx="25" cy="40" r="2" />
        <circle cx="33" cy="37" r="2" />
      </g>
    </template>

    <template v-else>
      <path d="M13 28h22a7 7 0 0 0 .9-13.9A9.5 9.5 0 0 0 17.4 16 6 6 0 0 0 13 28Z" fill="#64748b" />
      <path d="M26 30l-6 8h5l-2 7 8-10h-5l2-5Z" fill="#fbbf24" />
    </template>
  </svg>
</template>

<script setup>
/**
 * @file 天气图标组件
 * @desc 根据 WMO 天气码渲染对应的 SVG 天气图片，明暗主题通用
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { computed } from 'vue'

const props = defineProps({
  /** WMO 天气代码 */
  code: { type: [Number, String], default: 0 },
  /** 是否白天，影响晴间多云的太阳/月亮显示 */
  isDay: { type: Boolean, default: true }
})

/** 将 WMO 天气码归类为图标类型 */
const kind = computed(() => {
  const code = Number(props.code)
  if (code === 0) return props.isDay ? 'sun' : 'moon'
  if (code === 1 || code === 2) return 'partly'
  if (code === 3) return 'cloud'
  if (code === 45 || code === 48) return 'fog'
  if ((code >= 51 && code <= 67) || (code >= 80 && code <= 82)) return 'rain'
  if ((code >= 71 && code <= 77) || code === 85 || code === 86) return 'snow'
  if (code >= 95) return 'thunder'
  return 'cloud'
})
</script>

<style lang="scss" scoped>
.weather-icon {
  display: block;
  width: 22px;
  height: 22px;
  flex: none;
}
</style>

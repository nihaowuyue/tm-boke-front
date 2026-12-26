<template>
  <div class="page-shell calendar-page">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">天机历</h1>
      <div class="month-nav">
        <button type="button" @click="shiftMonth(-1)">‹</button>
        <span>{{ viewYear }}.{{ String(viewMonth).padStart(2, '0') }}</span>
        <button type="button" @click="shiftMonth(1)">›</button>
      </div>
    </header>

    <div class="astro-hero glass-card">
      <div class="astro-ring" />
      <div class="astro-inner">
        <p class="astro-kicker">☷ 农历 · 干支 · 宜忌</p>
        <h2 class="astro-title">{{ selectedAlmanac.lunar.monthInChinese }}{{ selectedAlmanac.lunar.dayInChinese }}</h2>
        <p class="astro-sub">{{ selectedAlmanac.solar.year }}年{{ selectedAlmanac.solar.month }}月{{ selectedAlmanac.solar.day }}日 · {{ selectedAlmanac.solar.week }} · {{ selectedAlmanac.lunar.dayGanZhi }}</p>
        <div class="astro-tags">
          <span>生肖 {{ selectedAlmanac.lunar.shengXiao }}</span>
          <span v-if="selectedAlmanac.lunar.jieQi">{{ selectedAlmanac.lunar.jieQi }}</span>
          <span>{{ selectedAlmanac.lunar.xingZuo || selectedAlmanac.solar.xingZuo || '星象' }}</span>
        </div>
      </div>
    </div>

    <div class="calendar-card glass-card">
      <div class="week-head">
        <span v-for="w in WEEKDAYS" :key="w">{{ w }}</span>
      </div>
      <div class="calendar-grid">
        <button v-for="cell in cells" :key="cell.key" type="button" class="cal-cell"
          :class="{ 'cal-cell--out': !cell.inMonth, 'cal-cell--today': cell.key === todayKey, 'cal-cell--selected': cell.key === selectedKey }"
          @click="selectedKey = cell.key">
          <span class="cal-day">{{ cell.day }}</span>
          <span class="cal-lunar" :class="{ 'cal-lunar--festival': cell.festival || cell.jieQi }">{{ cell.festival || cell.jieQi || cell.lunarDay }}</span>
        </button>
      </div>
    </div>

    <div class="detail-card glass-card">
      <div class="detail-row">
        <span class="detail-label detail-label--yi">宜</span>
        <span class="detail-values">{{ selectedAlmanac.lunar.yi.slice(0, 6).join(' · ') || '诸事不宜' }}</span>
      </div>
      <div class="detail-row">
        <span class="detail-label detail-label--ji">忌</span>
        <span class="detail-values">{{ selectedAlmanac.lunar.ji.slice(0, 6).join(' · ') || '诸事不忌' }}</span>
      </div>
      <div class="detail-info">
        <div><span>冲煞</span><b>{{ selectedAlmanac.lunar.chong }} {{ selectedAlmanac.lunar.sha }}</b></div>
        <div><span>财神</span><b>{{ selectedAlmanac.lunar.cai }}</b></div>
        <div><span>喜神</span><b>{{ selectedAlmanac.lunar.xi }}</b></div>
        <div><span>值神</span><b>{{ selectedAlmanac.lunar.tianShen }}</b></div>
        <div><span>纳音</span><b>{{ selectedAlmanac.lunar.nayin }}</b></div>
        <div><span>星宿</span><b>{{ selectedAlmanac.lunar.xiu }}</b></div>
      </div>
      <div class="detail-extra">
        <p>彭祖百忌：{{ selectedAlmanac.lunar.pengZuGan }} {{ selectedAlmanac.lunar.pengZuZhi }}</p>
        <p>吉神：{{ selectedAlmanac.lunar.jiShen.join('、') || '无' }}</p>
        <p>凶煞：{{ selectedAlmanac.lunar.xiongSha.join('、') || '无' }}</p>
      </div>
    </div>

    <div class="section-head"><span class="section-title">◷ 十二时辰吉凶</span></div>
    <div class="times-grid">
      <div v-for="time in selectedAlmanac.lunar.times" :key="time.zhi" class="time-card glass-card"
        :class="time.luck === '吉' ? 'time-card--ji' : 'time-card--xiong'">
        <span class="time-zhi">{{ time.zhi }}时</span>
        <span class="time-luck">{{ time.luck }}</span>
        <span class="time-god">{{ time.god }}</span>
      </div>
    </div>

    <div class="section-head"><span class="section-title">✦ 命理三阁</span></div>
    <FortuneTools />

    <p class="almanac-note">民俗文化娱乐，仅供消遣参考，不构成决策依据</p>
  </div>
</template>

<script setup>
/**
 * @file 移动端天机历
 * @desc 暗金月历、当日宜忌、十二时辰与八字六爻八宅三阁
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import FortuneTools from './FortuneTools.vue'
import { WEEKDAYS, getDayAlmanac, getMonthCalendar } from '@/utils/almanac'

const router = useRouter()
const now = new Date()
const viewYear = ref(now.getFullYear())
const viewMonth = ref(now.getMonth() + 1)
const todayKey = getDayAlmanac(now).dateKey
const selectedKey = ref(todayKey)

const cells = computed(() => getMonthCalendar(viewYear.value, viewMonth.value))
const selectedAlmanac = computed(() => getDayAlmanac(new Date(selectedKey.value.replace(/-/g, '/'))))

/**
 * 切换月份
 * @param {number} delta 月份增减量
 * @returns {void}
 */
function shiftMonth(delta) {
  const date = new Date(viewYear.value, viewMonth.value - 1 + delta, 1)
  viewYear.value = date.getFullYear()
  viewMonth.value = date.getMonth() + 1
}
</script>

<style scoped lang="scss">
.calendar-page {
  padding-top: calc(env(safe-area-inset-top) + 10px);
}

.back-btn {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}

.month-nav {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--ma-gold);

  button {
    width: 26px;
    height: 26px;
    border-radius: 8px;
    border: 1px solid rgba(247, 200, 107, 0.3);
    background: rgba(247, 200, 107, 0.1);
    color: var(--ma-gold);
    font-size: 16px;
    cursor: pointer;
  }
}

.astro-hero {
  position: relative;
  padding: 20px 16px;
  overflow: hidden;
  border-color: rgba(247, 200, 107, 0.28);
  background: linear-gradient(135deg, rgba(44, 34, 22, 0.9), rgba(18, 22, 46, 0.88));
}

.astro-ring {
  position: absolute;
  top: -70px;
  right: -60px;
  width: 210px;
  height: 210px;
  border-radius: 50%;
  border: 1px solid rgba(247, 200, 107, 0.28);
  box-shadow: inset 0 0 0 18px rgba(247, 200, 107, 0.04), 0 0 0 14px rgba(247, 200, 107, 0.03);
}

.astro-inner {
  position: relative;
}

.astro-kicker {
  font-size: 10px;
  letter-spacing: 2px;
  color: var(--ma-gold);
}

.astro-title {
  margin-top: 6px;
  font-size: 26px;
  font-weight: 900;
  background: var(--ma-gold-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.astro-sub {
  margin-top: 4px;
  font-size: 11px;
  color: var(--ma-text-sub);
}

.astro-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;

  span {
    padding: 2px 8px;
    border-radius: 8px;
    font-size: 10px;
    color: var(--ma-gold);
    border: 1px solid rgba(247, 200, 107, 0.28);
    background: rgba(247, 200, 107, 0.08);
  }
}

.calendar-card {
  margin-top: 12px;
  padding: 10px 8px;
}

.week-head,
.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 3px;
}

.week-head {
  margin-bottom: 6px;

  span {
    text-align: center;
    font-size: 10px;
    color: var(--ma-gold);
    opacity: 0.8;
  }
}

.cal-cell {
  height: 48px;
  border: 1px solid transparent;
  border-radius: 9px;
  background: rgba(14, 19, 42, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1px;
  cursor: pointer;
}

.cal-cell--out {
  opacity: 0.3;
}

.cal-cell--today {
  border-color: rgba(247, 200, 107, 0.6);
}

.cal-cell--selected {
  background: rgba(247, 200, 107, 0.16);
  border-color: var(--ma-gold);
}

.cal-day {
  font-size: 13px;
  font-weight: 700;
  color: var(--ma-text);
}

.cal-lunar {
  font-size: 9px;
  color: var(--ma-text-muted);
  white-space: nowrap;
  overflow: hidden;
  max-width: 100%;
}

.cal-lunar--festival {
  color: var(--ma-gold);
}

.detail-card {
  margin-top: 12px;
  padding: 14px;
}

.detail-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 10px;
}

.detail-label {
  width: 24px;
  height: 24px;
  flex: none;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 900;
}

.detail-label--yi {
  color: #0a2618;
  background: var(--ma-green);
}

.detail-label--ji {
  color: #2d0a14;
  background: #ff8ea8;
}

.detail-values {
  flex: 1;
  font-size: 12px;
  color: var(--ma-text-sub);
  line-height: 1.8;
}

.detail-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px solid rgba(247, 200, 107, 0.14);

  div {
    display: flex;
    justify-content: space-between;
    font-size: 11px;
  }

  span {
    color: var(--ma-text-muted);
  }

  b {
    color: var(--ma-text);
    font-weight: 600;
  }
}

.detail-extra {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid rgba(247, 200, 107, 0.14);
  font-size: 10px;
  color: var(--ma-text-muted);

  p {
    margin-bottom: 4px;
  }
}

.times-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 7px;
}

.time-card {
  padding: 8px 4px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  text-align: center;
}

.time-card--ji {
  border-color: rgba(75, 227, 160, 0.35);
}

.time-card--xiong {
  border-color: rgba(255, 142, 168, 0.28);
}

.time-zhi {
  font-size: 12px;
  font-weight: 800;
  color: var(--ma-text);
}

.time-luck {
  font-size: 10px;
  font-weight: 700;
  color: var(--ma-green);
}

.time-card--xiong .time-luck {
  color: #ff8ea8;
}

.time-god {
  font-size: 9px;
  color: var(--ma-text-muted);
}

.almanac-note {
  margin-top: 20px;
  text-align: center;
  font-size: 10px;
  color: var(--ma-text-muted);
}
</style>

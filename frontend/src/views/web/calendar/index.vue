<template>
  <div class="calendar-page">
    <div class="star-bg" />
    <svg class="hero-mandala" viewBox="0 0 400 400" fill="none" aria-hidden="true">
      <circle cx="200" cy="200" r="188" stroke="rgba(230,196,122,0.22)" stroke-width="1" />
      <circle cx="200" cy="200" r="150" stroke="rgba(230,196,122,0.14)" stroke-width="1" stroke-dasharray="4 6" />
      <circle cx="200" cy="200" r="104" stroke="rgba(230,196,122,0.2)" stroke-width="1" />
      <path d="M200 12v376M12 200h376M67 67l266 266M333 67L67 333" stroke="rgba(230,196,122,0.1)" stroke-width="1" />
    </svg>

    <header class="calendar-hero">
      <span class="hero-eyebrow">✦ ALMANAC · 天机历 ✦</span>
      <h1 class="hero-title">天机历 <span>万事通鉴</span></h1>
      <p class="hero-sub">黄历宜忌 · 干支五行 · 八字命理 · 六爻卜卦 · 八宅风水</p>
      <div class="hero-today">
        <span>{{ todayInfo.solar.year }}年{{ todayInfo.solar.month }}月{{ todayInfo.solar.day }}日 {{ todayInfo.solar.week }}</span>
        <span class="today-sep" />
        <span>{{ todayInfo.lunar.yearGanZhi }}年 · {{ todayInfo.lunar.monthInChinese }}月{{ todayInfo.lunar.dayInChinese }} · {{ todayInfo.lunar.shengXiao }}年</span>
        <span class="today-sep" />
        <span>宜 {{ todayInfo.lunar.yi.slice(0, 3).join('、') }}</span>
      </div>
    </header>

    <div class="calendar-grid">
      <!-- 月历 -->
      <section class="month-card glass-ink">
        <div class="month-head">
          <button type="button" class="nav-btn" title="上个月" @click="changeMonth(-1)">‹</button>
          <div class="month-title">
            <strong>{{ viewYear }} 年 {{ viewMonth }} 月</strong>
            <span>{{ selectedAlmanac.lunar.yearGanZhi }}年 · {{ selectedAlmanac.lunar.monthInChinese }}月</span>
          </div>
          <button type="button" class="nav-btn" title="下个月" @click="changeMonth(1)">›</button>
          <button type="button" class="today-btn" @click="goToday">回今日</button>
        </div>

        <div class="week-head">
          <span v-for="w in WEEK_HEAD" :key="w">{{ w }}</span>
        </div>

        <div class="day-grid">
          <button
            v-for="cell in cells"
            :key="cell.key"
            type="button"
            class="day-cell"
            :class="{
              'day-cell--out': !cell.inMonth,
              'day-cell--today': cell.key === todayKey,
              'day-cell--selected': cell.key === selectedAlmanac.dateKey,
              'day-cell--festival': cell.jieQi || cell.festival,
              'day-cell--luck': cell.luck === '吉'
            }"
            @click="selectDate(cell.date)"
          >
            <span class="day-num">{{ cell.day }}</span>
            <span class="day-lunar">{{ cell.jieQi || cell.festival || (cell.day === 1 ? cell.lunarMonth + '月' : cell.lunarDay) }}</span>
            <span v-if="cell.yi" class="day-yi">宜·{{ cell.yi }}</span>
            <span v-else class="day-yi" />
          </button>
        </div>
      </section>

      <!-- 当日详情 -->
      <section class="detail-card glass-ink">
        <div class="detail-top">
          <div class="detail-stamp">
            <span class="stamp-month">{{ selectedAlmanac.lunar.monthInChinese }}月</span>
            <strong class="stamp-day">{{ selectedAlmanac.lunar.dayInChinese }}</strong>
            <span class="stamp-ganzhi">{{ selectedAlmanac.lunar.dayGanZhi }}日</span>
          </div>
          <div class="detail-heading">
            <h2>{{ selectedAlmanac.solar.year }}年{{ selectedAlmanac.solar.month }}月{{ selectedAlmanac.solar.day }}日 · {{ selectedAlmanac.solar.week }}</h2>
            <p>{{ selectedAlmanac.lunar.yearGanZhi }}年（{{ selectedAlmanac.lunar.shengXiao }}） {{ selectedAlmanac.lunar.monthGanZhi }}月 {{ selectedAlmanac.solar.xingZuo }}</p>
            <div class="detail-badges">
              <span class="badge badge--luck">{{ selectedAlmanac.lunar.tianShenType }} · {{ selectedAlmanac.lunar.tianShenLuck }}日</span>
              <span v-if="selectedAlmanac.lunar.jieQi" class="badge badge--gold">{{ selectedAlmanac.lunar.jieQi }}</span>
              <span v-if="selectedAlmanac.lunar.festival" class="badge badge--gold">{{ selectedAlmanac.lunar.festival }}</span>
              <span v-if="selectedAlmanac.lunar.shuJiu" class="badge">{{ selectedAlmanac.lunar.shuJiu }}</span>
            </div>
          </div>
        </div>

        <div class="yi-ji-row">
          <div class="yi-ji-block yi-ji-block--yi">
            <span class="yi-ji-label">宜</span>
            <div class="yi-ji-tags">
              <span v-for="item in selectedAlmanac.lunar.yi" :key="item">{{ item }}</span>
            </div>
          </div>
          <div class="yi-ji-block yi-ji-block--ji">
            <span class="yi-ji-label">忌</span>
            <div class="yi-ji-tags">
              <span v-for="item in selectedAlmanac.lunar.ji" :key="item">{{ item }}</span>
            </div>
          </div>
        </div>

        <div class="attr-title">✦ 当日属性</div>
        <div class="attr-grid">
          <div class="attr-item"><span>冲煞</span><strong>{{ selectedAlmanac.lunar.chong }} 煞{{ selectedAlmanac.lunar.sha }}</strong></div>
          <div class="attr-item"><span>建除</span><strong>{{ selectedAlmanac.lunar.zhiXing }}日 · {{ selectedAlmanac.lunar.tianShen }}</strong></div>
          <div class="attr-item"><span>星宿</span><strong>{{ selectedAlmanac.lunar.xiu }}（{{ selectedAlmanac.lunar.xiuLuck }}）</strong></div>
          <div class="attr-item"><span>纳音</span><strong>{{ selectedAlmanac.lunar.nayin }}</strong></div>
          <div class="attr-item"><span>财神 / 喜神</span><strong>{{ selectedAlmanac.lunar.cai }} / {{ selectedAlmanac.lunar.xi }}</strong></div>
          <div class="attr-item"><span>福神 / 阳贵</span><strong>{{ selectedAlmanac.lunar.fu }} / {{ selectedAlmanac.lunar.yangGui }}</strong></div>
          <div class="attr-item"><span>太岁 / 旬空</span><strong>{{ selectedAlmanac.lunar.taiSui }} / {{ selectedAlmanac.lunar.xunKong }}</strong></div>
          <div class="attr-item"><span>物候 / 六曜</span><strong>{{ selectedAlmanac.lunar.wuHou || '—' }} · {{ selectedAlmanac.lunar.liuYao }}</strong></div>
        </div>

        <div class="god-row">
          <div><span class="god-label god-label--luck">吉神宜趋</span><p>{{ selectedAlmanac.lunar.jiShen.join('、') || '无' }}</p></div>
          <div><span class="god-label god-label--ban">凶煞宜忌</span><p>{{ selectedAlmanac.lunar.xiongSha.join('、') || '无' }}</p></div>
          <div><span class="god-label">彭祖百忌</span><p>{{ selectedAlmanac.lunar.pengZuGan }}；{{ selectedAlmanac.lunar.pengZuZhi }}</p></div>
        </div>

        <div class="attr-title">✦ 十二时辰吉凶</div>
        <div class="time-grid">
          <div
            v-for="time in selectedAlmanac.lunar.times"
            :key="time.ganZhi"
            class="time-cell"
            :class="time.luck === '吉' ? 'time-cell--luck' : 'time-cell--ban'"
          >
            <span class="time-zhi">{{ time.zhi }}时</span>
            <strong>{{ time.luck }}</strong>
            <span class="time-god">{{ time.god }}</span>
          </div>
        </div>
      </section>
    </div>

    <FortuneTools />

    <p class="disclaimer">✦ 天机历内容源自传统历法与民俗文化，仅供文化消遣与娱乐参考，不构成任何决策依据 ✦</p>
  </div>
</template>

<script setup>
/**
 * @file 天机历页面
 * @desc 豪华暗金风格黄历日历，展示公历农历、节气宜忌、当日属性、十二时辰及八字卜卦风水三阁
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { computed, ref } from 'vue'
import { getDayAlmanac, getMonthCalendar } from '@/utils/almanac'
import FortuneTools from './FortuneTools.vue'

/** 月历表头 */
const WEEK_HEAD = ['一', '二', '三', '四', '五', '六', '日']

const now = new Date()
const todayKey = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
const todayInfo = getDayAlmanac(now)
const selected = ref(new Date(now.getFullYear(), now.getMonth(), now.getDate()))
const viewYear = ref(now.getFullYear())
const viewMonth = ref(now.getMonth() + 1)

const cells = computed(() => getMonthCalendar(viewYear.value, viewMonth.value))
const selectedAlmanac = computed(() => getDayAlmanac(selected.value))

/**
 * 切换上下月
 * @param {number} delta -1 上个月，1 下个月
 * @returns {void}
 */
function changeMonth(delta) {
  const target = new Date(viewYear.value, viewMonth.value - 1 + delta, 1)
  viewYear.value = target.getFullYear()
  viewMonth.value = target.getMonth() + 1
}

/**
 * 选中指定日期
 * @param {Date} date 公历日期
 * @returns {void}
 */
function selectDate(date) {
  selected.value = new Date(date.getFullYear(), date.getMonth(), date.getDate())
}

/** 回到今天并重置月份视图 */
function goToday() {
  selected.value = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  viewYear.value = now.getFullYear()
  viewMonth.value = now.getMonth() + 1
}
</script>

<style lang="scss" scoped>
.calendar-page {
  --gold: #e6c47a;
  --gold-bright: #ffe6ae;
  --gold-gradient: linear-gradient(120deg, #c99a4b, #ffe6ae 50%, #d8ab60);
  --gold-muted: #a89a7b;
  --gold-soft-text: #d9cfb8;
  --gold-border: rgba(230, 196, 122, 0.28);
  --gold-shadow: 0 18px 50px rgba(0, 0, 0, 0.45), inset 0 1px 0 rgba(255, 230, 174, 0.1);
  --gold-radius-lg: 22px;
  position: relative;
  padding: 12px 0 40px;
  color: var(--gold-soft-text);
  isolation: isolate;
}

.star-bg {
  position: absolute;
  inset: 0;
  z-index: -1;
  background:
    radial-gradient(ellipse at 20% 0%, rgba(124, 108, 255, 0.16), transparent 50%),
    radial-gradient(ellipse at 85% 15%, rgba(230, 196, 122, 0.14), transparent 45%),
    radial-gradient(ellipse at 50% 100%, rgba(20, 184, 166, 0.1), transparent 50%),
    #0b0d1a;
}

.hero-mandala {
  position: absolute;
  top: -60px;
  right: -80px;
  z-index: -1;
  width: 400px;
  height: 400px;
  opacity: 0.55;
  animation: mandala-spin 90s linear infinite;
  pointer-events: none;
}

.glass-ink {
  border-radius: var(--gold-radius-lg);
  border: 1px solid var(--gold-border);
  background: rgba(15, 18, 34, 0.86);
  backdrop-filter: blur(18px);
  box-shadow: var(--gold-shadow);
}

/* 顶部英雄区 */
.calendar-hero {
  position: relative;
  padding: 34px 32px 30px;
  margin-bottom: 24px;
  border-radius: var(--gold-radius-lg);
  border: 1px solid var(--gold-border);
  background:
    radial-gradient(circle at 80% 20%, rgba(230, 196, 122, 0.16), transparent 45%),
    linear-gradient(135deg, rgba(24, 27, 48, 0.94), rgba(15, 18, 34, 0.9));
  box-shadow: var(--gold-shadow);
  overflow: hidden;
}

.hero-eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 4px;
  color: var(--gold);
}

.hero-title {
  margin: 12px 0 8px;
  font-size: clamp(32px, 5vw, 48px);
  font-weight: 900;
  letter-spacing: 2px;
  color: #fff6e0;
}

.hero-title span {
  background: var(--gold-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hero-sub {
  margin: 0;
  font-size: 13px;
  letter-spacing: 2px;
  color: var(--gold-muted);
}

.hero-today {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-top: 22px;
  padding: 12px 16px;
  border-radius: 12px;
  border: 1px solid var(--gold-border);
  background: rgba(230, 196, 122, 0.06);
  font-size: 12px;
  color: var(--gold-soft-text);
}

.today-sep {
  width: 1px;
  height: 12px;
  background: var(--gold-border);
}

/* 月历 + 当日详情两栏 */
.calendar-grid {
  display: grid;
  grid-template-columns: 1.05fr 1fr;
  gap: 20px;
  align-items: start;
  margin-bottom: 20px;
}

.month-card,
.detail-card {
  padding: 22px;
}

.month-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 16px;
  margin-bottom: 14px;
  border-bottom: 1px solid var(--gold-border);
}

.nav-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px solid var(--gold-border);
  background: rgba(230, 196, 122, 0.08);
  color: var(--gold-bright);
  font-size: 18px;
  line-height: 1;
  cursor: pointer;
  transition: background 0.25s, transform 0.25s;
}

.nav-btn:hover {
  background: rgba(230, 196, 122, 0.2);
  transform: scale(1.06);
}

.month-title {
  flex: 1;
  text-align: center;
}

.month-title strong {
  display: block;
  font-size: 19px;
  color: var(--gold-bright);
  letter-spacing: 1px;
}

.month-title span {
  font-size: 11px;
  color: var(--gold-muted);
}

.today-btn {
  padding: 6px 12px;
  border-radius: 999px;
  border: 1px solid var(--gold-border);
  background: transparent;
  color: var(--gold);
  font-family: inherit;
  font-size: 11px;
  cursor: pointer;
}

.today-btn:hover {
  background: rgba(230, 196, 122, 0.14);
}

.week-head,
.day-grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 4px;
}

.week-head {
  margin-bottom: 6px;
}

.week-head span {
  text-align: center;
  font-size: 11px;
  font-weight: 700;
  color: var(--gold);
}

.day-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  min-height: 66px;
  padding: 6px 2px;
  border-radius: 10px;
  border: 1px solid transparent;
  background: rgba(255, 255, 255, 0.02);
  color: var(--gold-soft-text);
  font-family: inherit;
  cursor: pointer;
  transition: border-color 0.2s, background 0.2s, transform 0.2s;
}

.day-cell:hover {
  border-color: var(--gold-border);
  transform: translateY(-2px);
}

.day-cell--out {
  opacity: 0.38;
}

.day-cell--festival .day-lunar {
  color: var(--gold-bright);
  font-weight: 700;
}

.day-cell--luck .day-yi {
  color: #7ce0c3;
}

.day-cell--today {
  border-color: var(--gold);
  box-shadow: 0 0 14px rgba(230, 196, 122, 0.25);
}

.day-cell--selected {
  border-color: var(--gold);
  background: linear-gradient(160deg, rgba(230, 196, 122, 0.26), rgba(230, 196, 122, 0.08));
}

.day-num {
  font-size: 15px;
  font-weight: 800;
  color: #fff3d6;
  font-variant-numeric: tabular-nums;
}

.day-lunar {
  font-size: 10px;
  color: var(--gold-muted);
  max-width: 100%;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.day-yi {
  font-size: 9px;
  color: #ff9aa8;
  max-width: 100%;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

/* 当日详情 */
.detail-top {
  display: flex;
  gap: 18px;
  align-items: center;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--gold-border);
}

.detail-stamp {
  flex: none;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 92px;
  height: 104px;
  border-radius: 14px;
  border: 1px solid var(--gold);
  background: linear-gradient(155deg, rgba(230, 196, 122, 0.18), rgba(230, 196, 122, 0.03));
  box-shadow: 0 0 24px rgba(230, 196, 122, 0.18), inset 0 0 16px rgba(230, 196, 122, 0.1);
}

.stamp-month {
  font-size: 11px;
  color: var(--gold);
  letter-spacing: 2px;
}

.stamp-day {
  margin: 2px 0;
  font-size: 28px;
  font-weight: 900;
  background: var(--gold-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.stamp-ganzhi {
  font-size: 10px;
  color: var(--gold-muted);
}

.detail-heading h2 {
  margin: 0 0 6px;
  font-size: 19px;
  color: #fff3d6;
}

.detail-heading p {
  margin: 0;
  font-size: 12px;
  color: var(--gold-muted);
}

.detail-badges {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
}

.badge {
  padding: 3px 9px;
  border-radius: 999px;
  border: 1px solid var(--gold-border);
  font-size: 10px;
  color: var(--gold-soft-text);
}

.badge--luck { color: #7ce0c3; border-color: rgba(124, 224, 195, 0.4); }
.badge--gold { color: var(--gold-bright); background: rgba(230, 196, 122, 0.12); }

.yi-ji-row {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin: 16px 0;
}

.yi-ji-block {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid var(--gold-border);
  background: rgba(10, 12, 24, 0.55);
}

.yi-ji-label {
  flex: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 900;
  color: #0b0d1a;
}

.yi-ji-block--yi .yi-ji-label { background: linear-gradient(135deg, #7ce0c3, #3bbfa0); }
.yi-ji-block--ji .yi-ji-label { background: linear-gradient(135deg, #ff9aa8, #e05d72); }

.yi-ji-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.yi-ji-tags span {
  padding: 3px 9px;
  border-radius: 999px;
  font-size: 11px;
  background: rgba(255, 255, 255, 0.05);
}

.yi-ji-block--yi .yi-ji-tags span { color: #7ce0c3; }
.yi-ji-block--ji .yi-ji-tags span { color: #ff9aa8; }

.attr-title {
  margin: 18px 0 10px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--gold);
}

.attr-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
}

.attr-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 9px 12px;
  border-radius: 10px;
  background: rgba(230, 196, 122, 0.05);
  border: 1px solid rgba(230, 196, 122, 0.14);
}

.attr-item span {
  font-size: 10px;
  color: var(--gold-muted);
}

.attr-item strong {
  font-size: 12px;
  color: var(--gold-bright);
  font-weight: 600;
}

.god-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 10px;
  padding: 12px 14px;
  border-radius: 12px;
  background: rgba(10, 12, 24, 0.55);
  border: 1px solid rgba(230, 196, 122, 0.14);
}

.god-label {
  display: inline-block;
  margin-bottom: 3px;
  font-size: 10px;
  font-weight: 700;
  color: var(--gold);
}

.god-label--luck { color: #7ce0c3; }
.god-label--ban { color: #ff9aa8; }

.god-row p {
  margin: 0;
  font-size: 11px;
  line-height: 1.6;
  color: var(--gold-soft-text);
}

.time-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 6px;
}

.time-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: 8px 2px;
  border-radius: 10px;
  border: 1px solid var(--gold-border);
  background: rgba(10, 12, 24, 0.6);
}

.time-zhi {
  font-size: 10px;
  color: var(--gold-muted);
}

.time-cell strong {
  font-size: 13px;
}

.time-god {
  font-size: 9px;
  color: var(--gold-muted);
}

.time-cell--luck { border-color: rgba(124, 224, 195, 0.35); }
.time-cell--luck strong { color: #7ce0c3; }
.time-cell--ban { border-color: rgba(255, 154, 168, 0.3); }
.time-cell--ban strong { color: #ff9aa8; }

.disclaimer {
  margin: 24px 0 0;
  text-align: center;
  font-size: 11px;
  letter-spacing: 1px;
  color: var(--gold-muted);
}

@keyframes mandala-spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@media (max-width: 1000px) {
  .calendar-grid { grid-template-columns: 1fr; }
}

@media (max-width: 640px) {
  .calendar-hero { padding: 24px 16px; }
  .month-card,
  .detail-card { padding: 16px 12px; }
  .day-cell { min-height: 56px; }
  .day-yi { display: none; }
  .attr-grid { grid-template-columns: 1fr; }
  .time-grid { grid-template-columns: repeat(4, minmax(0, 1fr)); }
}
</style>

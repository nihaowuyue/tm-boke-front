<template>
  <view class="page-shell calendar-page">
    <view class="page-head">
      <view>
        <text class="page-title">天机历</text>
        <text class="page-subtitle">农历 · 干支 · 宜忌 · 命理</text>
      </view>
      <view class="month-nav">
        <view class="nav-btn" @tap="shiftMonth(-1)">‹</view>
        <text class="nav-text">{{ viewYear }}.{{ String(viewMonth).padStart(2, '0') }}</text>
        <view class="nav-btn" @tap="shiftMonth(1)">›</view>
      </view>
    </view>

    <view class="astro-hero glass-card">
      <view class="astro-ring" />
      <text class="astro-kicker">☷ 农历 · 干支 · 宜忌</text>
      <text class="astro-title">{{ selectedAlmanac.lunar.monthInChinese }}{{ selectedAlmanac.lunar.dayInChinese }}</text>
      <text class="astro-sub">{{ selectedAlmanac.solar.year }}年{{ selectedAlmanac.solar.month }}月{{ selectedAlmanac.solar.day }}日 · {{ selectedAlmanac.solar.week }} · {{ selectedAlmanac.lunar.dayGanZhi }}</text>
      <view class="astro-tags">
        <text>生肖 {{ selectedAlmanac.lunar.shengXiao }}</text>
        <text v-if="selectedAlmanac.lunar.jieQi">{{ selectedAlmanac.lunar.jieQi }}</text>
        <text>{{ selectedAlmanac.solar.xingZuo }}</text>
      </view>
    </view>

    <view class="calendar-card glass-card">
      <view class="week-head">
        <text v-for="w in WEEKDAYS" :key="w">{{ w }}</text>
      </view>
      <view class="calendar-grid">
        <view v-for="cell in cells" :key="cell.key" class="cal-cell"
          :class="{ 'cal-cell--out': !cell.inMonth, 'cal-cell--today': cell.key === todayKey, 'cal-cell--selected': cell.key === selectedKey }"
          @tap="selectedKey = cell.key">
          <text class="cal-day">{{ cell.day }}</text>
          <text class="cal-lunar" :class="{ 'cal-lunar--festival': cell.festival || cell.jieQi }">{{ cell.festival || cell.jieQi || cell.lunarDay }}</text>
        </view>
      </view>
    </view>

    <view class="detail-card glass-card">
      <view class="detail-row">
        <view class="detail-label detail-label--yi"><text>宜</text></view>
        <text class="detail-values">{{ selectedAlmanac.lunar.yi.slice(0, 6).join(' · ') || '诸事不宜' }}</text>
      </view>
      <view class="detail-row">
        <view class="detail-label detail-label--ji"><text>忌</text></view>
        <text class="detail-values">{{ selectedAlmanac.lunar.ji.slice(0, 6).join(' · ') || '诸事不忌' }}</text>
      </view>
      <view class="detail-info">
        <view><text>冲煞</text><text class="detail-bold">{{ selectedAlmanac.lunar.chong }} {{ selectedAlmanac.lunar.sha }}</text></view>
        <view><text>财神</text><text class="detail-bold">{{ selectedAlmanac.lunar.cai }}</text></view>
        <view><text>喜神</text><text class="detail-bold">{{ selectedAlmanac.lunar.xi }}</text></view>
        <view><text>值神</text><text class="detail-bold">{{ selectedAlmanac.lunar.tianShen }}</text></view>
      </view>
      <view class="detail-extra">
        <text>彭祖百忌：{{ selectedAlmanac.lunar.pengZuGan }} {{ selectedAlmanac.lunar.pengZuZhi }}</text>
        <text>吉神：{{ selectedAlmanac.lunar.jiShen.join('、') || '无' }}</text>
        <text>凶煞：{{ selectedAlmanac.lunar.xiongSha.join('、') || '无' }}</text>
      </view>
    </view>

    <view class="section-head"><text class="section-title">◷ 十二时辰吉凶</text></view>
    <view class="times-grid">
      <view v-for="time in selectedAlmanac.lunar.times" :key="time.zhi" class="time-card glass-card"
        :class="time.luck === '吉' ? 'time-card--ji' : 'time-card--xiong'">
        <text class="time-zhi">{{ time.zhi }}时</text>
        <text class="time-luck">{{ time.luck }}</text>
        <text class="time-god">{{ time.god }}</text>
      </view>
    </view>

    <view class="section-head"><text class="section-title">✦ 命理三阁</text></view>
    <view class="fortune-tabs">
      <view v-for="tab in FORTUNE_TABS" :key="tab.key" class="fortune-tab"
        :class="{ 'fortune-tab--active': fortuneTab === tab.key }" @tap="fortuneTab = tab.key">
        {{ tab.label }}
      </view>
    </view>

    <view v-if="fortuneTab === 'bazi'" class="fortune-card glass-card">
      <text class="fortune-desc">输入出生年月日时，排定四柱与五行</text>
      <view class="form-row">
        <u-input v-model="baziForm.year" type="number" placeholder="出生年份" border="none" :customStyle="inputStyle" />
        <u-input v-model="baziForm.month" type="number" placeholder="月" border="none" :customStyle="inputStyle" />
        <u-input v-model="baziForm.day" type="number" placeholder="日" border="none" :customStyle="inputStyle" />
        <u-input v-model="baziForm.hour" type="number" placeholder="时(0-23)" border="none" :customStyle="inputStyle" />
      </view>
      <u-button text="排 八 字" :customStyle="goldBtn" @click="runBaZi" />
      <view v-if="baziResult" class="result-box">
        <text class="result-title">{{ baziResult.ganZhi }}</text>
        <text class="result-line">日主：{{ baziResult.dayMaster }}（{{ baziResult.masterElement }}） · {{ baziResult.shengXiao }} · {{ baziResult.xingZuo }}</text>
        <view class="pillar-row">
          <view v-for="p in baziResult.pillars" :key="p.label" class="pillar-card">
            <text class="pillar-label">{{ p.label }}</text>
            <text class="pillar-gz">{{ p.ganZhi }}</text>
            <text class="pillar-note">{{ p.naYin }}</text>
          </view>
        </view>
        <text class="result-line">五行：{{ wuxingText }}</text>
        <text class="result-line">心性：{{ baziResult.trait }}</text>
      </view>
    </view>

    <view v-if="fortuneTab === 'liuyao'" class="fortune-card glass-card">
      <text class="fortune-desc">静心默念所问之事，摇卦观象</text>
      <u-input v-model="hexQuestion" placeholder="输入所问之事，如：近日求职" border="none" :customStyle="inputStyle" />
      <u-button text="起 卦" :customStyle="goldBtn" @click="runHexagram" />
      <view v-if="hexResult" class="result-box">
        <text class="result-title">{{ hexResult.mainName }} → {{ hexResult.changedName }}</text>
        <text class="result-line">所问：{{ hexResult.question }}</text>
        <text class="result-line">动爻：{{ hexResult.moving.length ? hexResult.moving.join('、') : '无（六爻安静）' }}</text>
        <view class="yao-list">
          <text v-for="(value, index) in hexResult.yao" :key="index" class="yao-line">
            {{ value === 9 ? '▬▬ ○ 老阳' : value === 6 ? '▬ ▬ × 老阴' : value === 7 ? '▬▬▬ 少阳' : '▬ ▬ 少阴' }}
          </text>
        </view>
        <text class="result-line">{{ hexResult.summary }}</text>
      </view>
    </view>

    <view v-if="fortuneTab === 'fengshui'" class="fortune-card glass-card">
      <text class="fortune-desc">按出生年份与性别排八宅命卦，查看方位吉凶</text>
      <view class="form-row">
        <u-input v-model="fsForm.year" type="number" placeholder="出生年份" border="none" :customStyle="inputStyle" />
        <view class="gender-picker">
          <view class="gender-btn" :class="{ 'gender-btn--active': fsForm.gender === '男' }" @tap="fsForm.gender = '男'">男</view>
          <view class="gender-btn" :class="{ 'gender-btn--active': fsForm.gender === '女' }" @tap="fsForm.gender = '女'">女</view>
        </view>
      </view>
      <u-button text="排 命 卦" :customStyle="goldBtn" @click="runFengShui" />
      <view v-if="fsResult" class="result-box">
        <text class="result-title">{{ fsResult.mingGua }}卦 · {{ fsResult.group }}</text>
        <view class="direction-grid">
          <view v-for="d in fsResult.directions" :key="d.gua" class="direction-card"
            :class="d.luck === '吉' ? 'direction-card--ji' : 'direction-card--xiong'"
            @tap="chooseDirection(d.direction)">
            <text class="direction-symbol">{{ d.symbol }}</text>
            <text class="direction-name">{{ d.direction }}</text>
            <text class="direction-star">{{ d.star }} · {{ d.luck }}</text>
          </view>
        </view>
        <text class="result-line">{{ fsAdvice }}</text>
      </view>
    </view>

    <text class="almanac-note">民俗文化娱乐，仅供消遣参考，不构成决策依据</text>
  </view>
</template>

<script setup>
/**
 * @file 天机历（分包）
 * @desc 暗金月历、当日宜忌、十二时辰与八字/六爻/八宅三阁，全部使用 view 组件
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, reactive, ref } from 'vue'
import { WEEKDAYS, getDayAlmanac, getMonthCalendar, getBaZi, castHexagram, getFengShui } from '@/utils/almanac'

const now = new Date()
const viewYear = ref(now.getFullYear())
const viewMonth = ref(now.getMonth() + 1)
const todayKey = getDayAlmanac(now).dateKey
const selectedKey = ref(todayKey)
const cells = computed(() => getMonthCalendar(viewYear.value, viewMonth.value))
const selectedAlmanac = computed(() => getDayAlmanac(new Date(selectedKey.value.replace(/-/g, '/'))))

const fortuneTab = ref('bazi')
const FORTUNE_TABS = [
  { key: 'bazi', label: '八字命理' },
  { key: 'liuyao', label: '六爻卜卦' },
  { key: 'fengshui', label: '八宅风水' }
]
const inputStyle = { padding: '14rpx 16rpx', borderRadius: '16rpx', background: 'rgba(13,18,40,0.78)', color: '#eef1ff', fontSize: '24rpx' }
const goldBtn = { width: '100%', height: '76rpx', borderRadius: '22rpx', background: 'linear-gradient(135deg,#fbe3a1,#d78a3c)', color: '#2a1a06', border: 'none', fontSize: '28rpx', fontWeight: 'bold', marginTop: '20rpx' }

const baziForm = reactive({ year: '1995', month: '6', day: '15', hour: '8' })
const baziResult = ref(null)
const hexQuestion = ref('')
const hexResult = ref(null)
const fsForm = reactive({ year: '1995', gender: '男', direction: '正北' })
const fsResult = ref(null)
const wuxingText = computed(() => baziResult.value
  ? Object.keys(baziResult.value.wuxing).map((k) => `${k}${baziResult.value.wuxing[k]}`).join(' · ')
  : '')
const fsAdvice = computed(() => fsResult.value ? getFengShui({ ...fsForm }).advice : '')

/**
 * 切换月份
 * @param {number} delta 月份增减
 * @returns {void}
 */
function shiftMonth(delta) {
  const date = new Date(viewYear.value, viewMonth.value - 1 + delta, 1)
  viewYear.value = date.getFullYear()
  viewMonth.value = date.getMonth() + 1
}

/**
 * 排八字
 * @returns {void}
 */
function runBaZi() {
  baziResult.value = getBaZi({
    year: Number(baziForm.year),
    month: Number(baziForm.month),
    day: Number(baziForm.day),
    hour: Number(baziForm.hour),
    gender: '男'
  })
}

/**
 * 六爻起卦
 * @returns {void}
 */
function runHexagram() {
  hexResult.value = castHexagram(hexQuestion.value.trim())
}

/**
 * 排八宅命卦
 * @returns {void}
 */
function runFengShui() {
  fsResult.value = getFengShui({ ...fsForm })
}

/**
 * 选择关注方位
 * @param {string} direction 方位
 * @returns {void}
 */
function chooseDirection(direction) {
  fsForm.direction = direction
}
</script>

<style scoped lang="scss">
.calendar-page {
  padding-top: 24rpx;
}

.month-nav {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.nav-btn {
  width: 52rpx;
  height: 52rpx;
  border-radius: 16rpx;
  border: 1rpx solid rgba(247, 200, 107, 0.3);
  background: rgba(247, 200, 107, 0.1);
  color: #f7c86b;
  text-align: center;
  line-height: 50rpx;
  font-size: 32rpx;
}

.nav-text {
  font-size: 24rpx;
  color: #f7c86b;
}

.astro-hero {
  position: relative;
  padding: 36rpx 32rpx;
  overflow: hidden;
  border-color: rgba(247, 200, 107, 0.28);
  background: linear-gradient(135deg, rgba(44, 34, 22, 0.9), rgba(18, 22, 46, 0.88));
}

.astro-ring {
  position: absolute;
  top: -140rpx;
  right: -120rpx;
  width: 420rpx;
  height: 420rpx;
  border-radius: 50%;
  border: 2rpx solid rgba(247, 200, 107, 0.22);
}

.astro-kicker {
  display: block;
  font-size: 20rpx;
  letter-spacing: 4rpx;
  color: #f7c86b;
}

.astro-title {
  display: block;
  margin-top: 12rpx;
  font-size: 52rpx;
  font-weight: 900;
  background: linear-gradient(135deg, #fbe3a1, #f1b95a, #d78a3c);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.astro-sub {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #aeb8dc;
}

.astro-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 20rpx;

  text {
    padding: 4rpx 16rpx;
    border-radius: 12rpx;
    font-size: 20rpx;
    color: #f7c86b;
    border: 1rpx solid rgba(247, 200, 107, 0.28);
  }
}

.calendar-card {
  margin-top: 24rpx;
  padding: 18rpx 12rpx;
}

.week-head,
.calendar-grid {
  display: flex;
  flex-wrap: wrap;
}

.week-head text {
  width: 14.285%;
  text-align: center;
  font-size: 20rpx;
  color: #f7c86b;
  margin-bottom: 12rpx;
}

.cal-cell {
  width: 14.285%;
  height: 96rpx;
  border: 1rpx solid transparent;
  border-radius: 16rpx;
  background: rgba(14, 19, 42, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.cal-cell--out { opacity: 0.3; }
.cal-cell--today { border-color: rgba(247, 200, 107, 0.6); }
.cal-cell--selected { border-color: #f7c86b; background: rgba(247, 200, 107, 0.16); }

.cal-day {
  font-size: 26rpx;
  font-weight: 700;
}

.cal-lunar {
  font-size: 18rpx;
  color: #7b86b0;
  max-width: 100%;
  overflow: hidden;
  white-space: nowrap;
}

.cal-lunar--festival { color: #f7c86b; }

.detail-card {
  margin-top: 24rpx;
  padding: 28rpx;
}

.detail-row {
  display: flex;
  align-items: flex-start;
  gap: 18rpx;
  margin-bottom: 20rpx;
}

.detail-label {
  width: 48rpx;
  height: 48rpx;
  flex: none;
  border-radius: 14rpx;
  text-align: center;
  line-height: 48rpx;
  font-size: 24rpx;
  font-weight: 900;
}

.detail-label--yi { background: #4be3a0; color: #0a2618; }
.detail-label--ji { background: #ff8ea8; color: #2d0a14; }

.detail-values {
  flex: 1;
  font-size: 24rpx;
  color: #aeb8dc;
}

.detail-info {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(247, 200, 107, 0.14);

  view {
    width: calc(50% - 8rpx);
    display: flex;
    justify-content: space-between;
    font-size: 22rpx;
    color: #7b86b0;
  }
}

.detail-bold { color: #eef1ff; font-weight: 600; }

.detail-extra {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(247, 200, 107, 0.14);

  text {
    display: block;
    margin-bottom: 6rpx;
    font-size: 20rpx;
    color: #7b86b0;
  }
}

.times-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 14rpx;
}

.time-card {
  width: calc(25% - 11rpx);
  padding: 16rpx 6rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.time-card--ji { border-color: rgba(75, 227, 160, 0.35); }
.time-card--xiong { border-color: rgba(255, 142, 168, 0.28); }
.time-zhi { font-size: 24rpx; font-weight: 800; }
.time-luck { font-size: 20rpx; color: #4be3a0; font-weight: 700; }
.time-card--xiong .time-luck { color: #ff8ea8; }
.time-god { font-size: 18rpx; color: #7b86b0; }

.fortune-tabs {
  display: flex;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.fortune-tab {
  flex: 1;
  height: 64rpx;
  line-height: 64rpx;
  text-align: center;
  border-radius: 18rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.2);
  background: rgba(14, 19, 42, 0.7);
  color: #aeb8dc;
  font-size: 24rpx;
}

.fortune-tab--active {
  border-color: rgba(247, 200, 107, 0.5);
  background: rgba(247, 200, 107, 0.15);
  color: #f7c86b;
  font-weight: 700;
}

.fortune-card {
  padding: 28rpx;
}

.fortune-desc {
  display: block;
  margin-bottom: 20rpx;
  font-size: 22rpx;
  color: #7b86b0;
}

.form-row {
  display: flex;
  gap: 10rpx;
}

.result-box {
  margin-top: 28rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid rgba(247, 200, 107, 0.2);
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.result-title {
  font-size: 34rpx;
  font-weight: 900;
  background: linear-gradient(135deg, #fbe3a1, #f1b95a);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.result-line {
  font-size: 24rpx;
  color: #aeb8dc;
}

.pillar-row {
  display: flex;
  gap: 12rpx;
}

.pillar-card {
  flex: 1;
  padding: 16rpx 8rpx;
  border-radius: 16rpx;
  background: rgba(247, 200, 107, 0.08);
  border: 1rpx solid rgba(247, 200, 107, 0.2);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.pillar-label { font-size: 20rpx; color: #7b86b0; }
.pillar-gz { font-size: 30rpx; font-weight: 800; color: #f7c86b; }
.pillar-note { font-size: 18rpx; color: #7b86b0; }

.yao-list {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.yao-line {
  padding: 8rpx 16rpx;
  border-radius: 10rpx;
  background: rgba(247, 200, 107, 0.08);
  font-size: 24rpx;
  color: #f7c86b;
}

.gender-picker {
  display: flex;
  gap: 8rpx;
}

.gender-btn {
  width: 70rpx;
  height: 60rpx;
  line-height: 60rpx;
  text-align: center;
  border-radius: 14rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.2);
  color: #aeb8dc;
  font-size: 24rpx;
}

.gender-btn--active {
  background: rgba(247, 200, 107, 0.18);
  border-color: #f7c86b;
  color: #f7c86b;
}

.direction-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.direction-card {
  width: calc(25% - 9rpx);
  padding: 16rpx 6rpx;
  border-radius: 16rpx;
  background: rgba(14, 19, 42, 0.7);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.direction-card--ji { border: 1rpx solid rgba(75, 227, 160, 0.4); }
.direction-card--xiong { border: 1rpx solid rgba(255, 142, 168, 0.3); }
.direction-symbol { font-size: 30rpx; color: #f7c86b; }
.direction-name { font-size: 20rpx; color: #eef1ff; }
.direction-star { font-size: 18rpx; color: #7b86b0; }

.almanac-note {
  display: block;
  margin-top: 32rpx;
  text-align: center;
  font-size: 20rpx;
  color: #7b86b0;
}
</style>

<template>
  <section class="fortune-section glass-ink">
    <div class="fortune-tabs">
      <button
        v-for="tab in TABS"
        :key="tab.key"
        type="button"
        class="fortune-tab"
        :class="{ 'fortune-tab--active': activeTab === tab.key }"
        @click="activeTab = tab.key"
      ><span class="tab-icon">{{ tab.icon }}</span>{{ tab.label }}</button>
    </div>

    <!-- 八字命理 -->
    <div v-if="activeTab === 'bazi'" class="fortune-body">
      <p class="fortune-hint">输入出生信息，排定四柱干支、十神与五行属性（民俗娱乐推演）</p>
      <div class="form-row">
        <label class="field">出生日期<input v-model="birth.date" type="date" /></label>
        <label class="field">出生时辰
          <select v-model="birth.hour">
            <option v-for="h in HOURS" :key="h.value" :value="h.value">{{ h.label }}</option>
          </select>
        </label>
        <label class="field">性别
          <select v-model="birth.gender">
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
        </label>
        <button type="button" class="gold-btn" @click="runBaZi">✦ 排盘推演</button>
      </div>

      <div v-if="baziResult" class="bazi-result">
        <div class="pillar-grid">
          <div v-for="pillar in baziResult.pillars" :key="pillar.label" class="pillar-card">
            <span class="pillar-label">{{ pillar.label }} · {{ pillar.shiShen }}</span>
            <strong class="pillar-ganzhi">{{ pillar.ganZhi }}</strong>
            <span class="pillar-nayin">{{ pillar.naYin }}</span>
          </div>
        </div>
        <div class="wuxing-box">
          <span class="wuxing-title">五行分布</span>
          <div v-for="count in wuxingList" :key="count.name" class="wuxing-row">
            <span class="wuxing-name">{{ count.name }}</span>
            <span class="wuxing-dots">
              <i v-for="n in count.value" :key="n" class="wuxing-dot" />
            </span>
            <span class="wuxing-count">{{ count.value }}</span>
          </div>
        </div>
        <div class="reading-box">
          <span class="reading-tag">日主 {{ baziResult.dayMaster }} · {{ baziResult.masterElement }}</span>
          <p>{{ baziResult.trait.text }} 命局中{{ baziResult.strongest }}气较旺，以上为传统民俗性格解读，仅供消遣。</p>
        </div>
      </div>
    </div>

    <!-- 六爻卜卦 -->
    <div v-else-if="activeTab === 'divination'" class="fortune-body">
      <p class="fortune-hint">凝神静气，默念所问之事，三枚铜钱摇六爻成卦</p>
      <div class="form-row">
        <label class="field field--wide">所问之事<input v-model="question" type="text" placeholder="例如：近期事业、出行、缘分" /></label>
        <button type="button" class="gold-btn" @click="runDivination">✦ 焚香起卦</button>
      </div>

      <div v-if="hexagram" class="hex-result">
        <div class="hex-lines">
          <div v-for="(value, index) in hexagram.yao" :key="index" class="hex-line">
            <span class="hex-pos">{{ ['上爻', '五爻', '四爻', '三爻', '二爻', '初爻'][index] }}</span>
            <span class="hex-symbol" :class="{ 'hex-symbol--moving': value === 6 || value === 9 }">
              {{ value === 9 ? '⚊○' : value === 6 ? '⚋×' : value === 7 ? '⚊' : '⚋' }}
            </span>
            <span class="hex-mark">{{ value === 9 ? '老阳动' : value === 6 ? '老阴动' : value === 7 ? '少阳' : '少阴' }}</span>
          </div>
        </div>
        <div class="hex-summary-box">
          <div class="hex-name-row">
            <span class="hex-gua">{{ hexagram.upperSymbol }}{{ hexagram.lowerSymbol }} {{ hexagram.mainName }}</span>
            <span v-if="hexagram.changedName !== hexagram.mainName" class="hex-change">之卦 → {{ hexagram.changedName }}</span>
          </div>
          <p class="hex-question">所问：{{ hexagram.question }}</p>
          <p class="hex-text">{{ hexagram.summary }}</p>
        </div>
      </div>
    </div>

    <!-- 八宅风水 -->
    <div v-else class="fortune-body">
      <p class="fortune-hint">按出生年份与性别定命卦，查看八方位吉凶与今日方位参考</p>
      <div class="form-row">
        <label class="field">出生年份<input v-model.number="fs.year" type="number" min="1930" max="2026" /></label>
        <label class="field">性别
          <select v-model="fs.gender">
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
        </label>
        <label class="field">关注方位
          <select v-model="fs.direction">
            <option v-for="dir in DIRECTIONS" :key="dir" :value="dir">{{ dir }}</option>
          </select>
        </label>
        <button type="button" class="gold-btn" @click="runFengShui">✦ 推演方位</button>
      </div>

      <div v-if="fsResult" class="fs-result">
        <div class="compass">
          <div class="compass-ring">
            <span class="compass-center">{{ fsResult.mingGuaSymbol }}<small>{{ fsResult.mingGua }}命</small></span>
            <span
              v-for="item in fsResult.directions"
              :key="item.gua"
              class="compass-point"
              :class="[`compass-point--${item.direction}`, item.luck === '吉' ? 'compass-point--luck' : 'compass-point--ban']"
            >{{ item.direction }}</span>
          </div>
        </div>
        <div class="fs-right">
          <div class="fs-badge">{{ fsResult.group }} · {{ fsResult.mingGua }}卦</div>
          <div class="direction-grid">
            <div
              v-for="item in fsResult.directions"
              :key="item.gua"
              class="direction-card"
              :class="item.luck === '吉' ? 'direction-card--luck' : 'direction-card--ban'"
            >
              <strong>{{ item.direction }}</strong>
              <span>{{ item.star }} · {{ item.luck }}</span>
            </div>
          </div>
          <p class="fs-advice">{{ fsResult.advice }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
/**
 * @file 命理三阁组件
 * @desc 八字排盘、六爻起卦与八宅风水罗盘，民俗文化娱乐互动模块
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { getBaZi, castHexagram, getFengShui } from '@/utils/almanac'

/** 顶部三阁标签 */
const TABS = [
  { key: 'bazi', icon: '☯', label: '八字命理' },
  { key: 'divination', icon: '☷', label: '六爻卜卦' },
  { key: 'fengshui', icon: '◈', label: '八宅风水' }
]
/** 十二时辰选项 */
const HOURS = [
  { value: 0, label: '子时 23-01' }, { value: 2, label: '丑时 01-03' },
  { value: 4, label: '寅时 03-05' }, { value: 6, label: '卯时 05-07' },
  { value: 8, label: '辰时 07-09' }, { value: 10, label: '巳时 09-11' },
  { value: 12, label: '午时 11-13' }, { value: 14, label: '未时 13-15' },
  { value: 16, label: '申时 15-17' }, { value: 18, label: '酉时 17-19' },
  { value: 20, label: '戌时 19-21' }, { value: 22, label: '亥时 21-23' }
]
/** 八方位列表 */
const DIRECTIONS = ['正北', '东北', '正东', '东南', '正南', '西南', '正西', '西北']
/** 五行显示顺序 */
const WUXING_ORDER = ['金', '木', '水', '火', '土']

const activeTab = ref('bazi')
const birth = reactive({ date: '1995-08-15', hour: 10, gender: '男' })
const question = ref('')
const fs = reactive({ year: 1995, gender: '男', direction: '正北' })
const baziResult = ref(null)
const hexagram = ref(null)
const fsResult = ref(null)

/**
 * 按出生信息排八字
 * @returns {void}
 */
function runBaZi() {
  const parts = String(birth.date).split('-').map(Number)
  if (parts.length !== 3 || !parts[0] || !parts[1] || !parts[2]) return
  baziResult.value = getBaZi({ year: parts[0], month: parts[1], day: parts[2], hour: Number(birth.hour), gender: birth.gender })
}

/**
 * 三枚铜钱摇六爻起卦
 * @returns {void}
 */
function runDivination() {
  hexagram.value = castHexagram(question.value.trim())
}

/**
 * 按出生信息推演八宅方位
 * @returns {void}
 */
function runFengShui() {
  fsResult.value = getFengShui({ year: Number(fs.year), gender: fs.gender, direction: fs.direction })
}

onMounted(() => {
  runBaZi()
  runFengShui()
})
</script>

<style lang="scss" scoped>
.fortune-section {
  border-radius: var(--gold-radius-lg);
  border: 1px solid var(--gold-border);
  background: rgba(15, 18, 34, 0.86);
  backdrop-filter: blur(18px);
  box-shadow: var(--gold-shadow);
  overflow: hidden;
}

.fortune-tabs {
  display: flex;
  gap: 6px;
  padding: 14px 20px 0;
  border-bottom: 1px solid var(--gold-border);
  background: linear-gradient(90deg, rgba(230, 196, 122, 0.08), transparent);
}

.fortune-tab {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border: 1px solid transparent;
  border-bottom: none;
  border-radius: 12px 12px 0 0;
  background: transparent;
  color: var(--gold-muted);
  font-family: inherit;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: color 0.25s, background 0.25s;
}

.fortune-tab:hover {
  color: var(--gold-bright);
}

.fortune-tab--active {
  color: var(--gold-bright);
  border-color: var(--gold-border);
  background: rgba(230, 196, 122, 0.12);
  box-shadow: inset 0 2px 0 var(--gold);
}

.tab-icon {
  font-size: 17px;
  color: var(--gold);
}

.fortune-body {
  padding: 22px 24px 26px;
}

.fortune-hint {
  margin: 0 0 16px;
  font-size: 12px;
  color: var(--gold-muted);
}

.form-row {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 11px;
  color: var(--gold-muted);
}

.field--wide {
  flex: 1;
  min-width: 220px;
}

.field input,
.field select {
  min-width: 130px;
  padding: 9px 12px;
  border-radius: 10px;
  border: 1px solid var(--gold-border);
  background: rgba(10, 12, 24, 0.85);
  color: var(--gold-bright);
  font-family: inherit;
  font-size: 13px;
  outline: none;
}

.field input:focus,
.field select:focus {
  border-color: var(--gold);
}

.gold-btn {
  padding: 10px 22px;
  border: 1px solid var(--gold);
  border-radius: 10px;
  background: linear-gradient(120deg, #9a6b2f, #e6c47a 50%, #b8873d);
  color: #1a1408;
  font-family: inherit;
  font-size: 13px;
  font-weight: 800;
  cursor: pointer;
  box-shadow: 0 6px 22px rgba(230, 196, 122, 0.24);
  transition: transform 0.25s, box-shadow 0.25s;
}

.gold-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 28px rgba(230, 196, 122, 0.4);
}

/* 八字排盘 */
.bazi-result {
  margin-top: 22px;
}

.pillar-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.pillar-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 16px 10px;
  border-radius: 14px;
  border: 1px solid var(--gold-border);
  background: linear-gradient(180deg, rgba(230, 196, 122, 0.1), rgba(10, 12, 24, 0.6));
}

.pillar-label {
  font-size: 11px;
  color: var(--gold-muted);
}

.pillar-ganzhi {
  font-size: 24px;
  font-weight: 800;
  letter-spacing: 3px;
  background: var(--gold-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.pillar-nayin {
  font-size: 11px;
  color: var(--gold-soft-text);
}

.wuxing-box {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 10px;
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 12px;
  border: 1px solid var(--gold-border);
  background: rgba(10, 12, 24, 0.55);
}

.wuxing-title {
  grid-column: 1 / -1;
  font-size: 11px;
  letter-spacing: 2px;
  color: var(--gold);
}

.wuxing-row {
  display: flex;
  align-items: center;
  gap: 6px;
}

.wuxing-name {
  font-size: 12px;
  font-weight: 700;
  color: var(--gold-bright);
}

.wuxing-dots {
  display: inline-flex;
  gap: 3px;
}

.wuxing-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--gold-gradient);
  box-shadow: 0 0 6px rgba(230, 196, 122, 0.5);
}

.wuxing-count {
  font-size: 11px;
  color: var(--gold-muted);
}

.reading-box {
  margin-top: 14px;
  padding: 14px 16px;
  border-radius: 12px;
  border-left: 2px solid var(--gold);
  background: rgba(230, 196, 122, 0.06);
}

.reading-tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 999px;
  border: 1px solid var(--gold-border);
  color: var(--gold);
  font-size: 11px;
  font-weight: 700;
}

.reading-box p {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--gold-soft-text);
}

/* 六爻起卦 */
.hex-result {
  display: grid;
  grid-template-columns: 0.9fr 1.1fr;
  gap: 20px;
  margin-top: 20px;
}

.hex-lines {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 14px 16px;
  border-radius: 14px;
  border: 1px solid var(--gold-border);
  background: rgba(10, 12, 24, 0.6);
}

.hex-line {
  display: grid;
  grid-template-columns: 42px 1fr 56px;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.hex-pos,
.hex-mark {
  color: var(--gold-muted);
  font-size: 11px;
}

.hex-symbol {
  text-align: center;
  font-size: 18px;
  letter-spacing: 4px;
  color: var(--gold-soft-text);
}

.hex-symbol--moving {
  color: var(--gold-bright);
  text-shadow: 0 0 12px rgba(230, 196, 122, 0.75);
}

.hex-summary-box {
  padding: 18px 20px;
  border-radius: 14px;
  border: 1px solid var(--gold-border);
  background: linear-gradient(140deg, rgba(230, 196, 122, 0.1), rgba(10, 12, 24, 0.65));
}

.hex-name-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.hex-gua {
  font-size: 22px;
  font-weight: 800;
  background: var(--gold-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hex-change {
  font-size: 12px;
  color: var(--gold);
}

.hex-question {
  margin: 12px 0 6px;
  font-size: 12px;
  color: var(--gold-muted);
}

.hex-text {
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
  color: var(--gold-soft-text);
}

/* 八宅风水罗盘 */
.fs-result {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 24px;
  align-items: center;
  margin-top: 22px;
}

.compass {
  display: flex;
  justify-content: center;
}

.compass-ring {
  position: relative;
  width: 220px;
  height: 220px;
  border-radius: 50%;
  border: 2px solid var(--gold);
  background:
    radial-gradient(circle, rgba(230, 196, 122, 0.16) 0 26%, transparent 27%),
    repeating-conic-gradient(from 0deg, rgba(230, 196, 122, 0.12) 0deg 1deg, transparent 1deg 45deg),
    rgba(10, 12, 24, 0.85);
  box-shadow: 0 0 30px rgba(230, 196, 122, 0.22), inset 0 0 24px rgba(230, 196, 122, 0.14);
}

.compass-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  font-size: 28px;
  font-weight: 800;
  color: var(--gold-bright);
  text-shadow: 0 0 14px rgba(230, 196, 122, 0.5);
}

.compass-center small {
  font-size: 11px;
  font-weight: 600;
  color: var(--gold-muted);
}

.compass-point {
  position: absolute;
  font-size: 11px;
  font-weight: 700;
}

.compass-point--luck { color: #7ce0c3; }
.compass-point--ban { color: #ff9aa8; }

.compass-point--正北 { top: 8px; left: 50%; transform: translateX(-50%); }
.compass-point--东北 { top: 22px; right: 22px; }
.compass-point--正东 { top: 50%; right: 8px; transform: translateY(-50%); }
.compass-point--东南 { bottom: 22px; right: 22px; }
.compass-point--正南 { bottom: 8px; left: 50%; transform: translateX(-50%); }
.compass-point--西南 { bottom: 22px; left: 22px; }
.compass-point--正西 { top: 50%; left: 8px; transform: translateY(-50%); }
.compass-point--西北 { top: 22px; left: 22px; }

.fs-badge {
  display: inline-block;
  margin-bottom: 12px;
  padding: 4px 12px;
  border-radius: 999px;
  border: 1px solid var(--gold-border);
  background: rgba(230, 196, 122, 0.12);
  color: var(--gold-bright);
  font-size: 12px;
  font-weight: 700;
}

.direction-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
}

.direction-card {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 9px 10px;
  border-radius: 10px;
  border: 1px solid var(--gold-border);
  background: rgba(10, 12, 24, 0.6);
}

.direction-card strong {
  font-size: 13px;
  color: var(--gold-bright);
}

.direction-card span {
  font-size: 11px;
}

.direction-card--luck span { color: #7ce0c3; }
.direction-card--ban span { color: #ff9aa8; }

.fs-advice {
  margin: 12px 0 0;
  font-size: 12px;
  line-height: 1.7;
  color: var(--gold-soft-text);
}

@media (max-width: 900px) {
  .pillar-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .wuxing-box { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .hex-result,
  .fs-result { grid-template-columns: 1fr; }
}

@media (max-width: 560px) {
  .fortune-body { padding: 18px 14px 22px; }
  .direction-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .fortune-tab { padding: 10px 12px; font-size: 13px; }
}
</style>

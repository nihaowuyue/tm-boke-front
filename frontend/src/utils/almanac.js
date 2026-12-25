/**
 * @file 黄历与民俗命理算法
 * @desc 基于 lunar-javascript 组装每日黄历属性、月历、八字排盘、六爻起卦与八宅风水，均为民俗文化娱乐数据
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { Solar } from 'lunar-javascript'

/** 星期文案 */
const WEEKDAYS = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']

/** 八卦基础信息，key 为卦名，index 为三爻自下而上二进制值（阳=1）对应的卦序 */
const BAGUA = {
  乾: { symbol: '☰', element: '金', meaning: '天 · 刚健' },
  兑: { symbol: '☱', element: '金', meaning: '泽 · 喜悦' },
  离: { symbol: '☲', element: '火', meaning: '火 · 光明' },
  震: { symbol: '☳', element: '木', meaning: '雷 · 奋起' },
  巽: { symbol: '☴', element: '木', meaning: '风 · 顺入' },
  坎: { symbol: '☵', element: '水', meaning: '水 · 险陷' },
  艮: { symbol: '☶', element: '土', meaning: '山 · 静止' },
  坤: { symbol: '☷', element: '土', meaning: '地 · 厚载' }
}

/** 三爻二进制值 0~7 对应的卦名 */
const BAGUA_BY_INDEX = ['坤', '艮', '坎', '巽', '震', '离', '兑', '乾']
/** 六十四卦行列共用的卦序 */
const BAGUA_ORDER = ['乾', '兑', '离', '震', '巽', '坎', '艮', '坤']

/** 六十四卦名称矩阵：行 = 上卦，列 = 下卦 */
const GUA_MATRIX = {
  乾: ['乾为天', '天泽履', '天火同人', '天雷无妄', '天风姤', '天水讼', '天山遁', '天地否'],
  兑: ['泽天夬', '兑为泽', '泽火革', '泽雷随', '泽风大过', '泽水困', '泽山咸', '泽地萃'],
  离: ['火天大有', '火泽睽', '离为火', '火雷噬嗑', '火风鼎', '火水未济', '火山旅', '火地晋'],
  震: ['雷天大壮', '雷泽归妹', '雷火丰', '震为雷', '雷风恒', '雷水解', '雷山小过', '雷地豫'],
  巽: ['风天小畜', '风泽中孚', '风火家人', '风雷益', '巽为风', '风水涣', '风山渐', '风地观'],
  坎: ['水天需', '水泽节', '水火既济', '水雷屯', '水风井', '坎为水', '水山蹇', '水地比'],
  艮: ['山天大畜', '山泽损', '山火贲', '山雷颐', '山风蛊', '山水蒙', '艮为山', '山地剥'],
  坤: ['地天泰', '地泽临', '地火明夷', '地雷复', '地风升', '地水师', '地山谦', '坤为地']
}

/** 八卦对应的方位与后天八卦方位名 */
const BAGUA_DIRECTION = {
  坎: '正北', 艮: '东北', 震: '正东', 巽: '东南',
  离: '正南', 坤: '西南', 兑: '正西', 乾: '西北'
}

/** 八宅游年星：四吉（生气/天医/延年/伏位）与四凶（绝命/五鬼/六煞/祸害） */
const EIGHT_MANSIONS = {
  坎: { 生气: '巽', 天医: '震', 延年: '离', 伏位: '坎', 绝命: '坤', 五鬼: '艮', 六煞: '乾', 祸害: '兑' },
  离: { 生气: '震', 天医: '坎', 延年: '巽', 伏位: '离', 绝命: '乾', 五鬼: '坤', 六煞: '艮', 祸害: '兑' },
  震: { 生气: '离', 天医: '坎', 延年: '巽', 伏位: '震', 绝命: '兑', 五鬼: '乾', 六煞: '坤', 祸害: '艮' },
  巽: { 生气: '坎', 天医: '离', 延年: '震', 伏位: '巽', 绝命: '乾', 五鬼: '坤', 六煞: '兑', 祸害: '艮' },
  乾: { 生气: '兑', 天医: '坤', 延年: '艮', 伏位: '乾', 绝命: '离', 五鬼: '巽', 六煞: '坎', 祸害: '震' },
  坤: { 生气: '乾', 天医: '艮', 延年: '兑', 伏位: '坤', 绝命: '巽', 五鬼: '震', 六煞: '离', 祸害: '坎' },
  艮: { 生气: '坤', 天医: '乾', 延年: '兑', 伏位: '艮', 绝命: '巽', 五鬼: '离', 六煞: '震', 祸害: '坎' },
  兑: { 生气: '乾', 天医: '艮', 延年: '坤', 伏位: '兑', 绝命: '震', 五鬼: '坎', 六煞: '巽', 祸害: '离' }
}

/** 吉凶星解读文案 */
const STAR_NOTES = {
  生气: '活力进取，宜开拓与求财',
  天医: '安康顺遂，宜调养与求学',
  延年: '稳长久远，宜合作与安居',
  伏位: '静守蓄势，宜沉淀与规划',
  绝命: '起伏较大，宜谨慎避冲',
  五鬼: '易生波折，宜稳守勿躁',
  六煞: '口舌纷扰，宜低调缓行',
  祸害: '小有阻滞，宜三思后动'
}

/** 五行对应的日主性格关键词（民俗娱乐文案） */
const DAY_MASTER_TRAITS = {
  金: { word: '刚毅果决', text: '重原则、讲效率，做事干脆利落，适合在规则清晰的领域发挥。' },
  木: { word: '上进通达', text: '有生发之力，善于规划与成长，适合持续积累、开拓新局。' },
  水: { word: '灵动善思', text: '思维敏捷、适应力强，擅长沟通应变与洞察细节。' },
  火: { word: '热忱明朗', text: '行动力强、待人真诚，适合表达、创造与凝聚人气。' },
  土: { word: '沉稳包容', text: '踏实可靠、重承诺，适合作长期主义与统筹协调。' }
}

/** 五行相生相克统计顺序 */
const WUXING_ORDER = ['金', '木', '水', '火', '土']

/**
 * 将八卦方位简写转换为中文方位
 * @param {string} gua 八卦名，如「离」
 * @returns {string} 中文方位，如「正南」
 * @example directionOf('离') // '正南'
 */
function directionOf(gua) {
  return BAGUA_DIRECTION[gua] || gua
}

/**
 * 组装指定日期的完整黄历信息
 * @param {Date} date 公历日期
 * @returns {Object} 当日黄历属性对象
 */
function getDayAlmanac(date) {
  const solar = Solar.fromDate(date)
  const lunar = solar.getLunar()
  const times = lunar.getTimes().slice(0, 12).map((time) => ({
    zhi: time.getZhi(),
    ganZhi: time.getGanZhi(),
    type: time.getTianShenType(),
    luck: time.getTianShenLuck(),
    god: time.getTianShen(),
    yi: time.getYi().slice(0, 3),
    ji: time.getJi().slice(0, 3)
  }))
  return {
    dateKey: `${solar.getYear()}-${String(solar.getMonth()).padStart(2, '0')}-${String(solar.getDay()).padStart(2, '0')}`,
    solar: {
      year: solar.getYear(),
      month: solar.getMonth(),
      day: solar.getDay(),
      week: solar.getWeekInChinese(),
      xingZuo: `${solar.getXingZuo()}座`,
      festival: solar.getFestivals().join('、')
    },
    lunar: {
      yearGanZhi: lunar.getYearInGanZhi(),
      monthGanZhi: lunar.getMonthInGanZhi(),
      dayGanZhi: lunar.getDayInGanZhi(),
      yearInChinese: lunar.getYearInChinese(),
      monthInChinese: lunar.getMonthInChinese(),
      dayInChinese: lunar.getDayInChinese(),
      shengXiao: lunar.getYearShengXiao(),
      jieQi: lunar.getJieQi(),
      festival: lunar.getFestivals().concat(lunar.getOtherFestivals()).join('、'),
      yi: lunar.getDayYi(),
      ji: lunar.getDayJi(),
      chong: lunar.getDayChongDesc(),
      sha: lunar.getDaySha(),
      pengZuGan: lunar.getPengZuGan(),
      pengZuZhi: lunar.getPengZuZhi(),
      jiShen: lunar.getDayJiShen(),
      xiongSha: lunar.getDayXiongSha(),
      tianShen: lunar.getDayTianShen(),
      tianShenType: lunar.getDayTianShenType(),
      tianShenLuck: lunar.getDayTianShenLuck(),
      zhiXing: lunar.getZhiXing(),
      xiu: `${lunar.getXiu()}${lunar.getZheng()}${lunar.getAnimal()}`,
      xiuLuck: lunar.getXiuLuck(),
      nayin: lunar.getDayNaYin(),
      cai: directionOf(lunar.getDayPositionCai()),
      xi: directionOf(lunar.getDayPositionXi()),
      fu: directionOf(lunar.getDayPositionFu()),
      yangGui: directionOf(lunar.getDayPositionYangGui()),
      yinGui: directionOf(lunar.getDayPositionYinGui()),
      taiSui: lunar.getYearPositionTaiSuiDesc(),
      dayLu: lunar.getDayLu(),
      xunKong: lunar.getDayXunKong(),
      shuJiu: lunar.getShuJiu() ? lunar.getShuJiu().getName() : '',
      wuHou: lunar.getWuHou(),
      liuYao: lunar.getLiuYao(),
      times
    }
  }
}

/**
 * 生成指定年月的 6x7 月历网格，周一为一周起始
 * @param {number} year 公历年
 * @param {number} month 公历月 1~12
 * @returns {Array<Object>} 42 个日期格，含当日黄历摘要
 */
function getMonthCalendar(year, month) {
  const first = new Date(year, month - 1, 1)
  const offset = (first.getDay() + 6) % 7
  const start = new Date(year, month - 1, 1 - offset)
  const cells = []
  for (let i = 0; i < 42; i++) {
    const date = new Date(start.getFullYear(), start.getMonth(), start.getDate() + i)
    const item = getDayAlmanac(date)
    cells.push({
      key: item.dateKey,
      date,
      inMonth: date.getMonth() === month - 1,
      day: date.getDate(),
      lunarDay: item.lunar.dayInChinese,
      lunarMonth: item.lunar.monthInChinese,
      jieQi: item.lunar.jieQi,
      festival: item.solar.festival || item.lunar.festival,
      yi: item.lunar.yi[0] || '',
      ji: item.lunar.ji[0] || '',
      luck: item.lunar.tianShenLuck
    })
  }
  return cells
}

/**
 * 根据出生信息排八字并生成五行统计与通俗解读
 * @param {{year: number, month: number, day: number, hour: number, gender: string}} birth 出生年月日时与性别
 * @returns {Object} 四柱、五行、纳音与命格解读
 */
function getBaZi(birth) {
  const solar = Solar.fromYmdHms(birth.year, birth.month, birth.day, Number(birth.hour), 0, 0)
  const lunar = solar.getLunar()
  const ec = lunar.getEightChar()
  const pillars = [
    { label: '年柱', ganZhi: ec.getYear(), naYin: ec.getYearNaYin(), shiShen: ec.getYearShiShenGan() },
    { label: '月柱', ganZhi: ec.getMonth(), naYin: ec.getMonthNaYin(), shiShen: ec.getMonthShiShenGan() },
    { label: '日柱', ganZhi: ec.getDay(), naYin: ec.getDayNaYin(), shiShen: '日元' },
    { label: '时柱', ganZhi: ec.getTime(), naYin: ec.getTimeNaYin(), shiShen: ec.getTimeShiShenGan() }
  ]
  const wuxing = { 金: 0, 木: 0, 水: 0, 火: 0, 土: 0 }
  pillars.forEach((pillar) => {
    const chars = pillar.ganZhi.split('')
    const ganElement = LunarElement(chars[0])
    const zhiElement = LunarElement(chars[1])
    if (ganElement) wuxing[ganElement] += 1
    if (zhiElement) wuxing[zhiElement] += 1
  })
  const dayMaster = ec.getDayGan()
  const masterElement = LunarElement(dayMaster) || '木'
  const trait = DAY_MASTER_TRAITS[masterElement]
  const strongest = WUXING_ORDER.reduce((a, b) => (wuxing[a] >= wuxing[b] ? a : b))
  return {
    ganZhi: `${ec.getYear()} ${ec.getMonth()} ${ec.getDay()} ${ec.getTime()}`,
    shengXiao: lunar.getYearShengXiao(),
    xingZuo: solar.getXingZuo() + '座',
    dayMaster,
    masterElement,
    trait,
    strongest,
    wuxing,
    pillars,
    naYin: pillars.map((p) => p.naYin)
  }
}

/** 天干地支五行对照，用于八字五行计数 */
const ELEMENT_MAP = {
  甲: '木', 乙: '木', 丙: '火', 丁: '火', 戊: '土', 己: '土', 庚: '金', 辛: '金', 壬: '水', 癸: '水',
  子: '水', 丑: '土', 寅: '木', 卯: '木', 辰: '土', 巳: '火', 午: '火', 未: '土', 申: '金', 酉: '金', 戌: '土', 亥: '水'
}

/**
 * 查询单个天干或地支的五行属性
 * @param {string} char 天干或地支
 * @returns {string} 五行名
 */
function LunarElement(char) {
  return ELEMENT_MAP[char] || ''
}

/**
 * 三枚铜钱摇一爻：三背为老阳9、两背为少阳7、一背为少阴8、无背为老阴6
 * @returns {number} 6/7/8/9
 */
function castOneYao() {
  const heads = [0, 1, 2].filter(() => Math.random() < 0.5).length
  if (heads === 3) return 9
  if (heads === 2) return 7
  if (heads === 1) return 8
  return 6
}

/**
 * 依六爻摇卦结果计算本卦、变卦与动爻
 * @param {string} question 所问之事
 * @returns {Object} 六爻、本卦、变卦、动爻与解读
 */
function castHexagram(question) {
  const yao = []
  for (let i = 0; i < 6; i++) yao.push(castOneYao())
  const toBinary = (list) => (list[0] >= 7 ? 1 : 0) + (list[1] >= 7 ? 2 : 0) + (list[2] >= 7 ? 4 : 0)
  const lower = BAGUA_BY_INDEX[toBinary(yao.slice(0, 3))]
  const upper = BAGUA_BY_INDEX[toBinary(yao.slice(3, 6))]
  const changed = yao.map((v) => (v === 9 ? 8 : v === 6 ? 7 : v))
  const lowerChanged = BAGUA_BY_INDEX[toBinary(changed.slice(0, 3))]
  const upperChanged = BAGUA_BY_INDEX[toBinary(changed.slice(3, 6))]
  const moving = yao.map((v, i) => (v === 6 || v === 9 ? i + 1 : 0)).filter(Boolean)
  const upperInfo = BAGUA[upper]
  const lowerInfo = BAGUA[lower]
  return {
    question: question || '随缘一问',
    yao: yao.slice().reverse(),
    lower,
    upper,
    mainName: GUA_MATRIX[upper][BAGUA_ORDER.indexOf(lower)],
    changedName: GUA_MATRIX[upperChanged][BAGUA_ORDER.indexOf(lowerChanged)],
    moving,
    upperSymbol: upperInfo.symbol,
    lowerSymbol: lowerInfo.symbol,
    summary: `上${upper}下${lower}，${upperInfo.meaning}作用于${lowerInfo.meaning}；${upperInfo.element}与${lowerInfo.element}相参，${moving.length ? `第 ${moving.join('、')} 爻发动，事态有转机，宜顺势而为。` : '六爻安静，局势平稳，宜守常待时。'}`
  }
}

/**
 * 按出生年份与性别计算八宅命卦与八方位吉凶
 * @param {{year: number, gender: string, direction: string}} params 出生年份、性别与关注方位
 * @returns {Object} 命卦、东西四命、八方位吉凶与所选方位解读
 */
function getFengShui(params) {
  const year = Number(params.year) || 1995
  const isMale = params.gender === '男'
  const twoDigit = ((year % 100) + 100) % 100
  let number = isMale ? (100 - twoDigit) % 9 : (twoDigit - 4 + 9) % 9
  if (number === 0) number = 9
  const mingGua = number === 5 ? (isMale ? '坤' : '艮') : { 1: '坎', 2: '坤', 3: '震', 4: '巽', 6: '乾', 7: '兑', 8: '艮', 9: '离' }[number]
  const eastGroup = ['坎', '离', '震', '巽'].includes(mingGua)
  const table = EIGHT_MANSIONS[mingGua]
  const directions = BAGUA_ORDER.map((gua) => {
    const star = Object.keys(table).find((key) => table[key] === gua)
    return {
      gua,
      direction: BAGUA_DIRECTION[gua],
      symbol: BAGUA[gua].symbol,
      star,
      luck: ['生气', '天医', '延年', '伏位'].includes(star) ? '吉' : '凶',
      note: STAR_NOTES[star]
    }
  })
  const selected = directions.find((item) => item.direction === params.direction) || directions[0]
  return {
    mingGua,
    mingGuaSymbol: BAGUA[mingGua].symbol,
    group: eastGroup ? '东四命' : '西四命',
    directions,
    selected,
    advice: `${params.direction || selected.direction}属${selected.star}方（${selected.luck}），${selected.note}。${eastGroup ? '东四命宜取坎、离、震、巽方位' : '西四命宜取乾、坤、艮、兑方位'}。`
  }
}

export { WEEKDAYS, BAGUA, BAGUA_DIRECTION, getDayAlmanac, getMonthCalendar, getBaZi, castHexagram, getFengShui }

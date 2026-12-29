/**
 * @file 身份证前端 OCR 识别工具
 * @desc 用 tesseract.js 在浏览器本地识别身份证正面，解析姓名、身份证号、性别、出生日期与住址，不占服务器资源、无需密钥
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */

/** 证件标签词，用于排除被误识别为姓名的内容 */
const ID_CARD_LABELS = ['姓名', '性别', '民族', '出生', '住址', '公民身份号码', '签发机关', '有效期限']
/** 身份证校验位权重，GB11643-1999 */
const ID_WEIGHTS = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2]
/** 身份证校验位映射，GB11643-1999 */
const ID_CHECK_CODES = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2']

/**
 * 识别身份证图片并回显结构化字段
 * @param {string|File} image 图片地址或本地 File 对象
 * @param {Function} [onProgress] 识别进度回调，参数为 0-100 的整数
 * @returns {Promise<Object>} {realName,idCard,gender,birthday,address,confidence,needReview,message}
 * @example recognizeIdCard(file, (p) => { ocrProgress.value = p }).then((res) => { form.realName = res.realName })
 */
export function recognizeIdCard(image, onProgress) {
  return import('tesseract.js').then(({ createWorker }) => createWorker('chi_sim', 1, {
    logger: (msg) => {
      if (msg.status === 'recognizing text' && onProgress) {
        onProgress(Math.round(msg.progress * 100))
      }
    }
  })).then((worker) => worker.recognize(image)
    .then((result) => {
      const parsed = parseIdCardText(result.data?.text || '')
      parsed.confidence = Math.round(result.data?.confidence ?? 0)
      parsed.needReview = !parsed.realName || !isValidIdCard(parsed.idCard) || parsed.confidence < 70
      parsed.message = parsed.needReview ? '识别结果请仔细核对，可手动修改' : '识别完成，请核对回填信息'
      return parsed
    })
    .finally(() => worker.terminate()))
}

/**
 * 从 OCR 文本中解析身份证字段
 * @param {string} text OCR 原始文本
 * @returns {Object} {realName,idCard,gender,birthday,address}
 * @example parseIdCardText('姓名 张三 公民身份号码 110101199001011234')
 */
export function parseIdCardText(text) {
  const lines = text.split(/\r?\n/).map((line) => line.trim()).filter(Boolean)
  const joined = lines.join(' ')
  const idMatch = joined.match(/[1-9]\d{5}(?:19|20)\d{2}(?:0[1-9]|1[0-2])(?:0[1-9]|[12]\d|3[01])\d{3}[\dXx]/)
  const idCard = idMatch ? idMatch[0].toUpperCase() : ''
  const genderMatch = joined.match(/性\s*别\s*[:：]?\s*([男女])/)
  const birthMatch = joined.match(/出\s*生\s*[:：]?\s*(\d{4})\D+(\d{1,2})\D+(\d{1,2})/)
  const addressMatch = joined.match(/住\s*址\s*[:：]?\s*(.+?)(?=\s*(?:公民身份号码|姓名|性别|民族|出生|$))/)
  return {
    realName: extractName(lines, joined),
    idCard,
    gender: genderMatch ? genderMatch[1] : genderFromIdCard(idCard),
    birthday: birthMatch
      ? `${birthMatch[1]}-${birthMatch[2].padStart(2, '0')}-${birthMatch[3].padStart(2, '0')}`
      : birthdayFromIdCard(idCard),
    address: addressMatch ? addressMatch[1].trim() : ''
  }
}

/**
 * 校验 18 位身份证号校验位是否正确
 * @param {string} idCard 身份证号
 * @returns {boolean} 是否合法
 * @example isValidIdCard('110101199001011234')
 */
export function isValidIdCard(idCard) {
  if (!/^\d{17}[\dX]$/.test(idCard)) return false
  let sum = 0
  for (let i = 0; i < 17; i += 1) {
    sum += Number(idCard[i]) * ID_WEIGHTS[i]
  }
  return ID_CHECK_CODES[sum % 11] === idCard[17]
}

/** 从独立中文行或「姓名」标签后提取真实姓名 */
function extractName(lines, joined) {
  const labeled = joined.match(/姓\s*名\s*[:：]?\s*([\u4e00-\u9fa5·]{2,10})/)
  if (labeled) return labeled[1]
  const candidate = lines.find((line) => /^[\u4e00-\u9fa5·]{2,5}$/.test(line)
    && !ID_CARD_LABELS.some((label) => line.includes(label)))
  return candidate || ''
}

/**
 * 从身份证号第 17 位推导性别
 * @param {string} idCard 身份证号
 * @returns {string} 男、女或空字符串
 * @example genderFromIdCard('110101199001011234')
 */
export function genderFromIdCard(idCard) {
  if (!/^\d{17}[\dX]$/.test(idCard)) return ''
  return Number(idCard[16]) % 2 === 1 ? '男' : '女'
}

/**
 * 从身份证号第 7-14 位推导出生日期
 * @param {string} idCard 身份证号
 * @returns {string} yyyy-MM-dd 或空字符串
 * @example birthdayFromIdCard('110101199001011234')
 */
export function birthdayFromIdCard(idCard) {
  if (!/^\d{17}[\dX]$/.test(idCard)) return ''
  return `${idCard.substring(6, 10)}-${idCard.substring(10, 12)}-${idCard.substring(12, 14)}`
}

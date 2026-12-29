/**
 * @file 身份证前端 OCR 识别工具
 * @desc 基于 @luciaocr/vue 在浏览器本地离线识别身份证，直接返回结构化字段并做身份证号校验，不占服务器资源、无需密钥
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 2.0.0
 */

/** 身份证校验位权重，GB11643-1999 */
const ID_WEIGHTS = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2]
/** 身份证校验位映射，GB11643-1999 */
const ID_CHECK_CODES = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2']

/** 复用的浏览器 OCR 实例，避免重复初始化加载模型 */
let ocrInstance = null

/**
 * 识别身份证图片并回显结构化字段
 * @param {string|File} image 图片地址或本地 File 对象
 * @param {Function} [onProgress] 初始化进度回调，参数为引擎加载阶段文案
 * @returns {Promise<Object>} {realName,idCard,gender,birthday,address,confidence,needReview,message}
 * @example recognizeIdCard(url, (stage) => { ocrStage.value = stage }).then((res) => { form.realName = res.realName })
 */
export function recognizeIdCard(image, onProgress) {
  return import('@luciaocr/vue').then(({ createVueOCR }) => {
    if (!ocrInstance) {
      ocrInstance = createVueOCR({
        initTimeout: 60000,
        recognizeTimeout: 60000,
        onProgress: (message) => {
          if (onProgress) onProgress(String(message || ''))
        }
      })
    }
    return ocrInstance.init()
  }).then(() => ocrInstance.recognize(image, 'idCard-CN'))
    .then((result) => {
      const idCard = String(result.idNumber || '').trim().toUpperCase()
      const valid = !!result.valid && isValidIdCard(idCard)
      return {
        realName: String(result.name || '').trim(),
        idCard,
        gender: String(result.gender || genderFromIdCard(idCard)).trim(),
        birthday: normalizeBirthday(result.birthDate) || birthdayFromIdCard(idCard),
        address: String(result.address || '').trim(),
        confidence: valid ? 100 : 0,
        needReview: !valid || !result.name,
        message: valid ? '识别完成，请核对回填信息' : '识别结果请仔细核对，可手动修改'
      }
    })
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

/** 把「1949年12月31日」统一转为 yyyy-MM-dd */
function normalizeBirthday(raw) {
  const text = String(raw || '')
  const match = text.match(/(\d{4})\D+(\d{1,2})\D+(\d{1,2})/)
  if (!match) return text
  return `${match[1]}-${match[2].padStart(2, '0')}-${match[3].padStart(2, '0')}`
}

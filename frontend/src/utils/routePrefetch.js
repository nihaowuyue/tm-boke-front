/**
 * @file 路由智能预取
 * @desc 基于一阶马尔可夫转移矩阵学习用户跳转习惯，在浏览器空闲时预取最可能的下一路由 chunk
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */

/** localStorage 键，转移计数持久化 */
const TRANSITION_KEY = 'blog_route_transitions'
/** 单条转移最多保留次数，防止数值膨胀 */
const MAX_COUNT = 999
/** 预取置信度阈值：目标转移占比超过该值才预取 */
const CONFIDENCE = 0.25

/**
 * 读取转移矩阵 from -> { to: count }
 * @returns {Object} 转移矩阵
 */
function loadMatrix() {
  try {
    const value = JSON.parse(localStorage.getItem(TRANSITION_KEY) || '{}')
    return value && typeof value === 'object' ? value : {}
  } catch (e) {
    return {}
  }
}

/**
 * 记录一次路由跳转并预测下一个最可能路由
 * @param {string} from 来源路由 path
 * @param {string} to 目标路由 path
 * @returns {string|null} 预测的最可能下一路由，不足以预测时返回 null
 */
export function learnTransition(from, to) {
  if (!from || !to || from === to) return null
  const matrix = loadMatrix()
  const row = matrix[from] || {}
  row[to] = Math.min(MAX_COUNT, (row[to] || 0) + 1)
  matrix[from] = row
  try {
    localStorage.setItem(TRANSITION_KEY, JSON.stringify(matrix))
  } catch (e) {
    // 存储满时忽略
  }
  return predictNext(to, matrix)
}

/**
 * 依据转移矩阵预测下一路由，需总样本 >= 2 且置信度达阈值
 * @param {string} current 当前路由 path
 * @param {Object} matrix 转移矩阵
 * @returns {string|null} 预测路由或 null
 */
export function predictNext(current, matrix = loadMatrix()) {
  const row = matrix[current]
  if (!row) return null
  const entries = Object.entries(row)
  const total = entries.reduce((sum, [, count]) => sum + count, 0)
  if (total < 2) return null
  entries.sort((a, b) => b[1] - a[1])
  const [top, count] = entries[0]
  return count / total >= CONFIDENCE ? top : null
}

/**
 * 在浏览器空闲时预取目标路由的懒加载组件
 * @param {Object} router Vue Router 实例
 * @param {string} path 目标路由 path
 * @returns {void}
 */
export function prefetchRoute(router, path) {
  if (!router || !path) return
  const record = router.resolve(path)?.matched?.slice(-1)[0]
  const loader = record && record.components && record.components.default
  if (typeof loader !== 'function') return
  const run = () => loader().catch(() => {})
  if (window.requestIdleCallback) {
    window.requestIdleCallback(run, { timeout: 1500 })
  } else {
    setTimeout(run, 300)
  }
}

/**
 * 安装路由学习器：监听跳转、学习转移、空闲预取预测路由
 * @param {Object} router Vue Router 实例
 * @returns {() => void} 卸载函数
 * @example const stop = installRoutePrefetch(router)
 */
export function installRoutePrefetch(router) {
  let prev = ''
  router.afterEach((to) => {
    const predicted = learnTransition(prev, to.path)
    if (predicted) prefetchRoute(router, predicted)
    prev = to.path
  })
  return () => { prev = '' }
}

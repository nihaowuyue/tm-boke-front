/**
 * @file 自适应性能调度
 * @desc 采集 LCP/INP 真实指标并按设备能力分级，输出动效强度档位供渲染层自适应
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */

/** 动效档位：full 全量 / lite 精简 / off 关闭 */
export const PERF_TIER = { FULL: 2, LITE: 1, OFF: 0 }

/**
 * 依据硬件并发数、设备内存、网络类型评估设备能力档位
 * 弱设备主动降级粒子与动效，避免移动端发热与卡顿
 * @returns {number} PERF_TIER 档位
 */
export function detectTier() {
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    return PERF_TIER.OFF
  }
  const cores = navigator.hardwareConcurrency || 4
  const memory = navigator.deviceMemory || 4
  const net = navigator.connection && navigator.connection.effectiveType
  const slowNet = net === 'slow-2g' || net === '2g'
  if (cores <= 2 || memory <= 2 || slowNet) return PERF_TIER.OFF
  if (cores <= 4 || memory <= 4) return PERF_TIER.LITE
  return PERF_TIER.FULL
}

/**
 * 启动核心 Web Vitals 采集与实时降级
 * LCP 超过阈值时把档位下调一级，供订阅者响应
 * @param {function} onChange 档位变化回调 (tier, metrics) => void
 * @returns {{ stop: () => void, metrics: Object }} 含停止方法与指标快照
 * @example const gov = startPerfGovernor((tier) => setMotionTier(tier))
 */
export function startPerfGovernor(onChange) {
  const metrics = { lcp: null, inp: null, tier: detectTier() }
  let observers = []
  let degraded = false

  /** 依据 LCP 做一次兜底降级 */
  function maybeDegrade(reason, value) {
    if (degraded) return
    if (reason === 'lcp' && value > 2500) {
      degraded = true
      metrics.tier = Math.max(PERF_TIER.OFF, metrics.tier - 1)
      if (onChange) onChange(metrics.tier, metrics)
    }
  }

  if (typeof PerformanceObserver !== 'undefined') {
    try {
      const lcpObs = new PerformanceObserver((list) => {
        const entries = list.getEntries()
        const last = entries[entries.length - 1]
        metrics.lcp = Math.round(last.startTime)
        maybeDegrade('lcp', metrics.lcp)
      })
      lcpObs.observe({ type: 'largest-contentful-paint', buffered: true })
      observers.push(lcpObs)
    } catch (e) {
      // 浏览器不支持该指标时忽略
    }
    try {
      const inpObs = new PerformanceObserver((list) => {
        for (const entry of list.getEntries()) {
          if (entry.duration > metrics.inp) metrics.inp = Math.round(entry.duration)
        }
      })
      inpObs.observe({ type: 'event', buffered: true, durationThreshold: 40 })
      observers.push(inpObs)
    } catch (e) {
      // 浏览器不支持该指标时忽略
    }
  }

  if (onChange) onChange(metrics.tier, metrics)

  return {
    metrics,
    stop() {
      observers.forEach((obs) => obs.disconnect())
      observers = []
    }
  }
}

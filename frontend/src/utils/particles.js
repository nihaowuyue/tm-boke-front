/**
 * @file 背景粒子动画
 * @desc canvas 轻量粒子漂浮，数量随视口自适应且设上限，兼容减少动画偏好与页面隐藏
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */

/** 粒子数量上限，避免过多粒子影响性能 */
const MAX_PARTICLES = 26
/** 每颗粒子平均占据的像素面积，用于按视口估算数量 */
const AREA_PER_PARTICLE = 45000
/** 粒子连线最大距离（像素） */
const LINK_DISTANCE = 110
/** 粒子配色，低透明度，明暗主题下均可见 */
const COLORS = ['rgba(91, 91, 214, 0.35)', 'rgba(14, 165, 183, 0.30)', 'rgba(236, 72, 153, 0.25)']

/**
 * 在指定 canvas 上启动背景粒子动画，粒子数随性能档位自适应
 * @param {HTMLCanvasElement} canvas 目标画布
 * @param {number} tier 性能档位 0关闭 1精简 2全量，默认全量
 * @returns {{ stop: () => void, setTier: (number) => void }} 含停止与动态调整档位的方法
 * @example const anim = startParticles(canvasEl, 2); anim.setTier(1)
 */
export function startParticles(canvas, tier = 2) {
  if (!canvas || tier === 0 || window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    return { stop() {}, setTier() {} }
  }
  let tierScale = tier === 1 ? 0.5 : 1
  const ctx = canvas.getContext('2d')
  if (!ctx) {
    return { stop() {} }
  }

  let width = 0
  let height = 0
  let particles = []
  let rafId = 0
  let stopped = false

  /** 按视口尺寸重置画布与粒子 */
  function resize() {
    const dpr = Math.min(window.devicePixelRatio || 1, 2)
    width = window.innerWidth
    height = window.innerHeight
    canvas.width = width * dpr
    canvas.height = height * dpr
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
    const count = Math.max(6, Math.min(Math.round(MAX_PARTICLES * tierScale), Math.floor((width * height) / AREA_PER_PARTICLE)))
    particles = Array.from({ length: count }, () => ({
      x: Math.random() * width,
      y: Math.random() * height,
      vx: (Math.random() - 0.5) * 0.35,
      vy: (Math.random() - 0.5) * 0.35,
      r: 1.5 + Math.random() * 1.8,
      color: COLORS[Math.floor(Math.random() * COLORS.length)]
    }))
  }

  /** 绘制一帧并推进粒子位置 */
  function frame() {
    if (stopped) return
    ctx.clearRect(0, 0, width, height)
    for (let i = 0; i < particles.length; i++) {
      const p = particles[i]
      p.x += p.vx
      p.y += p.vy
      if (p.x < 0 || p.x > width) p.vx = -p.vx
      if (p.y < 0 || p.y > height) p.vy = -p.vy
      ctx.beginPath()
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
      ctx.fillStyle = p.color
      ctx.fill()
      for (let j = i + 1; j < particles.length; j++) {
        const q = particles[j]
        const dist = Math.hypot(p.x - q.x, p.y - q.y)
        if (dist < LINK_DISTANCE) {
          ctx.beginPath()
          ctx.moveTo(p.x, p.y)
          ctx.lineTo(q.x, q.y)
          ctx.strokeStyle = `rgba(91, 91, 214, ${(1 - dist / LINK_DISTANCE) * 0.12})`
          ctx.lineWidth = 0.6
          ctx.stroke()
        }
      }
    }
    rafId = requestAnimationFrame(frame)
  }

  /** 页面隐藏时暂停，恢复时继续 */
  function onVisibility() {
    if (document.hidden) {
      cancelAnimationFrame(rafId)
    } else if (!stopped) {
      rafId = requestAnimationFrame(frame)
    }
  }

  let resizeTimer = 0
  /** 窗口尺寸变化时防抖重建 */
  function onResize() {
    clearTimeout(resizeTimer)
    resizeTimer = setTimeout(resize, 200)
  }

  resize()
  rafId = requestAnimationFrame(frame)
  window.addEventListener('resize', onResize)
  document.addEventListener('visibilitychange', onVisibility)

  return {
    setTier(nextTier) {
      if (nextTier === 0) {
        stopped = true
        cancelAnimationFrame(rafId)
        ctx.clearRect(0, 0, width, height)
        return
      }
      tierScale = nextTier === 1 ? 0.5 : 1
      resize()
      if (stopped) {
        stopped = false
        rafId = requestAnimationFrame(frame)
      }
    },
    stop() {
      stopped = true
      cancelAnimationFrame(rafId)
      clearTimeout(resizeTimer)
      window.removeEventListener('resize', onResize)
      document.removeEventListener('visibilitychange', onVisibility)
    }
  }
}

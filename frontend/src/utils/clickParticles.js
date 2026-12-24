/**
 * @file 鼠标点击粒子特效
 * @desc canvas 点击迸发粒子，同时存活粒子上限 30，空闲时停止动画帧以省电
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */

/** 同时存活粒子上限，防止移动端发热 */
const MAX_PARTICLES = 30
/** 单次点击迸发粒子数 */
const BURST_COUNT = 8
/** 粒子颜色，低透明度，明暗主题下均可见 */
const COLORS = ['rgba(91, 91, 214, 0.75)', 'rgba(14, 165, 183, 0.7)', 'rgba(236, 72, 153, 0.65)']

/**
 * 启动全屏点击粒子特效
 * @returns {{ stop: () => void }} 含停止方法的对象
 * @example const fx = startClickParticles(); fx.stop()
 */
export function startClickParticles() {
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    return { stop() {} }
  }

  const canvas = document.createElement('canvas')
  canvas.className = 'app-click-particles'
  document.body.appendChild(canvas)
  const ctx = canvas.getContext('2d')
  if (!ctx) {
    canvas.remove()
    return { stop() {} }
  }

  let width = 0
  let height = 0
  let particles = []
  let rafId = 0
  let stopped = false

  /** 按视口尺寸重置画布，devicePixelRatio 上限 2 */
  function resize() {
    const dpr = Math.min(window.devicePixelRatio || 1, 2)
    width = window.innerWidth
    height = window.innerHeight
    canvas.width = width * dpr
    canvas.height = height * dpr
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  }

  /** 在点击坐标迸发一簇粒子，超出上限时丢弃最旧的 */
  function burst(x, y) {
    for (let i = 0; i < BURST_COUNT; i++) {
      const angle = Math.random() * Math.PI * 2
      const speed = 1.2 + Math.random() * 2.4
      particles.push({
        x,
        y,
        vx: Math.cos(angle) * speed,
        vy: Math.sin(angle) * speed,
        life: 1,
        decay: 0.025 + Math.random() * 0.02,
        r: 1.5 + Math.random() * 2,
        color: COLORS[Math.floor(Math.random() * COLORS.length)]
      })
    }
    if (particles.length > MAX_PARTICLES) {
      particles = particles.slice(-MAX_PARTICLES)
    }
    if (!rafId) {
      rafId = requestAnimationFrame(frame)
    }
  }

  /** 绘制一帧，推进粒子并回收已淡出的粒子 */
  function frame() {
    if (stopped) return
    ctx.clearRect(0, 0, width, height)
    particles = particles.filter((p) => p.life > 0)
    for (const p of particles) {
      p.x += p.vx
      p.y += p.vy
      p.vy += 0.06
      p.life -= p.decay
      ctx.globalAlpha = Math.max(p.life, 0)
      ctx.beginPath()
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
      ctx.fillStyle = p.color
      ctx.fill()
    }
    ctx.globalAlpha = 1
    if (particles.length > 0) {
      rafId = requestAnimationFrame(frame)
    } else {
      rafId = 0
    }
  }

  /** 点击页面任意位置触发迸发 */
  function onClick(event) {
    burst(event.clientX, event.clientY)
  }

  resize()
  window.addEventListener('resize', resize)
  document.addEventListener('click', onClick)

  return {
    stop() {
      stopped = true
      cancelAnimationFrame(rafId)
      window.removeEventListener('resize', resize)
      document.removeEventListener('click', onClick)
      canvas.remove()
    }
  }
}

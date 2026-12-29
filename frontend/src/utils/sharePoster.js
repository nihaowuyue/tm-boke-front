/**
 * @file 文章分享海报生成
 * @desc 用 Canvas 在本地绘制渐变分享卡片，不上传图片、不调用外部接口、不占服务器资源
 * @author WorkBuddy
 * @create 2026-12-29
 * @version 1.0.0
 */

/** 海报画布尺寸 */
const POSTER_WIDTH = 750
const POSTER_HEIGHT = 1080

/**
 * 按像素宽度拆分中文与英文混排文本
 * @param {CanvasRenderingContext2D} ctx 画布上下文
 * @param {string} text 原始文本
 * @param {number} maxWidth 单行最大宽度
 * @param {number} maxLines 最多行数
 * @returns {string[]} 换行后的文本行
 */
function wrapText(ctx, text, maxWidth, maxLines) {
  const lines = []
  let line = ''
  for (const char of String(text || '')) {
    if (ctx.measureText(line + char).width > maxWidth && line) {
      lines.push(line)
      line = char
      if (lines.length === maxLines) break
    } else {
      line += char
    }
  }
  if (lines.length < maxLines && line) lines.push(line)
  if (lines.length === maxLines) {
    const last = lines[maxLines - 1]
    if (ctx.measureText(last).width > maxWidth - 24) {
      lines[maxLines - 1] = `${last.slice(0, -1)}…`
    }
  }
  return lines
}

/**
 * 生成文章分享海报
 * @param {Object} article 文章对象，含 title/summary/categoryName/viewCount/publishedAt
 * @returns {Promise<Blob>} PNG 图片 Blob
 * @example createArticlePoster(article).then((blob) => { posterUrl.value = URL.createObjectURL(blob) })
 */
export function createArticlePoster(article) {
  return new Promise((resolve, reject) => {
    const canvas = document.createElement('canvas')
    canvas.width = POSTER_WIDTH
    canvas.height = POSTER_HEIGHT
    const ctx = canvas.getContext('2d')

    const bg = ctx.createLinearGradient(0, 0, POSTER_WIDTH, POSTER_HEIGHT)
    bg.addColorStop(0, '#2b2468')
    bg.addColorStop(0.5, '#4c2b8a')
    bg.addColorStop(1, '#8b3d84')
    ctx.fillStyle = bg
    ctx.fillRect(0, 0, POSTER_WIDTH, POSTER_HEIGHT)

    // 柔光装饰与网格质感
    const glow = ctx.createRadialGradient(620, 180, 20, 620, 180, 360)
    glow.addColorStop(0, 'rgba(255, 135, 184, 0.35)')
    glow.addColorStop(1, 'rgba(255, 135, 184, 0)')
    ctx.fillStyle = glow
    ctx.fillRect(0, 0, POSTER_WIDTH, POSTER_HEIGHT)

    ctx.fillStyle = 'rgba(255, 255, 255, 0.07)'
    for (let x = 60; x < POSTER_WIDTH; x += 60) ctx.fillRect(x, 0, 1, POSTER_HEIGHT)
    for (let y = 60; y < POSTER_HEIGHT; y += 60) ctx.fillRect(0, y, POSTER_WIDTH, 1)

    ctx.fillStyle = '#ffffff'
    ctx.font = '700 30px sans-serif'
    ctx.fillText('✦ 个人博客', 64, 96)
    ctx.fillStyle = 'rgba(255, 255, 255, 0.65)'
    ctx.font = '20px sans-serif'
    ctx.fillText('记录思考 · 沉淀热爱', 64, 136)

    const category = article?.categoryName || '未分类'
    ctx.fillStyle = 'rgba(255, 255, 255, 0.16)'
    ctx.fillRect(64, 190, Math.min(ctx.measureText(category).width + 48, 260), 48)
    ctx.fillStyle = '#ffffff'
    ctx.font = '600 22px sans-serif'
    ctx.fillText(category, 88, 222)

    ctx.font = '700 44px sans-serif'
    const titleLines = wrapText(ctx, article?.title || '', 620, 5)
    titleLines.forEach((line, i) => ctx.fillText(line, 64, 310 + i * 66))

    const summaryTop = 310 + titleLines.length * 66 + 24
    ctx.fillStyle = 'rgba(255, 255, 255, 0.78)'
    ctx.font = '24px sans-serif'
    wrapText(ctx, article?.summary || '', 620, 3).forEach((line, i) => {
      ctx.fillText(line, 64, summaryTop + i * 40)
    })

    ctx.strokeStyle = 'rgba(255, 255, 255, 0.25)'
    ctx.beginPath()
    ctx.moveTo(64, 920)
    ctx.lineTo(686, 920)
    ctx.stroke()

    ctx.fillStyle = 'rgba(255, 255, 255, 0.9)'
    ctx.font = '22px sans-serif'
    const date = String(article?.publishedAt || article?.createTime || '').slice(0, 10)
    ctx.fillText(`${date}   ·   👁 ${article?.viewCount || 0} 阅读`, 64, 972)
    ctx.fillStyle = 'rgba(255, 255, 255, 0.6)'
    ctx.font = '20px sans-serif'
    ctx.fillText('打开博客，阅读全文 →', 64, 1020)

    canvas.toBlob((blob) => {
      if (blob) resolve(blob)
      else reject(new Error('海报生成失败'))
    }, 'image/png')
  })
}

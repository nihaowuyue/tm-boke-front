/**
 * @file BM25 站内搜索引擎
 * @desc 纯前端全文检索：中文二元分词、倒排索引、BM25 相关性打分、编辑距离容错
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */

/** BM25 平滑参数：词频饱和度 */
const K1 = 1.5
/** BM25 长度归一化参数 */
const B = 0.75
/** 字段权重：标题 > 标签 > 摘要 > 正文 */
const FIELD_WEIGHT = { title: 3.0, tags: 2.0, summary: 1.5, content: 1.0 }
/** 编辑距离容错最大阈值 */
const MAX_EDIT_DISTANCE = 2

/**
 * 中文二元分词 + 英文/数字整词切分
 * 中文无天然词边界，bigram 兼顾召回率与无需词典；英文保留完整单词避免被拆碎
 * @param {string} text 原始文本
 * @returns {string[]} 词项数组
 * @example tokenize('Vue3 状态管理') -> ['vue3', '状态', '态管', '管理']
 */
export function tokenize(text) {
  const result = []
  const lower = String(text || '').toLowerCase()
  const segments = lower.match(/[\u4e00-\u9fa5]+|[a-z0-9_+#.-]+/g) || []
  for (const seg of segments) {
    if (/^[\u4e00-\u9fa5]/.test(seg)) {
      if (seg.length === 1) {
        result.push(seg)
      } else {
        for (let i = 0; i < seg.length - 1; i++) {
          result.push(seg.slice(i, i + 2))
        }
      }
    } else {
      result.push(seg)
    }
  }
  return result
}

/**
 * 计算两个字符串的 Levenshtein 编辑距离（用于拼写容错）
 * @param {string} a 字符串 A
 * @param {string} b 字符串 B
 * @returns {number} 编辑距离
 */
export function editDistance(a, b) {
  if (a === b) return 0
  if (!a.length) return b.length
  if (!b.length) return a.length
  let prev = Array.from({ length: b.length + 1 }, (_, i) => i)
  for (let i = 1; i <= a.length; i++) {
    const curr = [i]
    for (let j = 1; j <= b.length; j++) {
      const cost = a[i - 1] === b[j - 1] ? 0 : 1
      curr[j] = Math.min(prev[j] + 1, curr[j - 1] + 1, prev[j - 1] + cost)
    }
    prev = curr
  }
  return prev[b.length]
}

/**
 * 构建倒排索引与 BM25 打分器
 * @param {Array<Object>} docs 文章数组，需含 id/title/summary/content/tagNames
 * @returns {Object} 含 search 方法的引擎实例
 * @example const engine = createSearchEngine(articles); engine.search('状态管理')
 */
export function createSearchEngine(docs) {
  const documents = docs.map((doc) => {
    const fields = {
      title: tokenize(doc.title),
      tags: tokenize((doc.tagNames || []).join(' ')),
      summary: tokenize(doc.summary),
      content: tokenize(doc.content)
    }
    const weighted = []
    for (const [name, tokens] of Object.entries(fields)) {
      for (const token of tokens) weighted.push({ token, weight: FIELD_WEIGHT[name] })
    }
    return { id: doc.id, doc, fields, length: weighted.length, weighted }
  })

  /** 倒排索引：term -> [{ docIndex, weight }] */
  const inverted = new Map()
  documents.forEach((entry, docIndex) => {
    const tf = new Map()
    for (const { token, weight } of entry.weighted) {
      tf.set(token, (tf.get(token) || 0) + weight)
    }
    for (const [token, weight] of tf) {
      if (!inverted.has(token)) inverted.set(token, [])
      inverted.get(token).push({ docIndex, weight })
    }
  })

  const docCount = documents.length
  const avgLength = docCount
    ? documents.reduce((sum, entry) => sum + entry.length, 0) / docCount
    : 0

  /** 逆文档频率，平滑保证正值 */
  function idf(term) {
    const df = inverted.has(term) ? inverted.get(term).length : 0
    return Math.log(1 + (docCount - df + 0.5) / (df + 0.5))
  }

  /**
   * 查询：先精确倒排召回，命中不足时用编辑距离扩展词项容错召回
   * @param {string} query 查询词
   * @param {number} limit 返回条数上限
   * @returns {Array<Object>} 按 BM25 分数降序的 { doc, score, matched } 数组
   */
  function search(query, limit = 20) {
    const tokens = [...new Set(tokenize(query))]
    if (!tokens.length || !docCount) return []

    const scores = new Map()
    const matchedTerms = new Map()

    // 第一轮：精确词项召回
    for (const term of tokens) {
      const postings = inverted.get(term)
      if (!postings) continue
      const weight = idf(term)
      for (const { docIndex, weight: tf } of postings) {
        const entry = documents[docIndex]
        const norm = K1 * (1 - B + B * entry.length / (avgLength || 1))
        const gain = weight * (tf * (K1 + 1)) / (tf + norm)
        scores.set(docIndex, (scores.get(docIndex) || 0) + gain)
        if (!matchedTerms.has(docIndex)) matchedTerms.set(docIndex, new Set())
        matchedTerms.get(docIndex).add(term)
      }
    }

    // 第二轮：精确召回为空时，用词项近似匹配做容错
    if (!scores.size) {
      const vocab = [...inverted.keys()]
      for (const term of tokens) {
        for (const candidate of vocab) {
          if (Math.abs(candidate.length - term.length) > MAX_EDIT_DISTANCE) continue
          const dist = editDistance(term, candidate)
          if (dist > MAX_EDIT_DISTANCE || dist === 0) continue
          const tolerance = 1 / (dist + 1)
          const weight = idf(candidate) * tolerance
          for (const { docIndex, weight: tf } of inverted.get(candidate)) {
            const entry = documents[docIndex]
            const norm = K1 * (1 - B + B * entry.length / (avgLength || 1))
            const gain = weight * (tf * (K1 + 1)) / (tf + norm)
            scores.set(docIndex, (scores.get(docIndex) || 0) + gain)
            if (!matchedTerms.has(docIndex)) matchedTerms.set(docIndex, new Set())
            matchedTerms.get(docIndex).add(candidate)
          }
        }
      }
    }

    return [...scores.entries()]
      .sort((a, b) => b[1] - a[1])
      .slice(0, limit)
      .map(([docIndex, score]) => ({
        doc: documents[docIndex].doc,
        score: Number(score.toFixed(4)),
        matched: [...matchedTerms.get(docIndex)]
      }))
  }

  return { search, docCount, termCount: inverted.size }
}

export default createSearchEngine

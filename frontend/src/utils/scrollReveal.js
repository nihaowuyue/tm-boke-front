/**
 * @file 滚动渐显
 * @desc 基于 IntersectionObserver 为卡片进入视口时添加渐显类，零依赖
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */

/** 需要滚动渐显的元素选择器 */
const TARGET_SELECTOR = '.glass-card, .reveal'
/** 进入视口后添加的类名 */
const VISIBLE_CLASS = 'is-visible'
/** 观察根上的启用标记，保证 JS 未运行时内容始终可见 */
const READY_CLASS = 'reveal-ready'

/**
 * 在指定容器内启动滚动渐显，并自动观察后续异步插入的卡片
 * @param {HTMLElement} root 观察根容器
 * @returns {{ stop: () => void }} 含停止方法的对象
 * @example const reveal = startScrollReveal(document.querySelector('.app-main')); reveal.stop()
 */
export function startScrollReveal(root) {
  if (!root || !('IntersectionObserver' in window)
      || window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    return { stop() {} }
  }

  const seen = new WeakSet()
  const observer = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (!entry.isIntersecting) return
      entry.target.classList.add(VISIBLE_CLASS)
      observer.unobserve(entry.target)
    })
  }, { threshold: 0.08, rootMargin: '0px 0px -24px 0px' })

  /** 观察单个节点及其后代中尚未处理过的目标元素 */
  function observeTargets(node) {
    if (node.nodeType !== 1) return
    const nodes = node.matches(TARGET_SELECTOR) ? [node] : []
    node.querySelectorAll(TARGET_SELECTOR).forEach((el) => nodes.push(el))
    nodes.forEach((el) => {
      if (seen.has(el)) return
      seen.add(el)
      observer.observe(el)
    })
  }

  root.classList.add(READY_CLASS)
  observeTargets(root)

  const mutation = new MutationObserver((records) => {
    records.forEach((record) => {
      record.addedNodes.forEach((node) => observeTargets(node))
    })
  })
  mutation.observe(root, { childList: true, subtree: true })

  return {
    stop() {
      mutation.disconnect()
      observer.disconnect()
      root.classList.remove(READY_CLASS)
    }
  }
}

/**
 * @file 代码高亮按需加载
 * @desc 只注册博客常用语言，避免 highlight.js 全量语言包（约 1MB）拖累文章页首屏
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
import hljs from 'highlight.js/lib/core'
import javascript from 'highlight.js/lib/languages/javascript'
import typescript from 'highlight.js/lib/languages/typescript'
import java from 'highlight.js/lib/languages/java'
import bash from 'highlight.js/lib/languages/bash'
import xml from 'highlight.js/lib/languages/xml'
import sql from 'highlight.js/lib/languages/sql'
import scss from 'highlight.js/lib/languages/scss'
import css from 'highlight.js/lib/languages/css'
import nginx from 'highlight.js/lib/languages/nginx'
import ini from 'highlight.js/lib/languages/ini'
import json from 'highlight.js/lib/languages/json'
import python from 'highlight.js/lib/languages/python'
import plaintext from 'highlight.js/lib/languages/plaintext'

/** 语言别名到注册名的映射，兼容 markdown 里写的 js / sh / html 等简写 */
const ALIASES = {
  js: 'javascript',
  ts: 'typescript',
  sh: 'bash',
  shell: 'bash',
  html: 'xml',
  vue: 'xml',
  yml: 'ini',
  txt: 'plaintext',
  text: 'plaintext'
}

const LANGUAGES = {
  javascript, typescript, java, bash, xml, sql, scss, css,
  nginx, ini, json, python, plaintext
}

Object.entries(LANGUAGES).forEach(([name, grammar]) => hljs.registerLanguage(name, grammar))

/**
 * 对容器内代码块按需高亮，未注册语言安全降级为纯文本
 * @param {HTMLElement|null} container 渲染后的 markdown 容器
 * @returns {void}
 * @example highlightCode(contentRef.value)
 */
export function highlightCode(container) {
  if (!container) return
  container.querySelectorAll('pre code').forEach((block) => {
    const raw = (block.className || '').match(/language-([\w+-]+)/)
    const lang = ALIASES[raw ? raw[1] : ''] || (raw ? raw[1] : '')
    if (lang && hljs.getLanguage(lang)) {
      hljs.highlightElement(block)
    } else {
      block.classList.add('hljs')
    }
  })
}

export default hljs

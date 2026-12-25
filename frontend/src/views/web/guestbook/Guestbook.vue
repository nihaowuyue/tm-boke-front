<template>
  <div class="guestbook-page">
    <div class="guest-aurora guest-aurora-a" />
    <div class="guest-aurora guest-aurora-b" />

    <header class="guest-hero">
      <span class="guest-eyebrow">✦ GUESTBOOK · 时光胶囊 ✦</span>
      <h1 class="guest-title">时光<span>留言墙</span></h1>
      <p class="guest-sub">把此刻的心情写进时间的信封，等未来的某一天再读起</p>
      <div class="guest-count">✦ 已收录 {{ list.length }} 条留言</div>
    </header>

    <section ref="formRef" class="compose-card glass-card">
      <div class="compose-head">
        <span class="compose-eyebrow">WRITE A NOTE</span>
        <h2>写一张留言卡片</h2>
      </div>

      <div v-if="replyTarget" class="reply-banner">
        <span>↳ 正在回复 <strong>@{{ replyTarget.nickname || '访客' }}</strong></span>
        <button type="button" class="reply-cancel" @click="cancelReply">取消回复</button>
      </div>

      <div class="mood-chips">
        <button
          v-for="mood in MOODS"
          :key="mood.label"
          type="button"
          class="mood-chip"
          @click="applyMood(mood.prefix)"
        >{{ mood.icon }} {{ mood.label }}</button>
      </div>

      <el-input
        v-model="form.content"
        type="textarea"
        :rows="4"
        maxlength="1000"
        show-word-limit
        placeholder="写下你想说的话，提交后立即上墙…"
      />

      <div class="compose-footer">
        <span v-if="!userStore.isLogin" class="login-hint">
          留言需登录，<router-link to="/login">先去登录 →</router-link>
        </span>
        <span v-else class="login-hint">✦ 友善发言，让每一条留言都值得被收藏</span>
        <button type="button" class="submit-btn" :disabled="loading" @click="handleSubmit">
          {{ loading ? '寄出中…' : '✦ 寄出留言' }}
        </button>
      </div>
    </section>

    <div class="wall-head">
      <span class="wall-line" />
      <span class="wall-label">✦ 留言时间轴 ✦</span>
      <span class="wall-line" />
    </div>

    <BaseSkeleton v-if="listLoading" :rows="3" />
    <BaseEmptyState v-else-if="list.length === 0" description="还没有留言，来寄出第一张卡片吧" />
    <div v-else class="timeline">
      <article v-for="(item, index) in list" :key="item.id" class="timeline-item glass-card">
        <span class="timeline-dot" :class="`timeline-dot--${index % 4}`" />
        <div class="guest-avatar">{{ (item.nickname || '访').slice(0, 1) }}</div>
        <div class="guest-content">
          <div class="guest-head">
            <strong>{{ item.nickname || '匿名访客' }}</strong>
            <span class="guest-time">{{ formatDate(item.createTime) }}</span>
          </div>
          <p class="guest-text">{{ item.content }}</p>
          <div class="guest-foot">
            <span v-if="item.parentId" class="reply-tag">↳ 回复留言 #{{ item.parentId }}</span>
            <button type="button" class="reply-btn" @click="replyTo(item)">↩ 回复</button>
          </div>
        </div>
      </article>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Guestbook 留言板
 * @desc 炫酷时光留言墙，心情快捷前缀、回复目标、时间轴卡片与留言提交
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { addGuestbook, getGuestbook } from '@/api/portalApi'
import { formatDate } from '@/utils/format'
import { useUserStore } from '@/store/user'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 快捷心情前缀 */
const MOODS = [
  { icon: '✨', label: '打个招呼', prefix: '✨ 打个招呼：' },
  { icon: '💡', label: '提个建议', prefix: '💡 一点建议：' },
  { icon: '☕', label: '聊聊技术', prefix: '☕ 想聊聊技术：' },
  { icon: '📖', label: '读后有感', prefix: '📖 读完文章想说：' }
]

const userStore = useUserStore()
const formRef = ref(null)
const form = reactive({ content: '', parentId: 0 })
const replyTarget = ref(null)
const list = ref([])
const loading = ref(false)
const listLoading = ref(false)

onMounted(fetchList)

/** 拉取已通过留言 */
function fetchList() {
  listLoading.value = true
  return getGuestbook().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取留言失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取留言失败')
  }).finally(() => {
    listLoading.value = false
  })
}

/**
 * 追加心情前缀
 * @param {string} prefix 前缀文案
 * @returns {void}
 */
function applyMood(prefix) {
  const prefixList = MOODS.map((item) => item.prefix)
  const current = form.content.trim()
  const matched = prefixList.find((p) => current.startsWith(p))
  const body = matched ? current.slice(matched.length) : current
  form.content = prefix + body
}

/**
 * 设置回复目标并滚动到输入框
 * @param {Object} item 留言对象
 * @returns {void}
 */
function replyTo(item) {
  form.parentId = item.id
  replyTarget.value = item
  form.content = `回复 @${item.nickname || '访客'}：`
  formRef.value?.scrollIntoView({ behavior: 'smooth', block: 'center' })
}

/** 取消回复 */
function cancelReply() {
  form.parentId = 0
  replyTarget.value = null
}

/** 提交留言 */
function handleSubmit() {
  if (!userStore.isLogin) {
    ElMessage.info('登录后即可留言')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请输入留言内容')
    return
  }
  loading.value = true
  addGuestbook({ content: form.content.trim(), parentId: form.parentId }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '提交失败')
      return
    }
    ElMessage.success('留言已寄出，已上墙 ✦')
    form.content = ''
    cancelReply()
    fetchList()
  }).catch(() => {
    ElMessage.error('提交失败，请稍后重试')
  }).finally(() => {
    loading.value = false
  })
}
</script>

<style lang="scss" scoped>
.guestbook-page {
  position: relative;
  max-width: 900px;
  margin: 0 auto;
  padding: 12px 0 40px;
  isolation: isolate;
}

.guest-aurora {
  position: absolute;
  z-index: -1;
  border-radius: 50%;
  filter: blur(80px);
  pointer-events: none;
  animation: aurora-float 14s ease-in-out infinite;
}

.guest-aurora-a {
  top: -80px;
  left: -100px;
  width: 400px;
  height: 400px;
  background: var(--blog-aurora-1);
}

.guest-aurora-b {
  top: 240px;
  right: -120px;
  width: 360px;
  height: 360px;
  background: var(--blog-aurora-3);
  animation-delay: -6s;
}

.guest-hero {
  text-align: center;
  padding: 34px 20px 28px;
  margin-bottom: 20px;
  border-radius: var(--blog-radius-lg);
  border: 1px solid var(--blog-border-strong);
  background:
    radial-gradient(circle at 20% 0%, rgba(124, 108, 255, 0.16), transparent 55%),
    var(--blog-glass-bg);
  box-shadow: var(--blog-shadow-md), var(--blog-inset-hl);
}

.guest-eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--blog-primary);
}

.guest-title {
  margin: 10px 0 8px;
  font-size: clamp(30px, 5vw, 44px);
  font-weight: 900;
  color: var(--blog-text);
}

.guest-title span {
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.guest-sub {
  margin: 0;
  font-size: 13px;
  color: var(--blog-text-secondary);
}

.guest-count {
  display: inline-block;
  margin-top: 18px;
  padding: 5px 16px;
  border-radius: 999px;
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-size: 12px;
  font-weight: 700;
}

/* 留言输入卡片 */
.compose-card {
  position: relative;
  padding: 26px 28px;
  margin-bottom: 26px;
  overflow: hidden;
}

.compose-card::before {
  content: '';
  position: absolute;
  inset: 0 0 auto;
  height: 2px;
  background: var(--blog-gradient);
}

.compose-eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--blog-primary);
}

.compose-head h2 {
  margin: 6px 0 16px;
  font-size: 22px;
  font-weight: 800;
  color: var(--blog-text);
}

.reply-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 8px 14px;
  margin-bottom: 12px;
  border-radius: 10px;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  font-size: 12px;
}

.reply-cancel {
  border: none;
  background: transparent;
  color: var(--blog-text-secondary);
  font-family: inherit;
  font-size: 12px;
  cursor: pointer;
}

.mood-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 14px;
}

.mood-chip {
  padding: 6px 13px;
  border-radius: 999px;
  border: 1px solid var(--blog-border);
  background: var(--blog-glass-bg);
  color: var(--blog-text-secondary);
  font-family: inherit;
  font-size: 12px;
  cursor: pointer;
  transition: transform 0.25s var(--blog-ease), border-color 0.25s var(--blog-ease), color 0.25s var(--blog-ease);
}

.mood-chip:hover {
  transform: translateY(-2px);
  border-color: var(--blog-border-strong);
  color: var(--blog-primary);
}

.compose-footer {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 14px;
}

.login-hint {
  font-size: 12px;
  color: var(--blog-text-muted);
}

.login-hint a {
  color: var(--blog-primary);
  font-weight: 700;
}

.submit-btn {
  padding: 10px 24px;
  border: none;
  border-radius: 999px;
  background: var(--blog-gradient);
  color: #fff;
  font-family: inherit;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: var(--blog-shadow-glow);
  transition: transform 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease);
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 16px 38px rgba(124, 108, 255, 0.45);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: wait;
}

/* 时间轴分隔 */
.wall-head {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 20px;
}

.wall-line {
  flex: 1;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--blog-border-strong), transparent);
}

.wall-label {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--blog-primary);
}

/* 留言时间轴 */
.timeline {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.timeline::before {
  content: '';
  position: absolute;
  top: 18px;
  bottom: 18px;
  left: 27px;
  width: 2px;
  background: var(--blog-gradient);
  opacity: 0.35;
}

.timeline-item {
  position: relative;
  display: flex;
  gap: 18px;
  padding: 20px 22px;
  margin-left: 16px;
  transition: transform 0.3s var(--blog-ease), border-color 0.3s var(--blog-ease);
}

.timeline-item:hover {
  transform: translateX(4px);
  border-color: var(--blog-border-strong);
}

.timeline-dot {
  position: absolute;
  top: 28px;
  left: -24px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: var(--blog-primary);
  border: 3px solid var(--blog-surface);
  box-shadow: 0 0 12px 2px var(--blog-primary);

  &--1 { background: #ec4899; box-shadow: 0 0 12px 2px #ec4899; }
  &--2 { background: #0ea5b7; box-shadow: 0 0 12px 2px #0ea5b7; }
  &--3 { background: #f59e0b; box-shadow: 0 0 12px 2px #f59e0b; }
}

.guest-avatar {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: var(--blog-gradient);
  color: #fff;
  font-size: 19px;
  font-weight: 800;
  box-shadow: var(--blog-shadow-glow);
}

.guest-content {
  flex: 1;
  min-width: 0;
}

.guest-head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.guest-head strong {
  font-size: 15px;
  color: var(--blog-text);
}

.guest-time {
  font-size: 11px;
  color: var(--blog-text-muted);
}

.guest-text {
  margin: 10px 0 12px;
  font-size: 14px;
  line-height: 1.8;
  color: var(--blog-text-secondary);
  white-space: pre-wrap;
  word-break: break-word;
}

.guest-foot {
  display: flex;
  align-items: center;
  gap: 12px;
}

.reply-tag {
  font-size: 11px;
  color: var(--blog-primary);
}

.reply-btn {
  padding: 4px 12px;
  border-radius: 999px;
  border: 1px solid var(--blog-border);
  background: transparent;
  color: var(--blog-text-secondary);
  font-family: inherit;
  font-size: 11px;
  cursor: pointer;
  transition: color 0.25s, border-color 0.25s;
}

.reply-btn:hover {
  color: var(--blog-primary);
  border-color: var(--blog-border-strong);
}

@keyframes aurora-float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(24px, 18px) scale(1.1); }
}

@media (max-width: 640px) {
  .compose-card { padding: 20px 16px; }
  .timeline-item { padding: 16px 14px; gap: 12px; }
  .guest-avatar { width: 36px; height: 36px; font-size: 15px; }
}
</style>

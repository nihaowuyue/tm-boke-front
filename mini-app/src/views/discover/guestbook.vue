<template>
  <div class="page-shell guestbook-page">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">时光留言墙</h1>
      <span class="guest-count">{{ list.length }} 条</span>
    </header>

    <div class="guest-hero glass-card">
      <p class="guest-kicker">✉ LEAVE A MESSAGE</p>
      <h2 class="guest-title">把此刻的心情，留在时光里</h2>
      <p class="guest-sub">提交后立即上墙 · 敏感词自动静默处理</p>
    </div>

    <div class="guest-form glass-card">
      <div class="mood-row">
        <button v-for="mood in MOODS" :key="mood" type="button" class="mood-btn" :class="{ 'mood-btn--active': activeMood === mood }" @click="activeMood = mood">{{ mood }}</button>
      </div>
      <p v-if="replyTo" class="reply-tip">
        回复 <b>{{ replyTo.nickname || '网友' }}</b>
        <span @click="replyTo = null">取消</span>
      </p>
      <el-input v-model="content" type="textarea" :rows="3" resize="none" maxlength="300" show-word-limit placeholder="写下你想说的话..." />
      <button type="button" class="ma-btn-primary submit-btn" :disabled="submitting" @click="submitMessage">
        {{ submitting ? '寄出中...' : '寄出留言 ✦' }}
      </button>
    </div>

    <div class="section-head"><span class="section-title">✦ 留言时间轴</span></div>
    <div class="timeline">
      <div v-for="item in list" :key="item.id" class="time-node">
        <span class="time-dot" />
        <div class="time-card glass-card">
          <div class="time-head">
            <span class="time-avatar">{{ (item.nickname || 'U').slice(0, 1) }}</span>
            <div class="time-user">
              <b>{{ item.nickname || '匿名旅人' }}</b>
              <span>{{ formatDate(item.createTime) }}</span>
            </div>
            <span v-if="userStore.isLogin" class="time-reply" @click="replyTo = item">回复</span>
          </div>
          <p class="time-content">{{ item.content }}</p>
        </div>
      </div>
    </div>
    <div v-if="!list.length" class="glass-card ma-empty">
      <span class="ma-empty-icon">✉</span>
      还没有留言，来做第一个吧
    </div>
  </div>
</template>

<script setup>
/**
 * @file 时光留言墙
 * @desc 心情前缀、回复、竖向时间轴，配合后端静默审核提交即上墙
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getGuestbook, addGuestbook } from '@/api'
import { formatDate } from '@/utils/format'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const list = ref([])
const content = ref('')
const activeMood = ref('✨')
const replyTo = ref(null)
const submitting = ref(false)
const MOODS = ['✨', '😊', '💭', '🔥', '🌙', '♥']

/**
 * 加载留言列表
 * @returns {void}
 */
function fetchList() {
  getGuestbook().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
}

/**
 * 提交留言
 * @returns {void}
 */
function submitMessage() {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录后再留言')
    router.push({ path: '/auth/login', query: { redirect: '/discover/guestbook' } })
    return
  }
  const text = content.value.trim()
  if (!text) {
    ElMessage.warning('请输入留言内容')
    return
  }
  submitting.value = true
  addGuestbook({
    content: `${activeMood.value} ${text}`,
    parentId: replyTo.value?.id || 0
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '留言失败')
      return
    }
    content.value = ''
    replyTo.value = null
    ElMessage.success('留言已寄出，已上墙 ✦')
    fetchList()
  }).catch(() => {}).finally(() => {
    submitting.value = false
  })
}

onMounted(fetchList)
</script>

<style scoped lang="scss">
.guestbook-page {
  padding-top: calc(env(safe-area-inset-top) + 10px);
}

.back-btn {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}

.guest-count {
  font-size: 11px;
  color: var(--ma-text-muted);
}

.guest-hero {
  padding: 16px;
  background: linear-gradient(135deg, rgba(124, 107, 255, 0.22), rgba(255, 110, 199, 0.14));
}

.guest-kicker {
  font-size: 10px;
  letter-spacing: 2px;
  color: var(--ma-primary);
}

.guest-title {
  margin-top: 6px;
  font-size: 18px;
  font-weight: 900;
}

.guest-sub {
  margin-top: 4px;
  font-size: 11px;
  color: var(--ma-text-muted);
}

.guest-form {
  margin-top: 12px;
  padding: 12px;
}

.mood-row {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}

.mood-btn {
  width: 36px;
  height: 32px;
  border-radius: 10px;
  border: 1px solid var(--ma-border);
  background: rgba(14, 19, 42, 0.7);
  font-size: 17px;
  cursor: pointer;
}

.mood-btn--active {
  border-color: var(--ma-primary);
  background: rgba(124, 107, 255, 0.22);
}

.reply-tip {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 11px;
  color: var(--ma-text-muted);
}

.reply-tip span {
  color: var(--ma-primary);
  cursor: pointer;
}

.submit-btn {
  margin-top: 10px;
}

.timeline {
  position: relative;
  padding-left: 20px;
}

.timeline::before {
  content: '';
  position: absolute;
  top: 6px;
  bottom: 6px;
  left: 6px;
  width: 2px;
  background: linear-gradient(180deg, var(--ma-primary), var(--ma-primary-2), transparent);
}

.time-node {
  position: relative;
  margin-bottom: 12px;
}

.time-dot {
  position: absolute;
  left: -18px;
  top: 18px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--ma-gradient);
  box-shadow: 0 0 10px rgba(124, 107, 255, 0.8);
}

.time-card {
  padding: 12px;
}

.time-head {
  display: flex;
  align-items: center;
  gap: 9px;
}

.time-avatar {
  width: 30px;
  height: 30px;
  flex: none;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  color: #fff;
  background: var(--ma-gradient);
}

.time-user {
  flex: 1;
  display: flex;
  flex-direction: column;

  b {
    font-size: 12px;
  }

  span {
    font-size: 10px;
    color: var(--ma-text-muted);
  }
}

.time-reply {
  font-size: 11px;
  color: var(--ma-primary);
  cursor: pointer;
}

.time-content {
  margin-top: 8px;
  font-size: 13px;
  color: var(--ma-text-sub);
  white-space: pre-wrap;
}
</style>

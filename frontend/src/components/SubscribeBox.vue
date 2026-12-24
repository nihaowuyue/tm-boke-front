<template>
  <!-- 新文邮件订阅卡片 -->
  <section class="subscribe-box glass-card">
    <div class="subscribe-info">
      <span class="subscribe-eyebrow">NEWSLETTER</span>
      <h2 class="subscribe-title">订阅新文通知</h2>
      <p class="subscribe-desc">留下邮箱，新文章发布时第一时间送到你的收件箱，不受平台算法影响。</p>
    </div>
    <div class="subscribe-form">
      <el-input v-model="email" placeholder="输入你的邮箱" @keyup.enter="handleSubscribe" />
      <el-button type="primary" :loading="submitting" @click="handleSubscribe">订阅</el-button>
    </div>
  </section>
</template>

<script setup>
/**
 * @file 新文邮件订阅卡片
 * @desc 访客留邮箱订阅，通过后端发送新文通知
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { subscribeEmail } from '@/api/subscribeApi'

/** 简单邮箱格式校验正则 */
const EMAIL_PATTERN = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/

const email = ref('')
const submitting = ref(false)

/** 提交订阅邮箱 */
function handleSubscribe() {
  const value = email.value.trim().toLowerCase()
  if (!EMAIL_PATTERN.test(value)) {
    ElMessage.warning('请输入正确的邮箱地址')
    return
  }
  submitting.value = true
  subscribeEmail(value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '订阅失败')
      return
    }
    ElMessage.success('订阅成功，新文章发布后会通知你')
    email.value = ''
  }).catch(() => {
    ElMessage.error('订阅失败，请稍后重试')
  }).finally(() => {
    submitting.value = false
  })
}
</script>

<style lang="scss" scoped>
.subscribe-box {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 28px;
  margin-bottom: 28px;
  padding: 32px 36px;
  border-radius: var(--blog-radius-lg);
  border: 1px solid var(--blog-border);
  background: var(--blog-glass-bg);
  box-shadow: var(--blog-shadow-sm), var(--blog-inset-hl);
}

.subscribe-eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--blog-primary);
}

.subscribe-title {
  margin: 6px 0 8px;
  font-size: 22px;
  font-weight: 800;
  color: var(--blog-text);
}

.subscribe-desc {
  margin: 0;
  font-size: 13px;
  color: var(--blog-text-secondary);
}

.subscribe-form {
  display: flex;
  flex: none;
  gap: 10px;
  width: 380px;
}

@media (max-width: 900px) {
  .subscribe-box {
    flex-direction: column;
    align-items: stretch;
    padding: 24px 20px;
  }

  .subscribe-form {
    width: 100%;
  }
}
</style>

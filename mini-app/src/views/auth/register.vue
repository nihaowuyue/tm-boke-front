<template>
  <div class="auth-page">
    <button type="button" class="auth-back" @click="router.back()">‹</button>
    <div class="auth-hero">
      <div class="auth-logo">✧</div>
      <h1 class="auth-title">创建账号</h1>
      <p class="auth-sub">加入博客，收藏与评论更自在</p>
    </div>
    <div class="auth-card glass-card">
      <el-input v-model="form.username" placeholder="用户名（字母数字下划线）" clearable />
      <el-input v-model="form.nickname" placeholder="展示昵称（可选）" clearable />
      <el-input v-model="form.email" placeholder="邮箱" clearable />
      <el-input v-model="form.password" type="password" show-password placeholder="密码（至少 6 位）" />
      <el-input v-model="form.confirmPassword" type="password" show-password placeholder="确认密码" />
      <button type="button" class="ma-btn-primary" :disabled="submitting" @click="onSubmit">
        {{ submitting ? '注册中...' : '注 册' }}
      </button>
      <p class="auth-switch">已有账号？<span @click="router.replace('/auth/login')">去登录</span></p>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 注册页
 * @desc 用户名、昵称、邮箱、密码与确认密码校验
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const submitting = ref(false)
const form = reactive({ username: '', nickname: '', email: '', password: '', confirmPassword: '' })

/**
 * 提交注册
 * @returns {void}
 */
function onSubmit() {
  if (!form.username.trim() || !form.email.trim() || !form.password) {
    ElMessage.warning('请填写完整注册信息')
    return
  }
  if (form.password.length < 6) {
    ElMessage.warning('密码长度至少 6 位')
    return
  }
  if (form.password !== form.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  submitting.value = true
  userStore.register({
    username: form.username.trim(),
    nickname: form.nickname.trim(),
    email: form.email.trim(),
    password: form.password
  }).then((ok) => {
    if (!ok) return
    ElMessage.success('注册成功，欢迎加入 ✦')
    router.replace(route.query.redirect || '/mine')
  }).finally(() => {
    submitting.value = false
  })
}
</script>

<style scoped lang="scss">
.auth-page {
  min-height: 100vh;
  padding: calc(env(safe-area-inset-top) + 20px) 18px 40px;
}

.auth-back {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}

.auth-hero {
  text-align: center;
  margin: 24px 0 26px;
}

.auth-logo {
  width: 68px;
  height: 68px;
  margin: 0 auto 14px;
  border-radius: 22px;
  background: var(--ma-gradient);
  box-shadow: 0 10px 30px rgba(124, 107, 255, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 34px;
  color: #fff;
}

.auth-title {
  font-size: 24px;
  font-weight: 900;
  background: var(--ma-gradient);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.auth-sub {
  margin-top: 6px;
  font-size: 12px;
  color: var(--ma-text-muted);
}

.auth-card {
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.auth-switch {
  text-align: center;
  font-size: 11px;
  color: var(--ma-text-muted);

  span {
    color: var(--ma-primary);
    cursor: pointer;
  }
}
</style>

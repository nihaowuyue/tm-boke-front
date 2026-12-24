<template>
  <div class="auth-page">
    <div class="auth-aurora auth-aurora-one" />
    <div class="auth-aurora auth-aurora-two" />
    <div class="auth-card">
      <div class="auth-brand">
        <span class="brand-mark">B</span>
        <span class="brand-name">个人博客</span>
      </div>
      <h1 class="auth-title">创建账号</h1>
      <p class="auth-subtitle">加入博客，开启你的阅读与创作</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="handleSubmit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3-32 位字母、数字或下划线" autocomplete="username" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" autocomplete="email" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="至少 6 位，建议包含字母和数字"
            autocomplete="new-password"
          />
        </el-form-item>
        <div class="strength-bar">
          <span :class="['strength-segment', strengthLevel >= 1 ? 'active' : '']" />
          <span :class="['strength-segment', strengthLevel >= 2 ? 'active' : '']" />
          <span :class="['strength-segment', strengthLevel >= 3 ? 'active' : '']" />
          <span class="strength-text">{{ strengthText }}</span>
        </div>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入密码"
            autocomplete="new-password"
            @keyup.enter="handleSubmit"
          />
        </el-form-item>
        <el-button class="auth-submit" type="primary" :loading="loading" @click="handleSubmit">
          注册
        </el-button>
      </el-form>

      <div class="auth-tip">
        <span class="secure-dot" />
        <span>密码经 RSA 公钥加密传输</span>
      </div>
      <div class="auth-links">
        <router-link to="/login">已有账号？立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Register 注册页面
 * @desc 用户名、邮箱、密码强度校验、确认密码，密码经 RSA 加密后提交并自动登录
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', email: '', password: '', confirmPassword: '' })

/** 密码强度等级：0 空、1 弱、2 中、3 强 */
const strengthLevel = computed(() => {
  const pwd = form.password
  if (!pwd) return 0
  let level = 1
  if (pwd.length >= 8) level += 1
  if (/[A-Za-z]/.test(pwd) && /\d/.test(pwd)) level += 1
  return level
})

const strengthText = computed(() => ['', '弱', '中', '强'][strengthLevel.value])

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]{3,32}$/, message: '用户名需为 3-32 位字母、数字或下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

/** 校验表单并提交注册，成功后跳转 redirect 或首页 */
function handleSubmit() {
  formRef.value.validate((valid) => {
    if (!valid) return
    loading.value = true
    userStore.register({
      username: form.username.trim(),
      email: form.email.trim(),
      password: form.password
    })
      .then((ok) => {
        if (ok) {
          router.push(route.query.redirect || '/')
        }
      })
      .finally(() => {
        loading.value = false
      })
  })
}
</script>

<style lang="scss" scoped>
.auth-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  overflow: hidden;
  background: var(--blog-bg);
}

.auth-aurora {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  pointer-events: none;
}

.auth-aurora-one {
  width: 420px;
  height: 420px;
  top: -120px;
  left: -100px;
  background: var(--blog-aurora-1);
}

.auth-aurora-two {
  width: 380px;
  height: 380px;
  bottom: -120px;
  right: -80px;
  background: var(--blog-aurora-3);
}

.auth-card {
  position: relative;
  width: 100%;
  max-width: 420px;
  padding: 40px 36px;
  border-radius: var(--blog-radius-lg);
  background: var(--blog-surface);
  border: 1px solid var(--blog-border);
  box-shadow: var(--blog-shadow-lg);
}

.auth-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 28px;
}

.brand-mark {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #fff;
  background: var(--blog-gradient);
}

.brand-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--blog-text);
}

.auth-title {
  margin: 0 0 6px;
  font-size: 26px;
  font-weight: 700;
  color: var(--blog-text);
}

.auth-subtitle {
  margin: 0 0 28px;
  font-size: 14px;
  color: var(--blog-text-secondary);
}

.strength-bar {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: -10px 0 18px;
}

.strength-segment {
  flex: 1;
  height: 4px;
  border-radius: 2px;
  background: var(--blog-border);

  &.active {
    background: var(--blog-gradient);
  }
}

.strength-text {
  width: 24px;
  font-size: 12px;
  color: var(--blog-text-muted);
  text-align: right;
}

.auth-submit {
  width: 100%;
  margin-top: 8px;
}

.auth-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-top: 18px;
  font-size: 12px;
  color: var(--blog-text-muted);
}

.secure-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--blog-accent);
}

.auth-links {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--blog-border);
  font-size: 13px;

  a {
    color: var(--blog-primary);
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
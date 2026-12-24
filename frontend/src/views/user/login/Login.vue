<template>
  <div class="auth-page">
    <div class="auth-aurora auth-aurora-one" />
    <div class="auth-aurora auth-aurora-two" />
    <div class="auth-card">
      <div class="auth-brand">
        <span class="brand-mark">B</span>
        <span class="brand-name">个人博客</span>
      </div>
      <h1 class="auth-title">欢迎回来</h1>
      <p class="auth-subtitle">登录后继续阅读与创作</p>

      <el-alert v-if="reason" :title="reason" type="warning" :closable="false" show-icon class="auth-alert" />

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="handleSubmit">
        <el-form-item label="用户名 / 邮箱" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名或邮箱" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="请输入密码"
            autocomplete="current-password"
            @keyup.enter="handleSubmit"
          />
        </el-form-item>
        <el-button class="auth-submit" type="primary" :loading="loading" @click="handleSubmit">
          登录
        </el-button>
      </el-form>

      <div class="auth-tip">
        <span class="secure-dot" />
        <span>密码经 RSA 公钥加密传输</span>
      </div>
      <div class="auth-links">
        <router-link to="/register">没有账号？立即注册</router-link>
        <router-link to="/forgot-password">忘记密码</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Login 登录页面
 * @desc 用户名/邮箱 + 密码登录，密码经 RSA 加密后提交，登录成功跳转目标页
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

/** 从 401 跳转携带的友好提示 */
const reason = computed(() => route.query.reason || '')

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名或邮箱', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

/** 校验表单并提交登录，成功后跳转 redirect 或首页 */
function handleSubmit() {
  formRef.value.validate((valid) => {
    if (!valid) return
    loading.value = true
    userStore.login({ username: form.username.trim(), password: form.password })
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

.auth-alert {
  margin-bottom: 20px;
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
  justify-content: space-between;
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
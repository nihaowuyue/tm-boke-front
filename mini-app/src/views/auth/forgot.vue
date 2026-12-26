<template>
  <div class="auth-page">
    <button type="button" class="auth-back" @click="router.back()">‹</button>
    <div class="auth-hero">
      <div class="auth-logo">⚿</div>
      <h1 class="auth-title">找回密码</h1>
      <p class="auth-sub">使用注册邮箱与原密码重置</p>
    </div>
    <div class="auth-card glass-card">
      <el-input v-model="form.email" placeholder="注册邮箱" clearable />
      <el-input v-model="form.oldPassword" type="password" show-password placeholder="原密码" />
      <el-input v-model="form.newPassword" type="password" show-password placeholder="新密码" />
      <el-input v-model="form.confirmPassword" type="password" show-password placeholder="确认新密码" />
      <button type="button" class="ma-btn-primary" :disabled="submitting" @click="onSubmit">
        {{ submitting ? '提交中...' : '重置密码' }}
      </button>
      <p class="auth-switch">记起密码了？<span @click="router.replace('/auth/login')">去登录</span></p>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 找回密码页
 * @desc 邮箱与原密码校验后重置为新密码，密码 RSA 加密传输
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { forgotPassword } from '@/api'
import { encryptPassword } from '@/utils/crypto'

const router = useRouter()
const submitting = ref(false)
const form = reactive({ email: '', oldPassword: '', newPassword: '', confirmPassword: '' })

/**
 * 提交密码重置
 * @returns {void}
 */
function onSubmit() {
  if (!form.email.trim() || !form.oldPassword || !form.newPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (form.newPassword !== form.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  submitting.value = true
  encryptPassword(form.oldPassword).then((oldCipher) => {
    return encryptPassword(form.newPassword).then((newCipher) => {
      return forgotPassword({ email: form.email.trim(), oldPassword: oldCipher, newPassword: newCipher })
    })
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '重置失败')
      return
    }
    ElMessage.success('密码已重置，请重新登录')
    router.replace('/auth/login')
  }).catch((error) => {
    ElMessage.error(error?.message || '重置失败')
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
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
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

<template>
  <div class="auth-page">
    <div class="auth-orb auth-orb--1" />
    <div class="auth-orb auth-orb--2" />
    <button type="button" class="auth-back" @click="router.back()">‹</button>

    <div class="auth-hero">
      <div class="auth-logo">✦</div>
      <h1 class="auth-title">欢迎回来</h1>
      <p class="auth-sub">{{ appStore.siteConfig.name || '我的博客' }} · 掌上空间</p>
    </div>

    <div class="auth-card glass-card">
      <el-input v-model="form.username" placeholder="用户名 / 邮箱" clearable />
      <el-input v-model="form.password" type="password" show-password placeholder="密码" />
      <div class="captcha-row">
        <el-input v-model="form.captchaCode" placeholder="图形验证码" class="captcha-input" />
        <button type="button" class="captcha-box" title="点击刷新" @click="loadCaptcha">
          <img v-if="captcha.image" :src="captcha.image" alt="验证码" />
          <span v-else>刷新</span>
        </button>
      </div>
      <button type="button" class="ma-btn-primary" :disabled="submitting" @click="onSubmit">
        {{ submitting ? '登录中...' : '登 录' }}
      </button>
      <div class="auth-links">
        <span @click="router.push('/auth/register')">注册账号</span>
        <span @click="router.push('/auth/forgot')">忘记密码</span>
        <span @click="unlockDialog = true">账号解锁</span>
      </div>
    </div>

    <el-dialog v-model="unlockDialog" title="申请账号解锁" width="90%">
      <el-form label-position="top">
        <el-form-item label="被锁定的用户名"><el-input v-model="unlockForm.username" placeholder="请输入用户名" /></el-form-item>
        <el-form-item label="注册邮箱（可选）"><el-input v-model="unlockForm.email" placeholder="用于接收通知" /></el-form-item>
      </el-form>
      <template #footer>
        <button type="button" class="ma-btn-ghost" @click="unlockDialog = false">取消</button>
        <button type="button" class="ma-btn-ghost" @click="submitUnlock">提交申请</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * @file 登录页
 * @desc 图形验证码、RSA 加密登录、注册与找回入口、账号解锁申请
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchCaptcha, requestUnlock } from '@/api'
import { useUserStore } from '@/store/user'
import { useAppStore } from '@/store/app'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()
const submitting = ref(false)
const unlockDialog = ref(false)
const captcha = reactive({ image: '' })
const form = reactive({ username: '', password: '', captchaId: '', captchaCode: '' })
const unlockForm = reactive({ username: '', email: '' })

/**
 * 加载图形验证码
 * @returns {void}
 */
function loadCaptcha() {
  fetchCaptcha().then((res) => {
    if (res?.code != 1) return
    form.captchaId = res.data?.captchaId || ''
    captcha.image = res.data?.image || ''
  }).catch(() => {})
}

/**
 * 提交登录
 * @returns {void}
 */
function onSubmit() {
  if (!form.username.trim() || !form.password || !form.captchaCode.trim()) {
    ElMessage.warning('请填写完整登录信息')
    return
  }
  submitting.value = true
  userStore.login({
    username: form.username.trim(),
    password: form.password,
    captchaId: form.captchaId,
    captchaCode: form.captchaCode.trim()
  }).then((ok) => {
    if (!ok) {
      loadCaptcha()
      return
    }
    ElMessage.success('登录成功 ✦')
    router.replace(route.query.redirect || '/mine')
  }).finally(() => {
    submitting.value = false
  })
}

/**
 * 提交解锁申请
 * @returns {void}
 */
function submitUnlock() {
  if (!unlockForm.username.trim()) {
    ElMessage.warning('请输入用户名')
    return
  }
  requestUnlock({ username: unlockForm.username.trim(), email: unlockForm.email.trim() }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '提交失败')
      return
    }
    unlockDialog.value = false
    ElMessage.success('解锁申请已提交，请等待管理员处理')
  }).catch(() => {})
}

onMounted(loadCaptcha)
</script>

<style scoped lang="scss">
.auth-page {
  position: relative;
  min-height: 100vh;
  padding: calc(env(safe-area-inset-top) + 20px) 18px 40px;
  overflow: hidden;
}

.auth-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  pointer-events: none;
}

.auth-orb--1 {
  width: 240px;
  height: 240px;
  top: -80px;
  left: -90px;
  background: rgba(124, 107, 255, 0.45);
}

.auth-orb--2 {
  width: 200px;
  height: 200px;
  top: 30%;
  right: -90px;
  background: rgba(255, 110, 199, 0.32);
}

.auth-back {
  position: relative;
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
  position: relative;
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
  position: relative;
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.captcha-row {
  display: flex;
  gap: 10px;
}

.captcha-input {
  flex: 1;
}

.captcha-box {
  width: 108px;
  height: 32px;
  flex: none;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--ma-border-strong);
  background: #fff;
  cursor: pointer;
}

.captcha-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.auth-links {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: var(--ma-primary);

  span {
    cursor: pointer;
  }
}
</style>

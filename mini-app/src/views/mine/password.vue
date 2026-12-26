<template>
  <div class="page-shell">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">修改密码</h1>
      <span />
    </header>

    <div class="security-banner glass-card">
      <span class="shield">⚿</span>
      <div>
        <h2>账号安全守卫</h2>
        <p>密码经 RSA 加密传输，修改后其他会话将失效</p>
      </div>
    </div>

    <div class="password-card glass-card">
      <el-form label-position="top">
        <el-form-item label="当前密码"><el-input v-model="form.oldPassword" type="password" show-password placeholder="请输入当前密码" /></el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="form.newPassword" type="password" show-password placeholder="至少 6 位，建议含字母与数字" />
          <div class="strength-bar">
            <span v-for="n in 4" :key="n" :class="`strength-seg strength-seg--${n <= strength ? 'on' : 'off'}`" />
          </div>
          <p class="strength-text">{{ strengthText }}</p>
        </el-form-item>
        <el-form-item label="确认新密码"><el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入新密码" /></el-form-item>
      </el-form>
      <button type="button" class="ma-btn-primary" :disabled="submitting" @click="onSubmit">
        {{ submitting ? '提交中...' : '确认修改' }}
      </button>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 修改密码页
 * @desc 密码强度实时提示与 RSA 加密修改
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api'
import { encryptPassword } from '@/utils/crypto'

const router = useRouter()
const submitting = ref(false)
const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const strength = computed(() => {
  const pwd = form.newPassword
  if (!pwd) return 0
  let score = 1
  if (pwd.length >= 8) score += 1
  if (/[A-Za-z]/.test(pwd) && /\d/.test(pwd)) score += 1
  if (/[^A-Za-z0-9]/.test(pwd)) score += 1
  return score
})

const strengthText = computed(() => ['请输入新密码', '弱', '一般', '较强', '极强'][strength.value])

/**
 * 提交密码修改
 * @returns {void}
 */
function onSubmit() {
  if (!form.oldPassword || !form.newPassword) {
    ElMessage.warning('请填写当前密码与新密码')
    return
  }
  if (form.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (form.newPassword !== form.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  submitting.value = true
  encryptPassword(form.oldPassword).then((oldCipher) => {
    return encryptPassword(form.newPassword).then((newCipher) => {
      return changePassword({ oldPassword: oldCipher, newPassword: newCipher })
    })
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '修改失败')
      return
    }
    ElMessage.success('密码修改成功，请重新登录')
    router.replace('/auth/login')
  }).catch((error) => {
    ElMessage.error(error?.message || '修改失败')
  }).finally(() => {
    submitting.value = false
  })
}
</script>

<style scoped lang="scss">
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

.security-banner {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-color: rgba(124, 107, 255, 0.35);
  background: linear-gradient(135deg, rgba(124, 107, 255, 0.22), rgba(255, 110, 199, 0.12));
}

.shield {
  width: 42px;
  height: 42px;
  flex: none;
  border-radius: 14px;
  background: var(--ma-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.security-banner h2 {
  font-size: 15px;
  font-weight: 800;
}

.security-banner p {
  margin-top: 3px;
  font-size: 11px;
  color: var(--ma-text-sub);
}

.password-card {
  margin-top: 12px;
  padding: 16px;
}

.strength-bar {
  display: flex;
  gap: 5px;
  margin-top: 6px;
}

.strength-seg {
  flex: 1;
  height: 4px;
  border-radius: 3px;
}

.strength-seg--off {
  background: rgba(140, 160, 255, 0.16);
}

.strength-seg--on {
  background: linear-gradient(90deg, #4be3a0, #48e5ff, #7c6bff, #ff6ec7);
}

.strength-text {
  margin-top: 4px;
  font-size: 10px;
  color: var(--ma-text-muted);
}
</style>

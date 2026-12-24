<template>
  <div class="auth-page">
    <div class="auth-card">
      <h1 class="auth-title">找回密码</h1>
      <p class="auth-subtitle">通过注册邮箱与原密码重置密码，原密码与新密码经 RSA 加密传输</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="注册邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入注册邮箱" />
        </el-form-item>
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password placeholder="不少于 6 位" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
        </el-form-item>
        <el-button class="auth-submit" type="primary" :loading="loading" @click="handleSubmit">重置密码</el-button>
      </el-form>
      <div class="auth-links"><router-link to="/login">返回登录</router-link></div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file ForgotPassword 找回密码
 * @desc 校验邮箱与原密码后，RSA 加密原密码与新密码提交重置
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { forgotPassword } from '@/api/accountApi'
import { encryptPassword } from '@/utils/crypto'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ email: '', oldPassword: '', newPassword: '', confirmPassword: '' })
const rules = {
  email: [{ required: true, message: '请输入注册邮箱', trigger: 'blur' }],
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '密码不少于 6 位', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: (rule, value, cb) => cb(value === form.newPassword ? undefined : new Error('两次密码不一致')), trigger: 'blur' }
  ]
}

/** 校验并加密原密码与新密码后提交重置 */
function handleSubmit() {
  formRef.value.validate((valid) => {
    if (!valid) return
    loading.value = true
    encryptPassword(form.oldPassword).then((oldCipher) => {
      return encryptPassword(form.newPassword).then((newCipher) => {
        return forgotPassword({ email: form.email.trim(), oldPassword: oldCipher, newPassword: newCipher })
      })
    }).then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '重置失败')
        return
      }
      ElMessage.success('密码已重置，请使用新密码登录')
      router.push('/login')
    }).catch((err) => {
      ElMessage.error(err?.message || '重置失败')
    }).finally(() => {
      loading.value = false
    })
  })
}
</script>

<style lang="scss" scoped>
.auth-page { max-width: 440px; margin: 40px auto; }
.auth-card { background: var(--blog-glass-bg); border: 1px solid var(--blog-glass-border); border-radius: var(--blog-radius-lg); padding: 32px; box-shadow: var(--blog-shadow-md); }
.auth-title { font-size: 24px; margin: 0 0 6px; }
.auth-subtitle { color: var(--blog-text-secondary); font-size: 13px; margin: 0 0 24px; }
.auth-submit { width: 100%; }
.auth-links { margin-top: 16px; text-align: center; font-size: 13px; }
.auth-links a { color: var(--blog-primary); }
</style>
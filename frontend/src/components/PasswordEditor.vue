<template>
  <div class="password-editor" :class="{ 'password-editor--compact': compact }">
    <div class="security-banner">
      <div class="shield-emblem">
        <span class="shield-ring" />
        <span class="shield-core">⚿</span>
      </div>
      <div class="banner-copy">
        <strong>账号安全守卫</strong>
        <span>原密码与新密码均经 RSA 加密后传输，服务端不接触明文</span>
      </div>
      <span class="encrypt-chip">RSA 加密</span>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="password-form">
      <div class="field-block">
        <div class="field-label"><span class="field-step">01</span><span>验证身份</span></div>
        <el-form-item prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password autocomplete="current-password"
            placeholder="请输入当前登录密码" />
        </el-form-item>
      </div>

      <div class="field-block">
        <div class="field-label"><span class="field-step">02</span><span>设置新密码</span></div>
        <el-form-item prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password autocomplete="new-password"
            placeholder="建议 8 位以上，混合字母、数字与符号" />
        </el-form-item>
        <div class="strength-row">
          <div class="strength-bars" :class="`strength-bars--${strengthLevel}`">
            <span class="strength-seg" />
            <span class="strength-seg" />
            <span class="strength-seg" />
            <span class="strength-seg" />
          </div>
          <span class="strength-label" :class="`strength-label--${strengthLevel}`">{{ strengthText }}</span>
        </div>
        <ul class="check-list">
          <li :class="{ 'check-list--ok': form.newPassword.length >= 6 }">至少 6 位字符</li>
          <li :class="{ 'check-list--ok': hasLetter && hasNumber }">同时包含字母与数字</li>
          <li :class="{ 'check-list--ok': form.newPassword.length >= 10 }">10 位以上更安全</li>
          <li :class="{ 'check-list--ok': !!form.newPassword && form.newPassword !== form.oldPassword }">与原密码不同</li>
        </ul>
      </div>

      <div class="field-block">
        <div class="field-label"><span class="field-step">03</span><span>确认新密码</span></div>
        <el-form-item prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password autocomplete="new-password"
            placeholder="再次输入新密码" />
        </el-form-item>
        <span v-if="form.confirmPassword && form.confirmPassword !== form.newPassword" class="mismatch-tip">
          两次输入不一致，请检查
        </span>
      </div>

      <div class="editor-footer">
        <slot name="actions" :submit="handleSubmit" :loading="loading">
          <el-button class="cancel-btn" @click="$emit('cancel')">取消</el-button>
          <el-button type="primary" class="save-btn" :loading="loading" @click="handleSubmit">确认修改</el-button>
        </slot>
      </div>
    </el-form>
  </div>
</template>

<script setup>
/**
 * @file 修改密码编辑器
 * @desc 分步密码表单、实时强度评估与安全清单，供头像菜单弹窗与修改密码页复用
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api/accountApi'
import { encryptPassword } from '@/utils/crypto'

defineProps({
  compact: { type: Boolean, default: false }
})
const emit = defineEmits(['saved', 'cancel'])

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const hasLetter = computed(() => /[a-zA-Z]/.test(form.newPassword))
const hasNumber = computed(() => /\d/.test(form.newPassword))
const hasSpecial = computed(() => /[^a-zA-Z0-9]/.test(form.newPassword))

const strengthLevel = computed(() => {
  const pwd = form.newPassword
  if (!pwd) return 0
  let score = 0
  if (pwd.length >= 6) score += 1
  if (pwd.length >= 10 && hasLetter.value && hasNumber.value) score += 1
  if (hasLetter.value && hasNumber.value) score += 1
  if (hasSpecial.value && pwd.length >= 8) score += 1
  return Math.min(4, Math.max(1, score))
})

const strengthText = computed(() => ['未输入', '较弱', '一般', '较强', '极强'][strengthLevel.value])

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码不少于 6 位', trigger: 'blur' },
    { validator: (rule, value, cb) => cb(value && value === form.oldPassword ? new Error('新密码不能与原密码相同') : undefined), trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: (rule, value, cb) => cb(value === form.newPassword ? undefined : new Error('两次密码不一致')), trigger: 'blur' }
  ]
}

/** 分别加密原密码与新密码后提交 */
function handleSubmit() {
  formRef.value.validate((valid) => {
    if (!valid) return
    loading.value = true
    encryptPassword(form.oldPassword).then((oldCipher) => {
      return encryptPassword(form.newPassword).then((newCipher) => {
        return changePassword({ oldPassword: oldCipher, newPassword: newCipher })
      })
    }).then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '修改失败')
        return
      }
      ElMessage.success('密码已修改，请牢记新密码')
      form.oldPassword = ''
      form.newPassword = ''
      form.confirmPassword = ''
      formRef.value.resetFields()
      emit('saved')
    }).catch((err) => {
      ElMessage.error(err?.message || '修改失败')
    }).finally(() => {
      loading.value = false
    })
  })
}
</script>

<style lang="scss" scoped>
.password-editor {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.security-banner {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  border-radius: 20px;
  overflow: hidden;
  background: linear-gradient(125deg, rgba(14, 165, 183, 0.16), rgba(91, 91, 214, 0.14) 60%, rgba(236, 72, 153, 0.1));
  border: 1px solid var(--blog-border-strong);
}

.shield-emblem {
  position: relative;
  flex: none;
  width: 48px;
  height: 48px;
}

.shield-ring {
  position: absolute;
  inset: -2px;
  border-radius: 14px;
  background: conic-gradient(from 0deg, #0ea5b7, #5b5bd6, #ec4899, #0ea5b7);
  animation: shield-spin 7s linear infinite;
}

.shield-core {
  position: absolute;
  inset: 2px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: var(--blog-surface);
  color: var(--blog-primary);
  font-size: 22px;
}

.banner-copy {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.banner-copy strong {
  font-size: 16px;
  font-weight: 800;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.banner-copy span {
  font-size: 12px;
  color: var(--blog-text-secondary);
}

.encrypt-chip {
  flex: none;
  padding: 4px 10px;
  border-radius: 99px;
  font-size: 11px;
  font-weight: 700;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
  border: 1px solid var(--blog-border-strong);
}

.password-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.field-block {
  padding: 16px 18px 12px;
  border-radius: 16px;
  background: var(--blog-surface-2);
  border: 1px solid var(--blog-border);
  transition: border-color 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease);
}

.field-block:focus-within {
  border-color: var(--blog-border-strong);
  box-shadow: 0 0 0 3px var(--blog-primary-soft);
}

.field-label {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 13px;
  font-weight: 700;
  color: var(--blog-text);
}

.field-step {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  border-radius: 7px;
  background: var(--blog-gradient);
  color: #fff;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 0.3px;
}

.field-block :deep(.el-form-item) {
  margin-bottom: 6px;
}

.field-block :deep(.el-form-item__label) {
  display: none;
}

.strength-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 4px 0 10px;
}

.strength-bars {
  flex: 1;
  display: flex;
  gap: 5px;
}

.strength-seg {
  flex: 1;
  height: 5px;
  border-radius: 5px;
  background: var(--blog-border);
  transition: background 0.3s var(--blog-ease), box-shadow 0.3s var(--blog-ease);
}

.strength-bars--1 .strength-seg:nth-child(-n+1) { background: #e11d48; }
.strength-bars--2 .strength-seg:nth-child(-n+2) { background: #f59e0b; }
.strength-bars--3 .strength-seg:nth-child(-n+3) { background: #0ea5b7; }
.strength-bars--4 .strength-seg { background: linear-gradient(90deg, #10b981, #0ea5b7); box-shadow: 0 0 10px rgba(16, 185, 129, 0.4); }

.strength-label {
  font-size: 11px;
  font-weight: 700;
  color: var(--blog-text-muted);
}

.strength-label--1 { color: #e11d48; }
.strength-label--2 { color: #f59e0b; }
.strength-label--3 { color: #0ea5b7; }
.strength-label--4 { color: #10b981; }

.check-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 5px 12px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.check-list li {
  position: relative;
  padding-left: 16px;
  font-size: 11px;
  color: var(--blog-text-muted);
}

.check-list li::before {
  content: '○';
  position: absolute;
  left: 0;
  top: 0;
}

.check-list li.check-list--ok {
  color: #10b981;
}

.check-list li.check-list--ok::before {
  content: '✓';
}

.mismatch-tip {
  display: block;
  margin-top: 2px;
  font-size: 11px;
  color: var(--blog-danger);
}

.editor-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.save-btn {
  padding: 10px 26px;
  border: none;
  background: var(--blog-gradient);
  box-shadow: var(--blog-shadow-glow);
  font-weight: 700;
}

@keyframes shield-spin {
  to { transform: rotate(360deg); }
}

.password-editor--compact .security-banner {
  padding: 14px 16px;
}

.password-editor--compact .encrypt-chip {
  display: none;
}

@media (max-width: 640px) {
  .check-list {
    grid-template-columns: 1fr;
  }

  .encrypt-chip {
    display: none;
  }
}
</style>

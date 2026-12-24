<template>
  <div class="feature-page">
    <h1 class="page-title">修改密码</h1>
    <p class="page-desc">原密码与新密码均经 RSA 加密传输，新密码不少于 6 位。</p>
    <div class="glass-card form-box">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password placeholder="不少于 6 位" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
        </el-form-item>
        <el-button type="primary" :loading="loading" @click="handleSubmit">保存修改</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file ChangePassword 修改密码
 * @desc 校验原密码并加密提交新密码
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api/accountApi'
import { encryptPassword } from '@/utils/crypto'

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '密码不少于 6 位', trigger: 'blur' }],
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
      ElMessage.success('密码修改成功')
      form.oldPassword = ''
      form.newPassword = ''
      form.confirmPassword = ''
      formRef.value.resetFields()
    }).catch((err) => {
      ElMessage.error(err?.message || '修改失败')
    }).finally(() => {
      loading.value = false
    })
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 640px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.form-box { padding: 24px; }
</style>
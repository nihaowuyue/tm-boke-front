<template>
  <div class="admin-page">
    <h1 class="page-title">邮件配置</h1>
    <p class="page-desc">配置 SMTP 发信参数，保存后可查看配置状态（演示环境不实际发送）。</p>
    <div class="glass-card form-box">
      <el-form label-position="top">
        <el-form-item label="SMTP 主机"><el-input v-model="form.smtpHost" placeholder="smtp.example.com" /></el-form-item>
        <el-form-item label="SMTP 端口"><el-input v-model="form.smtpPort" placeholder="465" /></el-form-item>
        <el-form-item label="发件人邮箱"><el-input v-model="form.smtpUser" /></el-form-item>
        <el-form-item label="发件人密码 / 授权码"><el-input v-model="form.smtpPassword" type="password" show-password /></el-form-item>
        <div class="op-row">
          <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
          <el-button :loading="testing" @click="handleTest">测试连接</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file MailConfig 邮件配置
 * @desc 维护 SMTP 配置表单并保存
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfigsAdmin, saveConfigs } from '@/api/manageApi'

const saving = ref(false)
const testing = ref(false)
const form = reactive({ smtpHost: '', smtpPort: '', smtpUser: '', smtpPassword: '' })

onMounted(() => {
  getConfigsAdmin().then((res) => {
    if (res?.code == 1) {
      const cfg = res.data || {}
      Object.keys(form).forEach((k) => { form[k] = cfg[k] || '' })
    }
  }).catch(() => {})
})

/** 保存 SMTP 配置 */
function handleSave() {
  saving.value = true
  saveConfigs({ ...form }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
    ElMessage.success('邮件配置已保存')
  }).catch(() => { ElMessage.error('保存失败') }).finally(() => { saving.value = false })
}

/** 校验配置完整性 */
function handleTest() {
  if (!form.smtpHost || !form.smtpUser) {
    ElMessage.warning('请先填写 SMTP 主机与发件人邮箱')
    return
  }
  testing.value = true
  setTimeout(() => { testing.value = false; ElMessage.info('演示环境未连接真实 SMTP，配置已可保存') }, 600)
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 720px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.form-box { padding: 24px; }
.op-row { display: flex; gap: 12px; }
</style>
<template>
  <div class="admin-page">
    <h1 class="page-title">站点基础配置</h1>
    <p class="page-desc">配置站点名称、Logo、备案号、描述与关键词。</p>
    <div class="glass-card form-box">
      <el-form label-position="top">
        <el-form-item label="站点名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="站点 Logo"><ImageUploadField v-model="form.logo" label="站点 Logo" shape="circle" /></el-form-item>
        <el-form-item label="备案号"><el-input v-model="form.icp" /></el-form-item>
        <el-form-item label="站点描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="关键词"><el-input v-model="form.keywords" /></el-form-item>
        <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file SiteConfig 站点基础配置
 * @desc 维护站点名称、Logo、备案、描述与关键词
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfigsAdmin, saveConfigs } from '@/api/manageApi'
import ImageUploadField from '@/components/ImageUploadField.vue'
import { useAppStore } from '@/store/app'

const appStore = useAppStore()
const saving = ref(false)
const form = reactive({ name: '', logo: '', icp: '', description: '', keywords: '' })

onMounted(() => {
  getConfigsAdmin().then((res) => {
    if (res?.code == 1) {
      const cfg = res.data || {}
      Object.keys(form).forEach((k) => { form[k] = cfg[k] || '' })
    }
  }).catch(() => {})
})

/** 保存基础配置并同步应用状态 */
function handleSave() {
  saving.value = true
  saveConfigs({ ...form }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
    appStore.setSiteConfig({ name: form.name, logo: form.logo, icp: form.icp })
    ElMessage.success('配置已保存')
  }).catch(() => { ElMessage.error('保存失败') }).finally(() => { saving.value = false })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 760px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.form-box { padding: 24px; }
</style>
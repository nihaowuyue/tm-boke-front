<template>
  <div class="admin-page">
    <h1 class="page-title">存储配置</h1>
    <p class="page-desc">选择本地或对象存储方式，并填写对应的访问参数。</p>
    <div class="glass-card form-box">
      <el-form label-position="top">
        <el-form-item label="存储方式">
          <el-radio-group v-model="form.storageType">
            <el-radio value="local">本地存储</el-radio>
            <el-radio value="oss">对象存储</el-radio>
          </el-radio-group>
        </el-form-item>
        <template v-if="form.storageType === 'oss'">
          <el-form-item label="Bucket"><el-input v-model="form.ossBucket" /></el-form-item>
          <el-form-item label="访问域名"><el-input v-model="form.ossDomain" placeholder="https://..." /></el-form-item>
          <el-form-item label="区域"><el-input v-model="form.ossRegion" /></el-form-item>
        </template>
        <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file StorageConfig 存储配置
 * @desc 本地 / 对象存储切换与参数保存
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfigsAdmin, saveConfigs } from '@/api/manageApi'

const saving = ref(false)
const form = reactive({ storageType: 'local', ossBucket: '', ossDomain: '', ossRegion: '' })

onMounted(() => {
  getConfigsAdmin().then((res) => {
    if (res?.code == 1) {
      const cfg = res.data || {}
      Object.keys(form).forEach((k) => { if (cfg[k] !== undefined) form[k] = cfg[k] })
    }
  }).catch(() => {})
})

/** 保存存储配置 */
function handleSave() {
  saving.value = true
  saveConfigs({ ...form }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
    ElMessage.success('存储配置已保存')
  }).catch(() => { ElMessage.error('保存失败') }).finally(() => { saving.value = false })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 720px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.form-box { padding: 24px; }
</style>
<template>
  <div class="admin-page">
    <h1 class="page-title">功能开关配置</h1>
    <p class="page-desc">控制评论、注册、OCR、维护模式等全局功能开关。</p>
    <div class="glass-card box">
      <div v-for="item in switches" :key="item.key" class="switch-row">
        <div>
          <div class="switch-title">{{ item.label }}</div>
          <div class="switch-desc">{{ item.desc }}</div>
        </div>
        <el-switch :model-value="values[item.key] === 'true' || values[item.key] === '1'" @change="toggle(item.key, $event)" />
      </div>
      <el-button class="save-btn" type="primary" :loading="saving" @click="handleSave">保存开关</el-button>
    </div>
  </div>
</template>

<script setup>
/**
 * @file FeatureSwitchConfig 功能开关配置
 * @desc 全局功能开关维护，存入站点配置
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfigsAdmin, saveConfigs } from '@/api/manageApi'

/** 开关项定义 */
const switches = [
  { key: 'commentEnabled', label: '评论总开关', desc: '关闭后前台禁止提交评论' },
  { key: 'registerEnabled', label: '注册开关', desc: '关闭后禁止新用户注册' },
  { key: 'ocrEnabled', label: 'OCR 开关', desc: '实名认证 OCR 识别能力' },
  { key: 'maintenance', label: '维护模式', desc: '开启后普通访客看到维护页' }
]

const values = reactive({})
const saving = ref(false)

onMounted(() => {
  getConfigsAdmin().then((res) => {
    if (res?.code == 1) Object.assign(values, res.data || {})
  }).catch(() => {})
})

/**
 * 切换开关值
 * @param {string} key 配置键
 * @param {boolean} val 新值
 * @returns {void}
 */
function toggle(key, val) { values[key] = val ? 'true' : 'false' }

/** 保存所有开关 */
function handleSave() {
  saving.value = true
  const payload = {}
  switches.forEach((s) => { payload[s.key] = values[s.key] || 'false' })
  saveConfigs(payload).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
    ElMessage.success('开关已保存')
  }).catch(() => { ElMessage.error('保存失败') }).finally(() => { saving.value = false })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 760px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.box { padding: 24px; }
.switch-row { display: flex; justify-content: space-between; align-items: center; padding: 14px 0; border-bottom: 1px solid var(--blog-border); }
.switch-title { font-weight: 500; }
.switch-desc { font-size: 12px; color: var(--blog-text-muted); margin-top: 4px; }
.save-btn { margin-top: 20px; }
</style>
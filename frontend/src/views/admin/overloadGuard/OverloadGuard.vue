<template>
  <div class="admin-page">
    <h1 class="page-title">过载熔断保护</h1>
    <p class="page-desc">前台访问量在统计窗口内超过阈值时自动熔断，返回 503 保护后端；冷却结束后自动恢复。后台接口与登录入口不受影响。</p>

    <div class="status-row">
      <div class="status-card glass-card">
        <span class="status-label">当前窗口请求数</span>
        <div class="status-num">{{ status.currentQps }}<small> / {{ status.threshold }}</small></div>
      </div>
      <div class="status-card glass-card">
        <span class="status-label">熔断状态</span>
        <div class="status-num">
          <el-tag :type="status.tripped ? 'danger' : 'success'" effect="dark" round>
            {{ status.tripped ? '已熔断' : '正常' }}
          </el-tag>
        </div>
      </div>
      <div class="status-card glass-card">
        <span class="status-label">距离自动恢复</span>
        <div class="status-num">{{ status.tripped ? status.retryAfterSec + ' 秒' : '--' }}</div>
      </div>
    </div>

    <div class="glass-card config-box">
      <h3>触发规则配置</h3>
      <el-form label-width="160px" class="config-form">
        <el-form-item label="启用熔断">
          <el-switch v-model="form.enabled" />
        </el-form-item>
        <el-form-item label="窗口内最大请求数">
          <el-input-number v-model="form.threshold" :min="1" :max="100000" />
          <span class="form-hint">超过该值即触发熔断</span>
        </el-form-item>
        <el-form-item label="统计窗口（毫秒）">
          <el-input-number v-model="form.windowMs" :min="100" :max="60000" :step="1000" />
          <span class="form-hint">滑动统计时间范围</span>
        </el-form-item>
        <el-form-item label="熔断持续（毫秒）">
          <el-input-number v-model="form.cooldownMs" :min="1000" :max="600000" :step="1000" />
          <span class="form-hint">到期自动恢复</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
          <el-button :loading="loading" @click="fetchAll">刷新状态</el-button>
          <el-button type="warning" plain :loading="resetting" @click="handleReset">立即恢复</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file OverloadGuard 过载熔断保护
 * @desc 配置前台 QPS 熔断阈值与窗口，查看实时状态并手动恢复
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfigsAdmin, saveConfigs, getOverloadStatus, resetOverload } from '@/api/manageApi'

const loading = ref(false)
const saving = ref(false)
const resetting = ref(false)
const status = reactive({ tripped: false, currentQps: 0, threshold: 120, windowMs: 1000, cooldownMs: 30000, retryAfterSec: 0 })
const form = reactive({ enabled: false, threshold: 120, windowMs: 1000, cooldownMs: 30000 })

onMounted(fetchAll)

/** 拉取状态与配置 */
function fetchAll() {
  loading.value = true
  return Promise.all([getOverloadStatus(), getConfigsAdmin()]).then(([s, c]) => {
    if (s?.code != 1 || c?.code != 1) {
      ElMessage.error(s?.message || c?.message || c?.msg || '获取熔断状态失败')
      return
    }
    Object.assign(status, s.data || {})
    const cfg = c.data || {}
    form.enabled = cfg.overload_enabled === '1'
    form.threshold = Number(cfg.overload_threshold || 120)
    form.windowMs = Number(cfg.overload_window_ms || 1000)
    form.cooldownMs = Number(cfg.overload_cooldown_ms || 30000)
  }).catch(() => {
    ElMessage.error('获取熔断状态失败')
  }).finally(() => {
    loading.value = false
  })
}

/** 保存熔断配置，后端即时刷新生效 */
function handleSave() {
  saving.value = true
  return saveConfigs({
    overload_enabled: form.enabled ? '1' : '0',
    overload_threshold: String(form.threshold),
    overload_window_ms: String(form.windowMs),
    overload_cooldown_ms: String(form.cooldownMs)
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '保存失败')
      return
    }
    ElMessage.success('配置已保存并生效')
    fetchAll()
  }).catch(() => {
    ElMessage.error('保存失败')
  }).finally(() => {
    saving.value = false
  })
}

/** 手动恢复，立即关闭熔断 */
function handleReset() {
  resetting.value = true
  return resetOverload().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '恢复失败')
      return
    }
    ElMessage.success('已恢复')
    fetchAll()
  }).catch(() => {
    ElMessage.error('恢复失败')
  }).finally(() => {
    resetting.value = false
  })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.status-row { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; margin-bottom: 16px; }
.status-card { padding: 16px 20px; }
.status-label { font-size: 12px; color: var(--blog-text-secondary); }
.status-num { font-size: 26px; font-weight: 700; margin-top: 6px; line-height: 1.3; }
.status-num small { font-size: 14px; font-weight: 400; color: var(--blog-text-secondary); }
.config-box { padding: 20px; }
.config-box h3 { margin: 0 0 16px; font-size: 16px; }
.config-form { max-width: 560px; }
.form-hint { margin-left: 12px; font-size: 12px; color: var(--blog-text-secondary); }
</style>

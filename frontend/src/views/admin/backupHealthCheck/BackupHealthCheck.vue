<template>
  <div class="admin-page">
    <h1 class="page-title">备份 / 健康检查 / 限流</h1>
    <p class="page-desc">查看数据表清单与服务健康状态，手动触发健康检查与备份信息刷新。</p>
    <div class="glass-card box">
      <div class="op-row">
        <el-button type="primary" :loading="checking" @click="handleHealth">手动健康检查</el-button>
        <el-button :loading="backing" @click="handleBackup">刷新备份信息</el-button>
        <el-tag v-if="health.status" :type="health.status === 'UP' ? 'success' : 'danger'" effect="plain" round>
          服务状态：{{ health.status }}
        </el-tag>
      </div>
      <el-alert v-if="health.time" :title="`数据库表 ${health.tables} 张，检查时间 ${formatDate(health.time)}`" type="info" :closable="false" show-icon class="mb" />
      <h3>数据表清单</h3>
      <el-table :data="tables" v-loading="backing" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="tableName" label="表名" min-width="220" />
        <el-table-column prop="tableRows" label="预估行数" min-width="120" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
/**
 * @file BackupHealthCheck 备份、健康检查、限流配置
 * @desc 健康检查触发与数据表备份信息查看
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getBackupInfo, getHealth } from '@/api/manageApi'
import { formatDate } from '@/utils/format'

const health = reactive({})
const tables = ref([])
const checking = ref(false)
const backing = ref(false)

onMounted(() => { handleHealth(); handleBackup() })

/** 触发健康检查 */
function handleHealth() {
  checking.value = true
  getHealth().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '检查失败'); return }
    Object.assign(health, res.data || {})
    ElMessage.success('服务运行正常')
  }).catch(() => { ElMessage.error('检查失败') }).finally(() => { checking.value = false })
}

/** 刷新备份信息 */
function handleBackup() {
  backing.value = true
  getBackupInfo().then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取备份信息失败'); return }
    tables.value = res.data || []
    ElMessage.success('备份信息已刷新')
  }).catch(() => { ElMessage.error('获取备份信息失败') }).finally(() => { backing.value = false })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.box { padding: 24px; }
.op-row { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; margin-bottom: 16px; }
.mb { margin-bottom: 16px; }
</style>
<template>
  <div class="admin-page">
    <h1 class="page-title">日志查看面板</h1>
    <p class="page-desc">查看登录日志、操作日志与访问日志（字段已脱敏）。</p>
    <BaseSearch>
      <el-radio-group v-model="logType" @change="fetchList">
        <el-radio-button value="login">登录日志</el-radio-button>
        <el-radio-button value="operation">操作日志</el-radio-button>
        <el-radio-button value="visit">访问日志</el-radio-button>
      </el-radio-group>
      <template #actions><el-button @click="fetchList">刷新</el-button></template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <template v-if="logType === 'login'">
        <el-table-column prop="username" label="账号" min-width="140" />
        <el-table-column prop="ip" label="IP" min-width="140" />
        <el-table-column prop="status" label="结果" min-width="90">
          <template #default="{ row }">{{ row.status === 1 ? '成功' : '失败' }}</template>
        </el-table-column>
        <el-table-column prop="ua" label="设备信息" min-width="220" show-overflow-tooltip />
        <el-table-column prop="message" label="说明" min-width="180" />
        <el-table-column prop="createTime" label="时间" min-width="160" />
      </template>
      <template v-else-if="logType === 'operation'">
        <el-table-column prop="operator" label="操作人" min-width="120" />
        <el-table-column prop="module" label="模块" min-width="120" />
        <el-table-column prop="operation" label="操作" min-width="180" />
        <el-table-column prop="detail" label="详情" min-width="220" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" min-width="160" />
      </template>
      <template v-else>
        <el-table-column prop="articleId" label="文章 ID" min-width="100" />
        <el-table-column prop="ipHash" label="IP 哈希" min-width="180" />
        <el-table-column prop="referer" label="来源" min-width="180" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" min-width="160" />
      </template>
    </el-table>
    <BaseEmptyState v-if="!loading && list.length === 0" description="暂无日志记录" />
  </div>
</template>

<script setup>
/**
 * @file LogViewer 日志查看面板
 * @desc 按类型查看登录、操作与访问日志
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getLogs } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const logType = ref('login')
const list = ref([])
const loading = ref(false)

onMounted(fetchList)

/** 拉取所选类型日志 */
function fetchList() {
  loading.value = true
  return getLogs(logType.value).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取日志失败'); return }
    list.value = res.data || []
  }).catch(() => { ElMessage.error('获取日志失败') }).finally(() => { loading.value = false })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1180px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>
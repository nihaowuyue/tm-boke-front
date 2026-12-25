<template>
  <div class="app-container">
    <el-tabs v-model="logType" @tab-change="handleTypeChange">
      <el-tab-pane label="登录日志" name="login" />
      <el-tab-pane label="操作日志" name="operation" />
      <el-tab-pane label="文章访问日志" name="visit" />
      <el-tab-pane label="页面访问流量" name="access" />
    </el-tabs>

    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="关键字">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="按当前日志维度过滤" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <template v-if="logType === 'login'">
        <el-table-column label="登录账号" prop="username" min-width="150" align="center" />
        <el-table-column label="IP 摘要" prop="ip" min-width="140" align="center" />
        <el-table-column label="结果" min-width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">{{ scope.row.status === 1 ? '成功' : '失败' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="说明" prop="message" min-width="220" align="center" show-overflow-tooltip />
        <el-table-column label="UA 摘要" prop="ua" min-width="240" align="center" show-overflow-tooltip />
      </template>
      <template v-else-if="logType === 'operation'">
        <el-table-column label="操作人" prop="operator" min-width="120" align="center" />
        <el-table-column label="操作内容" prop="operation" min-width="150" align="center" />
        <el-table-column label="模块" prop="module" min-width="120" align="center" />
        <el-table-column label="详情" prop="detail" min-width="260" align="center" show-overflow-tooltip />
      </template>
      <template v-else-if="logType === 'visit'">
        <el-table-column label="文章 ID" prop="articleId" min-width="90" align="center" />
        <el-table-column label="文章标题" prop="articleTitle" min-width="240" align="center" show-overflow-tooltip />
        <el-table-column label="来源 Referer" prop="referer" min-width="220" align="center" show-overflow-tooltip />
        <el-table-column label="UA 摘要" prop="ua" min-width="260" align="center" show-overflow-tooltip />
      </template>
      <template v-else>
        <el-table-column label="访问路径" prop="path" min-width="240" align="center" show-overflow-tooltip />
        <el-table-column label="UA 摘要" prop="ua" min-width="340" align="center" show-overflow-tooltip />
      </template>
      <el-table-column label="时间" min-width="170" align="center">
        <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script setup name="BlogLog">
/**
 * @file 博客业务日志页面
 * @desc 按类型分页查询门户后端的 login_log、operation_log、visit_log、access_log 日志
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getBlogLogs } from '@/api/blog/system'

const logType = ref('login')
const loading = ref(false)
const list = ref([])
const total = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '' })

/** 加载当前类型日志分页 */
function getList() {
  loading.value = true
  getBlogLogs({ ...queryParams, type: logType.value }).then((res) => {
    list.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 切换日志类型 Tab */
function handleTypeChange() {
  queryParams.pageNum = 1
  getList()
}

/** 执行查询 */
function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

/** 重置查询 */
function handleReset() {
  queryParams.keyword = ''
  handleQuery()
}

onMounted(getList)
</script>

<style lang="scss" scoped>
.query-input {
  width: 220px;
}
</style>

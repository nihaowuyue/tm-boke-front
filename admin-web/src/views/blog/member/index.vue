<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="会员列表" name="member" />
      <el-tab-pane label="账号解锁申请" name="unlock" />
    </el-tabs>

    <template v-if="activeTab === 'member'">
      <el-form :model="queryParams" :inline="true" class="query-form">
        <el-form-item label="关键字">
          <el-input v-model="queryParams.keyword" class="query-input" placeholder="用户名、邮箱或昵称" clearable @keyup.enter="handleQuery" />
        </el-form-item>
        <el-form-item label="账号状态">
          <el-select v-model="queryParams.status" class="query-select" placeholder="全部状态" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="memberList" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" label="序号" width="80" align="center" />
        <el-table-column label="用户名" prop="username" min-width="130" align="center" />
        <el-table-column label="昵称" prop="nickname" min-width="120" align="center" />
        <el-table-column label="邮箱" prop="email" min-width="200" align="center" show-overflow-tooltip />
        <el-table-column label="角色" min-width="90" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'warning' : 'info'">{{ scope.row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="锁定状态" min-width="100" align="center">
          <template #default="scope">
            <el-tag v-if="Number(scope.row.locked) === 1" type="danger">已锁定</el-tag>
            <span v-else>正常（失败{{ scope.row.failCount }}次）</span>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" min-width="100" align="center">
          <template #default="scope">
            <el-switch v-model="scope.row.status" :active-value="1" :inactive-value="0" :disabled="scope.row.role === 'ADMIN'" @change="handleStatusChange(scope.row)" />
          </template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="170" align="center">
          <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" min-width="200" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Key" @click="openPasswordDialog(scope.row)" v-hasPermi="['blog:member:resetPwd']">重置密码</el-button>
            <el-button v-if="Number(scope.row.locked) === 1" link type="success" icon="Unlock" @click="handleUnlock(scope.row)" v-hasPermi="['blog:member:unlock']">解锁</el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="memberTotal > 0"
        :total="memberTotal"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getMemberListData"
      />
    </template>

    <template v-else>
      <el-table v-loading="loading" :data="unlockList" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" label="序号" width="80" align="center" />
        <el-table-column label="申请账号" prop="username" min-width="130" align="center" />
        <el-table-column label="联系邮箱" prop="email" min-width="200" align="center" />
        <el-table-column label="申请 IP" prop="ip" min-width="140" align="center" />
        <el-table-column label="状态" min-width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'warning' : 'info'">{{ scope.row.status === 0 ? '待处理' : '已处理' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" min-width="170" align="center">
          <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="设备摘要" prop="ua" min-width="220" align="center" show-overflow-tooltip />
      </el-table>

      <pagination
        v-show="unlockTotal > 0"
        :total="unlockTotal"
        v-model:page="unlockQuery.pageNum"
        v-model:limit="unlockQuery.pageSize"
        @pagination="getUnlockList"
      />
    </template>

    <el-dialog v-model="passwordOpen" title="重置会员密码" width="440px" append-to-body>
      <p class="password-tip">正在为会员 <b>{{ passwordRow.username }}</b> 重置登录密码（提交后后端使用 BCrypt 加密存储）。</p>
      <el-form ref="passwordRef" :model="passwordForm" :rules="passwordRules" label-width="80px">
        <el-form-item label="新密码" prop="password">
          <el-input v-model="passwordForm.password" type="password" show-password placeholder="6 到 72 位新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitPassword">确认重置</el-button>
        <el-button @click="passwordOpen = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogMember">
/**
 * @file 博客会员管理页面
 * @desc 维护博客前台 user 表会员（启停、BCrypt 重置密码、解锁）与查看账号解锁申请
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getMemberList, updateMemberStatus, resetMemberPassword, unlockMember, getUnlockRequests } from '@/api/blog/user'

const { proxy } = getCurrentInstance()
const activeTab = ref('member')
const loading = ref(false)
const memberList = ref([])
const memberTotal = ref(0)
const unlockList = ref([])
const unlockTotal = ref(0)
const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined })
const unlockQuery = reactive({ pageNum: 1, pageSize: 10 })

const passwordOpen = ref(false)
const passwordRef = ref(null)
const passwordRow = reactive({ id: null, username: '' })
const passwordForm = reactive({ password: '' })
const passwordRules = { password: [{ required: true, min: 6, max: 72, message: '密码长度须在 6 到 72 位之间', trigger: 'blur' }] }

/** 加载会员分页列表 */
function getMemberListData() {
  loading.value = true
  getMemberList(queryParams).then((res) => {
    memberList.value = res.rows || []
    memberTotal.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 加载解锁申请分页 */
function getUnlockList() {
  loading.value = true
  getUnlockRequests(unlockQuery).then((res) => {
    unlockList.value = res.rows || []
    unlockTotal.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 切换 Tab 时刷新对应列表 */
function handleTabChange() {
  if (activeTab.value === 'member') {
    getMemberListData()
  } else {
    getUnlockList()
  }
}

/** 执行搜索 */
function handleQuery() {
  queryParams.pageNum = 1
  getMemberListData()
}

/** 重置筛选 */
function handleReset() {
  queryParams.keyword = ''
  queryParams.status = undefined
  handleQuery()
}

/**
 * 会员启用/禁用状态变更（失败自动回滚开关）
 * @param {object} row 会员行
 */
function handleStatusChange(row) {
  const targetStatus = row.status
  updateMemberStatus(row.id, targetStatus).then(() => {
    proxy.$modal.msgSuccess(targetStatus === 1 ? '账号已启用' : '账号已禁用')
  }).catch(() => {
    row.status = targetStatus === 1 ? 0 : 1
  })
}

/**
 * 打开重置密码弹窗
 * @param {object} row 会员行
 */
function openPasswordDialog(row) {
  passwordRow.id = row.id
  passwordRow.username = row.username
  passwordForm.password = ''
  passwordOpen.value = true
}

/** 提交重置密码 */
function submitPassword() {
  passwordRef.value.validate((valid) => {
    if (!valid) return
    resetMemberPassword(passwordRow.id, passwordForm.password).then(() => {
      proxy.$modal.msgSuccess('密码重置成功')
      passwordOpen.value = false
    }).catch(() => {})
  })
}

/**
 * 解封会员账号
 * @param {object} row 会员行
 */
function handleUnlock(row) {
  proxy.$modal.confirm(`确认解封会员“${row.username}”并清零失败次数吗？`).then(() => {
    return unlockMember(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess('账号已解锁')
    getMemberListData()
  }).catch(() => {})
}

onMounted(getMemberListData)
</script>

<style lang="scss" scoped>
.query-input {
  width: 220px;
}
.query-select {
  width: 140px;
}
.password-tip {
  margin: 0 0 16px;
  font-size: 13px;
  color: var(--el-text-color-regular);
}
</style>

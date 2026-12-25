<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" class="query-form">
      <el-form-item label="敏感词">
        <el-input v-model="queryParams.keyword" class="query-input" placeholder="按敏感词搜索" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
        <el-button icon="Refresh" @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="toolbar-row">
      <el-button type="primary" icon="Plus" @click="openAddDialog" v-hasPermi="['blog:sensitive:add']">新增敏感词</el-button>
      <el-button type="warning" icon="DocumentAdd" @click="importOpen = true" v-hasPermi="['blog:sensitive:import']">批量导入</el-button>
    </div>

    <el-table v-loading="loading" :data="list" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="敏感词" prop="word" min-width="240" align="center" />
      <el-table-column label="处理级别" min-width="160" align="center">
        <template #default="scope">
          <el-tag :type="levelTagType(scope.row.level)">{{ levelLabel(scope.row.level) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="添加时间" min-width="180" align="center">
        <template #default="scope">{{ parseTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="120" align="center">
        <template #default="scope">
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['blog:sensitive:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog v-model="open" title="新增敏感词" width="440px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="敏感词" prop="word">
          <el-input v-model="form.word" placeholder="请输入敏感词" />
        </el-form-item>
        <el-form-item label="处理级别">
          <el-radio-group v-model="form.level">
            <el-radio :value="1">1 提示</el-radio>
            <el-radio :value="2">2 替换</el-radio>
            <el-radio :value="3">3 拦截</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="submitAdd">保存</el-button>
        <el-button @click="open = false">取消</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="importOpen" title="批量导入敏感词" width="560px" append-to-body>
      <p class="import-tip">支持换行或中英文逗号分隔多个词。批量导入的词默认按级别 2（替换）处理，已存在的词会自动跳过。</p>
      <el-input v-model="importText" type="textarea" :rows="8" placeholder="请输入敏感词，用换行分隔..." />
      <template #footer>
        <el-button type="warning" @click="submitImport">开始导入</el-button>
        <el-button @click="importOpen = false">取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="BlogSensitiveWord">
/**
 * @file 敏感词管理页面
 * @desc 敏感词分页维护、单个新增与批量导入（门户评论自动机自动感知词库变化）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getSensitiveWordList, addSensitiveWord, importSensitiveWords, deleteSensitiveWord } from '@/api/blog/operation'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const open = ref(false)
const importOpen = ref(false)
const importText = ref('')
const formRef = ref(null)

const queryParams = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const form = reactive({ word: '', level: 2 })
const rules = { word: [{ required: true, message: '敏感词不能为空', trigger: 'blur' }] }

/**
 * 敏感词级别文案
 * @param {number} level 级别
 * @returns {string} 文案
 */
function levelLabel(level) {
  const map = { 1: '1 提示', 2: '2 替换', 3: '3 拦截' }
  return map[level] || String(level)
}

/**
 * 级别标签颜色
 * @param {number} level 级别
 * @returns {string} tag type
 */
function levelTagType(level) {
  const map = { 1: 'info', 2: 'warning', 3: 'danger' }
  return map[level] || 'info'
}

/** 加载敏感词分页列表 */
function getList() {
  loading.value = true
  getSensitiveWordList(queryParams).then((res) => {
    list.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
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

/** 打开新增弹窗 */
function openAddDialog() {
  form.word = ''
  form.level = 2
  open.value = true
}

/** 提交新增敏感词 */
function submitAdd() {
  formRef.value.validate((valid) => {
    if (!valid) return
    addSensitiveWord({ ...form }).then(() => {
      proxy.$modal.msgSuccess('新增成功')
      open.value = false
      getList()
    }).catch(() => {})
  })
}

/** 提交批量导入 */
function submitImport() {
  if (!importText.value.trim()) {
    proxy.$modal.msgWarning('请输入要导入的敏感词文本')
    return
  }
  importSensitiveWords(importText.value).then((res) => {
    proxy.$modal.msgSuccess(`导入完成，实际新增 ${res.data} 个敏感词`)
    importText.value = ''
    importOpen.value = false
    getList()
  }).catch(() => {})
}

/**
 * 删除敏感词
 * @param {object} row 敏感词行
 */
function handleDelete(row) {
  proxy.$modal.confirm(`确认删除敏感词“${row.word}”吗？`).then(() => {
    return deleteSensitiveWord(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  }).catch(() => {})
}

onMounted(getList)
</script>

<style lang="scss" scoped>
.query-input {
  width: 220px;
}
.toolbar-row {
  margin-bottom: 14px;
}
.import-tip {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  line-height: 1.6;
}
</style>

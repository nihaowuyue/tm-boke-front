<template>
  <div class="app-container">
    <el-alert type="info" :closable="false" show-icon
      title="这里配置博客门户前台顶部导航菜单，支持站内路径（如 /articles）与外链（如 https://example.com），保存后门户即时生效。" />

    <div class="toolbar-row">
      <el-button type="primary" icon="Plus" @click="handleAdd" v-hasPermi="['blog:navigation:edit']">新增菜单</el-button>
      <el-button type="success" icon="Check" :loading="saving" @click="handleSave" v-hasPermi="['blog:navigation:edit']">保存导航</el-button>
      <el-button icon="RefreshLeft" @click="handleResetDefault" v-hasPermi="['blog:navigation:edit']">恢复默认</el-button>
    </div>

    <el-table v-loading="loading" :data="items" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" label="序号" width="80" align="center" />
      <el-table-column label="菜单标题" min-width="180" align="center">
        <template #default="scope">
          <el-input v-model="scope.row.title" placeholder="如：文章" />
        </template>
      </el-table-column>
      <el-table-column label="跳转路径" min-width="280" align="center">
        <template #default="scope">
          <el-input v-model="scope.row.path" placeholder="/articles 或 https://..." />
        </template>
      </el-table-column>
      <el-table-column label="显示" min-width="90" align="center">
        <template #default="scope">
          <el-switch v-model="scope.row.visible" />
        </template>
      </el-table-column>
      <el-table-column label="排序" min-width="150" align="center">
        <template #default="scope">
          <el-button link type="primary" icon="Top" :disabled="scope.$index === 0" @click="handleMove(scope.$index, -1)">上移</el-button>
          <el-button link type="primary" icon="Bottom" :disabled="scope.$index === items.length - 1" @click="handleMove(scope.$index, 1)">下移</el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="90" align="center">
        <template #default="scope">
          <el-button link type="danger" icon="Delete" @click="handleRemove(scope.$index)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-card class="preview-card" shadow="never">
      <template #header>前台导航预览（灰色为已隐藏菜单）</template>
      <div class="preview-nav">
        <template v-for="(item, index) in items" :key="index">
          <span v-if="item.title" class="preview-item" :class="{ 'preview-item--hidden': item.visible === false }">{{ item.title }}</span>
        </template>
      </div>
    </el-card>
  </div>
</template>

<script setup name="BlogNavigation">
/**
 * @file 前台导航菜单配置
 * @desc 维护博客门户顶部导航项，保存到 site_config.navigation（JSON 数组）
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getNavigation, saveNavigation } from '@/api/blog/system'

/** 默认导航项，恢复默认时使用 */
const DEFAULT_ITEMS = [
  { title: '首页', path: '/', visible: true },
  { title: '文章', path: '/articles', visible: true },
  { title: '分类', path: '/categories', visible: true },
  { title: '归档', path: '/archive', visible: true },
  { title: '搜索', path: '/search', visible: true },
  { title: '关于', path: '/about', visible: true }
]

const loading = ref(false)
const saving = ref(false)
const items = ref([])

/** 加载当前导航配置 */
function loadNavigation() {
  loading.value = true
  getNavigation().then((res) => {
    items.value = Array.isArray(res.data) ? res.data.map((item) => ({ ...item })) : []
  }).catch(() => {}).finally(() => {
    loading.value = false
  })
}

/** 新增一项 */
function handleAdd() {
  items.value.push({ title: '', path: '', visible: true })
}

/** 上移或下移一项 */
function handleMove(index, offset) {
  const target = index + offset
  const current = items.value[index]
  items.value[index] = items.value[target]
  items.value[target] = current
}

/** 删除一项 */
function handleRemove(index) {
  items.value.splice(index, 1)
}

/** 恢复默认导航（需点击保存后才写入后端） */
function handleResetDefault() {
  items.value = DEFAULT_ITEMS.map((item) => ({ ...item }))
}

/** 保存导航配置到后端 */
function handleSave() {
  for (const item of items.value) {
    if (!item.title?.trim() || !item.path?.trim()) {
      ElMessage.warning('每条导航的标题和路径都不能为空')
      return
    }
  }
  saving.value = true
  saveNavigation(items.value).then(() => {
    ElMessage.success('导航菜单已保存，门户前台即时生效')
  }).catch(() => {}).finally(() => {
    saving.value = false
  })
}

onMounted(loadNavigation)
</script>

<style lang="scss" scoped>
.toolbar-row {
  margin: 14px 0;
}

.preview-card {
  margin-top: 16px;
}

.preview-nav {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  padding: 8px 4px;
}

.preview-item {
  color: var(--el-text-color-primary);
  font-size: 14px;
}

.preview-item--hidden {
  color: var(--el-text-color-placeholder);
  text-decoration: line-through;
}
</style>

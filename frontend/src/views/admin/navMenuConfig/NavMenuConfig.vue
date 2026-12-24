<template>
  <div class="admin-page">
    <h1 class="page-title">导航菜单配置</h1>
    <p class="page-desc">配置前台导航项与显隐，按每行「标题=路径」格式保存。</p>
    <div class="glass-card box">
      <el-input v-model="navText" type="textarea" :rows="10" placeholder="每行一项，格式：标题=路径&#10;例如：首页=/" />
      <div class="op-row">
        <el-button type="primary" :loading="saving" @click="handleSave">保存导航</el-button>
        <el-button @click="resetDefault">恢复默认</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file NavMenuConfig 导航菜单配置
 * @desc 以文本形式维护前台导航项，保存到站点配置
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfigsAdmin, saveConfigs } from '@/api/manageApi'

/** 默认导航配置 */
const DEFAULT_NAV = '首页=/\n文章=/articles\n归档=/archive\n搜索=/search\n关于=/about\n友链=/links'

const navText = ref('')
const saving = ref(false)

onMounted(() => {
  getConfigsAdmin().then((res) => {
    if (res?.code == 1) navText.value = res.data?.navigation || DEFAULT_NAV
  }).catch(() => {})
})

/** 保存导航配置 */
function handleSave() {
  saving.value = true
  saveConfigs({ navigation: navText.value }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '保存失败'); return }
    ElMessage.success('导航配置已保存')
  }).catch(() => { ElMessage.error('保存失败') }).finally(() => { saving.value = false })
}

/** 恢复默认导航 */
function resetDefault() { navText.value = DEFAULT_NAV }
</script>

<style lang="scss" scoped>
.admin-page { max-width: 800px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.box { padding: 24px; }
.op-row { margin-top: 14px; }
</style>
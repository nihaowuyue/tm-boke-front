<template>
  <div class="page-shell">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">友情链接</h1>
      <button type="button" class="ma-btn-ghost" @click="dialogVisible = true">申请友链</button>
    </header>

    <div class="links-grid">
      <a v-for="item in list" :key="item.id" :href="item.url" target="_blank" rel="noopener noreferrer" class="link-card glass-card">
        <img v-if="item.logo" class="link-logo" :src="item.logo" alt="" />
        <span v-else class="link-logo link-logo--text">{{ (item.name || 'L').slice(0, 1) }}</span>
        <div class="link-info">
          <b>{{ item.name }}</b>
          <p>{{ item.description || '一起交流技术与生活' }}</p>
        </div>
      </a>
    </div>
    <div v-if="!list.length" class="glass-card ma-empty">
      <span class="ma-empty-icon">🔗</span>
      暂无友链，欢迎申请
    </div>

    <el-dialog v-model="dialogVisible" title="申请友情链接" width="90%">
      <el-form :model="form" label-position="top">
        <el-form-item label="站点名称"><el-input v-model="form.name" placeholder="你的站点名称" /></el-form-item>
        <el-form-item label="站点地址"><el-input v-model="form.url" placeholder="https://..." /></el-form-item>
        <el-form-item label="站点简介"><el-input v-model="form.description" type="textarea" :rows="2" placeholder="简单介绍一下你的站点" /></el-form-item>
      </el-form>
      <template #footer>
        <button type="button" class="ma-btn-ghost" @click="dialogVisible = false">取消</button>
        <button type="button" class="ma-btn-ghost" @click="submitApply">提交申请</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * @file 友情链接页
 * @desc 友链卡片展示与友链申请
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getWebLinks, applyLink } from '@/api'

const router = useRouter()
const list = ref([])
const dialogVisible = ref(false)
const form = reactive({ name: '', url: '', description: '' })

onMounted(() => {
  getWebLinks().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
})

/**
 * 提交友链申请
 * @returns {void}
 */
function submitApply() {
  if (!form.name.trim() || !form.url.trim()) {
    ElMessage.warning('请填写站点名称与地址')
    return
  }
  applyLink({ ...form }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '申请失败')
      return
    }
    dialogVisible.value = false
    form.name = ''
    form.url = ''
    form.description = ''
    ElMessage.success('申请已提交，等待审核')
  }).catch(() => {})
}
</script>

<style scoped lang="scss">
.back-btn {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}

.links-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.link-card {
  padding: 12px;
  display: flex;
  align-items: center;
  gap: 9px;
}

.link-logo {
  width: 38px;
  height: 38px;
  flex: none;
  border-radius: 12px;
  object-fit: cover;
}

.link-logo--text {
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 900;
  color: #fff;
  background: var(--ma-gradient);
}

.link-info {
  min-width: 0;

  b {
    display: block;
    font-size: 12px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  p {
    margin-top: 2px;
    font-size: 10px;
    color: var(--ma-text-muted);
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}
</style>

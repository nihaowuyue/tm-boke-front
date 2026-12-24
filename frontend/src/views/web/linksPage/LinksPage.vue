<template>
  <div class="feature-page">
    <h1 class="page-title">友情链接</h1>
    <p class="page-desc">展示已审核通过的友链，也支持在此提交友链申请。</p>
    <div class="link-toolbar">
      <el-button type="primary" @click="dialogVisible = true">申请友链</el-button>
    </div>
    <BaseSkeleton v-if="loading" :rows="3" />
    <BaseEmptyState v-else-if="list.length === 0" description="暂无友链" />
    <div v-else class="link-grid">
      <a v-for="item in list" :key="item.id" class="glass-card link-card" :href="item.url" target="_blank" rel="noopener">
        <img v-if="item.logo" :src="item.logo" alt="" loading="lazy" />
        <div>
          <strong>{{ item.name }}</strong>
          <p>{{ item.description }}</p>
        </div>
      </a>
    </div>

    <el-dialog v-model="dialogVisible" title="申请友链" width="440px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="站点名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="站点地址" prop="url"><el-input v-model="form.url" placeholder="https://" /></el-form-item>
        <el-form-item label="站点描述"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleApply">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * @file LinksPage 友链页
 * @desc 友链卡片展示与友链申请
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { applyLink, getWebLinks } from '@/api/portalApi'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ name: '', url: '', description: '' })
const rules = {
  name: [{ required: true, message: '请输入站点名称', trigger: 'blur' }],
  url: [{ required: true, message: '请输入站点地址', trigger: 'blur' }]
}

onMounted(() => {
  loading.value = true
  getWebLinks().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取友链失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取友链失败')
  }).finally(() => {
    loading.value = false
  })
})

/** 提交友链申请 */
function handleApply() {
  formRef.value.validate((valid) => {
    if (!valid) return
    submitting.value = true
    applyLink({ ...form }).then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '提交失败')
        return
      }
      ElMessage.success('友链申请已提交，等待审核')
      dialogVisible.value = false
      form.name = ''
      form.url = ''
      form.description = ''
    }).catch(() => {
      ElMessage.error('提交失败')
    }).finally(() => {
      submitting.value = false
    })
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.link-toolbar { margin-bottom: 16px; }
.link-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 14px; }
.link-card { padding: 16px; display: flex; gap: 12px; align-items: center; }
.link-card img { width: 40px; height: 40px; border-radius: 8px; object-fit: cover; }
.link-card strong { font-size: 15px; color: var(--blog-primary); }
.link-card p { margin: 4px 0 0; font-size: 12px; color: var(--blog-text-secondary); }
</style>
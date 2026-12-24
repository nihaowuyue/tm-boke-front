<template>
  <div class="feature-page">
    <h1 class="page-title">个人资料</h1>
    <p class="page-desc">维护昵称与头像地址，保存后同步更新登录状态。</p>
    <div class="glass-card form-box">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="头像地址" prop="avatar">
          <el-input v-model="form.avatar" placeholder="https://..." @input="avatarLoadError = false" />
          <img v-if="form.avatar" class="avatar-preview" :src="form.avatar" alt="头像预览" @error="avatarLoadError = true" />
          <span v-if="avatarLoadError" class="avatar-hint">图片地址无法加载，请检查</span>
        </el-form-item>
        <el-button type="primary" :loading="loading" @click="handleSubmit">保存资料</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Profile 个人资料
 * @desc 编辑昵称与头像地址，图片地址校验后保存
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchProfile } from '@/api/auth'
import { updateProfile } from '@/api/accountApi'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const avatarLoadError = ref(false)
const form = reactive({ nickname: '', avatar: '' })
const rules = { nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }] }

onMounted(() => {
  fetchProfile().then((res) => {
    if (res?.code == 1) {
      form.nickname = res.data?.nickname || ''
      form.avatar = res.data?.avatar || ''
    }
  }).catch(() => {})
})

/** 保存个人资料 */
function handleSubmit() {
  avatarLoadError.value = false
  formRef.value.validate((valid) => {
    if (!valid) return
    loading.value = true
    updateProfile({ nickname: form.nickname.trim(), avatar: form.avatar.trim() }).then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '保存失败')
        return
      }
      ElMessage.success('资料已保存')
      userStore.loadProfile()
    }).catch(() => {
      ElMessage.error('保存失败')
    }).finally(() => {
      loading.value = false
    })
  })
}

</script>

<style lang="scss" scoped>
.feature-page { max-width: 640px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.form-box { padding: 24px; }
.avatar-preview { display: block; width: 72px; height: 72px; border-radius: 50%; object-fit: cover; margin-top: 10px; }
.avatar-hint { display: block; color: var(--blog-danger); font-size: 12px; margin-top: 6px; }
</style>
<template>
  <div class="feature-page">
    <h1 class="page-title">个人资料</h1>
    <p class="page-desc">维护昵称与头像，支持直接上传本地图片作为头像，保存后同步更新登录状态。</p>
    <div class="glass-card form-box">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="头像" prop="avatar">
          <div class="avatar-field">
            <el-input v-model="form.avatar" placeholder="头像图片地址，或直接点击右侧上传" @input="avatarLoadError = false" />
            <el-upload
              ref="avatarUploadRef"
              action="#"
              accept="image/jpeg,image/png,image/gif,image/webp"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleAvatarChange"
            >
              <el-button :loading="avatarUploading">上传头像</el-button>
            </el-upload>
          </div>
          <img v-if="form.avatar" class="avatar-preview" :src="form.avatar" alt="头像预览" @error="avatarLoadError = true" />
          <span v-if="avatarLoadError" class="avatar-hint">图片地址无法加载，请重新上传或检查地址</span>
        </el-form-item>
        <el-button type="primary" :loading="loading" @click="handleSubmit">保存资料</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Profile 个人资料
 * @desc 编辑昵称与头像，支持本地上传头像图片或填写图片 URL
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.1.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchProfile } from '@/api/auth'
import { updateProfile } from '@/api/accountApi'
import { uploadImage, validateImageFile } from '@/api/uploadApi'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const avatarLoadError = ref(false)
const avatarUploading = ref(false)
const avatarUploadRef = ref(null)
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

/**
 * 选择本地头像后立即上传到服务器并回填头像 URL
 * @param {Object} uploadFile Element Plus el-upload 文件对象
 * @returns {void}
 */
function handleAvatarChange(uploadFile) {
  avatarUploadRef.value?.clearFiles()
  const file = uploadFile?.raw
  if (!file) return
  const invalidReason = validateImageFile(file)
  if (invalidReason) {
    ElMessage.warning(invalidReason)
    return
  }
  avatarUploading.value = true
  uploadImage(file).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '头像上传失败')
      return
    }
    form.avatar = res.data?.url || ''
    avatarLoadError.value = false
    ElMessage.success('头像已上传，点击保存资料后生效')
  }).catch(() => {
    ElMessage.error('头像上传失败，请稍后重试')
  }).finally(() => {
    avatarUploading.value = false
  })
}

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
.avatar-field { display: flex; align-items: center; gap: 12px; width: 100%; }
.avatar-preview { display: block; width: 72px; height: 72px; border-radius: 50%; object-fit: cover; margin-top: 10px; }
.avatar-hint { display: block; color: var(--blog-danger); font-size: 12px; margin-top: 6px; }
</style>

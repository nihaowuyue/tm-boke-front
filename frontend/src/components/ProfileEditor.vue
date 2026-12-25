<template>
  <div class="profile-editor" :class="{ 'profile-editor--compact': compact }">
    <div class="editor-hero">
      <div class="hero-glow hero-glow-a" />
      <div class="hero-glow hero-glow-b" />
      <div class="hero-avatar">
        <span class="hero-ring" />
        <span class="hero-core">
          <img v-if="previewAvatar" :src="previewAvatar" alt="头像预览" class="hero-img" @error="avatarLoadError = true" />
          <span v-else class="hero-initial">{{ avatarInitial }}</span>
        </span>
        <span class="hero-online" />
      </div>
      <div class="hero-meta">
        <div class="hero-name-row">
          <strong>{{ profile.nickname || profile.username || '博客用户' }}</strong>
          <span class="role-chip" :class="{ 'role-chip--admin': isAdmin }">{{ isAdmin ? '管理员' : '会员' }}</span>
        </div>
        <span class="hero-handle">@{{ profile.username || 'user' }}</span>
        <span v-if="profile.email" class="hero-email">{{ profile.email }}</span>
      </div>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="editor-form">
      <div class="section-title">
        <span class="section-bar" />
        <span>基础信息</span>
      </div>

      <el-form-item label="展示昵称" prop="nickname">
        <el-input v-model="form.nickname" maxlength="32" show-word-limit placeholder="给自己起一个好看的昵称" />
      </el-form-item>

      <el-form-item label="头像" prop="avatar">
        <ImageUploadField v-model="form.avatar" shape="avatar" label="头像" />
        <span class="field-hint">点击或拖拽本地图片上传，留空则使用昵称首字生成渐变头像</span>
      </el-form-item>

      <div class="editor-footer">
        <slot name="actions" :submit="handleSubmit" :loading="loading">
          <el-button class="cancel-btn" @click="$emit('cancel')">取消</el-button>
          <el-button type="primary" class="save-btn" :loading="loading" @click="handleSubmit">保存资料</el-button>
        </slot>
      </div>
    </el-form>
  </div>
</template>

<script setup>
/**
 * @file 个人资料编辑器
 * @desc 头像光环预览、本地上传与 URL 回填、昵称校验，供头像菜单弹窗与个人资料页复用
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchProfile } from '@/api/auth'
import { updateProfile } from '@/api/accountApi'
import ImageUploadField from '@/components/ImageUploadField.vue'
import { useUserStore } from '@/store/user'

const props = defineProps({
  compact: { type: Boolean, default: false }
})
const emit = defineEmits(['saved', 'cancel'])

const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const avatarLoadError = ref(false)
const profile = reactive({ username: '', email: '', nickname: '', avatar: '', role: '' })
const form = reactive({ nickname: '', avatar: '' })
const rules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 32, message: '昵称最多 32 个字符', trigger: 'blur' }
  ]
}

const isAdmin = computed(() => userStore.verifiedAdmin)
const previewAvatar = computed(() => form.avatar.trim() || '')
const avatarInitial = computed(() => {
  const name = form.nickname || profile.nickname || profile.username || '✦'
  return String(name).trim().charAt(0).toUpperCase()
})

/** 加载最新资料 */
function loadProfile() {
  fetchProfile().then((res) => {
    if (res?.code != 1) return
    profile.username = res.data?.username || ''
    profile.email = res.data?.email || ''
    profile.nickname = res.data?.nickname || ''
    profile.avatar = res.data?.avatar || ''
    profile.role = res.data?.role || ''
    form.nickname = profile.nickname
    form.avatar = profile.avatar
  }).catch(() => {})
}

/** 提交资料并刷新全局用户态 */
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
      ElMessage.success('个人资料已更新')
      userStore.loadProfile()
      emit('saved', { nickname: form.nickname.trim(), avatar: form.avatar.trim() })
    }).catch(() => {
      ElMessage.error('保存失败')
    }).finally(() => {
      loading.value = false
    })
  })
}

onMounted(loadProfile)
</script>

<style lang="scss" scoped>
.profile-editor {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.editor-hero {
  position: relative;
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 22px;
  border-radius: 20px;
  overflow: hidden;
  background: linear-gradient(125deg, rgba(91, 91, 214, 0.14), rgba(236, 72, 153, 0.09) 55%, rgba(14, 165, 183, 0.12));
  border: 1px solid var(--blog-border-strong);
}

.hero-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(38px);
  pointer-events: none;
}

.hero-glow-a {
  top: -60px;
  left: -40px;
  width: 180px;
  height: 180px;
  background: var(--blog-aurora-1);
}

.hero-glow-b {
  right: -40px;
  bottom: -70px;
  width: 200px;
  height: 200px;
  background: var(--blog-aurora-2);
}

.hero-avatar {
  position: relative;
  flex: none;
  width: 74px;
  height: 74px;
}

.hero-ring {
  position: absolute;
  inset: -3px;
  border-radius: 50%;
  background: conic-gradient(from 0deg, #5b5bd6, #ec4899, #0ea5b7, #fbbf24, #5b5bd6);
  animation: editor-ring-spin 6s linear infinite;
}

.hero-core {
  position: absolute;
  inset: 3px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 3px solid var(--blog-surface);
  background: var(--blog-gradient);
  color: #fff;
  font-size: 28px;
  font-weight: 800;
  overflow: hidden;
  box-shadow: 0 0 22px rgba(91, 91, 214, 0.4);
}

.hero-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-online {
  position: absolute;
  right: 2px;
  bottom: 2px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #10b981;
  border: 3px solid var(--blog-surface);
}

.hero-meta {
  position: relative;
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.hero-name-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.hero-name-row strong {
  font-size: 19px;
  font-weight: 800;
  background: var(--blog-gradient-text);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.role-chip {
  padding: 2px 9px;
  border-radius: 99px;
  font-size: 11px;
  font-weight: 700;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
}

.role-chip--admin {
  background: linear-gradient(120deg, #f59e0b, #ec4899);
  color: #fff;
}

.hero-handle,
.hero-email {
  font-size: 12px;
  color: var(--blog-text-secondary);
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  font-size: 14px;
  font-weight: 700;
  color: var(--blog-text);
}

.section-bar {
  width: 3px;
  height: 15px;
  border-radius: 3px;
  background: var(--blog-gradient);
}

.editor-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--blog-text-secondary);
}

.field-hint,
.field-error {
  display: block;
  margin-top: 4px;
  font-size: 11px;
  line-height: 1.4;
}

.field-hint { color: var(--blog-text-muted); }
.field-error { color: var(--blog-danger); }

.editor-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 6px;
}

.save-btn {
  padding: 10px 26px;
  border: none;
  background: var(--blog-gradient);
  box-shadow: var(--blog-shadow-glow);
  font-weight: 700;
}

@keyframes editor-ring-spin {
  to { transform: rotate(360deg); }
}

.profile-editor--compact .editor-hero {
  padding: 16px;
  gap: 12px;
}

.profile-editor--compact .hero-avatar {
  width: 56px;
  height: 56px;
}

.profile-editor--compact .hero-core {
  font-size: 21px;
}

.profile-editor--compact .hero-name-row strong {
  font-size: 16px;
}

@media (max-width: 640px) {
  .editor-hero {
    flex-wrap: wrap;
  }
}
</style>

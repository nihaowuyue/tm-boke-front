<template>
  <div class="page-shell">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">个人资料</h1>
      <span />
    </header>

    <div class="editor-hero glass-card">
      <div class="halo-ring" />
      <div class="avatar" :class="{ 'avatar--image': isAvatarImage }">
        <img v-if="isAvatarImage" :src="form.avatar" alt="头像" />
        <span v-else>{{ firstChar }}</span>
      </div>
      <p class="hero-name">{{ form.nickname || userStore.userInfo?.username || '我' }}</p>
      <p class="hero-sub">{{ form.email || '未绑定邮箱' }}</p>
    </div>

    <div class="editor-card glass-card">
      <div class="section-title">头像上传</div>
      <ImageUploadField v-model="form.avatar" shape="circle" upload-text="点击上传头像" />
      <el-form label-position="top" class="editor-form">
        <el-form-item label="展示昵称"><el-input v-model="form.nickname" maxlength="32" show-word-limit placeholder="给自己起一个好看的昵称" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" disabled /></el-form-item>
      </el-form>
      <button type="button" class="ma-btn-primary" :disabled="submitting" @click="onSubmit">
        {{ submitting ? '保存中...' : '保存资料' }}
      </button>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 个人资料页
 * @desc 头像本地上传（无 URL 输入）与昵称修改
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import ImageUploadField from '@/components/ImageUploadField.vue'
import { fetchProfile, updateProfile } from '@/api'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const submitting = ref(false)
const form = reactive({ nickname: '', email: '', avatar: '' })
const isAvatarImage = computed(() => /^(https?:|\/)/.test(String(form.avatar || '')))
const firstChar = computed(() => (form.nickname || userStore.userInfo?.username || 'U').slice(0, 1).toUpperCase())

onMounted(() => {
  fetchProfile().then((res) => {
    if (res?.code != 1) return
    form.nickname = res.data?.nickname || ''
    form.email = res.data?.email || ''
    form.avatar = res.data?.avatar || ''
  }).catch(() => {})
})

/**
 * 保存资料并刷新全局用户态
 * @returns {void}
 */
function onSubmit() {
  if (!form.nickname.trim()) {
    ElMessage.warning('请输入展示昵称')
    return
  }
  submitting.value = true
  updateProfile({ nickname: form.nickname.trim(), avatar: form.avatar }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '保存失败')
      return
    }
    userStore.loadProfile()
    ElMessage.success('资料已保存')
    router.back()
  }).catch(() => {}).finally(() => {
    submitting.value = false
  })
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

.editor-hero {
  position: relative;
  padding: 26px 16px;
  text-align: center;
  overflow: hidden;
}

.halo-ring {
  position: absolute;
  top: 12px;
  left: 50%;
  width: 100px;
  height: 100px;
  margin-left: -50px;
  border-radius: 50%;
  background: conic-gradient(#7c6bff, #ff6ec7, #48e5ff, #7c6bff);
  animation: ma-spin 8s linear infinite;
}

.avatar {
  position: relative;
  width: 84px;
  height: 84px;
  margin: 0 auto 10px;
  border-radius: 50%;
  border: 4px solid #0c1026;
  background: var(--ma-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: 900;
  color: #fff;
  overflow: hidden;
}

.avatar--image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-name {
  font-size: 18px;
  font-weight: 900;
}

.hero-sub {
  font-size: 11px;
  color: var(--ma-text-muted);
}

.editor-card {
  margin-top: 12px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.editor-form {
  margin-top: 2px;
}
</style>

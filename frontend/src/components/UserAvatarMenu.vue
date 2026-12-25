<template>
  <div ref="avatarWrap" class="avatar-wrap">
    <button type="button" class="avatar-trigger" :class="{ 'avatar-trigger--open': menuOpen }" title="个人中心" @click.stop="menuOpen = !menuOpen">
      <span class="avatar-ring" />
      <span class="avatar-core">
        <img v-if="userStore.userInfo?.avatar" :src="userStore.userInfo.avatar" alt="头像" class="avatar-img" />
        <span v-else class="avatar-fallback">{{ avatarInitial }}</span>
      </span>
      <span class="avatar-online" />
    </button>

    <transition name="menu-pop">
      <div v-if="menuOpen" class="user-menu" @click.stop>
        <div class="menu-profile">
          <div class="menu-avatar">
            <img v-if="userStore.userInfo?.avatar" :src="userStore.userInfo.avatar" alt="" />
            <span v-else>{{ avatarInitial }}</span>
          </div>
          <div class="menu-identity">
            <strong>{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '博客用户' }}</strong>
            <span>@{{ userStore.userInfo?.username || 'user' }}</span>
          </div>
          <span class="role-badge" :class="{ 'role-badge--admin': userStore.isAdmin }">{{ userStore.isAdmin ? 'ADMIN' : 'MEMBER' }}</span>
        </div>

        <div class="menu-grid">
          <button type="button" class="menu-item" @click="openPanel('profile')"><span class="menu-icon">✎</span><span>个人资料</span></button>
          <button type="button" class="menu-item" @click="openPanel('password')"><span class="menu-icon">⚿</span><span>修改密码</span></button>
          <button type="button" class="menu-item" @click="go('/user/favorites')"><span class="menu-icon">★</span><span>我的收藏</span></button>
          <button type="button" class="menu-item" @click="go('/user/comments')"><span class="menu-icon">✉</span><span>我的评论</span></button>
          <button type="button" class="menu-item" @click="go('/user/sessions')"><span class="menu-icon">◈</span><span>会话管理</span></button>
          <button type="button" class="menu-item" @click="go('/user/identity')"><span class="menu-icon">❖</span><span>实名认证</span></button>
          <button type="button" class="menu-item" @click="appStore.toggleDarkMode()">
            <span class="menu-icon">{{ appStore.darkMode ? '☀' : '☾' }}</span>
            <span>{{ appStore.darkMode ? '亮色模式' : '暗色模式' }}</span>
          </button>
          <button v-if="userStore.isAdmin" type="button" class="menu-item menu-item--admin" @click="go('/admin/dashboard')">
            <span class="menu-icon">⚡</span><span>后台管理</span>
          </button>
        </div>

        <button type="button" class="logout-btn" @click="handleLogout"><span>⇥</span><span>退出登录</span></button>
      </div>
    </transition>

    <el-dialog v-model="profileOpen" title="个人资料" width="460px" append-to-body align-center>
      <div class="dialog-avatar-row">
        <div class="dialog-avatar">
          <img v-if="profileForm.avatar" :src="profileForm.avatar" alt="" />
          <span v-else>{{ avatarInitial }}</span>
        </div>
        <div class="dialog-upload">
          <el-upload ref="avatarUploadRef" action="#" accept="image/jpeg,image/png,image/gif,image/webp"
            :auto-upload="false" :show-file-list="false" :on-change="handleAvatarChange">
            <el-button :loading="avatarUploading">上传新头像</el-button>
          </el-upload>
          <p class="dialog-tip">支持 jpg/png/gif/webp，最大 5MB</p>
        </div>
      </div>
      <el-form :model="profileForm" label-position="top">
        <el-form-item label="昵称">
          <el-input v-model="profileForm.nickname" maxlength="32" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="头像地址">
          <el-input v-model="profileForm.avatar" placeholder="或粘贴图片地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="profileOpen = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="passwordOpen" title="修改密码" width="440px" append-to-body align-center>
      <el-form :model="pwdForm" label-position="top">
        <el-form-item label="原密码">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="不少于 6 位" />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordOpen = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="savePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * @file 炫酷头像下拉菜单与个人设置模块
 * @desc 渐变光环头像入口，下拉提供资料修改、改密、收藏、评论、会话、实名、主题切换与退出登录
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'
import { changePassword, updateProfile } from '@/api/accountApi'
import { uploadImage, validateImageFile } from '@/api/uploadApi'
import { encryptPassword } from '@/utils/crypto'

const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const avatarWrap = ref(null)
const avatarUploadRef = ref(null)
const menuOpen = ref(false)
const profileOpen = ref(false)
const passwordOpen = ref(false)
const saving = ref(false)
const avatarUploading = ref(false)

const profileForm = reactive({ nickname: '', avatar: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const avatarInitial = computed(() => {
  const name = userStore.userInfo?.nickname || userStore.userInfo?.username || '✦'
  return String(name).trim().charAt(0).toUpperCase()
})

/** 点击页面其它区域关闭下拉面板 */
function handleOutsideClick(event) {
  if (menuOpen.value && !avatarWrap.value?.contains(event.target)) {
    menuOpen.value = false
  }
}

/** 打开资料或改密弹窗 */
function openPanel(type) {
  menuOpen.value = false
  if (type === 'profile') {
    profileForm.nickname = userStore.userInfo?.nickname || ''
    profileForm.avatar = userStore.userInfo?.avatar || ''
    profileOpen.value = true
  } else {
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
    passwordOpen.value = true
  }
}

/** 跳转页面并关闭菜单 */
function go(path) {
  menuOpen.value = false
  router.push(path)
}

/** 上传头像并回填地址 */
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
    profileForm.avatar = res.data?.url || ''
    ElMessage.success('头像已上传，点击保存资料后生效')
  }).catch(() => {
    ElMessage.error('头像上传失败，请稍后重试')
  }).finally(() => {
    avatarUploading.value = false
  })
}

/** 保存个人资料 */
function saveProfile() {
  const nickname = profileForm.nickname.trim()
  if (!nickname) {
    ElMessage.warning('昵称不能为空')
    return
  }
  saving.value = true
  updateProfile({ nickname, avatar: profileForm.avatar.trim() }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '保存失败')
      return
    }
    ElMessage.success('个人资料已更新')
    profileOpen.value = false
    userStore.loadProfile()
  }).catch(() => {
    ElMessage.error('保存失败')
  }).finally(() => {
    saving.value = false
  })
}

/** 保存新密码（原密码与新密码均 RSA 加密传输） */
function savePassword() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword || !pwdForm.confirmPassword) {
    ElMessage.warning('请填写完整密码信息')
    return
  }
  if (pwdForm.newPassword.length < 6) {
    ElMessage.warning('新密码不少于 6 位')
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  saving.value = true
  encryptPassword(pwdForm.oldPassword).then((oldCipher) => {
    return encryptPassword(pwdForm.newPassword).then((newCipher) => {
      return changePassword({ oldPassword: oldCipher, newPassword: newCipher })
    })
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '修改密码失败')
      return
    }
    ElMessage.success('密码已修改，下次登录请使用新密码')
    passwordOpen.value = false
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  }).catch(() => {
    ElMessage.error('修改密码失败')
  }).finally(() => {
    saving.value = false
  })
}

/** 退出登录 */
function handleLogout() {
  menuOpen.value = false
  userStore.logout()
  router.push('/')
}

onMounted(() => document.addEventListener('click', handleOutsideClick))
onUnmounted(() => document.removeEventListener('click', handleOutsideClick))
</script>

<style lang="scss" scoped>
.avatar-wrap {
  position: relative;
  display: inline-flex;
  align-items: center;
}

.avatar-trigger {
  position: relative;
  width: 38px;
  height: 38px;
  padding: 0;
  border: none;
  background: transparent;
  cursor: pointer;
  border-radius: 50%;
  transition: transform 0.3s var(--blog-ease);
}

.avatar-trigger:hover,
.avatar-trigger--open {
  transform: scale(1.08);
}

.avatar-ring {
  position: absolute;
  inset: -2px;
  border-radius: 50%;
  background: conic-gradient(from 0deg, #5b5bd6, #ec4899, #0ea5b7, #fbbf24, #5b5bd6);
  animation: ring-spin 5s linear infinite;
  opacity: 0.9;
}

.avatar-core {
  position: absolute;
  inset: 2px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 2px solid var(--blog-surface);
  background: var(--blog-gradient);
  color: #fff;
  font-size: 15px;
  font-weight: 800;
  overflow: hidden;
  box-shadow: 0 0 16px rgba(91, 91, 214, 0.35);
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-online {
  position: absolute;
  right: 0;
  bottom: 0;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #10b981;
  border: 2px solid var(--blog-surface);
}

.user-menu {
  position: absolute;
  top: calc(100% + 14px);
  right: 0;
  width: 296px;
  padding: 14px;
  border-radius: 20px;
  background: var(--blog-surface);
  border: 1px solid var(--blog-border-strong);
  box-shadow: var(--blog-shadow-lg), var(--blog-inset-hl);
  backdrop-filter: blur(18px);
  z-index: 2200;
}

.menu-profile {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  margin-bottom: 10px;
  border-radius: 14px;
  background: linear-gradient(120deg, rgba(91, 91, 214, 0.14), rgba(236, 72, 153, 0.1));
}

.menu-avatar,
.dialog-avatar {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: var(--blog-gradient);
  color: #fff;
  font-weight: 800;
  overflow: hidden;
}

.menu-avatar img,
.dialog-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.menu-identity {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.menu-identity strong {
  font-size: 14px;
  color: var(--blog-text);
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.menu-identity span {
  font-size: 11px;
  color: var(--blog-text-muted);
}

.role-badge {
  padding: 3px 7px;
  border-radius: 99px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.5px;
  background: var(--blog-primary-soft);
  color: var(--blog-primary);
}

.role-badge--admin {
  background: linear-gradient(120deg, #f59e0b, #ec4899);
  color: #fff;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 10px;
  border: 1px solid transparent;
  border-radius: 10px;
  background: transparent;
  color: var(--blog-text-secondary);
  font-size: 12px;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s var(--blog-ease);
}

.menu-item:hover {
  background: var(--blog-primary-soft);
  border-color: var(--blog-border-strong);
  color: var(--blog-text);
  transform: translateX(2px);
}

.menu-icon {
  width: 20px;
  text-align: center;
  font-size: 14px;
  color: var(--blog-primary);
}

.menu-item--admin .menu-icon {
  color: #f59e0b;
}

.logout-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  margin-top: 10px;
  padding: 10px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(120deg, rgba(225, 29, 72, 0.14), rgba(225, 29, 72, 0.24));
  color: var(--blog-danger);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s var(--blog-ease);
}

.logout-btn:hover {
  background: linear-gradient(120deg, #e11d48, #f43f5e);
  color: #fff;
}

.dialog-avatar-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;
}

.dialog-avatar {
  width: 58px;
  height: 58px;
  font-size: 22px;
}

.dialog-tip {
  margin: 6px 0 0;
  font-size: 11px;
  color: var(--blog-text-muted);
}

.menu-pop-enter-active,
.menu-pop-leave-active {
  transition: opacity 0.18s var(--blog-ease), transform 0.18s var(--blog-ease);
}

.menu-pop-enter-from,
.menu-pop-leave-to {
  opacity: 0;
  transform: translateY(-8px) scale(0.96);
}

@keyframes ring-spin {
  to { transform: rotate(360deg); }
}
</style>

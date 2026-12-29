<template>
  <div class="auth-page">
    <div class="auth-aurora auth-aurora-one" />
    <div class="auth-aurora auth-aurora-two" />
    <div class="auth-card">
      <div class="auth-brand">
        <span class="brand-mark">B</span>
        <span class="brand-name">个人博客</span>
      </div>
      <h1 class="auth-title">创建账号</h1>
      <p class="auth-subtitle">加入博客，开启你的阅读与创作</p>
      <el-alert v-if="!registerEnabled" class="auth-alert" type="warning" :closable="false" show-icon title="新用户注册已暂时关闭" />

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="handleSubmit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3-32 位字母、数字或下划线" autocomplete="username" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" autocomplete="email" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="至少 6 位，建议包含字母和数字"
            autocomplete="new-password"
          />
        </el-form-item>
        <div class="strength-bar">
          <span :class="['strength-segment', strengthLevel >= 1 ? 'active' : '']" />
          <span :class="['strength-segment', strengthLevel >= 2 ? 'active' : '']" />
          <span :class="['strength-segment', strengthLevel >= 3 ? 'active' : '']" />
          <span class="strength-text">{{ strengthText }}</span>
        </div>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入密码"
            autocomplete="new-password"
            @keyup.enter="handleSubmit"
          />
        </el-form-item>

        <div class="identity-section">
          <div class="identity-head">
            <span class="identity-title">实名身份信息</span>
            <span :class="['identity-badge', ocrDone ? 'identity-badge--done' : '']">
              {{ ocrLoading ? '识别中' : ocrDone ? '已识别' : '上传即自动识别' }}
            </span>
          </div>
          <p class="identity-desc">上传身份证正反面，正面上传后自动在本地识别并回填身份信息，核对无误后提交审核。</p>

          <div class="idcard-grid">
            <el-form-item label="身份证正面" prop="frontImage">
              <ImageUploadField v-model="form.frontImage" label="身份证正面" shape="idcard" @uploaded="handleFrontUploaded" />
            </el-form-item>
            <el-form-item label="身份证反面" prop="backImage">
              <ImageUploadField v-model="form.backImage" label="身份证反面" shape="idcard" />
            </el-form-item>
          </div>

          <div v-if="ocrLoading" class="ocr-panel">
            <div class="ocr-progress-head">
              <span>{{ ocrStage }}</span>
              <span>{{ ocrProgress }}%</span>
            </div>
            <div class="ocr-progress-track">
              <div class="ocr-progress-fill" :style="{ width: `${Math.max(ocrProgress, 6)}%` }" />
            </div>
          </div>

          <div v-if="ocrDone" :class="['ocr-result', { 'ocr-result--review': ocrNeedReview }]">
            <div class="ocr-result-head">
              <span>识别结果</span>
              <span class="ocr-confidence">{{ ocrNeedReview ? '需人工核对' : '校验通过' }}</span>
            </div>
            <div class="ocr-result-grid">
              <div><span>性别</span><strong>{{ genderText || '—' }}</strong></div>
              <div><span>出生</span><strong>{{ birthdayText || '—' }}</strong></div>
              <div class="ocr-result-addr"><span>住址</span><strong>{{ ocrAddress || '—' }}</strong></div>
            </div>
            <p class="ocr-tip">{{ ocrTip }}</p>
          </div>

          <el-alert
            v-if="ocrDone && ocrNeedReview"
            title="识别置信度较低或校验未通过，请仔细核对并手动修正"
            type="warning"
            :closable="false"
            show-icon
            class="identity-alert"
          />

          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="识别后自动回填，也可手动填写" />
          </el-form-item>
          <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="form.idCard" placeholder="识别后自动回填，也可手动填写" maxlength="18" />
          </el-form-item>
        </div>

        <el-button class="auth-submit" type="primary" :loading="loading" :disabled="!registerEnabled" @click="handleSubmit">
          注册
        </el-button>
      </el-form>

      <div class="auth-tip">
        <span class="secure-dot" />
        <span>密码经 RSA 公钥加密传输 · 证件识别在浏览器本地离线完成</span>
      </div>
      <div class="auth-links">
        <router-link to="/login">已有账号？立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Register 注册页面
 * @desc 账号密码校验与 RSA 加密注册；上传身份证后由 @luciaocr/vue 浏览器本地离线识别回填姓名、身份证号、性别与出生日期，提交后进入实名审核；受注册与 OCR 开关控制
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 3.2.0
 */
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAppStore } from '@/store/app'
import { useUserStore } from '@/store/user'
import ImageUploadField from '@/components/ImageUploadField.vue'
import { birthdayFromIdCard, genderFromIdCard, isValidIdCard, recognizeIdCard } from '@/utils/idCardOcr'

const router = useRouter()
const route = useRoute()
const appStore = useAppStore()
const userStore = useUserStore()
const registerEnabled = computed(() => appStore.isFeatureOn('registerEnabled'))

const formRef = ref(null)
const loading = ref(false)
const ocrLoading = ref(false)
const ocrProgress = ref(0)
const ocrStage = ref('正在初始化本地识别引擎...')
const ocrDone = ref(false)
const ocrNeedReview = ref(false)
const ocrConfidence = ref(0)
const ocrAddress = ref('')
const ocrTip = ref('')
const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  frontImage: '',
  backImage: '',
  realName: '',
  idCard: ''
})

/** 密码强度等级：0 空、1 弱、2 中、3 强 */
const strengthLevel = computed(() => {
  const pwd = form.password
  if (!pwd) return 0
  let level = 1
  if (pwd.length >= 8) level += 1
  if (/[A-Za-z]/.test(pwd) && /\d/.test(pwd)) level += 1
  return level
})

const strengthText = computed(() => ['', '弱', '中', '强'][strengthLevel.value])
const normalizedIdCard = computed(() => form.idCard.trim().toUpperCase())
const genderText = computed(() => genderFromIdCard(normalizedIdCard.value))
const birthdayText = computed(() => birthdayFromIdCard(normalizedIdCard.value))

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]{3,32}$/, message: '用户名需为 3-32 位字母、数字或下划线', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  frontImage: [{ required: true, message: '请上传身份证正面照片', trigger: 'change' }],
  backImage: [{ required: true, message: '请上传身份证反面照片', trigger: 'change' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value && !isValidIdCard(value.trim().toUpperCase())) {
          callback(new Error('身份证号格式或校验位不正确'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

/** 把引擎加载阶段文案转成中文提示与进度 */
function handleOcrProgress(message) {
  const text = String(message || '')
  if (text.includes('OpenCV')) {
    ocrStage.value = '加载图像引擎...'
    ocrProgress.value = 25
  } else if (text.includes('PaddleOCR')) {
    ocrStage.value = '加载离线识别引擎...'
    ocrProgress.value = 50
  } else if (text.includes('dictionary')) {
    ocrStage.value = '加载中文字库...'
    ocrProgress.value = 70
  } else if (text.includes('detection')) {
    ocrStage.value = '加载文字检测模型...'
    ocrProgress.value = 85
  } else if (text.includes('recognition')) {
    ocrStage.value = '加载文字识别模型...'
    ocrProgress.value = 95
  }
}

/** 身份证正面上传成功后自动执行浏览器本地 OCR 并回填 */
function handleFrontUploaded(url) {
  form.frontImage = url
  if (!url) return
  if (!appStore.isFeatureOn('ocrEnabled')) {
    ocrTip.value = '自动识别已关闭，请手动填写身份信息'
    return
  }
  ocrLoading.value = true
  ocrProgress.value = 0
  ocrStage.value = '正在初始化本地识别引擎...'
  ocrDone.value = false
  recognizeIdCard(url, handleOcrProgress)
    .then((result) => {
      if (result.realName) form.realName = result.realName
      if (result.idCard) form.idCard = result.idCard
      ocrConfidence.value = result.confidence
      ocrNeedReview.value = result.needReview
      ocrAddress.value = result.address
      ocrTip.value = result.message
      ocrProgress.value = 100
      ocrDone.value = true
      if (result.needReview) {
        ElMessage.warning('识别结果请仔细核对，可手动修改')
      } else {
        ElMessage.success('身份信息识别完成，已自动回填')
      }
    })
    .catch(() => {
      ocrTip.value = '本地识别失败，请手动填写身份信息'
      ElMessage.warning('识别失败，请手动填写身份信息')
    })
    .finally(() => {
      ocrLoading.value = false
    })
}

/** 校验表单并提交注册，成功后跳转 redirect 或首页 */
function handleSubmit() {
  if (!registerEnabled.value) return
  formRef.value.validate((valid) => {
    if (!valid) return
    loading.value = true
    userStore.register({
      username: form.username.trim(),
      email: form.email.trim(),
      password: form.password,
      realName: form.realName.trim(),
      idCard: normalizedIdCard.value,
      frontImage: form.frontImage,
      backImage: form.backImage,
      confidence: ocrConfidence.value
    })
      .then((ok) => {
        if (ok) {
          router.push(route.query.redirect || '/')
        }
      })
      .finally(() => {
        loading.value = false
      })
  })
}
</script>

<style lang="scss" scoped>
.auth-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  overflow: hidden;
  background: var(--blog-bg);
}

.auth-aurora {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  pointer-events: none;
}

.auth-aurora-one {
  width: 420px;
  height: 420px;
  top: -120px;
  left: -100px;
  background: var(--blog-aurora-1);
}

.auth-aurora-two {
  width: 380px;
  height: 380px;
  bottom: -120px;
  right: -80px;
  background: var(--blog-aurora-3);
}

.auth-card {
  position: relative;
  width: 100%;
  max-width: 620px;
  padding: 40px 36px;
  border-radius: var(--blog-radius-lg);
  background: var(--blog-surface);
  border: 1px solid var(--blog-border);
  box-shadow: var(--blog-shadow-lg);
}

.auth-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 28px;
}

.brand-mark {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #fff;
  background: var(--blog-gradient);
}

.brand-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--blog-text);
}

.auth-title {
  margin: 0 0 6px;
  font-size: 26px;
  font-weight: 700;
  color: var(--blog-text);
}

.auth-subtitle {
  margin: 0 0 28px;
  font-size: 14px;
  color: var(--blog-text-secondary);
}

.auth-alert {
  margin: -12px 0 20px;
}

.strength-bar {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: -10px 0 18px;
}

.strength-segment {
  flex: 1;
  height: 4px;
  border-radius: 2px;
  background: var(--blog-border);

  &.active {
    background: var(--blog-gradient);
  }
}

.strength-text {
  width: 24px;
  font-size: 12px;
  color: var(--blog-text-muted);
  text-align: right;
}

.identity-section {
  margin: 24px 0 8px;
  padding: 20px;
  border-radius: var(--blog-radius-md);
  border: 1px solid var(--blog-border);
  background: var(--blog-surface-2);
}

.identity-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.identity-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--blog-text);
}

.identity-badge {
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 11px;
  color: var(--blog-text-secondary);
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-surface);

  &.identity-badge--done {
    color: var(--blog-accent);
    border-color: var(--blog-accent);
    background: var(--blog-primary-soft);
  }
}

.identity-desc {
  margin: 8px 0 16px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--blog-text-muted);
}

.idcard-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.ocr-panel {
  padding: 12px 14px;
  margin-bottom: 14px;
  border-radius: 12px;
  border: 1px solid var(--blog-border-strong);
  background: var(--blog-surface);
}

.ocr-progress-head {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--blog-text-secondary);
  margin-bottom: 8px;
}

.ocr-progress-track {
  height: 5px;
  border-radius: 3px;
  overflow: hidden;
  background: var(--blog-border);
}

.ocr-progress-fill {
  height: 100%;
  border-radius: 3px;
  background: var(--blog-gradient);
  transition: width 0.25s var(--blog-ease);
}

.ocr-result {
  padding: 14px 16px;
  margin-bottom: 14px;
  border-radius: 12px;
  border: 1px solid var(--blog-accent);
  background: var(--blog-primary-soft);

  &.ocr-result--review {
    border-color: var(--blog-warning, #e6a23c);
  }
}

.ocr-result-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13px;
  font-weight: 700;
  color: var(--blog-text);
  margin-bottom: 10px;
}

.ocr-confidence {
  font-size: 11px;
  font-weight: 600;
  color: var(--blog-accent);
}

.ocr-result-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px 16px;
  font-size: 12px;

  div {
    display: flex;
    gap: 8px;
  }

  span {
    color: var(--blog-text-muted);
    flex-shrink: 0;
  }

  strong {
    color: var(--blog-text);
    font-weight: 600;
  }
}

.ocr-result-addr {
  grid-column: 1 / -1;
}

.ocr-tip {
  margin: 10px 0 0;
  font-size: 11px;
  color: var(--blog-text-muted);
}

.identity-alert {
  margin-bottom: 14px;
}

.auth-submit {
  width: 100%;
  margin-top: 8px;
}

.auth-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-top: 18px;
  font-size: 12px;
  color: var(--blog-text-muted);
}

.secure-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--blog-accent);
}

.auth-links {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--blog-border);
  font-size: 13px;

  a {
    color: var(--blog-primary);
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>

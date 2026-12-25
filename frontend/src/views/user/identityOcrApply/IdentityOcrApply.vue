<template>
  <div class="feature-page">
    <h1 class="page-title">身份证 OCR 提交</h1>
    <p class="page-desc">上传身份证正反面照片并执行识别，识别结果回填后由用户确认再提交审核。</p>
    <div class="glass-card form-box">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="身份证正面" prop="frontImage">
          <ImageUploadField v-model="form.frontImage" label="身份证正面" shape="idcard" />
        </el-form-item>
        <el-form-item label="身份证反面" prop="backImage">
          <ImageUploadField v-model="form.backImage" label="身份证反面" shape="idcard" />
        </el-form-item>
        <el-form-item>
          <el-button :loading="ocrLoading" @click="handleOcr">执行 OCR 识别</el-button>
        </el-form-item>
        <el-alert v-if="lowConfidence" title="识别置信度较低，请仔细核对识别结果" type="warning" :closable="false" show-icon class="mb" />
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="识别后回填或手动填写" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="识别后回填或手动填写" />
        </el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确认并提交审核</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file IdentityOcrApply 身份证 OCR 提交表单
 * @desc 执行 OCR 识别回填字段，用户确认后提交实名审核
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { recognizeOcr, submitIdentity } from '@/api/accountApi'
import ImageUploadField from '@/components/ImageUploadField.vue'

const router = useRouter()
const formRef = ref(null)
const ocrLoading = ref(false)
const submitting = ref(false)
const confidence = ref(100)
const form = reactive({ frontImage: '', backImage: '', realName: '', idCard: '' })
const rules = {
  frontImage: [{ required: true, message: '请上传身份证正面照片', trigger: 'change' }],
  backImage: [{ required: true, message: '请上传身份证反面照片', trigger: 'change' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }]
}

/** 置信度低于阈值时提示人工核对 */
const lowConfidence = computed(() => confidence.value < 90)

/** 调用 OCR 并回填结果 */
function handleOcr() {
  if (!form.frontImage || !form.backImage) {
    ElMessage.warning('请先上传身份证正反面照片')
    return
  }
  ocrLoading.value = true
  recognizeOcr({ frontImage: form.frontImage, backImage: form.backImage, realName: form.realName, idCard: form.idCard })
    .then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '识别失败')
        return
      }
      form.realName = res.data?.realName || ''
      form.idCard = res.data?.idCard || ''
      confidence.value = res.data?.confidence ?? 100
      ElMessage.success('识别完成，请核对回填信息')
    }).catch(() => {
      ElMessage.error('识别失败')
    }).finally(() => {
      ocrLoading.value = false
    })
}

/** 提交实名审核 */
function handleSubmit() {
  formRef.value.validate((valid) => {
    if (!valid) return
    submitting.value = true
    submitIdentity({ ...form, confidence: confidence.value }).then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '提交失败')
        return
      }
      ElMessage.success('实名认证已提交，等待审核')
      router.push('/user/identity')
    }).catch(() => {
      ElMessage.error('提交失败')
    }).finally(() => {
      submitting.value = false
    })
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 680px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.form-box { padding: 24px; }
.mb { margin-bottom: 16px; }
</style>
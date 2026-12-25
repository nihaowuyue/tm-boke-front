<template>
  <div class="app-container" v-loading="loading">
    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>博客站点配置（site_config）</span>
          <div>
            <el-button icon="Refresh" @click="loadConfigs">重新加载</el-button>
            <el-button type="primary" icon="Check" @click="handleSave" v-hasPermi="['blog:config:edit']">保存全部配置</el-button>
          </div>
        </div>
      </template>
      <el-alert
        title="这里修改的是博客站点自身配置（博客表 site_config），与若依自带的“参数设置（sys_config）”互不相关。保存后门户页面即时读取最新值。"
        type="info"
        :closable="false"
        class="tip-alert"
      />

      <el-form label-width="180px" class="config-form">
        <el-divider content-position="left">基础信息</el-divider>
        <el-form-item v-for="item in baseFields" :key="item.key" :label="item.label">
          <div class="field-row">
            <el-input v-model="formMap[item.key]" :placeholder="item.placeholder" class="field-input" />
            <el-upload
              v-if="item.key === 'logo'"
              :show-file-list="false"
              accept="image/jpeg,image/png,image/gif,image/webp"
              :http-request="handleUploadLogo"
            >
              <el-button icon="Picture" v-hasPermi="['blog:upload:image']">上传 Logo</el-button>
            </el-upload>
          </div>
          <div v-if="item.hint" class="field-hint">{{ item.hint }}</div>
        </el-form-item>

        <el-divider content-position="left">功能开关（true 开启 / false 关闭）</el-divider>
        <el-form-item label="开启评论功能">
          <el-switch v-model="formMap.commentEnabled" active-value="true" inactive-value="false" />
        </el-form-item>
        <el-form-item label="开放用户注册">
          <el-input v-model="formMap.registerEnabled" class="field-input" placeholder="true 或 false" />
        </el-form-item>
        <el-form-item label="开启 RSS 订阅">
          <el-input v-model="formMap.rss" class="field-input" placeholder="true 或 false" />
        </el-form-item>
        <el-form-item label="维护模式">
          <el-input v-model="formMap.maintenance" class="field-input" placeholder="true 或 false" />
        </el-form-item>

        <el-divider content-position="left">SMTP 邮件推送配置</el-divider>
        <el-form-item label="SMTP 服务器">
          <el-input v-model="formMap.smtpHost" class="field-input" placeholder="如 smtp.qq.com" />
        </el-form-item>
        <el-form-item label="SMTP 端口">
          <el-input v-model="formMap.smtpPort" class="field-input" placeholder="如 465 或 587" />
        </el-form-item>
        <el-form-item label="SMTP 发件账号">
          <el-input v-model="formMap.smtpUsername" class="field-input" placeholder="邮箱地址" />
        </el-form-item>
        <el-form-item label="SMTP 授权码">
          <el-input v-model="formMap.smtpPassword" type="password" show-password class="field-input" placeholder="邮箱 SMTP 授权码" />
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>其他扩展参数（含过载保护 overload_*）</span>
          <span class="field-hint">overload_* 参数在门户后端有内存缓存，修改后需重启门户后端生效</span>
        </div>
      </template>
      <el-table :data="extraRows" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column label="配置键" prop="key" min-width="240" align="center">
          <template #default="scope">
            <span class="key-text">{{ scope.row.key }}</span>
          </template>
        </el-table-column>
        <el-table-column label="配置值" min-width="380" align="center">
          <template #default="scope">
            <el-input v-model="formMap[scope.row.key]" />
          </template>
        </el-table-column>
        <el-table-column label="说明" min-width="220" align="center">
          <template #default="scope">{{ knownHints[scope.row.key] || '自定义扩展配置' }}</template>
        </el-table-column>
      </el-table>

      <div class="add-key-row">
        <el-input v-model="newKey" class="key-input" placeholder="新增配置键名，如 custom_key" />
        <el-input v-model="newValue" class="value-input" placeholder="配置值" />
        <el-button icon="Plus" @click="handleAddKey">添加配置项</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup name="BlogConfig">
/**
 * @file 博客站点设置页面
 * @desc 读写门户 blog 库的 site_config 表：站点基础信息、功能开关、SMTP 邮件与扩展参数
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import { getSiteConfigs, saveSiteConfigs } from '@/api/blog/system'
import { uploadBlogImage, validateBlogImage } from '@/api/blog/article'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const formMap = reactive({})
const newKey = ref('')
const newValue = ref('')

const baseFields = [
  { key: 'name', label: '站点名称', placeholder: '个人博客名称' },
  { key: 'logo', label: '站点 Logo', placeholder: 'Logo 图片地址', hint: '建议使用本站上传的 /api/web/uploads/ 地址或完整 URL' },
  { key: 'description', label: '站点描述', placeholder: '网站简介（SEO description）' },
  { key: 'keywords', label: 'SEO 关键词', placeholder: '英文逗号分隔' },
  { key: 'icp', label: 'ICP 备案号', placeholder: '如：京ICP备XXXXXXXX号' },
  { key: 'privacy', label: '隐私政策说明', placeholder: '隐私政策文本内容' },
  { key: 'sensitive_replacement', label: '敏感词替换符', placeholder: '默认 ***' }
]

const knownHints = {
  overload_enabled: '过载保护开关（1 开启 / 0 关闭）',
  overload_threshold: '统计窗口内允许的最大请求数',
  overload_window_ms: '过载统计窗口时长（毫秒）',
  overload_cooldown_ms: '触发过载后的冷却时长（毫秒）',
  smtp_from: '邮件发件人显示地址'
}

const extraRows = computed(() => {
  const knownKeys = new Set(baseFields.map((item) => item.key).concat(['commentEnabled', 'registerEnabled', 'rss', 'maintenance', 'smtpHost', 'smtpPort', 'smtpUsername', 'smtpPassword']))
  return Object.keys(formMap)
    .filter((key) => !knownKeys.has(key))
    .sort()
    .map((key) => ({ key }))
})

/** 从后端加载 site_config 全部键值 */
function loadConfigs() {
  loading.value = true
  getSiteConfigs().then((res) => {
    Object.keys(formMap).forEach((key) => delete formMap[key])
    const data = res.data || {}
    Object.assign(formMap, data)
    if (formMap.commentEnabled === undefined || formMap.commentEnabled === '') {
      formMap.commentEnabled = 'true'
    }
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/**
 * 上传站点 Logo 图片并回填地址
 * @param {object} options el-upload 参数
 * @returns {void}
 */
function handleUploadLogo(options) {
  const errorMsg = validateBlogImage(options.file)
  if (errorMsg) {
    proxy.$modal.msgError(errorMsg)
    return
  }
  uploadBlogImage(options.file).then((res) => {
    formMap.logo = res.data?.url || ''
    proxy.$modal.msgSuccess('Logo 上传成功，点击右上角保存生效')
  }).catch(() => {})
}

/** 添加新的自定义配置键值对 */
function handleAddKey() {
  const key = newKey.value.trim()
  if (!key) {
    proxy.$modal.msgWarning('请输入配置键名')
    return
  }
  formMap[key] = newValue.value
  newKey.value = ''
  newValue.value = ''
}

/** 批量保存配置并提示过载参数缓存注意事项 */
function handleSave() {
  saveSiteConfigs({ ...formMap }).then((res) => {
    proxy.$modal.msgSuccess(res.msg || '保存成功')
  }).catch(() => {})
}

onMounted(loadConfigs)
</script>

<style lang="scss" scoped>
.section-card {
  margin-bottom: 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}
.tip-alert {
  margin-bottom: 16px;
}
.field-row {
  display: flex;
  gap: 8px;
  align-items: center;
  width: 100%;
}
.field-input {
  max-width: 560px;
}
.field-hint {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  line-height: 1.5;
}
.key-text {
  font-family: Consolas, Monaco, monospace;
  font-size: 13px;
}
.add-key-row {
  margin-top: 14px;
  display: flex;
  gap: 10px;
}
.key-input {
  width: 260px;
}
.value-input {
  width: 320px;
}
</style>

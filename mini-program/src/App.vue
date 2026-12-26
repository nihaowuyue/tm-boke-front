<script setup>
/**
 * @file 应用根组件
 * @desc 初始化站点配置与登录态核实
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onLaunch, onShow } from '@dcloudio/uni-app'
import { getSiteConfigs } from '@/api'
import { appStore } from '@/store/app'
import { userStore } from '@/store/user'

onLaunch(() => {
  getSiteConfigs().then((res) => {
    if (res?.code == 1) appStore.setSiteConfig(res.data || {})
  }).catch(() => {})
  if (userStore.isLogin) {
    userStore.verifyProfile()
  }
})

onShow(() => {})
</script>

<style lang="scss">
@import 'uview-plus/index.scss';
@import './styles/global.scss';
</style>

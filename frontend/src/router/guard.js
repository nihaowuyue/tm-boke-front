/**
 * @file 路由守卫
 * @desc meta.public 页面免登录公开访问；其余页面需登录；后台页面向后端核实 ADMIN 角色；切换页面自动上报访问
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 3.0.0
 */
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { reportVisit } from '@/api/visitApi'

/** 站点名称，用于拼接浏览器标题 */
const SITE_NAME = '个人博客'
/** 登录页路径 */
const LOGIN_PATH = '/login'
/** 首页路径 */
const HOME_PATH = '/'
/** 登录用户也可直接访问的认证入口 */
const PUBLIC_PATHS = ['/login', '/register', '/forgot-password']

/**
 * 注册全局路由守卫
 * @param {Object} router Vue Router 实例
 * @returns {void}
 * @example setupRouterGuard(router)
 */
export function setupRouterGuard(router) {
  router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    document.title = to.meta.title ? `${to.meta.title} - ${SITE_NAME}` : SITE_NAME

    if (to.meta.public || PUBLIC_PATHS.includes(to.path)) {
      next()
      return
    }
    if (!userStore.isLogin) {
      next({ path: LOGIN_PATH, query: { redirect: to.fullPath } })
      return
    }
    if (to.meta.requiresAdmin || to.path.startsWith('/admin')) {
      // 后台角色必须向后端核实一次，不信任 localStorage 里可被篡改的 role 字段
      if (userStore.verifiedAdmin) {
        next()
        return
      }
      userStore.verifyProfile().then((loaded) => {
        if (loaded && useUserStore().verifiedAdmin) {
          next()
          return
        }
        ElMessage.error('无后台访问权限')
        next(HOME_PATH)
      })
      return
    }
    next()
  })

  // 路由切换完成后上报页面访问，用于后台流量监控，失败不影响导航
  router.afterEach((to) => {
    reportVisit(to.path).catch(() => {})
  })
}

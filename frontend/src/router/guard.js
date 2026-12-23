/**
 * @file 路由守卫
 * @desc 仅认证入口公开，其余页面未登录一律跳转登录页；后台页额外校验 ADMIN 角色
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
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
/** 免登录可访问的认证入口 */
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

    if (PUBLIC_PATHS.includes(to.path)) {
      next()
      return
    }
    if (!userStore.isLogin) {
      next({ path: LOGIN_PATH, query: { redirect: to.fullPath } })
      return
    }
    if (to.meta.requiresAdmin && !userStore.isAdmin) {
      ElMessage.error('无后台访问权限')
      next(HOME_PATH)
      return
    }
    next()
  })

  // 路由切换完成后上报页面访问，用于后台流量监控，失败不影响导航
  router.afterEach((to) => {
    reportVisit(to.path).catch(() => {})
  })
}

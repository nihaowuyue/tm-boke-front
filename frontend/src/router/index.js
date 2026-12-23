/**
 * @file 路由入口
 * @desc 汇总前台、用户中心、后台路由与异常页路由
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { createRouter, createWebHashHistory } from 'vue-router'
import { webRoutes, userRoutes, adminRoutes } from './routes'
import { setupRouterGuard } from './guard'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    ...webRoutes,
    ...userRoutes,
    ...adminRoutes,
    {
      path: '/404',
      name: 'NotFound',
      component: () => import('@/views/error/NotFound.vue'),
      meta: { title: '页面不存在', public: true }
    },
    {
      path: '/500',
      name: 'ServerError',
      component: () => import('@/views/error/ServerError.vue'),
      meta: { title: '服务异常', public: true }
    },
    { path: '/:pathMatch(.*)*', redirect: '/404' }
  ],
  scrollBehavior: () => ({ top: 0 })
})

setupRouterGuard(router)

export default router

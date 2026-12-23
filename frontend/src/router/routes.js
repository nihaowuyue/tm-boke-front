/**
 * @file 路由表
 * @desc 前台、用户中心、后台页面路由，按功能点编号与文档一一对应
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */

/** 前台公开路由 */
export const webRoutes = [
  { path: "/", name: "F01", component: () => import('@/views/web/f-01.vue'), meta: { title: "首页聚合", public: true } },
  { path: "/feature/f-02", name: "F02", component: () => import('@/views/web/f-02.vue'), meta: { title: "全局导航", public: true } },
  { path: "/feature/f-03", name: "F03", component: () => import('@/views/web/f-03.vue'), meta: { title: "页脚", public: true } },
  { path: "/feature/f-04", name: "F04", component: () => import('@/views/web/f-04.vue'), meta: { title: "回到顶部 + 阅读进度", public: true } },
  { path: "/feature/f-05", name: "F05", component: () => import('@/views/web/f-05.vue'), meta: { title: "全局搜索入口", public: true } },
  { path: "/articles", name: "F06", component: () => import('@/views/web/f-06.vue'), meta: { title: "文章列表", public: true } },
  { path: "/feature/f-07", name: "F07", component: () => import('@/views/web/f-07.vue'), meta: { title: "筛选排序", public: true } },
  { path: "/article/:id", name: "F08", component: () => import('@/views/web/f-08.vue'), meta: { title: "文章详情", public: true } },
  { path: "/feature/f-09", name: "F09", component: () => import('@/views/web/f-09.vue'), meta: { title: "文章目录 TOC", public: true } },
  { path: "/feature/f-10", name: "F10", component: () => import('@/views/web/f-10.vue'), meta: { title: "相关推荐", public: true } },
  { path: "/archive", name: "F11", component: () => import('@/views/web/f-11.vue'), meta: { title: "文章归档", public: true } },
  { path: "/categories", name: "F12", component: () => import('@/views/web/f-12.vue'), meta: { title: "分类、标签页", public: true } },
  { path: "/search", name: "F13", component: () => import('@/views/web/f-13.vue'), meta: { title: "搜索页", public: true } },
  { path: "/feature/f-14", name: "F14", component: () => import('@/views/web/f-14.vue'), meta: { title: "阅读统计上报", public: true } },
  { path: "/feature/f-15", name: "F15", component: () => import('@/views/web/f-15.vue'), meta: { title: "评论提交", requiresAuth: true } },
  { path: "/feature/f-16", name: "F16", component: () => import('@/views/web/f-16.vue'), meta: { title: "评论状态展示", public: true } },
  { path: "/feature/f-17", name: "F17", component: () => import('@/views/web/f-17.vue'), meta: { title: "评论防刷交互", public: true } },
  { path: "/feature/f-18", name: "F18", component: () => import('@/views/web/f-18.vue'), meta: { title: "文章点赞", requiresAuth: true } },
  { path: "/feature/f-19", name: "F19", component: () => import('@/views/web/f-19.vue'), meta: { title: "文章收藏", requiresAuth: true } },
  { path: "/feature/f-20", name: "F20", component: () => import('@/views/web/f-20.vue'), meta: { title: "分享", public: true } },
  { path: "/about", name: "F21", component: () => import('@/views/web/f-21.vue'), meta: { title: "关于页", public: true } },
  { path: "/guestbook", name: "F22", component: () => import('@/views/web/f-22.vue'), meta: { title: "留言板", public: true } },
  { path: "/links", name: "F23", component: () => import('@/views/web/f-23.vue'), meta: { title: "友链页", public: true } },
  { path: "/moments", name: "F24", component: () => import('@/views/web/f-24.vue'), meta: { title: "说说动态", public: true } },
  { path: "/gallery", name: "F25", component: () => import('@/views/web/f-25.vue'), meta: { title: "相册", public: true } },
  { path: "/collections", name: "F26", component: () => import('@/views/web/f-26.vue'), meta: { title: "专栏合集", public: true } },
  { path: "/projects", name: "F27", component: () => import('@/views/web/f-27.vue'), meta: { title: "项目展示", public: true } },
  { path: "/feature/f-28", name: "F28", component: () => import('@/views/web/f-28.vue'), meta: { title: "图片懒加载", public: true } },
  { path: "/feature/f-29", name: "F29", component: () => import('@/views/web/f-29.vue'), meta: { title: "骨架屏", public: true } },
  { path: "/feature/f-30", name: "F30", component: () => import('@/views/web/f-30.vue'), meta: { title: "维护模式", public: true } },
  { path: "/feature/f-31", name: "F31", component: () => import('@/views/web/f-31.vue'), meta: { title: "私密文章适配", public: true } },
]

/** 用户中心路由，除登录注册找回密码外均需登录 */
export const userRoutes = [
  { path: "/register", name: "U01", component: () => import('@/views/user/u-01.vue'), meta: { title: "注册页面", public: true } },
  { path: "/login", name: "U02", component: () => import('@/views/user/u-02.vue'), meta: { title: "登录页面", public: true } },
  { path: "/forgot-password", name: "U03", component: () => import('@/views/user/u-03.vue'), meta: { title: "找回密码", public: true } },
  { path: "/user/password", name: "U04", component: () => import('@/views/user/u-04.vue'), meta: { title: "修改密码", requiresAuth: true } },
  { path: "/user/profile", name: "U05", component: () => import('@/views/user/u-05.vue'), meta: { title: "个人资料", requiresAuth: true } },
  { path: "/user/comments", name: "U06", component: () => import('@/views/user/u-06.vue'), meta: { title: "我的评论", requiresAuth: true } },
  { path: "/user/favorites", name: "U07", component: () => import('@/views/user/u-07.vue'), meta: { title: "我的收藏", requiresAuth: true } },
  { path: "/user/identity", name: "U08", component: () => import('@/views/user/u-08.vue'), meta: { title: "实名认证入口", requiresAuth: true } },
  { path: "/user/identity/apply", name: "U09", component: () => import('@/views/user/u-09.vue'), meta: { title: "身份证 OCR 提交表单", requiresAuth: true } },
  { path: "/user/delete", name: "U10", component: () => import('@/views/user/u-10.vue'), meta: { title: "账号注销", requiresAuth: true } },
  { path: "/user/sessions", name: "U11", component: () => import('@/views/user/u-11.vue'), meta: { title: "会话管理", requiresAuth: true } },
]

/** 后台管理路由，强制 ADMIN 角色 */
export const adminRoutes = [
  { path: "/admin/articles", name: "B01", component: () => import('@/views/admin/b-01.vue'), meta: { title: "文章列表", requiresAdmin: true } },
  { path: "/admin/articles/edit", name: "B02", component: () => import('@/views/admin/b-02.vue'), meta: { title: "新建/编辑文章", requiresAdmin: true } },
  { path: "/admin/b-03", name: "B03", component: () => import('@/views/admin/b-03.vue'), meta: { title: "草稿自动保存", requiresAdmin: true } },
  { path: "/admin/b-04", name: "B04", component: () => import('@/views/admin/b-04.vue'), meta: { title: "版本历史", requiresAdmin: true } },
  { path: "/admin/b-05", name: "B05", component: () => import('@/views/admin/b-05.vue'), meta: { title: "发布控制", requiresAdmin: true } },
  { path: "/admin/articles/trash", name: "B06", component: () => import('@/views/admin/b-06.vue'), meta: { title: "回收站", requiresAdmin: true } },
  { path: "/admin/b-07", name: "B07", component: () => import('@/views/admin/b-07.vue'), meta: { title: "置顶、推荐开关、单篇评论开关", requiresAdmin: true } },
  { path: "/admin/b-08", name: "B08", component: () => import('@/views/admin/b-08.vue'), meta: { title: "文章导入导出", requiresAdmin: true } },
  { path: "/admin/categories", name: "B09", component: () => import('@/views/admin/b-09.vue'), meta: { title: "分类管理", requiresAdmin: true } },
  { path: "/admin/tags", name: "B10", component: () => import('@/views/admin/b-10.vue'), meta: { title: "标签管理", requiresAdmin: true } },
  { path: "/admin/pages", name: "B11", component: () => import('@/views/admin/b-11.vue'), meta: { title: "独立页面管理", requiresAdmin: true } },
  { path: "/admin/b-12", name: "B12", component: () => import('@/views/admin/b-12.vue'), meta: { title: "导航菜单配置", requiresAdmin: true } },
  { path: "/admin/comments", name: "B13", component: () => import('@/views/admin/b-13.vue'), meta: { title: "评论后台列表", requiresAdmin: true } },
  { path: "/admin/b-14", name: "B14", component: () => import('@/views/admin/b-14.vue'), meta: { title: "评论审核", requiresAdmin: true } },
  { path: "/admin/b-15", name: "B15", component: () => import('@/views/admin/b-15.vue'), meta: { title: "后台回复评论", requiresAdmin: true } },
  { path: "/admin/sensitive-words", name: "B16", component: () => import('@/views/admin/b-16.vue'), meta: { title: "敏感词管理", requiresAdmin: true } },
  { path: "/admin/users", name: "B17", component: () => import('@/views/admin/b-17.vue'), meta: { title: "用户列表", requiresAdmin: true } },
  { path: "/admin/b-18", name: "B18", component: () => import('@/views/admin/b-18.vue'), meta: { title: "用户启用/禁用、重置密码", requiresAdmin: true } },
  { path: "/admin/identity-audits", name: "B19", component: () => import('@/views/admin/b-19.vue'), meta: { title: "实名认证审核列表", requiresAdmin: true } },
  { path: "/admin/b-20", name: "B20", component: () => import('@/views/admin/b-20.vue'), meta: { title: "实名图片查看", requiresAdmin: true } },
  { path: "/admin/b-21", name: "B21", component: () => import('@/views/admin/b-21.vue'), meta: { title: "审核记录查看", requiresAdmin: true } },
  { path: "/admin/dashboard", name: "B22", component: () => import('@/views/admin/b-22.vue'), meta: { title: "数据看板", requiresAdmin: true } },
  { path: "/admin/site-config", name: "B23", component: () => import('@/views/admin/b-23.vue'), meta: { title: "站点基础配置", requiresAdmin: true } },
  { path: "/admin/b-24", name: "B24", component: () => import('@/views/admin/b-24.vue'), meta: { title: "功能开关配置", requiresAdmin: true } },
  { path: "/admin/b-25", name: "B25", component: () => import('@/views/admin/b-25.vue'), meta: { title: "邮件配置", requiresAdmin: true } },
  { path: "/admin/b-26", name: "B26", component: () => import('@/views/admin/b-26.vue'), meta: { title: "存储配置", requiresAdmin: true } },
  { path: "/admin/announcements", name: "B27", component: () => import('@/views/admin/b-27.vue'), meta: { title: "公告管理", requiresAdmin: true } },
  { path: "/admin/links", name: "B28", component: () => import('@/views/admin/b-28.vue'), meta: { title: "友链管理", requiresAdmin: true } },
  { path: "/admin/logs", name: "B29", component: () => import('@/views/admin/b-29.vue'), meta: { title: "日志查看面板", requiresAdmin: true } },
  { path: "/admin/b-30", name: "B30", component: () => import('@/views/admin/b-30.vue'), meta: { title: "备份、健康检查、限流配置（扩展 P2）", requiresAdmin: true } },
  { path: "/admin/monitor", name: "B31", component: () => import('@/views/admin/b-31.vue'), meta: { title: "服务器监控", requiresAdmin: true } },
]

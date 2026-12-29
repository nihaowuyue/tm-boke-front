/**
 * @file 路由表
 * @desc 前台公开主流程、用户中心、后台核心模块路由；历史功能点独立路由统一重定向到主流程
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */

/** 前台门户公开页面，meta.public = true 免登录可访问 */
export const webRoutes = [
  { path: "/", name: "Home", component: () => import('@/views/web/home/Home.vue'), meta: { title: "首页", public: true } },
  { path: "/articles", name: "ArticleList", component: () => import('@/views/web/articleList/ArticleList.vue'), meta: { title: "文章列表", public: true } },
  { path: "/article/:id", name: "ArticleDetail", component: () => import('@/views/web/articleDetail/ArticleDetail.vue'), meta: { title: "文章详情", public: true } },
  { path: "/archive", name: "ArticleArchive", component: () => import('@/views/web/articleArchive/ArticleArchive.vue'), meta: { title: "文章归档", public: true } },
  { path: "/categories", name: "CategoryTags", component: () => import('@/views/web/categoryTags/CategoryTags.vue'), meta: { title: "分类与标签", public: true } },
  { path: "/search", name: "SearchPage", component: () => import('@/views/web/searchPage/SearchPage.vue'), meta: { title: "搜索", public: true } },
  { path: "/about", name: "About", component: () => import('@/views/web/about/About.vue'), meta: { title: "关于", public: true } },
  { path: "/page/:slug", name: "PageDetail", component: () => import('@/views/web/pageDetail/PageDetail.vue'), meta: { title: "独立页面", public: true } },
  { path: "/calendar", name: "Calendar", component: () => import('@/views/web/calendar/index.vue'), meta: { title: "天机历", public: true } },
  { path: "/games", name: "Games", component: () => import('@/views/web/games/index.vue'), meta: { title: "轻趣游戏厅", public: true } },
  { path: "/galaxy", name: "Galaxy", component: () => import('@/views/web/galaxy/Galaxy.vue'), meta: { title: "文章星系", public: true } },
  { path: "/reading-report", name: "ReadingReport", component: () => import('@/views/web/readingReport/ReadingReport.vue'), meta: { title: "阅读报告", public: true } },
  { path: "/guestbook", name: "Guestbook", component: () => import('@/views/web/guestbook/Guestbook.vue'), meta: { title: "留言板", public: true } },
  { path: "/links", name: "LinksPage", component: () => import('@/views/web/linksPage/LinksPage.vue'), meta: { title: "友链", public: true } },
  { path: "/moments", name: "Moments", component: () => import('@/views/web/moments/Moments.vue'), meta: { title: "说说", public: true } },
  { path: "/gallery", name: "Gallery", component: () => import('@/views/web/gallery/Gallery.vue'), meta: { title: "相册", public: true } },
  { path: "/collections", name: "Collections", component: () => import('@/views/web/collections/Collections.vue'), meta: { title: "专栏合集", public: true } },
  { path: "/projects", name: "Projects", component: () => import('@/views/web/projects/Projects.vue'), meta: { title: "项目展示", public: true } },
  // 原 /feature/* 演示页已并入全局布局、列表或详情页，保留旧链接重定向兼容收藏夹与外链
  { path: "/feature/global-nav", redirect: "/" },
  { path: "/feature/footer", redirect: "/" },
  { path: "/feature/back-to-top", redirect: "/" },
  { path: "/feature/global-search-entry", redirect: "/search" },
  { path: "/feature/filter-sort", redirect: (to) => ({ path: '/articles', query: to.query }) },
  { path: "/feature/article-toc", redirect: "/articles" },
  { path: "/feature/related-articles", redirect: "/articles" },
  { path: "/feature/reading-report", redirect: "/reading-report" },
  { path: "/feature/comment-submit", redirect: "/articles" },
  { path: "/feature/comment-status", redirect: "/user/comments" },
  { path: "/feature/comment-anti-spam", redirect: "/articles" },
  { path: "/feature/article-like", redirect: "/articles" },
  { path: "/feature/article-favorite", redirect: "/user/favorites" },
  { path: "/feature/share", redirect: "/articles" },
  { path: "/feature/image-lazy-load", redirect: "/articles" },
  { path: "/feature/skeleton-demo", redirect: "/articles" },
  { path: "/feature/maintenance-mode", redirect: "/" },
  { path: "/feature/private-article-demo", redirect: "/articles" }
]

/** 用户中心路由，除登录注册找回密码外均需登录 */
export const userRoutes = [
  { path: "/register", name: "Register", component: () => import('@/views/user/register/Register.vue'), meta: { title: "注册页面", public: true } },
  { path: "/login", name: "Login", component: () => import('@/views/user/login/Login.vue'), meta: { title: "登录页面", public: true } },
  { path: "/forgot-password", name: "ForgotPassword", component: () => import('@/views/user/forgotPassword/ForgotPassword.vue'), meta: { title: "找回密码", public: true } },
  { path: "/user/password", name: "ChangePassword", component: () => import('@/views/user/changePassword/ChangePassword.vue'), meta: { title: "修改密码", requiresAuth: true } },
  { path: "/user/profile", name: "Profile", component: () => import('@/views/user/profile/Profile.vue'), meta: { title: "个人资料", requiresAuth: true } },
  { path: "/user/comments", name: "MyComments", component: () => import('@/views/user/myComments/MyComments.vue'), meta: { title: "我的评论", requiresAuth: true } },
  { path: "/user/favorites", name: "MyFavorites", component: () => import('@/views/user/myFavorites/MyFavorites.vue'), meta: { title: "我的收藏", requiresAuth: true } },
  { path: "/user/identity", name: "IdentityVerify", component: () => import('@/views/user/identityVerify/IdentityVerify.vue'), meta: { title: "实名认证入口", requiresAuth: true } },
  { path: "/user/identity/apply", name: "IdentityOcrApply", component: () => import('@/views/user/identityOcrApply/IdentityOcrApply.vue'), meta: { title: "身份证 OCR 提交表单", requiresAuth: true } },
  { path: "/user/delete", name: "AccountDelete", component: () => import('@/views/user/accountDelete/AccountDelete.vue'), meta: { title: "账号注销", requiresAuth: true } },
  { path: "/user/sessions", name: "SessionManage", component: () => import('@/views/user/sessionManage/SessionManage.vue'), meta: { title: "会话管理", requiresAuth: true } }
]

/** 后台管理路由，强制 ADMIN 角色；拆散子功能已并入对应主页面并保留重定向 */
export const adminRoutes = [
  { path: "/admin/articles", name: "ArticleManage", component: () => import('@/views/admin/articleManage/ArticleManage.vue'), meta: { title: "文章管理", requiresAdmin: true } },
  { path: "/admin/articles/edit", name: "ArticleEdit", component: () => import('@/views/admin/articleEdit/ArticleEdit.vue'), meta: { title: "新建/编辑文章", requiresAdmin: true } },
  { path: "/admin/categories", name: "CategoryManage", component: () => import('@/views/admin/categoryManage/CategoryManage.vue'), meta: { title: "分类管理", requiresAdmin: true } },
  { path: "/admin/tags", name: "TagManage", component: () => import('@/views/admin/tagManage/TagManage.vue'), meta: { title: "标签管理", requiresAdmin: true } },
  { path: "/admin/pages", name: "PageManage", component: () => import('@/views/admin/pageManage/PageManage.vue'), meta: { title: "独立页面管理", requiresAdmin: true } },
  { path: "/admin/nav-menu-config", name: "NavMenuConfig", component: () => import('@/views/admin/navMenuConfig/NavMenuConfig.vue'), meta: { title: "导航菜单配置", requiresAdmin: true } },
  { path: "/admin/comments", name: "CommentList", component: () => import('@/views/admin/commentList/CommentList.vue'), meta: { title: "评论管理", requiresAdmin: true } },
  { path: "/admin/sensitive-words", name: "SensitiveWordManage", component: () => import('@/views/admin/sensitiveWordManage/SensitiveWordManage.vue'), meta: { title: "敏感词管理", requiresAdmin: true } },
  { path: "/admin/users", name: "UserList", component: () => import('@/views/admin/userList/UserList.vue'), meta: { title: "用户列表", requiresAdmin: true } },
  { path: "/admin/unlock-requests", name: "UnlockRequest", component: () => import('@/views/admin/unlockRequest/UnlockRequest.vue'), meta: { title: "账号解锁申请", requiresAdmin: true } },
  { path: "/admin/identity-audits", name: "IdentityAuditList", component: () => import('@/views/admin/identityAuditList/IdentityAuditList.vue'), meta: { title: "实名认证审核", requiresAdmin: true } },
  { path: "/admin/dashboard", name: "Dashboard", component: () => import('@/views/admin/dashboard/Dashboard.vue'), meta: { title: "数据看板", requiresAdmin: true } },
  { path: "/admin/site-config", name: "SiteConfig", component: () => import('@/views/admin/siteConfig/SiteConfig.vue'), meta: { title: "站点基础配置", requiresAdmin: true } },
  { path: "/admin/feature-switch-config", name: "FeatureSwitchConfig", component: () => import('@/views/admin/featureSwitchConfig/FeatureSwitchConfig.vue'), meta: { title: "功能开关配置", requiresAdmin: true } },
  { path: "/admin/mail-config", name: "MailConfig", component: () => import('@/views/admin/mailConfig/MailConfig.vue'), meta: { title: "邮件配置", requiresAdmin: true } },
  { path: "/admin/storage-config", name: "StorageConfig", component: () => import('@/views/admin/storageConfig/StorageConfig.vue'), meta: { title: "存储配置", requiresAdmin: true } },
  { path: "/admin/announcements", name: "AnnouncementManage", component: () => import('@/views/admin/announcementManage/AnnouncementManage.vue'), meta: { title: "公告管理", requiresAdmin: true } },
  { path: "/admin/links", name: "LinkManage", component: () => import('@/views/admin/linkManage/LinkManage.vue'), meta: { title: "友链管理", requiresAdmin: true } },
  { path: "/admin/logs", name: "LogViewer", component: () => import('@/views/admin/logViewer/LogViewer.vue'), meta: { title: "日志查看面板", requiresAdmin: true } },
  { path: "/admin/backup-health-check", name: "BackupHealthCheck", component: () => import('@/views/admin/backupHealthCheck/BackupHealthCheck.vue'), meta: { title: "备份与健康检查", requiresAdmin: true } },
  { path: "/admin/monitor", name: "ServerMonitor", component: () => import('@/views/admin/serverMonitor/ServerMonitor.vue'), meta: { title: "服务器监控", requiresAdmin: true } },
  { path: "/admin/login-map", name: "LoginLocationMap", component: () => import('@/views/admin/loginLocationMap/LoginLocationMap.vue'), meta: { title: "登录地点分布", requiresAdmin: true } },
  { path: "/admin/overload-guard", name: "OverloadGuard", component: () => import('@/views/admin/overloadGuard/OverloadGuard.vue'), meta: { title: "过载熔断保护", requiresAdmin: true } },
  // 原拆散后台功能页重定向，旧链接继续可用
  { path: "/admin/draft-auto-save", redirect: "/admin/articles/edit" },
  { path: "/admin/version-history", redirect: (to) => ({ path: '/admin/articles/edit', query: { ...to.query, panel: 'versions' } }) },
  { path: "/admin/publish-control", redirect: "/admin/articles" },
  { path: "/admin/articles/trash", redirect: (to) => ({ path: '/admin/articles', query: { ...to.query, tab: 'trash' } }) },
  { path: "/admin/article-features", redirect: "/admin/articles" },
  { path: "/admin/article-import-export", redirect: (to) => ({ path: '/admin/articles', query: { ...to.query, dialog: 'import' } }) },
  { path: "/admin/comment-audit", redirect: "/admin/comments" },
  { path: "/admin/comment-reply", redirect: "/admin/comments" },
  { path: "/admin/user-manage", redirect: (to) => ({ path: '/admin/users', query: to.query }) },
  { path: "/admin/identity-image-viewer", redirect: (to) => ({ path: '/admin/identity-audits', query: to.query }) },
  { path: "/admin/audit-record-viewer", redirect: (to) => ({ path: '/admin/identity-audits', query: to.query }) }
]

/**
 * @file 路由表
 * @desc 前台、用户中心、后台页面路由，按功能点编号与文档一一对应
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */

/** 前台公开路由 */
export const webRoutes = [
  { path: "/", name: "Home", component: () => import('@/views/web/home/Home.vue'), meta: { title: "首页聚合", public: true } },
  { path: "/feature/global-nav", name: "GlobalNav", component: () => import('@/views/web/globalNav/GlobalNav.vue'), meta: { title: "全局导航", public: true } },
  { path: "/feature/footer", name: "Footer", component: () => import('@/views/web/footer/Footer.vue'), meta: { title: "页脚", public: true } },
  { path: "/feature/back-to-top", name: "BackToTop", component: () => import('@/views/web/backToTop/BackToTop.vue'), meta: { title: "回到顶部 + 阅读进度", public: true } },
  { path: "/feature/global-search-entry", name: "GlobalSearchEntry", component: () => import('@/views/web/globalSearchEntry/GlobalSearchEntry.vue'), meta: { title: "全局搜索入口", public: true } },
  { path: "/articles", name: "ArticleList", component: () => import('@/views/web/articleList/ArticleList.vue'), meta: { title: "文章列表", public: true } },
  { path: "/feature/filter-sort", name: "FilterSort", component: () => import('@/views/web/filterSort/FilterSort.vue'), meta: { title: "筛选排序", public: true } },
  { path: "/article/:id", name: "ArticleDetail", component: () => import('@/views/web/articleDetail/ArticleDetail.vue'), meta: { title: "文章详情", public: true } },
  { path: "/feature/article-toc", name: "ArticleToc", component: () => import('@/views/web/articleToc/ArticleToc.vue'), meta: { title: "文章目录 TOC", public: true } },
  { path: "/feature/related-articles", name: "RelatedArticles", component: () => import('@/views/web/relatedArticles/RelatedArticles.vue'), meta: { title: "相关推荐", public: true } },
  { path: "/archive", name: "ArticleArchive", component: () => import('@/views/web/articleArchive/ArticleArchive.vue'), meta: { title: "文章归档", public: true } },
  { path: "/categories", name: "CategoryTags", component: () => import('@/views/web/categoryTags/CategoryTags.vue'), meta: { title: "分类、标签页", public: true } },
  { path: "/search", name: "SearchPage", component: () => import('@/views/web/searchPage/SearchPage.vue'), meta: { title: "搜索页", public: true } },
  { path: "/feature/reading-report", name: "ReadingReport", component: () => import('@/views/web/readingReport/ReadingReport.vue'), meta: { title: "阅读统计上报", public: true } },
  { path: "/feature/comment-submit", name: "CommentSubmit", component: () => import('@/views/web/commentSubmit/CommentSubmit.vue'), meta: { title: "评论提交", requiresAuth: true } },
  { path: "/feature/comment-status", name: "CommentStatus", component: () => import('@/views/web/commentStatus/CommentStatus.vue'), meta: { title: "评论状态展示", public: true } },
  { path: "/feature/comment-anti-spam", name: "CommentAntiSpam", component: () => import('@/views/web/commentAntiSpam/CommentAntiSpam.vue'), meta: { title: "评论防刷交互", public: true } },
  { path: "/feature/article-like", name: "ArticleLike", component: () => import('@/views/web/articleLike/ArticleLike.vue'), meta: { title: "文章点赞", requiresAuth: true } },
  { path: "/feature/article-favorite", name: "ArticleFavorite", component: () => import('@/views/web/articleFavorite/ArticleFavorite.vue'), meta: { title: "文章收藏", requiresAuth: true } },
  { path: "/feature/share", name: "Share", component: () => import('@/views/web/share/Share.vue'), meta: { title: "分享", public: true } },
  { path: "/about", name: "About", component: () => import('@/views/web/about/About.vue'), meta: { title: "关于页", public: true } },
  { path: "/guestbook", name: "Guestbook", component: () => import('@/views/web/guestbook/Guestbook.vue'), meta: { title: "留言板", public: true } },
  { path: "/links", name: "LinksPage", component: () => import('@/views/web/linksPage/LinksPage.vue'), meta: { title: "友链页", public: true } },
  { path: "/moments", name: "Moments", component: () => import('@/views/web/moments/Moments.vue'), meta: { title: "说说动态", public: true } },
  { path: "/gallery", name: "Gallery", component: () => import('@/views/web/gallery/Gallery.vue'), meta: { title: "相册", public: true } },
  { path: "/collections", name: "Collections", component: () => import('@/views/web/collections/Collections.vue'), meta: { title: "专栏合集", public: true } },
  { path: "/projects", name: "Projects", component: () => import('@/views/web/projects/Projects.vue'), meta: { title: "项目展示", public: true } },
  { path: "/feature/image-lazy-load", name: "ImageLazyLoad", component: () => import('@/views/web/imageLazyLoad/ImageLazyLoad.vue'), meta: { title: "图片懒加载", public: true } },
  { path: "/feature/skeleton-demo", name: "SkeletonDemo", component: () => import('@/views/web/skeletonDemo/SkeletonDemo.vue'), meta: { title: "骨架屏", public: true } },
  { path: "/feature/maintenance-mode", name: "MaintenanceMode", component: () => import('@/views/web/maintenanceMode/MaintenanceMode.vue'), meta: { title: "维护模式", public: true } },
  { path: "/feature/private-article-demo", name: "PrivateArticleDemo", component: () => import('@/views/web/privateArticleDemo/PrivateArticleDemo.vue'), meta: { title: "私密文章适配", public: true } },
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
  { path: "/user/sessions", name: "SessionManage", component: () => import('@/views/user/sessionManage/SessionManage.vue'), meta: { title: "会话管理", requiresAuth: true } },
]

/** 后台管理路由，强制 ADMIN 角色 */
export const adminRoutes = [
  { path: "/admin/articles", name: "ArticleManage", component: () => import('@/views/admin/articleManage/ArticleManage.vue'), meta: { title: "文章列表", requiresAdmin: true } },
  { path: "/admin/articles/edit", name: "ArticleEdit", component: () => import('@/views/admin/articleEdit/ArticleEdit.vue'), meta: { title: "新建/编辑文章", requiresAdmin: true } },
  { path: "/admin/draft-auto-save", name: "DraftAutoSave", component: () => import('@/views/admin/draftAutoSave/DraftAutoSave.vue'), meta: { title: "草稿自动保存", requiresAdmin: true } },
  { path: "/admin/version-history", name: "VersionHistory", component: () => import('@/views/admin/versionHistory/VersionHistory.vue'), meta: { title: "版本历史", requiresAdmin: true } },
  { path: "/admin/publish-control", name: "PublishControl", component: () => import('@/views/admin/publishControl/PublishControl.vue'), meta: { title: "发布控制", requiresAdmin: true } },
  { path: "/admin/articles/trash", name: "RecycleBin", component: () => import('@/views/admin/recycleBin/RecycleBin.vue'), meta: { title: "回收站", requiresAdmin: true } },
  { path: "/admin/article-features", name: "ArticleFeatures", component: () => import('@/views/admin/articleFeatures/ArticleFeatures.vue'), meta: { title: "置顶、推荐开关、单篇评论开关", requiresAdmin: true } },
  { path: "/admin/article-import-export", name: "ArticleImportExport", component: () => import('@/views/admin/articleImportExport/ArticleImportExport.vue'), meta: { title: "文章导入导出", requiresAdmin: true } },
  { path: "/admin/categories", name: "CategoryManage", component: () => import('@/views/admin/categoryManage/CategoryManage.vue'), meta: { title: "分类管理", requiresAdmin: true } },
  { path: "/admin/tags", name: "TagManage", component: () => import('@/views/admin/tagManage/TagManage.vue'), meta: { title: "标签管理", requiresAdmin: true } },
  { path: "/admin/pages", name: "PageManage", component: () => import('@/views/admin/pageManage/PageManage.vue'), meta: { title: "独立页面管理", requiresAdmin: true } },
  { path: "/admin/nav-menu-config", name: "NavMenuConfig", component: () => import('@/views/admin/navMenuConfig/NavMenuConfig.vue'), meta: { title: "导航菜单配置", requiresAdmin: true } },
  { path: "/admin/comments", name: "CommentList", component: () => import('@/views/admin/commentList/CommentList.vue'), meta: { title: "评论后台列表", requiresAdmin: true } },
  { path: "/admin/comment-audit", name: "CommentAudit", component: () => import('@/views/admin/commentAudit/CommentAudit.vue'), meta: { title: "评论审核", requiresAdmin: true } },
  { path: "/admin/comment-reply", name: "CommentReply", component: () => import('@/views/admin/commentReply/CommentReply.vue'), meta: { title: "后台回复评论", requiresAdmin: true } },
  { path: "/admin/sensitive-words", name: "SensitiveWordManage", component: () => import('@/views/admin/sensitiveWordManage/SensitiveWordManage.vue'), meta: { title: "敏感词管理", requiresAdmin: true } },
  { path: "/admin/users", name: "UserList", component: () => import('@/views/admin/userList/UserList.vue'), meta: { title: "用户列表", requiresAdmin: true } },
  { path: "/admin/user-manage", name: "UserManage", component: () => import('@/views/admin/userManage/UserManage.vue'), meta: { title: "用户启用/禁用、重置密码", requiresAdmin: true } },
  { path: "/admin/identity-audits", name: "IdentityAuditList", component: () => import('@/views/admin/identityAuditList/IdentityAuditList.vue'), meta: { title: "实名认证审核列表", requiresAdmin: true } },
  { path: "/admin/identity-image-viewer", name: "IdentityImageViewer", component: () => import('@/views/admin/identityImageViewer/IdentityImageViewer.vue'), meta: { title: "实名图片查看", requiresAdmin: true } },
  { path: "/admin/audit-record-viewer", name: "AuditRecordViewer", component: () => import('@/views/admin/auditRecordViewer/AuditRecordViewer.vue'), meta: { title: "审核记录查看", requiresAdmin: true } },
  { path: "/admin/dashboard", name: "Dashboard", component: () => import('@/views/admin/dashboard/Dashboard.vue'), meta: { title: "数据看板", requiresAdmin: true } },
  { path: "/admin/site-config", name: "SiteConfig", component: () => import('@/views/admin/siteConfig/SiteConfig.vue'), meta: { title: "站点基础配置", requiresAdmin: true } },
  { path: "/admin/feature-switch-config", name: "FeatureSwitchConfig", component: () => import('@/views/admin/featureSwitchConfig/FeatureSwitchConfig.vue'), meta: { title: "功能开关配置", requiresAdmin: true } },
  { path: "/admin/mail-config", name: "MailConfig", component: () => import('@/views/admin/mailConfig/MailConfig.vue'), meta: { title: "邮件配置", requiresAdmin: true } },
  { path: "/admin/storage-config", name: "StorageConfig", component: () => import('@/views/admin/storageConfig/StorageConfig.vue'), meta: { title: "存储配置", requiresAdmin: true } },
  { path: "/admin/announcements", name: "AnnouncementManage", component: () => import('@/views/admin/announcementManage/AnnouncementManage.vue'), meta: { title: "公告管理", requiresAdmin: true } },
  { path: "/admin/links", name: "LinkManage", component: () => import('@/views/admin/linkManage/LinkManage.vue'), meta: { title: "友链管理", requiresAdmin: true } },
  { path: "/admin/logs", name: "LogViewer", component: () => import('@/views/admin/logViewer/LogViewer.vue'), meta: { title: "日志查看面板", requiresAdmin: true } },
  { path: "/admin/backup-health-check", name: "BackupHealthCheck", component: () => import('@/views/admin/backupHealthCheck/BackupHealthCheck.vue'), meta: { title: "备份、健康检查、限流配置（扩展 P2）", requiresAdmin: true } },
  { path: "/admin/monitor", name: "ServerMonitor", component: () => import('@/views/admin/serverMonitor/ServerMonitor.vue'), meta: { title: "服务器监控", requiresAdmin: true } },
  { path: "/admin/login-map", name: "LoginLocationMap", component: () => import('@/views/admin/loginLocationMap/LoginLocationMap.vue'), meta: { title: "登录地点分布", requiresAdmin: true } },
  { path: "/admin/overload-guard", name: "OverloadGuard", component: () => import('@/views/admin/overloadGuard/OverloadGuard.vue'), meta: { title: "过载熔断保护", requiresAdmin: true } },
  { path: "/admin/unlock-requests", name: "UnlockRequest", component: () => import('@/views/admin/unlockRequest/UnlockRequest.vue'), meta: { title: "账号解锁申请", requiresAdmin: true } },
]
-- ============================================================================
-- 博客管理后台菜单与按钮权限初始化脚本（MySQL 5.7 / 8.0）
--
-- 执行前提：门户后端的 blog 数据库已经存在业务表（首次启动门户后端会自动建表）。
-- 首次部署若依后台时，请在 blog 数据库中按以下顺序依次执行（均在 admin-server/sql 目录下）：
--   1) ry_20261117.sql  -- 若依系统表（sys_*）与默认账号 admin / admin123
--                         注意：该脚本含 drop table if exists sys_*，仅限首次初始化若依时执行，
--                         只影响 sys_* 表，不会影响博客无前缀业务表（user/article/comment 等）。
--   2) quartz.sql       -- 若依定时任务表（qrtz_*）
--   3) blog_menu.sql    -- 本脚本（博客管理菜单，可重复执行，只重建 menu_id 3000~4999）
--
-- 说明：
--   - 超级管理员 admin（user_id=1）默认拥有全部菜单与按钮权限，无需分配角色。
--   - 新建其他后台角色时，在若依【系统管理 -> 角色管理】勾选“博客管理”下对应菜单/按钮即可授权。
--   - 本脚本只清理 menu_id 3000~4999 区间，不会改动若依自带的系统管理/监控菜单。
-- ============================================================================

DELETE FROM sys_role_menu WHERE menu_id BETWEEN 3000 AND 4999;
DELETE FROM sys_menu WHERE menu_id BETWEEN 3000 AND 4999;

-- 隐藏若依默认的“若依官网”外链菜单（仅隐藏不删除）
UPDATE sys_menu SET visible = '1' WHERE menu_id = 4;

-- 一级目录：博客管理（order_num=0 排在最前）
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES (3000, '博客管理', 0, 0, 'blog', NULL, '', '', 1, 0, 'M', '0', '0', '', 'guide', 'admin', NOW(), '博客业务管理目录');

-- 二级菜单
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(3100, '博客看板',     3000, 1,  'dashboard',    'blog/dashboard/index',      '', 'BlogDashboard',    1, 0, 'C', '0', '0', 'blog:dashboard:list',    'dashboard',     'admin', NOW(), '博客数据概览与访问趋势'),
(3200, '文章管理',     3000, 2,  'article',      'blog/article/index',        '', 'BlogArticle',      1, 0, 'C', '0', '0', 'blog:article:list',      'edit',          'admin', NOW(), '文章编辑/发布/回收站/版本/导入导出'),
(3300, '分类管理',     3000, 3,  'category',     'blog/category/index',       '', 'BlogCategory',     1, 0, 'C', '0', '0', 'blog:category:list',     'tree',          'admin', NOW(), '文章分类管理'),
(3400, '标签管理',     3000, 4,  'tag',          'blog/tag/index',            '', 'BlogTag',          1, 0, 'C', '0', '0', 'blog:tag:list',          'star',          'admin', NOW(), '文章标签管理与合并'),
(3500, '评论管理',     3000, 5,  'comment',      'blog/comment/index',        '', 'BlogComment',      1, 0, 'C', '0', '0', 'blog:comment:list',      'message',       'admin', NOW(), '评论审核与回复'),
(3600, '独立页面',     3000, 6,  'page',         'blog/page/index',           '', 'BlogPage',         1, 0, 'C', '0', '0', 'blog:page:list',         'documentation', 'admin', NOW(), '关于等独立页面管理'),
(3700, '展示内容',     3000, 7,  'content',      'blog/content/index',        '', 'BlogContent',      1, 0, 'C', '0', '0', 'blog:content:list',      'tab',           'admin', NOW(), '说说/相册/专栏/项目管理'),
(3800, '留言板',       3000, 8,  'guestbook',    'blog/guestbook/index',      '', 'BlogGuestbook',    1, 0, 'C', '0', '0', 'blog:guestbook:list',    'form',          'admin', NOW(), '留言板审核'),
(3900, '公告管理',     3000, 9,  'announcement', 'blog/announcement/index',   '', 'BlogAnnouncement', 1, 0, 'C', '0', '0', 'blog:announcement:list', 'post',          'admin', NOW(), '站点公告管理'),
(4000, '友链管理',     3000, 10, 'link',         'blog/link/index',           '', 'BlogLink',         1, 0, 'C', '0', '0', 'blog:link:list',         'link',          'admin', NOW(), '友情链接管理'),
(4100, '会员管理',     3000, 11, 'member',       'blog/member/index',         '', 'BlogMember',       1, 0, 'C', '0', '0', 'blog:member:list',       'peoples',       'admin', NOW(), '博客前台会员与解锁申请'),
(4200, '实名审核',     3000, 12, 'identity',     'blog/identity/index',       '', 'BlogIdentity',     1, 0, 'C', '0', '0', 'blog:identity:list',     'validCode',     'admin', NOW(), '实名认证审核与证件查看'),
(4300, '敏感词管理',   3000, 13, 'sensitive',    'blog/sensitiveWord/index',  '', 'BlogSensitiveWord',1, 0, 'C', '0', '0', 'blog:sensitive:list',    'lock',          'admin', NOW(), '评论敏感词维护'),
(4400, '博客站点设置', 3000, 14, 'siteConfig',   'blog/config/index',         '', 'BlogConfig',       1, 0, 'C', '0', '0', 'blog:config:list',       'system',        'admin', NOW(), '博客站点参数设置'),
(4500, '博客日志',     3000, 15, 'blogLog',      'blog/log/index',            '', 'BlogLog',          1, 0, 'C', '0', '0', 'blog:log:list',          'log',           'admin', NOW(), '博客门户业务日志'),
(4550, '登录地点地图', 3000, 16, 'loginMap',     'blog/loginMap/index',       '', 'BlogLoginMap',     1, 0, 'C', '0', '0', 'blog:loginMap:list',     'international', 'admin', NOW(), '登录 IP 省市分布天地图'),
(4560, '前台导航菜单', 3000, 17, 'navigation',   'blog/navigation/index',     '', 'BlogNavigation',   1, 0, 'C', '0', '0', 'blog:navigation:list',   'guide',         'admin', NOW(), '配置博客门户前台顶部导航'),
(4570, '热搜榜单',     3000, 18, 'hotSearch',    'blog/hotSearch/index',      '', 'BlogHotSearch',    1, 0, 'C', '0', '0', 'blog:hotSearch:list',    'chart',         'admin', NOW(), '公开热搜前20排行（每3小时采集）');

-- 按钮权限：文章管理 (3200)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(3201, '文章查询',     3200, 1,  '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:article:query',    '#', 'admin', NOW(), ''),
(3202, '文章新增',     3200, 2,  '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:article:add',      '#', 'admin', NOW(), ''),
(3203, '文章修改',     3200, 3,  '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:article:edit',     '#', 'admin', NOW(), ''),
(3204, '发布状态变更', 3200, 4,  '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:article:status',   '#', 'admin', NOW(), ''),
(3205, '回收站管理',   3200, 5,  '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:article:trash',    '#', 'admin', NOW(), ''),
(3206, '文章导出',     3200, 6,  '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:article:export',   '#', 'admin', NOW(), ''),
(3207, '文章导入',     3200, 7,  '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:article:import',   '#', 'admin', NOW(), ''),
(3208, '版本历史',     3200, 8,  '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:article:version',  '#', 'admin', NOW(), ''),
(3209, '图片上传',     3200, 9,  '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:upload:image',     '#', 'admin', NOW(), '封面上传/正文插图权限，建议非超管编辑角色也勾选');

-- 按钮权限：分类管理 (3300)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(3301, '分类新增', 3300, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:category:add',    '#', 'admin', NOW(), ''),
(3302, '分类修改', 3300, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:category:edit',   '#', 'admin', NOW(), ''),
(3303, '分类删除', 3300, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:category:remove', '#', 'admin', NOW(), '');

-- 按钮权限：标签管理 (3400)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(3401, '标签新增', 3400, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:tag:add',    '#', 'admin', NOW(), ''),
(3402, '标签修改', 3400, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:tag:edit',   '#', 'admin', NOW(), ''),
(3403, '标签删除', 3400, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:tag:remove', '#', 'admin', NOW(), ''),
(3404, '标签合并', 3400, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:tag:merge',  '#', 'admin', NOW(), '');

-- 按钮权限：评论管理 (3500)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(3501, '历史记录查看', 3500, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:comment:query',  '#', 'admin', NOW(), ''),
(3502, '评论审核',     3500, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:comment:audit',  '#', 'admin', NOW(), '下架与恢复展示'),
(3503, '评论回复',     3500, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:comment:reply',  '#', 'admin', NOW(), ''),
(3504, '评论删除',     3500, 4, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:comment:remove', '#', 'admin', NOW(), '');

-- 按钮权限：独立页面 (3600)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(3601, '页面新增', 3600, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:page:add',    '#', 'admin', NOW(), ''),
(3602, '页面修改', 3600, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:page:edit',   '#', 'admin', NOW(), ''),
(3603, '页面删除', 3600, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:page:remove', '#', 'admin', NOW(), '');

-- 按钮权限：展示内容 (3700)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(3701, '内容新增', 3700, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:content:add',    '#', 'admin', NOW(), ''),
(3702, '内容修改', 3700, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:content:edit',   '#', 'admin', NOW(), ''),
(3703, '内容删除', 3700, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:content:remove', '#', 'admin', NOW(), '');

-- 按钮权限：留言板 (3800)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(3801, '留言审核', 3800, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:guestbook:audit', '#', 'admin', NOW(), '');

-- 按钮权限：公告管理 (3900)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(3901, '公告新增', 3900, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:announcement:add',    '#', 'admin', NOW(), ''),
(3902, '公告修改', 3900, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:announcement:edit',   '#', 'admin', NOW(), ''),
(3903, '公告删除', 3900, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:announcement:remove', '#', 'admin', NOW(), '');

-- 按钮权限：友链管理 (4000)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(4001, '友链新增', 4000, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:link:add',    '#', 'admin', NOW(), ''),
(4002, '友链修改', 4000, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:link:edit',   '#', 'admin', NOW(), ''),
(4003, '友链删除', 4000, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:link:remove', '#', 'admin', NOW(), '');

-- 按钮权限：会员管理 (4100)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(4101, '会员启停',   4100, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:member:status',   '#', 'admin', NOW(), ''),
(4102, '重置密码',   4100, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:member:resetPwd', '#', 'admin', NOW(), ''),
(4103, '账号解锁',   4100, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:member:unlock',   '#', 'admin', NOW(), '含查看解锁申请列表');

-- 按钮权限：实名审核 (4200)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(4201, '实名详情查看', 4200, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:identity:query', '#', 'admin', NOW(), ''),
(4202, '实名审核操作', 4200, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:identity:audit', '#', 'admin', NOW(), '');

-- 按钮权限：敏感词管理 (4300)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(4301, '敏感词新增', 4300, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:sensitive:add',    '#', 'admin', NOW(), ''),
(4302, '敏感词导入', 4300, 2, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:sensitive:import', '#', 'admin', NOW(), ''),
(4303, '敏感词删除', 4300, 3, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:sensitive:remove', '#', 'admin', NOW(), '');

-- 按钮权限：博客站点设置 (4400)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(4401, '站点配置保存', 4400, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:config:edit', '#', 'admin', NOW(), '');

-- 按钮权限：前台导航菜单 (4560)
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) VALUES
(4561, '导航菜单保存', 4560, 1, '', NULL, '', '', 1, 0, 'F', '0', '0', 'blog:navigation:edit', '#', 'admin', NOW(), '');

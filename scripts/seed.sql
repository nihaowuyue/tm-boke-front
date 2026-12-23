-- 个人博客演示数据（原创文字 + 无版权图片，图片来源 picsum.photos / Unsplash License）
-- 由 scripts/generate_seed.py 生成，可重复导入
SET NAMES utf8mb4;

INSERT IGNORE INTO category (id, name, slug, description, sort) VALUES (1, '前端开发', 'frontend', 'Vue3、Vite 与现代前端工程实践', 1);
INSERT IGNORE INTO category (id, name, slug, description, sort) VALUES (2, '后端架构', 'backend', 'Spring Boot 与安全认证设计', 2);
INSERT IGNORE INTO category (id, name, slug, description, sort) VALUES (3, '数据库', 'database', 'MySQL 建模与查询优化', 3);
INSERT IGNORE INTO category (id, name, slug, description, sort) VALUES (4, '运维部署', 'devops', 'Linux、Nginx 与自动化部署', 4);
INSERT IGNORE INTO category (id, name, slug, description, sort) VALUES (5, '随笔杂谈', 'notes', '开发过程中的思考与记录', 5);
INSERT IGNORE INTO tag (id, name, slug) VALUES (1, 'Vue3', 'vue3');
INSERT IGNORE INTO tag (id, name, slug) VALUES (2, 'Vite', 'vite');
INSERT IGNORE INTO tag (id, name, slug) VALUES (3, 'Spring Boot', 'spring-boot');
INSERT IGNORE INTO tag (id, name, slug) VALUES (4, 'JWT', 'jwt');
INSERT IGNORE INTO tag (id, name, slug) VALUES (5, 'RSA', 'rsa');
INSERT IGNORE INTO tag (id, name, slug) VALUES (6, 'MySQL', 'mysql');
INSERT IGNORE INTO tag (id, name, slug) VALUES (7, 'Nginx', 'nginx');
INSERT IGNORE INTO tag (id, name, slug) VALUES (8, 'Linux', 'linux');
INSERT IGNORE INTO tag (id, name, slug) VALUES (9, '安全', 'security');
INSERT IGNORE INTO tag (id, name, slug) VALUES (10, '性能优化', 'performance');
INSERT IGNORE INTO tag (id, name, slug) VALUES (11, '自动化', 'automation');
INSERT IGNORE INTO tag (id, name, slug) VALUES (12, '随笔', 'essay');
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (1, '用 Vue3 + Vite 搭建一个清爽的博客前台', '从零梳理前台结构、路由守卫与明暗主题设计。', '## 背景

本文围绕「用 Vue3 + Vite 搭建一个清爽的博客前台」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/0/1200/600)

## 核心要点

### 1. 组件拆分与目录约定

在这里结合具体场景讨论 **组件拆分与目录约定**，包括设计动机、实现细节与常见坑点。

### 2. Pinia 管理登录态

在这里结合具体场景讨论 **Pinia 管理登录态**，包括设计动机、实现细节与常见坑点。

### 3. 响应式与暗黑模式

在这里结合具体场景讨论 **响应式与暗黑模式**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/0/800/450', 1, 'post-1', 1, 1, 1, 1, 137, 5, 1, '2026-12-12 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (1, 1);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (1, 2);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (2, 'Pinia 状态管理：从登录态到持久化', '聊聊如何用 Pinia 替代 Vuex，并安全地处理令牌。', '## 背景

本文围绕「Pinia 状态管理：从登录态到持久化」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/2/1200/600)

## 核心要点

### 1. Setup Store 写法

在这里结合具体场景讨论 **Setup Store 写法**，包括设计动机、实现细节与常见坑点。

### 2. 令牌加密存储

在这里结合具体场景讨论 **令牌加密存储**，包括设计动机、实现细节与常见坑点。

### 3. 登出时的状态清理

在这里结合具体场景讨论 **登出时的状态清理**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/2/800/450', 1, 'post-2', 1, 0, 1, 1, 174, 10, 1, '2026-12-13 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (2, 1);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (3, 'Spring Boot 无状态认证：JWT 设计与实践', 'accessToken 与 refreshToken 的双令牌机制。', '## 背景

本文围绕「Spring Boot 无状态认证：JWT 设计与实践」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/4/1200/600)

## 核心要点

### 1. 令牌签发与校验

在这里结合具体场景讨论 **令牌签发与校验**，包括设计动机、实现细节与常见坑点。

### 2. 刷新令牌与黑名单

在这里结合具体场景讨论 **刷新令牌与黑名单**，包括设计动机、实现细节与常见坑点。

### 3. 无状态会话的优势

在这里结合具体场景讨论 **无状态会话的优势**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/4/800/450', 2, 'post-3', 1, 0, 1, 1, 211, 15, 1, '2026-12-14 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (3, 3);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (3, 4);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (4, '为什么登录密码要用 RSA 加密传输', '即使 HTTP 通道之外，也给密码加一层防护。', '## 背景

本文围绕「为什么登录密码要用 RSA 加密传输」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/6/1200/600)

## 核心要点

### 1. 非对称加密原理

在这里结合具体场景讨论 **非对称加密原理**，包括设计动机、实现细节与常见坑点。

### 2. 公钥下发与私钥解密

在这里结合具体场景讨论 **公钥下发与私钥解密**，包括设计动机、实现细节与常见坑点。

### 3. 时间戳防重放

在这里结合具体场景讨论 **时间戳防重放**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/6/800/450', 2, 'post-4', 1, 0, 0, 1, 248, 20, 1, '2026-12-15 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (4, 4);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (4, 5);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (4, 9);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (5, 'BCrypt 密码存储：别再明文存密码了', '加盐哈希与工作因子的工程取舍。', '## 背景

本文围绕「BCrypt 密码存储：别再明文存密码了」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/8/1200/600)

## 核心要点

### 1. 加盐与慢哈希

在这里结合具体场景讨论 **加盐与慢哈希**，包括设计动机、实现细节与常见坑点。

### 2. 工作因子选择

在这里结合具体场景讨论 **工作因子选择**，包括设计动机、实现细节与常见坑点。

### 3. 与 MD5 的对比

在这里结合具体场景讨论 **与 MD5 的对比**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/8/800/450', 2, 'post-5', 1, 0, 0, 1, 285, 25, 1, '2026-12-16 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (5, 3);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (5, 9);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (6, 'Spring Security 兜底鉴权：让新接口默认安全', '用 anyRequest().authenticated() 堵住遗漏。', '## 背景

本文围绕「Spring Security 兜底鉴权：让新接口默认安全」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/10/1200/600)

## 核心要点

### 1. 白名单精确放行

在这里结合具体场景讨论 **白名单精确放行**，包括设计动机、实现细节与常见坑点。

### 2. 过滤器统一监测

在这里结合具体场景讨论 **过滤器统一监测**，包括设计动机、实现细节与常见坑点。

### 3. 401 友好提示

在这里结合具体场景讨论 **401 友好提示**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/10/800/450', 2, 'post-6', 1, 0, 0, 1, 322, 30, 1, '2026-12-17 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (6, 3);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (6, 4);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (6, 9);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (7, 'MySQL 表设计：博客核心表结构拆解', '文章、分类、标签、评论的关联设计。', '## 背景

本文围绕「MySQL 表设计：博客核心表结构拆解」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/12/1200/600)

## 核心要点

### 1. 主键与索引

在这里结合具体场景讨论 **主键与索引**，包括设计动机、实现细节与常见坑点。

### 2. 关联表设计

在这里结合具体场景讨论 **关联表设计**，包括设计动机、实现细节与常见坑点。

### 3. 字符集与排序规则

在这里结合具体场景讨论 **字符集与排序规则**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/12/800/450', 3, 'post-7', 1, 0, 0, 1, 359, 35, 1, '2026-12-18 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (7, 6);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (8, 'MyBatis 分页与防深分页实践', 'PageHelper 使用中的几个注意点。', '## 背景

本文围绕「MyBatis 分页与防深分页实践」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/14/1200/600)

## 核心要点

### 1. 分页插件配置

在这里结合具体场景讨论 **分页插件配置**，包括设计动机、实现细节与常见坑点。

### 2. 合理页码限制

在这里结合具体场景讨论 **合理页码限制**，包括设计动机、实现细节与常见坑点。

### 3. 联合索引优化

在这里结合具体场景讨论 **联合索引优化**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/14/800/450', 3, 'post-8', 1, 0, 0, 1, 396, 40, 1, '2026-12-19 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (8, 6);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (8, 10);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (9, 'Nginx 静态托管与 /api 反向代理', '单端口同时服务前端与后端的标准配置。', '## 背景

本文围绕「Nginx 静态托管与 /api 反向代理」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/16/1200/600)

## 核心要点

### 1. try_files 支持 SPA

在这里结合具体场景讨论 **try_files 支持 SPA**，包括设计动机、实现细节与常见坑点。

### 2. 接口反向代理

在这里结合具体场景讨论 **接口反向代理**，包括设计动机、实现细节与常见坑点。

### 3. 静态资源缓存

在这里结合具体场景讨论 **静态资源缓存**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/16/800/450', 4, 'post-9', 1, 0, 0, 1, 433, 45, 1, '2026-12-20 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (9, 7);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (10, '一台云服务器上的完整部署流程', '从环境安装到 systemd 常驻的落地记录。', '## 背景

本文围绕「一台云服务器上的完整部署流程」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/18/1200/600)

## 核心要点

### 1. JDK 与 Maven 安装

在这里结合具体场景讨论 **JDK 与 Maven 安装**，包括设计动机、实现细节与常见坑点。

### 2. systemd 服务编排

在这里结合具体场景讨论 **systemd 服务编排**，包括设计动机、实现细节与常见坑点。

### 3. 防火墙端口放行

在这里结合具体场景讨论 **防火墙端口放行**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/18/800/450', 4, 'post-10', 1, 0, 0, 1, 470, 50, 1, '2026-12-21 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (10, 7);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (10, 8);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (10, 11);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (11, '写一个一键部署脚本：源码同步与自动打包', '把重复的发布动作收敛成一个脚本。', '## 背景

本文围绕「写一个一键部署脚本：源码同步与自动打包」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/20/1200/600)

## 核心要点

### 1. scp 同步源码

在这里结合具体场景讨论 **scp 同步源码**，包括设计动机、实现细节与常见坑点。

### 2. 免密与密码双模式

在这里结合具体场景讨论 **免密与密码双模式**，包括设计动机、实现细节与常见坑点。

### 3. 健康检查兜底

在这里结合具体场景讨论 **健康检查兜底**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/20/800/450', 4, 'post-11', 1, 0, 0, 1, 507, 55, 1, '2026-12-22 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (11, 8);
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (11, 11);
INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) VALUES (12, '关于写代码「一眼看懂」的一点想法', '简单直白，本身就是一种工程能力。', '## 背景

本文围绕「关于写代码「一眼看懂」的一点想法」展开，记录在实际项目中的落地思路与关键取舍。

![配图](https://picsum.photos/id/22/1200/600)

## 核心要点

### 1. 拒绝过度抽象

在这里结合具体场景讨论 **拒绝过度抽象**，包括设计动机、实现细节与常见坑点。

### 2. 命名比注释更重要

在这里结合具体场景讨论 **命名比注释更重要**，包括设计动机、实现细节与常见坑点。

### 3. 只改该改的

在这里结合具体场景讨论 **只改该改的**，包括设计动机、实现细节与常见坑点。

## 示例代码

```js
function greet(name) {
  return `Hello, ${name}!`
}
console.log(greet("blog"))
```

## 小结

把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。
', 'https://picsum.photos/id/22/800/450', 5, 'post-12', 1, 0, 0, 1, 544, 60, 1, '2026-12-23 09:14:41');
INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (12, 12);
INSERT IGNORE INTO comment (id, article_id, user_id, parent_id, nickname, content, status) VALUES (1, 1, 1, 0, '游客', '写得很清楚，正好解决了我项目里的疑问！', 1);
INSERT IGNORE INTO comment (id, article_id, user_id, parent_id, nickname, content, status) VALUES (2, 2, 1, 0, '露露', 'RSA 加密那段能再展开讲讲防重放吗？', 1);
INSERT IGNORE INTO comment (id, article_id, user_id, parent_id, nickname, content, status) VALUES (3, 3, 1, 2, '博主', '已在正文加了时间戳校验的说明，可以看下。', 1);
INSERT IGNORE INTO comment (id, article_id, user_id, parent_id, nickname, content, status) VALUES (4, 4, 4, 0, '小林', '兜底鉴权这个思路很实用，之前确实漏配过接口。', 1);
INSERT IGNORE INTO comment (id, article_id, user_id, parent_id, nickname, content, status) VALUES (5, 5, 9, 0, '阿杰', '照着部署流程一次成功，感谢分享。', 1);
INSERT IGNORE INTO comment (id, article_id, user_id, parent_id, nickname, content, status) VALUES (6, 6, 12, 0, '匿名读者', '「一眼看懂」这句话值得贴在每个工位上。', 1);
INSERT IGNORE INTO site_config (config_key, config_value, description) VALUES ('site_name', '个人博客', '站点名称');
INSERT IGNORE INTO site_config (config_key, config_value, description) VALUES ('site_description', '记录思考，沉淀热爱', '站点描述');
INSERT IGNORE INTO site_config (config_key, config_value, description) VALUES ('icp', '演示站点 · 仅供本地展示', '备案信息');
INSERT IGNORE INTO site_config (config_key, config_value, description) VALUES ('rss', '', 'RSS 地址');
INSERT IGNORE INTO announcement (id, title, content, visible) VALUES (1, '欢迎来到个人博客', '演示数据已就绪，欢迎探索各栏目文章。', 1);
INSERT IGNORE INTO link (id, name, url, description, sort, status) VALUES (1, 'Vue.js', 'https://vuejs.org', '渐进式前端框架', 1, 1);
INSERT IGNORE INTO link (id, name, url, description, sort, status) VALUES (2, 'Spring Boot', 'https://spring.io/projects/spring-boot', 'Java 应用开发框架', 2, 1);
INSERT IGNORE INTO link (id, name, url, description, sort, status) VALUES (3, 'MDN Web Docs', 'https://developer.mozilla.org', 'Web 技术文档', 3, 1);

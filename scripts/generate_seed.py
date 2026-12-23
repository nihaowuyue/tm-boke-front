# @file 演示数据生成脚本
# @desc 联网爬取无版权图片（picsum.photos，Unsplash 授权），搭配原创中文技术文章生成 seed.sql
# @author WorkBuddy
# @create 2026-12-23
# @version 1.0.0
# 版权说明：仅采集无版权图片，不搬运任何第三方博客正文；文章、分类、标签、评论均为原创演示内容。
import json
import urllib.request
from datetime import datetime, timedelta

SERVER = 'https://picsum.photos/v2/list?page={page}&limit=100'
FALLBACK_IDS = [10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29]

CATEGORIES = [
    (1, '前端开发', 'frontend', 'Vue3、Vite 与现代前端工程实践', 1),
    (2, '后端架构', 'backend', 'Spring Boot 与安全认证设计', 2),
    (3, '数据库', 'database', 'MySQL 建模与查询优化', 3),
    (4, '运维部署', 'devops', 'Linux、Nginx 与自动化部署', 4),
    (5, '随笔杂谈', 'notes', '开发过程中的思考与记录', 5),
]

TAGS = [
    (1, 'Vue3', 'vue3'), (2, 'Vite', 'vite'), (3, 'Spring Boot', 'spring-boot'),
    (4, 'JWT', 'jwt'), (5, 'RSA', 'rsa'), (6, 'MySQL', 'mysql'),
    (7, 'Nginx', 'nginx'), (8, 'Linux', 'linux'), (9, '安全', 'security'),
    (10, '性能优化', 'performance'), (11, '自动化', 'automation'), (12, '随笔', 'essay'),
]

# 原创文章主题：标题、分类、标签、摘要、要点列表
TOPICS = [
    ('用 Vue3 + Vite 搭建一个清爽的博客前台', 1, [1, 2], '从零梳理前台结构、路由守卫与明暗主题设计。',
     ['组件拆分与目录约定', 'Pinia 管理登录态', '响应式与暗黑模式']),
    ('Pinia 状态管理：从登录态到持久化', 1, [1], '聊聊如何用 Pinia 替代 Vuex，并安全地处理令牌。',
     ['Setup Store 写法', '令牌加密存储', '登出时的状态清理']),
    ('Spring Boot 无状态认证：JWT 设计与实践', 2, [3, 4], 'accessToken 与 refreshToken 的双令牌机制。',
     ['令牌签发与校验', '刷新令牌与黑名单', '无状态会话的优势']),
    ('为什么登录密码要用 RSA 加密传输', 2, [4, 5, 9], '即使 HTTP 通道之外，也给密码加一层防护。',
     ['非对称加密原理', '公钥下发与私钥解密', '时间戳防重放']),
    ('BCrypt 密码存储：别再明文存密码了', 2, [3, 9], '加盐哈希与工作因子的工程取舍。',
     ['加盐与慢哈希', '工作因子选择', '与 MD5 的对比']),
    ('Spring Security 兜底鉴权：让新接口默认安全', 2, [3, 4, 9], '用 anyRequest().authenticated() 堵住遗漏。',
     ['白名单精确放行', '过滤器统一监测', '401 友好提示']),
    ('MySQL 表设计：博客核心表结构拆解', 3, [6], '文章、分类、标签、评论的关联设计。',
     ['主键与索引', '关联表设计', '字符集与排序规则']),
    ('MyBatis 分页与防深分页实践', 3, [6, 10], 'PageHelper 使用中的几个注意点。',
     ['分页插件配置', '合理页码限制', '联合索引优化']),
    ('Nginx 静态托管与 /api 反向代理', 4, [7], '单端口同时服务前端与后端的标准配置。',
     ['try_files 支持 SPA', '接口反向代理', '静态资源缓存']),
    ('一台云服务器上的完整部署流程', 4, [7, 8, 11], '从环境安装到 systemd 常驻的落地记录。',
     ['JDK 与 Maven 安装', 'systemd 服务编排', '防火墙端口放行']),
    ('写一个一键部署脚本：源码同步与自动打包', 4, [8, 11], '把重复的发布动作收敛成一个脚本。',
     ['scp 同步源码', '免密与密码双模式', '健康检查兜底']),
    ('关于写代码「一眼看懂」的一点想法', 5, [12], '简单直白，本身就是一种工程能力。',
     ['拒绝过度抽象', '命名比注释更重要', '只改该改的']),
]


def fetch_image_ids(need):
    """联网爬取无版权图片 ID，失败时回退到内置列表"""
    ids = []
    for page in range(1, 4):
        try:
            req = urllib.request.Request(SERVER.format(page=page), headers={'User-Agent': 'Mozilla/5.0'})
            with urllib.request.urlopen(req, timeout=10) as resp:
                data = json.loads(resp.read().decode('utf-8'))
            for item in data:
                ids.append(int(item['id']))
        except Exception as error:
            print(f'爬取第 {page} 页图片失败，改用内置列表：{error}')
            break
        if len(ids) >= need:
            break
    if len(ids) < need:
        ids = FALLBACK_IDS[:]
    return ids[:need]


def sql_escape(text):
    """转义 SQL 字符串中的单引号与反斜杠"""
    return text.replace('\\', '\\\\').replace("'", "''")


def build_content(title, points, cover_id, image_id):
    """生成原创 Markdown 正文，含目录层级、代码块与配图"""
    cover = f'https://picsum.photos/id/{cover_id}/1200/600'
    lines = [f'## 背景', '',
             f'本文围绕「{title}」展开，记录在实际项目中的落地思路与关键取舍。', '',
             f'![配图]({cover})', '', '## 核心要点', '']
    for idx, point in enumerate(points, 1):
        lines.append(f'### {idx}. {point}')
        lines.append('')
        lines.append(f'在这里结合具体场景讨论 **{point}**，包括设计动机、实现细节与常见坑点。')
        lines.append('')
    lines += ['## 示例代码', '', '```js',
              'function greet(name) {',
              '  return `Hello, ${name}!`',
              '}',
              'console.log(greet("blog"))',
              '```', '',
              '## 小结', '',
              '把复杂问题拆成若干清晰的小步骤，代码自然会更容易读懂与维护。', '']
    return '\n'.join(lines)


def main():
    image_ids = fetch_image_ids(len(TOPICS) * 2)
    now = datetime.now()
    lines = [
        '-- 个人博客演示数据（原创文字 + 无版权图片，图片来源 picsum.photos / Unsplash License）',
        '-- 由 scripts/generate_seed.py 生成，可重复导入',
        'SET NAMES utf8mb4;',
        '',
    ]

    def add(sql, *args):
        escaped = [sql_escape(str(a)) if isinstance(a, str) else a for a in args]
        lines.append(sql % tuple(escaped) + ';')

    for cid, name, slug, desc, sort in CATEGORIES:
        add("INSERT IGNORE INTO category (id, name, slug, description, sort) VALUES (%s, '%s', '%s', '%s', %s)",
            cid, name, slug, desc, sort)

    for tid, name, slug in TAGS:
        add("INSERT IGNORE INTO tag (id, name, slug) VALUES (%s, '%s', '%s')", tid, name, slug)

    for idx, (title, cid, tids, summary, points) in enumerate(TOPICS, 1):
        cover_id = image_ids[(idx - 1) * 2]
        image_id = image_ids[(idx - 1) * 2 + 1]
        cover = f'https://picsum.photos/id/{cover_id}/800/450'
        content = build_content(title, points, cover_id, image_id)
        published = (now - timedelta(days=len(TOPICS) - idx)).strftime('%Y-%m-%d %H:%M:%S')
        is_top = 1 if idx == 1 else 0
        is_recommend = 1 if idx <= 3 else 0
        views = 100 + idx * 37
        add("INSERT IGNORE INTO article (id, title, summary, content, cover, category_id, slug, status, "
            "is_top, is_recommend, allow_comment, view_count, like_count, comment_count, published_at) "
            "VALUES (%s, '%s', '%s', '%s', '%s', %s, '%s', 1, %s, %s, 1, %s, %s, 1, '%s')",
            idx, title, summary, content, cover, cid, f'post-{idx}',
            is_top, is_recommend, views, idx * 5, published)
        for tid in tids:
            add('INSERT IGNORE INTO article_tag (article_id, tag_id) VALUES (%s, %s)', idx, tid)

    comments = [
        (1, 1, 0, '游客', '写得很清楚，正好解决了我项目里的疑问！'),
        (2, 1, 0, '露露', 'RSA 加密那段能再展开讲讲防重放吗？'),
        (3, 1, 2, '博主', '已在正文加了时间戳校验的说明，可以看下。'),
        (4, 4, 0, '小林', '兜底鉴权这个思路很实用，之前确实漏配过接口。'),
        (5, 9, 0, '阿杰', '照着部署流程一次成功，感谢分享。'),
        (6, 12, 0, '匿名读者', '「一眼看懂」这句话值得贴在每个工位上。'),
    ]
    for idx, (aid, uid, pid, nickname, content) in enumerate(comments, 1):
        add("INSERT IGNORE INTO comment (id, article_id, user_id, parent_id, nickname, content, status) "
            "VALUES (%s, %s, %s, %s, '%s', '%s', 1)", idx, aid, uid, pid, nickname, content)

    configs = [
        ('site_name', '个人博客', '站点名称'),
        ('site_description', '记录思考，沉淀热爱', '站点描述'),
        ('icp', '演示站点 · 仅供本地展示', '备案信息'),
        ('rss', '', 'RSS 地址'),
    ]
    for key, value, desc in configs:
        add("INSERT IGNORE INTO site_config (config_key, config_value, description) VALUES ('%s', '%s', '%s')",
            key, value, desc)

    add("INSERT IGNORE INTO announcement (id, title, content, visible) VALUES (1, '欢迎来到个人博客', '演示数据已就绪，欢迎探索各栏目文章。', 1)")
    links = [
        (1, 'Vue.js', 'https://vuejs.org', '渐进式前端框架', 1),
        (2, 'Spring Boot', 'https://spring.io/projects/spring-boot', 'Java 应用开发框架', 2),
        (3, 'MDN Web Docs', 'https://developer.mozilla.org', 'Web 技术文档', 3),
    ]
    for lid, name, url, desc, sort in links:
        add("INSERT IGNORE INTO link (id, name, url, description, sort, status) "
            "VALUES (%s, '%s', '%s', '%s', %s, 1)", lid, name, url, desc, sort)

    with open('seed.sql', 'w', encoding='utf-8') as f:
        f.write('\n'.join(lines) + '\n')
    print(f'已生成 seed.sql：{len(TOPICS)} 篇文章、{len(CATEGORIES)} 个分类、{len(TAGS)} 个标签、{len(comments)} 条评论')
    print(f'图片来源：picsum.photos（无版权），实际爬到 {len(image_ids)} 个图片 ID')


if __name__ == '__main__':
    main()

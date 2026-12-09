# 邪恶小猫咪的手账 · Little Evil Cat's Diary

一本永远写不完的猫咪日记：一个私人猫咪手账网站（前后端分离 CMS）。整站做成"被猫咪踩过、贴满照片和贴纸的手账本"，
后台带一个**可视化手账编辑器**，拖拽照片、贴纸、胶带、手写文字排版，保存后前台按你的版式展示。

## 功能一览

| 模块 | 说明 |
| --- | --- |
| 首页 | 笔记本纸张 + 索引标签导航，拍立得 + 便签式的"关于本喵"，最近日记，随手拍 |
| 关于本喵 | 猫咪身份证（便签拼贴）、自我介绍、喜欢 / 害怕、口头禅气泡 |
| 猫咪日记 | 按日期记录，支持图片 / 视频、心情、天气、年份筛选；做过手账的日记按自定义版式渲染 |
| 照片墙 | 不规则拍立得瀑布流，点击翻到背面看手写记录，可放大，按标签筛选 |
| 猫咪影院 | 视频墙（胶片样式卡片），点开在"猫耳小电视"里放映，←/→ 切换、Esc 关闭，可按标签筛选、盖猫爪；支持上传视频文件（单个 ≤ 100MB，自动截封面和读时长）或贴 B 站链接嵌入播放；首页展示最近 3 段 |
| 成长纪念册 | 时间线 + "随机翻一张回忆" |
| 猫咪表情包 | 专属粗糙涂鸦贴纸，支持下载计数，也是全站装饰素材 |
| 猫咪信箱 | 访客写信（信纸 / 明信片 / 便签三种样式），信投入信箱动画，后台审核后贴出，可回复 |
| 特色交互 | 鼠标移动留下猫爪印、页面加载猫咪从纸沿探出头、猫爪盖章点赞、日夜切换（暖色夜间手账）、涂鸦空状态、"页面被叼走了"404 |
| 手机端 | 前台和后台都适配手机：导航标签可横向滑动，页面不会左右晃；后台在窄屏下把菜单收进抽屉，表格在自己内部滑动，弹窗宽度跟着屏幕走。手账编辑器在手机上能改，精细排版还是建议用电脑 |
| 后台 | 密码登录、仪表盘、日记 / 照片 / 纪念 / 贴纸 / 留言 / 资料管理，留言审核与回复 |
| 手账编辑器 | Fabric.js 画布：加照片 / 贴纸 / 5 种胶带 / 三种字体的手写文字 / 日期印章 / 涂鸦笔；旋转、缩放、图层、复制；撤销重做；换纸色；预览；保存并发表；再次打开可继续编辑 |

## 技术栈

- 前端：Vue 3 + TypeScript + Vite 7 + Tailwind CSS 4 + Fabric.js 6 + GSAP + Element Plus（仅后台按需加载）
- 后端：Spring Boot 3.5 + MyBatis-Plus 3.5.19 + Java 21
- 数据库：MySQL 8（生产）/ H2 MySQL 兼容模式（本地开发，零安装）
- 文件：本地磁盘存储（`uploads/`），后期可换对象存储，只需改 `StorageService`
- 部署：Nginx + Docker Compose

## 目录结构

```
猫猫网站/
├── backend/                  Spring Boot 后端
│   └── src/main/resources/
│       ├── application.yml   通用配置（上传、管理员密码哈希、种子数据开关）
│       ├── application-dev.yml    本地：H2 文件数据库
│       ├── application-prod.yml   生产：MySQL
│       └── schema.sql        建表脚本（MySQL 与 H2 通用，可重复执行）
├── frontend/                 Vue 3 前端（前台 + 后台在同一个应用，路由懒加载）
│   ├── public/stickers/      表情包贴纸（透明底 PNG）和一个猫爪印章 SVG
│   └── src/
│       ├── components/       拍立得、胶带、便签、猫爪印、探出头、手账渲染器…
│       ├── views/            前台 8 个页面
│       └── admin/            后台页面 + ScrapbookEditorView.vue（手账编辑器）
├── scripts/gen-art.mjs       生成占位插画和猫爪印章贴纸（node scripts/gen-art.mjs）
├── frontend/nginx.conf       前端静态站点 + API 反向代理（Docker 用）
└── docker-compose.yml        mysql + backend + frontend
```

## 本地开发

前置：JDK 21、Maven 3.9、Node.js 20+。**本机没装 MySQL 也能跑**（开发环境默认用 H2）。

```bash
# 1. 后端（端口 8080）
cd backend
mvn spring-boot:run
# 首次启动会自动建表并写入一组占位示例数据；数据文件在 backend/data/

# 2. 前端（端口 5173，/api 和 /uploads 自动代理到 8080）
cd frontend
npm install
npm run dev
```

打开 <http://localhost:5173>。后台入口在页脚"主人入口"或直接访问 <http://localhost:5173/admin>。

- **默认后台密码：`123456789`**。修改方式：算出新密码的 SHA-256，替换 `application.yml` 里的 `app.admin.password-hash`，
  或启动时加环境变量 `ADMIN_PASSWORD_HASH`。Linux/Mac：`printf '新密码' | sha256sum`。
- 看表里的数据：<http://localhost:8080/h2-console>，JDBC URL 填 `jdbc:h2:file:./data/evilcat;MODE=MySQL;DATABASE_TO_LOWER=TRUE`，用户名 `sa`，密码空。
- 重置全部数据：停掉后端，删除 `backend/data/` 目录，再启动即可重新灌入示例数据。

### 视频怎么加

后台 → 猫咪影院 → 添加视频：

- **上传视频文件**：mp4 / webm / mov，单个最多 100MB（约 30 秒到 1 分钟的手机原片）。浏览器会自动截一帧当封面并读出时长，封面可以再换。
  部分 iPhone 拍的 HEVC 编码 `.mov` 在电脑浏览器里放不了，建议先转成 H.264 的 mp4。
- **B 站链接**：更长的视频建议传到 B 站，再把视频页链接（或 BV 号）贴进来，前台嵌入 B 站播放器，不占服务器空间和流量。`b23.tv` 短链接需要先在浏览器打开，复制地址栏里的完整链接。B 站视频的封面需要自己传一张。
- 上传上限在 `application.yml` 的 `app.upload.max-size` 和 `spring.servlet.multipart`，Docker 部署时 `frontend/nginx.conf` 的 `client_max_body_size` 也要一起改。

### 手账编辑器怎么用

1. 后台 → 猫咪日记 → 写日记（填日期、标题、正文、照片）→ "保存并去手账排版"。
2. 编辑器会自动生成一个初始版式（拍立得 + 胶带 + 标题 + 日期印章 + 贴纸），在左侧选素材点一下就加到页面中间。
3. 拖动移动、拖四角缩放、拖上方小箭头旋转；右侧面板可改字号、字体、颜色、图层。`Ctrl+Z` 撤销，`Ctrl+Shift+Z` 重做，`Delete` 删除。
4. "预览"看到的就是前台效果；"保存并发表"后前台立刻可见。
5. 没做手账版式的日记，前台会用默认版式展示；页面里没排进正文时，前台会在手账页下方自动补上日记正文。

### 换成你自己的照片

后台 → 照片墙 → 添加照片（可写"翻到背面的手写记录"）。日记里的照片在"写日记"里上传。
占位插画只是为了让你一打开就有内容看，全部可以在后台替换；
它们由 `scripts/gen-art.mjs` 生成，放在 `backend/src/main/resources/seed/`，首次启动时拷到 `backend/uploads/seed/`。

## 生产构建

```bash
cd backend && mvn -DskipTests package     # → backend/target/cat-scrapbook-server.jar
cd frontend && npm run build              # 类型检查 + 打包 → frontend/dist/
java -jar backend/target/cat-scrapbook-server.jar --spring.profiles.active=prod
```

生产环境需要提供环境变量：`DB_HOST` `DB_PORT` `DB_NAME` `DB_USER` `DB_PASSWORD` `ADMIN_PASSWORD_HASH`（必填）`UPLOAD_DIR`（可选）。
建表由 `schema.sql` 在启动时自动完成（`CREATE TABLE IF NOT EXISTS`）。

### Docker Compose 一键部署

```bash
ADMIN_PASSWORD_HASH=<新密码的 SHA-256> docker compose up -d --build
```

启动后访问 <http://localhost>（Nginx 同时托管前端静态文件并反向代理 `/api` 与 `/uploads`）。
上传的文件持久化在命名卷 `uploads` 中。

> 注意：本次开发环境中没有安装 Docker，`docker-compose.yml`、两个 `Dockerfile` 和 `frontend/nginx.conf` 是按标准写法编写的，**尚未在真机上实际跑过**，首次部署请留意构建日志。

## API 速览

统一响应 `{ code, message, data }`，`code = 0` 表示成功。后台接口都需要请求头 `X-Admin-Token`（登录接口除外）。

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/home` `/api/profile` | 首页聚合数据、猫咪资料 |
| GET | `/api/diary?page&size&year` `/api/diary/{id}` `/api/diary/years` | 已发表日记 |
| POST | `/api/diary/{id}/like` `/api/photos/{id}/like` | 猫爪点赞 |
| GET | `/api/photos` `/api/memories` `/api/memories/random` `/api/stickers` | 照片、纪念、贴纸 |
| GET / POST | `/api/guestbook` | 已审核留言 / 投信 |
| POST | `/api/admin/auth/login` | 登录，返回 token |
| POST | `/api/admin/upload` | 上传图片 / 视频（表单字段 `file`） |
| CRUD | `/api/admin/diary` `/api/admin/photos` `/api/admin/memories` `/api/admin/stickers` `/api/admin/guestbook` `/api/admin/profile` | 后台管理 |
| PUT | `/api/admin/diary/{id}/layout` | 保存手账布局 `{ layoutJson, preview }` |
| PATCH | `/api/admin/diary/{id}/publish?value=` | 发表 / 撤回 |

## 第一版没做的（按设计文档的取舍）

Redis、微服务、多用户权限、对象存储、AI 服务都没引入；前后端都还没有自动化测试。这些都可以在现有结构上继续加。

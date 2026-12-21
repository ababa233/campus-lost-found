# 校园失物招领平台（Campus Lost & Found）

> JavaEE 企业级开发 · 期末项目 · Spring Boot 4.1.1 + Java 21 + MySQL 8 + Vue 3 前后端分离

面向高校师生的校园失物招领平台：失主发布「寻物启事」，拾得者登记「失物招领」，
系统提供组合检索、认领验证、状态流转、智能配对、热力统计与校园地图，
帮助物品尽快回到主人手中。

## 一、技术栈

| 层次 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 4.1.1（Spring MVC + Spring Data JPA） |
| 运行环境 | Java 21（JDK 21 LTS） |
| 构建工具 | Maven 3.9+ |
| 数据库 | MySQL 8.0（utf8mb4） |
| 安全认证 | Spring Security 7 + JWT（jjwt 0.12.6）+ BCrypt |
| 前端 | Vue 3 + Vite 6 + Vue Router 4 |
| 组件与请求 | Element Plus + Axios |
| 可视化 | ECharts 5.6 + Leaflet 1.9 + qrcode |
| 校验 | Jakarta Bean Validation |

## 二、前后端分离架构

```
┌──────────────────────────┐        ┌───────────────────────────┐        ┌──────────────┐
│  frontend/  Vue 3 SPA    │  /api  │ backend/ Spring Boot REST │  JPA   │ MySQL 8      │
│  Vite :5173              │ ─────► │ :8080                     │ ─────► │ campus_lost_ │
│  Element Plus / Axios    │  JWT   │ Controller→Service→Repo   │        │ found        │
│  ECharts / Leaflet       │ ◄───── │ JWT Filter / Security     │ ◄───── │              │
└──────────────────────────┘  JSON  └───────────────────────────┘        └──────────────┘
```

- 前端只通过 `/api/**` 的 RESTful JSON 接口获取与提交数据，不包含任何服务端模板；
- 后端分层：`controller`（REST 接口）、`service`（业务规则/事务）、`repository`（数据访问）、
  `entity`（实体）、`dto`（视图/表单对象）、`config`（安全、异常、初始化）、`security`（JWT）；
- 认证方式为无状态 JWT：登录后前端把 token 放入 `localStorage`，Axios 拦截器在请求头
  自动附加 `Authorization: Bearer <token>`；前端路由守卫与后端角色校验共同控制权限。

## 三、工程结构

```
campus-lost-found/
├── backend/                                  Spring Boot 后端（Maven）
│   ├── pom.xml
│   └── src/main
│       ├── java/com/campus/lostfound
│       │   ├── controller/    AuthController、ApiController、ApiCategoryController、ApiAdminController
│       │   ├── service/       ItemService、UserService、MatchService、HeatmapService、CategoryService
│       │   ├── repository/    ItemRepository、UserRepository、CategoryRepository、ItemEventRepository
│       │   ├── entity/        Item、Category、ItemEvent、AppUser、Role
│       │   ├── dto/           ItemForm、ItemView、ItemQuery、PageResponse、LoginRequest、CategoryForm …
│       │   ├── config/        SecurityConfig、DataInitializer、GlobalExceptionHandler
│       │   └── security/      JwtService、JwtAuthenticationFilter
│       └── resources/application.yml
├── frontend/                                 Vue 3 前端（Vite）
│   ├── package.json
│   ├── vite.config.js                        /api 代理到 8080 + 构建配置
│   ├── public/img/                           物品照片与校园地图
│   └── src
│       ├── api/          http.js、index.js（Axios 实例与接口封装）
│       ├── stores/       auth.js（token、用户信息）
│       ├── layouts/      UserLayout.vue、AdminLayout.vue
│       ├── views/        Login、Register、ForgotPassword、用户端、管理端
│       ├── router.js     前端路由与权限守卫
│       └── styles/main.css
├── sql/schema.sql                            MySQL 8 建库建表与分类初始化脚本
├── docs/                                     实验报告与各版本界面截图
├── start.bat / stop.bat / run-dev.bat        一键启动、停止、开发模式
├── README.md
└── .gitignore
```

## 四、数据库初始化

1. 启动本地 MySQL 8 服务（Windows 服务名 `MySQL80`）。
2. 创建数据库（或直接执行 `sql/schema.sql`，脚本包含建库、建表与分类初始化）：

```sql
CREATE DATABASE IF NOT EXISTS campus_lost_found
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

3. 修改 `backend/src/main/resources/application.yml` 中的数据库账号密码（默认 `root/123456`）。
4. 首次启动后端时，JPA（`ddl-auto: update`）自动建表；`DataInitializer` 写入：
   - 6 个物品分类、12 条演示失物招领信息；
   - 默认管理员账号与演示普通用户账号。

**核心数据表**：`app_user`（账号）、`category`（分类）、`item`（失物招领信息，外键关联分类）、
`item_event`（发布/更新/认领/状态变更时间线）。

## 五、启动方式

### 方式一：一键启动（课堂演示推荐）

双击根目录 `start.bat`：脚本会检查 JDK/MySQL，必要时构建后端 jar、安装前端依赖，
然后分别启动后端（8080）与前端（5173）。启动完成后访问：

**<http://localhost:5173>**

停止服务双击 `stop.bat`（结束 8080 与 5173 端口进程）。

### 方式二：手动启动

```bash
# 1) 后端（新窗口）
cd backend
mvn spring-boot:run

# 2) 前端（新窗口）
cd frontend
npm install
npm run dev
```

前端开发服务器会把 `/api` 代理到 `http://127.0.0.1:8080`。

### 方式三：生产构建

```bash
cd frontend
npm run build          # 生成 frontend/dist
npm run preview        # 本地预览（仍需后端运行在同一台机器的 8080）
cd ../backend
mvn clean package -DskipTests
java -jar target/campus-lost-found-0.0.1-SNAPSHOT.jar
```

> 本机演示脚本使用 `D:\deepseek工作区\tools\` 下的 JDK 21、Maven、Node.js，
> 换电脑时修改 `start.bat` 顶部的 `JAVA_HOME`、`MAVEN_BIN`、`NODE_HOME` 路径即可。

## 六、默认测试账号

| 角色 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `Admin@123456` | 管理员入口 `/admin/login` |
| 普通用户 | `student` | `Student@123456` | 用户入口 `/login`，安全问题「我的第一所学校是？」→「示例大学」 |

- 用户端注册入口：`/register`；找回密码入口：`/forgot-password`。
- 普通用户访问 `/admin` 或 `/api/admin/**` 返回 403；管理员接口需要 `ADMIN` 角色。
- 管理员后台可管理信息、用户（启用/停用）与分类。

## 七、功能清单

| 模块 | 路由（前端） | 对应 API | 说明 |
| --- | --- | --- | --- |
| 用户注册/登录 | `/register`、`/login` | `POST /api/auth/register`、`POST /api/auth/login` | 密码 BCrypt 存储，登录返回 JWT |
| 找回密码 | `/forgot-password` | `POST /api/auth/forgot-password` | 账号/邮箱 + 安全问题答案验证后重置 |
| 工作台 | `/` | `GET /api/stats`、`GET /api/items` | 统计卡片 + ECharts 分类分布 + 最新发布 |
| 失物招领列表 | `/items` | `GET /api/items` | 关键词/类型/状态/分类组合查询 + MySQL 分页 |
| 详情/认领/状态 | `/items/:id` | `GET /api/items/{id}`、`POST /api/items/{id}/claim`、`POST /api/items/{id}/status` | 认领验证、状态流转、时间线、二维码 |
| 发布/编辑 | `/items/new`、`/items/:id/edit` | `POST /api/items`、`PUT /api/items/{id}` | 表单校验、内置图库选择 |
| 智能配对 | `/matches` | `GET /api/matches`、`GET /api/items/{id}/matches` | 分类 28 + 文本 40 + 地点 22 + 时间 10 加权评分 |
| 热力看板 | `/heatmap` | `GET /api/zones` | ECharts 堆叠柱状图 + 区域排行 |
| 校园地图 | `/map` | `GET /api/zones` | Leaflet CRS.Simple 加载本地校园图片 |
| 管理后台 | `/admin`、`/admin/items`、`/admin/users`、`/admin/categories` | `/api/admin/dashboard`、`/api/admin/users`、`/api/categories` | 信息管理、用户启用/停用、分类 CRUD |

技术要点：配对算法为纯 Java 实现，中文按 2-gram 切分后用 Jaccard 系数衡量相似度，
无需外部 AI 服务；图片与地图底图均放在前端 `public/img/`，不依赖外网 CDN。

## 八、REST API 说明

所有接口前缀 `/api`。除 `/api/auth/**` 与 `/api/ping` 外，需要请求头：

```
Authorization: Bearer <登录返回的 token>
```

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 公开 | 注册普通用户 |
| POST | `/api/auth/login` | 公开 | 登录并返回 JWT |
| POST | `/api/auth/forgot-password` | 公开 | 安全问题验证后重置密码 |
| GET | `/api/auth/me` | 登录 | 当前用户信息 |
| GET | `/api/items` | 登录 | 关键词/类型/状态/分类 + page/size 分页查询 |
| GET | `/api/items/{id}` | 登录 | 详情（累加浏览量） |
| POST / PUT / DELETE | `/api/items`、`/api/items/{id}` | 登录 | 失物信息增删改 |
| POST | `/api/items/{id}/claim` | 登录 | 认领验证 |
| POST | `/api/items/{id}/status` | 登录 | 状态流转 |
| GET | `/api/items/{id}/timeline` | 登录 | 事件时间线 |
| GET | `/api/items/{id}/matches` | 登录 | 单条信息智能配对 |
| GET | `/api/stats`、`/api/zones`、`/api/matches` | 登录 | 统计、区域热度、配对总览 |
| GET / POST / PUT / DELETE | `/api/categories`、`/api/categories/{id}` | 读登录 / 写管理员 | 分类维护 |
| GET | `/api/admin/users`、`/api/admin/dashboard` | 管理员 | 用户与后台统计 |
| POST | `/api/admin/users/{id}/toggle` | 管理员 | 启用/停用普通用户 |
| GET | `/swagger-ui.html` / `/v3/api-docs` | 公开 | OpenAPI 接口文档 |

## 九、Git 与提交记录

- 远程仓库：<https://github.com/ababa233/campus-lost-found>
- 本地使用 Git 管理，`.gitignore` 已过滤 `target/`、`node_modules/`、`backup/`、`tmp/` 等构建产物；
- 分阶段提交记录可用 `git log --oneline` 或 GitHub 仓库提交页查看（用户认证、前后端分离、
  Vue 前端、文档与脚本等阶段性提交）。

## 十、评分点对应

| 评分项 | 对应实现 |
| --- | --- |
| 工程规范与 Maven | `backend/`（Spring Boot 4.1.1 + Java 21 + Maven 分层）+ `frontend/`（Vue 3 + Vite）+ `sql/schema.sql` |
| README 与 Git | 本 README、`.gitignore`、GitHub 远程仓库与多次阶段性提交 |
| 核心业务闭环 | 注册/登录 → 发布 → 检索 → 认领验证 → 状态流转 → 归还；多表联动 `category/item/item_event/app_user` |
| 前端交互 | Element Plus 表单校验、消息提示、加载状态、路由守卫、错误反馈 |
| 进阶 1 RBAC | JWT + Spring Security 角色校验 + Vue 路由守卫 + `/api/admin/**` 防越权 |
| 进阶 2 搜索分页 | 关键词模糊查询 + 四个条件组合筛选 + Spring Data `Pageable` 真实分页 + Element Plus 分页器 |
| 进阶 4 数据可视化 | 工作台分类分布柱状图、热力图堆叠柱状图（ECharts）与 Leaflet 校园地图 |
| 进阶 5 特色业务 | 2-gram + Jaccard 智能配对、认领验证、事件时间线、热力区域统计 |

## 十一、界面截图

| 用户端工作台 | 失物招领列表 |
| --- | --- |
| ![工作台](docs/shots/v16/04-dashboard.png) | ![列表](docs/shots/v16/05-items.png) |

| 信息详情 | 管理控制台 |
| --- | --- |
| ![详情](docs/shots/v16/06-item-detail.png) | ![管理台](docs/shots/v16/11-admin-dashboard.png) |

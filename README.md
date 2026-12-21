# 校园失物招领平台（Campus Lost & Found）

> 课程期中项目 · Spring Boot 4.1.1 + Java 21 + MySQL 8 + Thymeleaf

一个面向校园师生的失物招领信息服务：失主发布「寻物启事」，拾得者登记「失物招领」，
平台按物品分类、地点、状态统一管理，帮助物品尽快回到主人手中。

---

## 一、技术栈

| 层次 | 技术 |
| --- | --- |
| 构建工具 | Maven 3.9+ |
| 运行环境 | Java 21 |
| 应用框架 | Spring Boot 4.1.1（Spring MVC + Spring Data JPA） |
| 数据库 | MySQL 8.0 |
| 模板引擎 | Thymeleaf |
| 校验 | Jakarta Bean Validation（spring-boot-starter-validation） |
| 安全 | Spring Security 7（spring-boot-starter-security） |
| 前端 | 原生 HTML / CSS / JavaScript（无外网 CDN 依赖） |

### 第三方组件（v1.2）

| 组件 | 版本 | 许可证 | 用途 | 集成方式 |
| --- | --- | --- | --- | --- |
| [Apache ECharts](https://github.com/apache/echarts) | 5.6.0 | Apache-2.0 | 热力图页面的区域对比柱状图 | 本地 `static/js/echarts.min.js` |
| [springdoc-openapi](https://github.com/springdoc/springdoc-openapi) | 3.2.0 | Apache-2.0 | `/swagger-ui.html` 接口文档（3.x 对应 Spring Boot 4.1） | Maven 依赖 |
| [ZXing](https://github.com/zxing/zxing) | 3.5.4 | Apache-2.0 | 为每条信息生成二维码，支持线下张贴 | Maven 依赖 |
| [Lucide Icons](https://github.com/lucide-icons/lucide) | 最新 sprite | ISC | 图表、二维码等新增图标 | 本地 `static/img/lucide-sprite.svg`（2019 个图标） |
| [Leaflet](https://github.com/Leaflet/Leaflet) | 1.9.4 | BSD-2-Clause | 校园地图打点与交互 | 本地 `static/lib/leaflet/`，用 `CRS.Simple` 加载本地校园图，不依赖在线瓦片 |

> 四个组件均本地打包，不依赖任何外部 CDN，断网环境可完整演示。
> 二维码与图表均由服务端/本地资源提供，答辩时不担心教室网络。

## 二、工程结构

```
campus-lost-found
├── pom.xml                          Maven 依赖与构建配置
├── sql/schema.sql                   数据库建表脚本（与 JPA 表结构一致）
└── src/main
    ├── java/com/campus/lostfound
    │   ├── CampusLostFoundApplication.java   启动类
    │   ├── controller/      ItemController、CategoryController、HomeController
    │   ├── service/         ItemService、CategoryService、DashboardStats
    │   ├── repository/      ItemRepository、CategoryRepository（Spring Data JPA）
    │   ├── entity/          Item、Category、ItemType、ItemStatus
    │   ├── dto/             ItemForm（表单）、ItemQuery（查询条件）
    │   ├── config/          DataInitializer（首次启动写入演示数据）
    │   └── exception/       BusinessException、NotFoundException
    └── resources
        ├── application.yml  数据源、JPA、Thymeleaf 配置
        ├── templates/       index、items/、categories/、fragments/、error
        └── static/          css/app.css、js/app.js
```

## 三、环境准备

1. 安装 **JDK 21**，并设置 `JAVA_HOME`。
2. 安装 **MySQL 8.0**，确保服务已启动（默认端口 3306）。
3. 创建数据库：

```sql
CREATE DATABASE campus_lost_found
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

> 也可直接执行 `sql/schema.sql` 一次性完成建库、建表与分类初始化。

4. 修改 `src/main/resources/application.yml` 中的数据库账号密码：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_lost_found?...
    username: root
    password: 你的密码
```

## 四、启动方式

### 方式一：双击脚本（课堂演示推荐）

| 脚本 | 作用 |
| --- | --- |
| `start.bat` | 检查 JDK、启动 MySQL 服务、缺失 jar 时自动打包，然后运行应用 |
| `stop.bat` | 结束占用 8080 端口的 Java 进程 |
| `run-dev.bat` | 开发模式（`mvn spring-boot:run`），改代码后重新运行即可生效 |

脚本顶部写死了当前机器的 JDK / Maven 路径，换电脑时用记事本改这两行即可：

```bat
set "JAVA_HOME=D:\deepseek工作区\tools\jdk21\jdk-21.0.13.0.2+1"
set "MAVEN_BIN=D:\deepseek工作区\tools\maven\apache-maven-3.9.16\bin"
```

### 方式二：命令行启动

```bash
# 1) 直接运行（开发时常用）
mvn spring-boot:run

# 2) 打包后运行（演示时更稳定）
mvn clean package -DskipTests
java -Dfile.encoding=UTF-8 -jar target/campus-lost-found-0.0.1-SNAPSHOT.jar
```

启动成功后访问：<http://localhost:8080>

> 看到日志 `Started CampusLostFoundApplication in x.x seconds` 即启动完成。
> 首次启动会自动建表（`spring.jpa.hibernate.ddl-auto=update`），
> 并在数据库为空时写入 6 个分类与 12 条演示信息。
> 启动后会自动创建默认管理员账号：`admin` / `Admin@123456`，请使用 `/admin/login` 登录管理后台。

## 五、功能清单

### 用户端与管理后台（v1.5）

| 入口 | 路由 | 说明 |
| --- | --- | --- |
| 用户登录 | `GET /login` | 用户端登录页，必须具备普通用户账号与密码 |
| 用户注册 | `GET /register` → `POST /register` | 用户名、显示名、邮箱、密码与找回密码安全问题 |
| 找回密码 | `GET /forgot-password` → `POST /forgot-password` | 通过账号或邮箱 + 安全问题答案验证后设置新密码 |
| 管理员登录 | `GET /admin/login` | 管理后台专用登录入口，仅管理员账号可进入 |
| 管理控制台 | `GET /admin` | 用户数、信息统计、最新信息与最新注册用户 |
| 信息管理 | `GET /admin/items` | 管理员查询、调整状态、删除失物信息 |
| 用户管理 | `GET /admin/users` | 查看账号，启用/停用普通用户 |
| 分类管理 | `GET /admin/categories` | 管理员新增、编辑、删除分类 |

- 默认管理员账号：`admin` / `Admin@123456`（首次启动由 `DataInitializer` 创建，仅用于课程演示，部署前请修改）。
- 演示用户账号：`student` / `Student@123456`（安全问题：我的第一所学校是？答案：示例大学）；也可通过注册页创建新账号。
- 用户端除 `/login`、`/register`、`/forgot-password` 与静态资源外，所有页面均需要登录。
- 管理后台 `/admin/**` 需要 `ADMIN` 角色；普通用户直接访问会返回 403。
- 密码与安全问题答案均使用 BCrypt 加密存储；新增/删除/状态变更等表单带 CSRF 保护。

### 失物招领信息（核心业务）

| 操作 | 路由 | 说明 |
| --- | --- | --- |
| 查询列表 | `GET /items` | 关键词 + 类型 + 状态 + 分类组合筛选，分页展示 |
| 查看详情 | `GET /items/{id}` | 展示完整信息，同时累加浏览次数 |
| 新增表单 | `GET /items/new` | 表单页（含服务端校验） |
| 新增提交 | `POST /items` | 保存到 MySQL，成功后跳转详情页 |
| 编辑表单 | `GET /items/{id}/edit` | 回显原有数据 |
| 修改提交 | `POST /items/{id}` | 更新记录 |
| 删除 | `POST /items/{id}/delete` | 二次确认后删除 |
| 状态流转 | `POST /items/{id}/status` | 待认领 → 认领中 → 已归还 |

### 分类管理

| 操作 | 路由 |
| --- | --- |
| 列表 | `GET /categories` |
| 新建 | `GET /categories/new` → `POST /categories` |
| 编辑 | `GET /categories/{id}/edit` → `POST /categories/{id}` |
| 删除 | `POST /categories/{id}/delete`（存在关联信息时禁止删除） |

### 工作台

- `GET /`：信息总数、待认领、已归还、近 7 天新增统计，分类分布图与最新发布列表。
- `GET /about`：项目技术栈与业务流程说明。

### 创新模块（v1.1）

| 模块 | 路由 | 说明 |
| --- | --- | --- |
| 智能配对 | `GET /matches` | 按「分类 28 + 特征 40 + 地点 22 + 时间 10」四维打分，为每条寻物启事给出 Top3 候选与匹配理由 |
| 认领验证 | `POST /items/{id}/claim` | 回答发布者设置的验证问题后才能认领；未认领时手机号显示为 `137****3403` |
| 事件时间线 | `GET /items/{id}` | `item_event` 表记录发布 / 更新 / 认领 / 状态变更，详情页按时间倒序展示 |
| 失物热力图 | `GET /heatmap` | 把自由文本地点归并到 9 个校园区域，按记录数分级着色，点击可下钻筛选 |
| 校园地图 | `GET /map` | 在杨林校区区域图上按坐标打点，标记显示该区域记录数，点击弹出摘要并可跳转筛选 |
| 物品照片 | 列表 / 详情 | 每条信息可配实物照片，列表显示 16:10 封面，详情页显示大图，点击可看原图 |

技术要点：配对算法为纯 Java 实现，中文按 2-gram 切分后用 Jaccard 系数衡量相似度，并对相邻 gram 做去重叠处理，无需任何分词库或外部 AI 服务。

### 物品照片（v1.4）

- 数据库字段：`item.image_url`（VARCHAR 200，可空）
- 内置图库：`src/main/resources/static/img/items/` 下 11 张实物照片，发布/编辑页可一键选用
- 图片来源：Pexels 免费图库（Pexels License，可免费商用），已统一裁剪为 800×600、质量 82
- 无照片的记录自动回退为分类 Emoji 图标，不影响原有布局

### 组件与接口（v1.2）

| 能力 | 入口 | 说明 |
| --- | --- | --- |
| 信息二维码 | `GET /items/{id}/qrcode` | ZXing 生成的 PNG，内容为该信息详情页地址，可打印张贴 |
| 区域对比图表 | `GET /heatmap` | ECharts 堆叠柱状图，区分寻物与招领 |
| 接口文档 | `GET /swagger-ui.html` | springdoc-openapi 自动生成，含全部 JSON 接口 |
| OpenAPI 描述 | `GET /v3/api-docs` | 标准 OpenAPI 3.1 JSON，可被 Postman / Apifox 导入 |

**REST 接口一览**

> 除 `/api/ping` 外，REST 接口均需要登录后访问（随浏览器会话或登录后的 Cookie）。

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/ping` | 健康检查 |
| GET | `/api/items` | 分页查询，支持 keyword / type / status / categoryId / page / size |
| GET | `/api/items/{id}` | 单条详情（联系方式已打码） |
| GET | `/api/items/{id}/matches` | 该信息的智能配对结果 |
| GET | `/api/stats` | 工作台统计 |
| GET | `/api/zones` | 校园区域热力统计 |

## 六、数据库设计

**category（物品分类）**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键，自增 |
| name | VARCHAR(20) UNIQUE | 分类名称 |
| icon | VARCHAR(8) | 图标（Emoji） |
| description | VARCHAR(100) | 分类说明 |
| sort_order | INT | 显示排序 |
| created_at | DATETIME | 创建时间 |

**item（失物招领信息）**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键，自增 |
| title | VARCHAR(60) | 物品名称 |
| type | ENUM | LOST 寻物 / FOUND 招领 |
| status | ENUM | OPEN / CLAIMED / RETURNED |
| category_id | BIGINT FK | 所属分类 |
| location | VARCHAR(80) | 丢失 / 拾得地点 |
| event_date | DATETIME | 丢失 / 拾得时间 |
| description | VARCHAR(500) | 详细描述 |
| contact_name | VARCHAR(30) | 联系人 |
| contact_phone | VARCHAR(20) | 联系电话 |
| verify_question | VARCHAR(60) | 认领验证问题（可空） |
| verify_answer | VARCHAR(60) | 认领验证答案（可空） |
| view_count | INT | 浏览次数 |
| created_at / updated_at | DATETIME | 审计时间 |

**item_event（处理轨迹，v1.1 新增）**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键，自增 |
| item_id | BIGINT FK | 关联 item |
| type | ENUM | CREATED / UPDATED / CLAIM / STATUS |
| note | VARCHAR(200) | 事件说明 |
| created_at | DATETIME | 事件发生时间 |

**app_user（账号，v1.5 新增）**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PK | 主键，自增 |
| username | VARCHAR(30) UNIQUE | 登录用户名 |
| password | VARCHAR(100) | BCrypt 密码哈希 |
| display_name | VARCHAR(30) | 显示名称 |
| email | VARCHAR(100) UNIQUE | 邮箱，用于找回密码定位账号 |
| role | ENUM('USER','ADMIN') | 角色 |
| enabled | TINYINT(1) | 是否启用 |
| security_question | VARCHAR(255) | 找回密码安全问题 |
| security_answer | VARCHAR(100) | BCrypt 安全问题答案哈希 |
| created_at | DATETIME | 注册时间 |

## 七、常见问题

| 问题 | 处理方式 |
| --- | --- |
| 启动报 `Access denied for user` | 检查 `application.yml` 中的用户名和密码 |
| 启动报 `Unknown database` | 先执行 `CREATE DATABASE campus_lost_found` |
| 页面中文乱码 | 确认数据库为 `utf8mb4`，连接串包含 `characterEncoding=UTF-8` |
| 端口 8080 被占用 | 修改 `application.yml` 中 `server.port` |
| 想清空演示数据 | 删除数据库后重启应用，会自动建表并写入 12 条演示数据 |
| 智能配对没有候选 | 需要同时存在「寻物启事」与「失物招领」记录，且得分 ≥ 35 才会展示 |

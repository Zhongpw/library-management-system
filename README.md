# 图书管理系统（Library Management System）

## 1. 项目介绍

本项目是一个基于 **Vue 3 + Spring Boot 3 + MySQL 8.0** 的前后端分离图书管理系统，作为大学课程设计使用。系统面向管理员和普通读者两类用户，提供图书管理、读者管理、借阅归还、借阅记录查询、首页数据统计与图表展示等功能。

设计原则：结构清晰、简单实用、真实调用后端接口、数据全部来自 MySQL 数据库，不使用写死的假数据。

系统访问地址：`http://localhost:5173`

## 2. 技术栈

### 前端

| 技术 | 版本 | 说明 |
|---|---|---|
| Vue | 3.5.13 | 组合式 API 前端框架 |
| Vite | 5.4.11 | 前端构建与开发服务器 |
| Vue Router | 4.5.0 | 路由与登录/角色守卫 |
| Pinia | 2.3.0 | 登录状态与用户信息管理 |
| Element Plus | 2.9.1 | UI 组件库 |
| @element-plus/icons-vue | 2.3.1 | 图标组件 |
| ECharts | 5.5.1 | 首页统计图表（分类柱状图、借阅状态环形图） |
| Axios | 1.7.9 | HTTP 请求统一封装 |

### 后端

| 技术 | 版本 | 说明 |
|---|---|---|
| Java | 17 | 开发运行环境 |
| Spring Boot | 3.2.5 | 后端框架 |
| MyBatis-Plus | 3.5.7 | ORM 与分页插件 |
| MySQL | 8.0 | 关系型数据库 |
| Maven | 3.9.9 | 项目构建 |
| jjwt | 0.11.5 | JWT 登录令牌 |
| spring-security-crypto | - | BCrypt 密码加密 |
| spring-boot-starter-validation | - | 请求参数校验 |

### 运行环境（本机实测）

- Node.js v22.23.2 / npm 10.9.8
- OpenJDK 17.0.2
- MySQL 8.0.45
- Windows PowerShell 7

## 3. 项目目录结构

```text
LibreSystem/
├── README.md                       项目说明文档
├── .gitignore
├── database/
│   └── library.sql                 建库、建表、索引/外键/CHECK 约束与初始测试数据
├── docs/
│   └── 前后端接口联调报告.md         前后端接口联调记录
├── scripts/
│   ├── start-mysql.ps1             启动项目内便携式 MySQL（可选）
│   ├── start-backend.ps1           启动 Spring Boot 后端
│   └── start-frontend.ps1          启动 Vue 前端开发服务器
├── library-backend/                Spring Boot 后端工程
│   ├── pom.xml
│   └── src/main/
│       ├── resources/application.yml
│       └── java/com/example/library/
│           ├── LibraryApplication.java
│           ├── annotation/RequireAdmin.java
│           ├── common/             统一返回 Result、分页 PageResult、JWT、全局异常
│           ├── config/             CORS、拦截器注册、分页插件、密码加密器
│           ├── controller/         认证、图书、读者、借阅记录、首页统计、健康检查
│           ├── dto/                请求参数对象及校验注解
│           ├── entity/             Book、Reader、BorrowRecord、SysUser
│           ├── interceptor/        AuthInterceptor 登录与管理员权限校验
│           ├── mapper/             MyBatis-Plus Mapper 与统计查询
│           ├── service/            业务接口与实现
│           └── vo/                 登录、用户信息、借阅记录、首页统计返回对象
└── library-frontend/               Vue 3 前端工程
    ├── package.json
    ├── vite.config.js              开发端口 5173 与 /api 代理
    ├── .env.development            VITE_API_BASE_URL=/api
    ├── .env.production             生产环境接口地址
    └── src/
        ├── main.js                 应用入口，Element Plus 中文语言包
        ├── App.vue
        ├── api/                    auth/book/reader/borrow/dashboard/system 接口封装
        ├── layout/MainLayout.vue   固定侧边栏、顶部导航、响应式折叠
        ├── router/index.js         路由与登录/角色守卫
        ├── stores/auth.js          Pinia 登录状态存储
        ├── styles/main.css         全局蓝白主题与响应式样式
        ├── utils/
        │   ├── auth.js             Token 与用户信息本地存储
        │   ├── request.js          Axios 实例、Token 注入、错误统一处理
        │   └── format.js           日期与价格格式化
        └── views/
            ├── LoginView.vue       登录页
            ├── DashboardView.vue   首页统计与图表
            ├── BookListView.vue    图书管理
            ├── ReaderListView.vue  读者管理
            ├── BorrowManageView.vue 借阅管理
            ├── BorrowRecordView.vue 借阅记录
            └── ProfileView.vue     个人信息
```

> `.tools/` 为项目中可选的便携式 JDK、Maven、MySQL、npm 缓存等本地环境目录，已被 `.gitignore` 忽略；如果使用本机已安装的环境，可以不使用该目录。

## 4. 环境要求

- JDK 17 及以上
- Maven 3.9 及以上
- Node.js 18 及以上（推荐 20/22）与 npm
- MySQL 8.0 及以上
- 现代浏览器（Chrome / Edge 等）

默认端口：

| 服务 | 端口 |
|---|---:|
| MySQL | 3306 |
| Spring Boot 后端 | 8080 |
| Vite 前端 | 5173 |

数据库默认连接配置位于 `library-backend/src/main/resources/application.yml`，支持通过环境变量覆盖：

| 环境变量 | 默认值 |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `3306` |
| `DB_NAME` | `library_management` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | `123456` |
| `JWT_SECRET` | 默认内置密钥（生产环境请替换） |
| `JWT_EXPIRATION` | `86400000`（24 小时，毫秒） |

## 5. 数据库导入步骤

1. 启动本机 MySQL 8.0（或使用项目内便携式 MySQL）：

   ```powershell
   # 可选：启动项目内便携式 MySQL（前台运行）
   powershell -ExecutionPolicy Bypass -File scripts\start-mysql.ps1
   ```

2. 确认 MySQL 已监听 3306 端口，root 密码为 `123456`（如不同请修改 `application.yml` 或设置 `DB_PASSWORD` 环境变量）。

3. 导入 `database/library.sql`（脚本会自动创建数据库 `library_management`、四张业务表并插入测试数据）：

   ```powershell
   cd D:\AI_Agent+\LibreSystem

   # 使用项目内便携式 MySQL 客户端
   .\.tools\mysql\bin\mysql.exe --protocol=tcp -h 127.0.0.1 -P 3306 -u root -p123456 --default-character-set=utf8mb4 -e "source D:/AI_Agent+/LibreSystem/database/library.sql"

   # 或者使用本机已安装的 mysql 客户端（将路径替换为实际路径）
   mysql.exe --protocol=tcp -h 127.0.0.1 -P 3306 -u root -p123456 --default-character-set=utf8mb4 -e "source D:/AI_Agent+/LibreSystem/database/library.sql"
   ```

4. 导入成功后数据库包含：

   - `sys_user`：2 个系统账号
   - `book`：15 本不同分类的图书
   - `reader`：8 位读者
   - `borrow_record`：5 条借阅记录（借阅中 3 条、已归还 2 条）

> 注意：重复执行 `library.sql` 会删除并重建四张业务表，并恢复初始测试数据。

## 6. 后端启动方法

### 方式一：使用启动脚本（推荐，自动使用项目内便携 JDK/Maven）

```powershell
cd D:\AI_Agent+\LibreSystem
powershell -ExecutionPolicy Bypass -File scripts\start-backend.ps1
```

### 方式二：手动编译并运行 JAR

```powershell
cd D:\AI_Agent+\LibreSystem\library-backend

# 设置 JAVA_HOME 指向 JDK 17（如已配置本机 JDK 可跳过）
$env:JAVA_HOME = "D:\AI_Agent+\LibreSystem\.tools\jdk"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# 编译打包
..\.tools\maven\bin\mvn.cmd -Dmaven.repo.local=..\.tools\m2-repository clean package -DskipTests

# 启动后端
..\.tools\jdk\bin\java.exe -Djava.io.tmpdir=..\.tools\tmp -jar target\library-backend-0.0.1-SNAPSHOT.jar
```

后端启动成功后访问健康检查接口确认数据库连接：

```text
GET http://localhost:8080/api/health
```

正常返回示例：

```json
{"code":200,"message":"操作成功","data":{"service":"library-backend","time":"2026-12-19 23:28:35","database":"UP","bookCount":15,"status":"UP"}}
```

## 7. 前端启动方法

### 方式一：使用启动脚本

```powershell
cd D:\AI_Agent+\LibreSystem
powershell -ExecutionPolicy Bypass -File scripts\start-frontend.ps1
```

脚本会在缺少 `node_modules` 时自动安装依赖，并启动 Vite 开发服务器。

### 方式二：手动启动

```powershell
cd D:\AI_Agent+\LibreSystem\library-frontend
npm install
npm run dev
```

浏览器访问：`http://localhost:5173`

前端开发服务器已配置 `/api` 代理到 `http://localhost:8080`。

### 生产构建

```powershell
cd D:\AI_Agent+\LibreSystem\library-frontend
npm run build
```

构建产物输出到 `library-frontend/dist/`。生产环境接口地址由 `.env.production` 中的 `VITE_API_BASE_URL` 控制（默认 `http://localhost:8080/api`）。

## 8. 默认测试账号

| 角色 | 用户名 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | `admin` | `admin123` | 可管理图书、读者，办理借阅/归还，查看全部借阅记录 |
| 普通用户 | `user` | `user123` | 关联读者王强（R2026003），仅查看图书信息和本人借阅记录 |

密码使用 BCrypt 加密存储，登录成功后返回 JWT Token，前端在后续请求中携带 `Authorization: Bearer <token>`。

## 9. 核心功能介绍

1. **登录与认证**
   - 用户名密码登录、BCrypt 校验、JWT 签发与拦截校验。
   - Token 本地持久化，未登录访问管理页面自动跳转登录页，刷新保持登录状态。
   - 登录失效或 Token 过期时自动清理登录信息并跳转登录页。

2. **系统首页 Dashboard**
   - 真实统计：图书总数量、图书种类数量、读者总人数、当前借阅数量、已归还数量、当前可借阅图书数量。
   - ECharts 图表：图书分类统计（水平柱状图）、借阅状态统计（环形图）。
   - 最近借阅记录、快捷入口、后端与数据库服务状态。

3. **图书管理**
   - 分页列表、按书名/作者关键字搜索、按分类筛选。
   - 管理员新增、编辑、删除图书，表单校验（ISBN、价格、库存等）。
   - 存在未归还记录或借阅历史的图书禁止删除。
   - 普通用户只读查看，隐藏新增/编辑/删除入口。

4. **读者管理（仅管理员）**
   - 读者列表、按编号/姓名/手机号/邮箱本地搜索。
   - 添加、编辑、删除读者，校验编号唯一、性别、手机号、邮箱格式。
   - 存在未归还记录或借阅历史的读者禁止删除。

5. **借阅管理（仅管理员）**
   - 选择读者、选择图书办理借阅；可借库存为 0 的图书不可选择。
   - 借阅时事务内扣减可借库存并生成借阅记录。
   - 借阅中记录分页展示，支持二次确认归还；归还时更新记录状态、归还时间并恢复库存。
   - 防止重复归还、库存不足借阅和可借库存为负数。

6. **借阅记录**
   - 分页查询，支持按读者姓名（管理员）、图书名称、借阅状态筛选。
   - 普通用户只能查看与自己账号关联读者的借阅记录。
   - 管理员可在列表中直接办理归还。

7. **个人信息**
   - 展示当前登录账号的用户名、真实姓名、角色、手机号、创建时间及权限说明。

8. **交互与样式**
   - 蓝白后台管理风格，固定左侧导航栏、顶部导航栏、卡片式布局。
   - 统一按钮、表格、弹窗、分页样式；删除和归还等操作二次确认。
   - Axios 统一封装与错误提示，表格空数据状态、响应式布局以及窄屏侧边栏自动折叠。

## 10. 主要接口清单

除 `POST /api/auth/login`、`GET /api/health` 外，所有 `/api/**` 接口均需携带 `Authorization: Bearer <token>`：

| 方法 | 接口 | 说明 |
|---|---|---|
| POST | `/api/auth/login` | 用户登录 |
| GET | `/api/auth/me` | 当前登录用户信息 |
| GET | `/api/health` | 健康检查 |
| GET | `/api/dashboard/stats` | 首页统计数据与图书分类统计 |
| GET | `/api/books` | 图书分页、搜索与分类筛选 |
| GET | `/api/books/{id}` | 图书详情 |
| POST | `/api/books` | 新增图书（管理员） |
| PUT | `/api/books/{id}` | 修改图书（管理员） |
| DELETE | `/api/books/{id}` | 删除图书（管理员） |
| GET | `/api/readers` | 读者列表（管理员） |
| POST | `/api/readers` | 新增读者（管理员） |
| PUT | `/api/readers/{id}` | 修改读者（管理员） |
| DELETE | `/api/readers/{id}` | 删除读者（管理员） |
| GET | `/api/borrow-records` | 借阅记录分页查询 |
| POST | `/api/borrow-records` | 办理借阅（管理员） |
| POST | `/api/borrow-records/{id}/return` | 办理归还（管理员） |

接口统一返回格式：

```json
{ "code": 200, "message": "操作成功", "data": {} }
```

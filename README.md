# 个人记账（Spring Boot + Vue 全栈示例）

[![CI](https://github.com/8dyhsh48fz-bot/springboot-vue-expense/actions/workflows/ci.yml/badge.svg)](https://github.com/8dyhsh48fz-bot/springboot-vue-expense/actions/workflows/ci.yml)

一个前后端分离的个人记账应用：记录收入与支出，按分类管理，按月查看总收入、总支出、结余和分类汇总（带占比条）。

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.3.5、MyBatis-Plus 3.5.7、MySQL 8 |
| 前端 | Vue 3、Vite 5、axios |
| 测试 | JUnit 5、Mockito（后端 Service 单元测试，Mock 数据访问层，不连数据库） |
| 通信 | REST API，统一返回 `{ code, message, data }`（`code = 0` 表示成功） |

## 功能

- 账目管理：新增、编辑、删除、列表查询；可按月份、类型（收入/支出）、分类筛选
- 分类管理：新增、行内编辑（名称、收支类型、排序）、删除分类；预置餐饮、交通、购物、工资等分类。分类下已有账目时禁止删除，也禁止更改收支类型（只能改名称和排序）
- 月度统计：所选月份的总收入、总支出、结余，以及按分类汇总（支出/收入分开，金额、笔数、占当月总额的百分比条）
- 参数校验与全局异常处理：非法输入返回可读的错误信息和对应的 HTTP 状态码，而不是堆栈

## 目录结构

```text
.
├── backend/                 # Spring Boot 后端
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/example/expense/
│       │   │   ├── controller/  # 接口层：/api/records、/api/categories、/api/stats
│       │   │   ├── service/     # 业务逻辑
│       │   │   ├── mapper/      # MyBatis-Plus 数据访问
│       │   │   ├── entity/      # 数据库表对应的实体
│       │   │   ├── dto/         # 请求/响应对象
│       │   │   ├── common/      # 统一返回 Result、异常处理
│       │   │   └── config/      # 跨域等配置
│       │   └── resources/
│       │       ├── application.yml
│       │       └── db/expense.sql   # 建表 + 种子数据
│       └── test/            # Service 单元测试（JUnit 5 + Mockito）
└── frontend/                # Vue 3 前端（单页应用）
    ├── vite.config.js       # 开发代理：/api -> http://localhost:8080
    └── src/
        ├── App.vue
        ├── components/      # StatsCards、RecordForm
        ├── api/             # axios 封装
        └── utils/           # 本地日期工具（避免时区偏差）
```

## 本地运行

前置条件：JDK 17+、Maven 3.9+、MySQL 8、Node.js 18+。

### 0. 获取代码

```bash
git clone https://github.com/8dyhsh48fz-bot/springboot-vue-expense.git
cd springboot-vue-expense
```

后面的命令都默认在仓库根目录 `springboot-vue-expense/` 下执行（启动后端、前端时再分别进入子目录）。

### 1. 导入数据库

> ⚠️ **警告**：`expense.sql` 里含有 `DROP TABLE IF EXISTS`，**重复执行会删掉已有表并清空里面的全部数据**，然后重建表、重新写入种子数据。已经在用的数据库不要重复导入。

脚本会创建 `expense_db` 数据库、两张表（`category`、`expense_record`），并写入预置分类和 7 条当月示例账目。

macOS / Linux / Windows CMD：

```bash
mysql -u root -p --default-character-set=utf8mb4 < backend/src/main/resources/db/expense.sql
```

Windows PowerShell 不支持 `<` 重定向，请用管道写法：

```powershell
Get-Content -Raw -Encoding UTF8 backend/src/main/resources/db/expense.sql | mysql -u root -p --default-character-set=utf8mb4
```

执行后会提示输入 MySQL 密码（输入时不回显，输完按回车）。

如果提示 `mysql` 不是可识别的命令，说明 MySQL 的 `bin` 目录不在 PATH 里。可以改用图形工具执行脚本：用 MySQL Workbench / DBeaver / Navicat 连接本地 MySQL，打开 `backend/src/main/resources/db/expense.sql` 文件并整段执行，效果相同。

### 2. 启动后端（终端 1）

数据库账号密码通过环境变量传入，不要把真实密码写进配置文件。

> ⚠️ **环境变量仅在当前终端窗口生效，必须在同一个窗口里启动后端。** 在一个窗口里设置、换个窗口启动，等于没设置，会报 `Access denied`。关掉窗口后环境变量也随之失效，下次启动要重新设置。

Windows PowerShell（整段复制到同一个窗口执行，把密码换成你自己的）：

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "你的MySQL密码"
cd backend
mvn spring-boot:run
```

macOS / Linux：

```bash
export DB_USERNAME=root
export DB_PASSWORD=你的MySQL密码
cd backend
mvn spring-boot:run
```

用 IDEA 启动也可以：打开 `backend` 目录，在 Run Configuration 的 **Environment variables** 一栏填 `DB_USERNAME=root;DB_PASSWORD=你的MySQL密码`（多项之间用分号分隔），再运行 `ExpenseApplication` 主类。

如果 MySQL 不在本地默认地址（`localhost:3306`），可用环境变量 `DB_URL` 覆盖整个连接串，例如 PowerShell 里 `$env:DB_URL = "jdbc:mysql://192.168.1.10:3306/expense_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"`，其余步骤不变。

看到日志里出现 `Started ExpenseApplication` 就说明启动成功，后端监听 `http://localhost:8080`。验证接口：直接在浏览器打开 http://localhost:8080/api/stats/monthly ，能看到一段 JSON（`code` 为 0，带当月总收入/总支出）即正常。也可以用命令行：

```bash
curl "http://localhost:8080/api/stats/monthly"
```

注意：Windows PowerShell 5.1 里的 `curl` 是 `Invoke-WebRequest` 的别名，参数不兼容，请改用 `curl.exe "http://localhost:8080/api/stats/monthly"`。

后端单元测试（不需要启动 MySQL）：在 `backend` 目录执行 `mvn test`。

### 3. 启动前端（另开终端 2）

保持后端终端不要关，**另开一个终端窗口**：

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 http://localhost:5173 。成功预期：页面显示当月 7 条示例账目，统计卡片为**总收入 ¥9100.00、总支出 ¥450.50、结余 ¥8649.50**，下方有支出/收入分类汇总和占比条。

开发时前端请求写的是相对路径 `/api/...`，Vite 开发服务器按 `frontend/vite.config.js` 里的 `server.proxy` 配置把 `/api` 转发到后端 `http://localhost:8080`，所以浏览器里不会出现跨域问题。注意这个代理**仅在 `npm run dev` 时生效**；`npm run build` 打包后是静态文件，生产部署时需要由 Nginx 等反向代理把 `/api` 转发到后端服务，前端代码本身不用改。

## 接口一览

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/records?month=2026-01&categoryId=1&type=EXPENSE` | 账目列表（筛选参数都可选；`type` 只能是 `EXPENSE` 或 `INCOME`） |
| GET | `/api/records/{id}` | 账目详情 |
| POST | `/api/records` | 新增账目 |
| PUT | `/api/records/{id}` | 编辑账目 |
| DELETE | `/api/records/{id}` | 删除账目 |
| GET | `/api/categories?type=EXPENSE` | 分类列表（`type` 可选，只能是 `EXPENSE` 或 `INCOME`） |
| GET | `/api/categories/{id}` | 分类详情 |
| POST | `/api/categories` | 新增分类 |
| PUT | `/api/categories/{id}` | 编辑分类（前端分类管理区有行内编辑入口；分类下已有账目时不能更改收支类型，只能改名称和排序） |
| DELETE | `/api/categories/{id}` | 删除分类（有账目时拒绝） |
| GET | `/api/stats/monthly?month=2026-01` | 月度统计（不传 `month` 默认当月） |

新增账目请求示例：

```json
{
  "categoryId": 1,
  "amount": 36.50,
  "recordDate": "2026-01-15",
  "note": "午餐"
}
```

账目的收入/支出类型由所属分类决定，金额始终为正数。金额校验：最多 10 位整数、2 位小数，取值范围 0.01–9999999999.99（与数据库 `DECIMAL(12,2)` 对齐），超出范围会被拒绝并返回可读提示。

响应统一为 `{ code, message, data }`。成功时 HTTP 状态码 200、`code = 0`；失败时 HTTP 状态码与 `code` 一致：`400` 参数校验失败或业务规则拒绝（如删除有账目的分类、金额超限、`type` 不合法），`404` 账目/分类/接口不存在，`409` 数据重复或存在关联冲突，`500` 服务器内部错误（不暴露内部细节）。`message` 是可直接展示给用户的中文提示。

## 常见问题

- **`Access denied for user 'root'@'localhost'`**：数据库密码不对，或环境变量没在启动后端的同一个终端窗口里设置（见上文警告）。确认密码正确，并在同一窗口重新设置 `DB_PASSWORD` 后再启动。
- **`Communications link failure`**：连不上 MySQL。确认 MySQL 服务已启动、端口是 3306；如果改过端口或不在本机，用 `DB_URL` 环境变量覆盖连接串。
- **JDK 版本问题**（如 `invalid target release: 17` 或类文件版本报错）：需要 JDK 17+。运行 `mvn -version` 看它实际用的 Java 版本；不对的话检查 `JAVA_HOME` 是否指向 JDK 17+ 的安装目录，改完重开终端再试。
- **中文分类乱码**：导入 SQL 时带上 `--default-character-set=utf8mb4`（上文命令已包含）；用图形工具导入时确认连接字符集为 utf8mb4。已经乱码的数据需要删表后按正确方式重新导入（注意上文的清数据警告）。
- **8080 / 5173 端口占用**（`Port 8080 was already in use` 或 Vite 提示端口被占用）：先关掉占用端口的旧进程（常见是上次没关的后端/前端终端）；后端也可在 `backend/src/main/resources/application.yml` 里改 `server.port`，但改了要同步改 `frontend/vite.config.js` 里的代理目标端口。前端端口被占时 Vite 会自动换一个端口，以终端输出的地址为准。

## 说明

- 金额使用 `BigDecimal` / `DECIMAL(12,2)`，避免浮点误差。
- 月度统计使用左闭右开区间 `[当月1日, 次月1日)`，不需要处理每月天数不同；缺省月份按 `Asia/Shanghai` 时区取当月。
- 前端日期一律用本地时间格式化（`frontend/src/utils/date.js`），避免 `toISOString()` 的 UTC 转换在凌晨造成日期/月份差一天。
- 本项目为单用户学习示例，未包含登录鉴权；如需多用户，可在账目表上增加 `user_id` 并接入 Spring Security。

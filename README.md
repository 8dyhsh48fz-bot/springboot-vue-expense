# 个人记账（Spring Boot + Vue 全栈示例）

一个前后端分离的个人记账应用：记录收入与支出，按分类管理，按月查看总收入、总支出、结余和分类汇总。

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.3.5、MyBatis-Plus 3.5.7、MySQL 8 |
| 前端 | Vue 3、Vite 5、axios |
| 通信 | REST API，统一返回 `{ code, message, data }`（`code = 0` 表示成功） |

## 功能

- 账目管理：新增、编辑、删除、列表查询；可按月份、类型（收入/支出）、分类筛选
- 分类管理：新增、删除分类（分类下还有账目时禁止删除）；预置餐饮、交通、购物、工资等分类
- 月度统计：当月总收入、总支出、结余，以及按分类汇总（金额 + 笔数）
- 参数校验与全局异常处理：非法输入返回可读的错误信息，而不是堆栈

## 目录结构

```text
.
├── backend/                 # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/expense/
│       │   ├── controller/  # 接口层：/api/records、/api/categories、/api/stats
│       │   ├── service/     # 业务逻辑
│       │   ├── mapper/      # MyBatis-Plus 数据访问
│       │   ├── entity/      # 数据库表对应的实体
│       │   ├── dto/         # 请求/响应对象
│       │   ├── common/      # 统一返回 Result、异常处理
│       │   └── config/      # 跨域等配置
│       └── resources/
│           ├── application.yml
│           └── db/expense.sql   # 建表 + 种子数据
└── frontend/                # Vue 3 前端（单页应用）
    ├── vite.config.js       # 开发代理：/api -> http://localhost:8080
    └── src/
        ├── App.vue
        ├── components/      # StatsCards、RecordForm
        └── api/             # axios 封装
```

## 本地运行

前置条件：JDK 17+、Maven 3.9+、MySQL 8、Node.js 18+。

### 1. 导入数据库

```bash
mysql -u root -p < backend/src/main/resources/db/expense.sql
```

脚本会创建 `expense_db` 数据库、两张表，并写入预置分类和几条当月示例账目。

### 2. 启动后端

数据库账号密码通过环境变量传入，不要把真实密码写进配置文件：

```bash
# Windows PowerShell:
#   $env:DB_USERNAME = "root"; $env:DB_PASSWORD = "你的密码"
# macOS / Linux:
export DB_USERNAME=root
export DB_PASSWORD=你的密码

cd backend
mvn spring-boot:run
```

后端监听 `http://localhost:8080`。可先验证统计接口：

```bash
curl "http://localhost:8080/api/stats/monthly"
```

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173` 即可使用。

开发时前端请求写的是相对路径 `/api/...`，Vite 开发服务器会按 `frontend/vite.config.js` 里的 `server.proxy` 配置，把 `/api` 转发到后端 `http://localhost:8080`，所以浏览器里不会出现跨域问题。

## 接口一览

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/records?month=2026-01&categoryId=1&type=EXPENSE` | 账目列表（筛选参数都可选） |
| GET | `/api/records/{id}` | 账目详情 |
| POST | `/api/records` | 新增账目 |
| PUT | `/api/records/{id}` | 编辑账目 |
| DELETE | `/api/records/{id}` | 删除账目 |
| GET | `/api/categories?type=EXPENSE` | 分类列表 |
| POST | `/api/categories` | 新增分类 |
| PUT | `/api/categories/{id}` | 编辑分类 |
| DELETE | `/api/categories/{id}` | 删除分类（有账目时拒绝） |
| GET | `/api/stats/monthly?month=2026-01` | 月度统计（不传 month 默认当月） |

新增账目请求示例：

```json
{
  "categoryId": 1,
  "amount": 36.50,
  "recordDate": "2026-01-15",
  "note": "午餐"
}
```

账目的收入/支出类型由所属分类决定，金额始终为正数。

## 说明

- 金额使用 `BigDecimal` / `DECIMAL(12,2)`，避免浮点误差。
- 月度统计使用左闭右开区间 `[当月1日, 次月1日)`，不需要处理每月天数不同。
- 本项目为单用户学习示例，未包含登录鉴权；如需多用户，可在账目表上增加 `user_id` 并接入 Spring Security。

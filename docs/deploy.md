# Epilogue Admin 部署说明

本文档用于本地演示、毕业设计答辩环境和 Docker Compose 一键部署。

## 1. 环境要求

- Docker 24+ 与 Docker Compose v2。
- 可用端口：`3306`、`6379`、`5672`、`15672`、`5432`、`18080`、`8088`。
- AI 功能需要配置 `DEEPSEEK_API_KEY` 和 `QWEN_VL_API_KEY`。

## 2. 一键启动

在项目根目录执行：

```bash
export DEEPSEEK_API_KEY=sk-your-deepseek-key
export QWEN_VL_API_KEY=sk-your-qwen-vl-key
docker-compose up --build
```

启动后访问：

| 服务 | 地址 | 说明 |
| --- | --- | --- |
| 前端 | http://localhost:8088 | 管理后台入口 |
| 后端 | http://localhost:18080 | API 服务 |
| Knife4j | http://localhost:18080/doc.html | 接口文档 |
| RabbitMQ 管理台 | http://localhost:15672 | 用户名 `admin`，密码 `admin123` |

默认登录账号：

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| `admin` | `admin123` | 系统管理员 |

## 3. 数据库初始化

Docker Compose 首次启动时会自动执行以下脚本：

| 数据库 | 脚本 | 作用 |
| --- | --- | --- |
| MySQL | `src/main/resources/db/schema.sql` | 初始化业务表、系统表和示例数据 |
| MySQL | `src/main/resources/db/mysql-readonly.sql` | 创建 NL2SQL 只读账号 `epilogue_readonly` |
| PostgreSQL | `src/main/resources/db/pgvector-init.sql` | 初始化 pgvector 扩展和语义缓存表 |

后端主数据源使用 MySQL root 账号执行业务写入；AI 查询执行使用 `DB_READONLY_USERNAME=epilogue_readonly`，只授予 `SELECT` 权限。

## 4. 关键环境变量

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` | Spring 运行环境 |
| `DB_URL` | Compose 内部 MySQL 地址 | 主库连接 |
| `DB_READONLY_URL` | Compose 内部 MySQL 地址 | NL2SQL 只读库连接 |
| `DB_READONLY_USERNAME` | `epilogue_readonly` | 只读账号 |
| `REDIS_HOST` | `redis` | 缓存、Token、限流 |
| `PGVECTOR_HOST` | `pgvector` | 语义缓存向量库 |
| `DEEPSEEK_API_KEY` | `sk-your-api-key` | SQL 生成、数据洞察、Embedding |
| `QWEN_VL_API_KEY` | `sk-your-api-key` | 多模态文件分析 |

## 5. 验证步骤

1. 登录前端：打开 http://localhost:8088，使用 `admin/admin123` 登录。
2. 访问 API 文档：打开 http://localhost:18080/doc.html。
3. 验证 AI 查询：进入“AI 智能查询”，输入“统计每个分类的金额总和”。
4. 验证 SQL 安全：输入带有删除、更新、敏感字段或系统表访问意图的问题，确认系统返回安全拦截。
5. 验证文件分析：进入“AI 文件分析”，上传图片或 PDF，查看 OCR、摘要和工具调用链路。
6. 验证数据大屏：进入“数据大屏”，查看 AI 查询趋势、意图分布、工具状态分布和 Pipeline 日志。

## 6. 答辩截图建议

- 登录页与首页概览。
- AI 智能查询的 Pipeline 进度、Agent 编排、工具调用链、生成 SQL、图表结果。
- SQL 安全拦截失败提示。
- AI 文件分析的 OCR、摘要和后端真实工具调用轨迹。
- 数据大屏的 AI 指标和 Pipeline 日志。
- Knife4j 接口文档页面。

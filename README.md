# Epilogue Admin

> AI 数据管理工作台 — 面向毕业设计展示的智能后台管理系统

## 项目简介

Epilogue Admin 是一个基于 **Spring Boot 3 + Vue 3 + TypeScript** 的全栈后台管理系统，集成 AI 智能查询、文件分析、数据可视化等能力，适合作为毕业设计项目展示。

## 功能特性

- 用户认证与权限管理（JWT + Redis）
- 用户 CRUD、角色分配、状态管理
- AI 自然语言查询（NL2SQL）
- AI 文件分析（图片识别、文档解析）
- 数据大屏可视化
- 操作日志审计
- 文件管理与上传
- 字典管理与参数配置

## 技术架构

```
┌─────────────────────────────────────────────────────────────┐
│                        前端层 (Vue 3)                        │
│  Vue 3 · TypeScript · Element Plus · Pinia · Vue Router    │
│  ECharts · Axios · Vite                                    │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                        网关/代理层                           │
│  Nginx (Docker) / Vite DevServer (本地开发)                 │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                        后端层 (Spring Boot 3)               │
│  Spring Boot 3.5 · MyBatis Plus · Redis · RabbitMQ         │
│  MySQL 8 · PostgreSQL + PGVector · Knife4j 文档            │
└─────────────────────────────────────────────────────────────┘
```

## 技术栈版本

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端 | Java | 17 |
| 后端 | Spring Boot | 3.5.14 |
| 后端 | MyBatis Plus | 3.5.7 |
| 后端 | MySQL | 8.0 |
| 后端 | Redis | 7 |
| 后端 | RabbitMQ | 3 |
| 后端 | PostgreSQL + PGVector | latest |
| 前端 | Vue | 3.4 |
| 前端 | TypeScript | 5.6 |
| 前端 | Element Plus | 2.7 |
| 前端 | Vite | 5.4 |

## 快速启动

### 方式一：Docker Compose 一键启动（推荐）

```bash
# 克隆项目
git clone https://gitee.com/have-a-cup-of-java11/epilogue-admin.git
cd epilogue-admin

# 启动全部服务（MySQL + Redis + RabbitMQ + PGVector + Backend + Frontend）
docker-compose up --build

# 访问前端 http://localhost:8088
# 访问后端 API http://localhost:18080
# 访问 API 文档 http://localhost:18080/doc.html
```

### 方式二：本地开发

**后端启动：**
```bash
# 需要本地安装 MySQL 8、Redis 7、RabbitMQ 3、PostgreSQL
# 创建数据库 epilogue_admin
mysql -u root -p -e "CREATE DATABASE epilogue_admin CHARACTER SET utf8mb4;"

# 启动后端
mvn spring-boot:run
# 或
mvn clean package -DskipTests
java -jar target/epilogue-admin-1.0-SNAPSHOT.jar
```

**前端启动：**
```bash
cd frontend
npm install
npm run dev
# 访问 http://localhost:5173
```

## 默认账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | admin123 | 系统管理员 |

## API 文档

- **Knife4j 文档**：启动后端后访问 `http://localhost:18080/doc.html`
- **OpenAPI JSON**：`http://localhost:18080/v3/api-docs`

## 项目目录

```
epilogue-admin/
├── src/main/java/          # 后端源码
│   └── com/epilogue/admin/
│       ├── common/         # 公共模块（异常、工具、安全）
│       ├── config/         # 配置类
│       └── modules/        # 业务模块
│           ├── auth/       # 认证与用户管理
│           ├── ai/         # AI 智能查询与文件分析
│           ├── content/    # 内容与数据管理
│           ├── notification/# 通知与消息
│           └── system/     # 系统管理（日志、字典、配置）
├── src/main/resources/     # 配置文件、SQL 脚本
├── src/test/java/          # 单元测试
├── frontend/               # 前端源码
│   ├── src/
│   │   ├── api/            # API 接口封装
│   │   ├── components/     # 公共组件
│   │   ├── composables/    # 组合式函数
│   │   ├── layout/         # 布局组件
│   │   ├── router/         # 路由配置
│   │   ├── stores/         # Pinia 状态管理
│   │   ├── views/          # 页面视图
│   │   └── assets/         # 样式与静态资源
│   ├── Dockerfile          # 前端 Docker 构建
│   └── nginx.conf          # Nginx 配置
├── Dockerfile              # 后端 Docker 构建
├── docker-compose.yml      # 全栈编排
├── pom.xml                 # Maven 配置
└── README.md               # 本文件
```

## 架构与 AI 接入

- AI 编码入口约定：[AGENTS.md](AGENTS.md)
- 架构地图：[docs/architecture/README.md](docs/architecture/README.md)
- 新功能接入清单：[docs/architecture/new-feature-playbook.md](docs/architecture/new-feature-playbook.md)

## 测试

```bash
# 运行全部单元测试
mvn test

# 查看 JaCoCo 覆盖率报告
target/site/jacoco/index.html
```

## 部署文档

详见 [docs/deploy.md](docs/deploy.md)

## 许可证

MIT License

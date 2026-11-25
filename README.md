# Epilogue Admin

<p align="center">
  <b>双判据缓存挡住答案不同的查询。</b><br/>
  <sub>AI 数据管理工作台 · 自然语言 → SQL 安全校验 → 双判据缓存召回 → 表格/图表/洞察</sub>
</p>

<p align="center">
  <a href="https://gitee.com/have-a-cup-of-java11/Epilogue Admin"><img src="https://gitee.com/have-a-cup-of-java11/Epilogue Admin/badge/star.svg?theme=dark" alt="Gitee Star"></a>
  <a href="https://gitee.com/have-a-cup-of-java11/Epilogue Admin"><img src="https://gitee.com/have-a-cup-of-java11/Epilogue Admin/badge/fork.svg?theme=dark" alt="Gitee Fork"></a>
  <br/>
  <img src="https://img.shields.io/badge/Java-17-2F74C0?style=flat-square&logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.14-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring%20Boot">
  <img src="https://img.shields.io/badge/MyBatis%20Plus-3.5.7-4479A1?style=flat-square" alt="MyBatis%20Plus">
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL">
  <img src="https://img.shields.io/badge/Redis-7-DC382D?style=flat-square&logo=redis&logoColor=white" alt="Redis">
  <img src="https://img.shields.io/badge/RabbitMQ-3-FF6600?style=flat-square&logo=rabbitmq&logoColor=white" alt="RabbitMQ">
  <img src="https://img.shields.io/badge/PostgreSQL-PGVector-4169E1?style=flat-square&logo=postgresql&logoColor=white" alt="PostgreSQL">
  <img src="https://img.shields.io/badge/Vue-3.4-42B883?style=flat-square&logo=vuedotjs&logoColor=white" alt="Vue">
  <img src="https://img.shields.io/badge/TypeScript-5.6-3178C6?style=flat-square&logo=typescript&logoColor=white" alt="TypeScript">
  <img src="https://img.shields.io/badge/Vite-5.4-646CFF?style=flat-square&logo=vite&logoColor=white" alt="Vite">
</p>

<p align="center">
  <sub><code>30% 覆盖率门槛 · 实测约 60%</code> · <code>3 个大模型密钥</code> · <code>8088 前端 / 18080 后端</code> · <code>双判据缓存匹配</code></sub>
</p>

---

## 流程

```mermaid
flowchart LR
  A["Vue 3 前端"] -->|"Nginx / Vite DevServer"| B["Spring Boot 3 后端"]
  B --> C{"双判据语义缓存"}
  C -->|"pgvector Top-K 召回"| D["表/列/聚合 · 谓词 · AST 结构校验"]
  D -->|"命中"| E["返回缓存结果"]
  D -->|"未命中"| F["JSqlParser AST 白名单 + 只读数据源"]
  F --> G["大模型生成只读 SQL"]
  G --> H["MySQL / PGVector 查询"]
  H --> I["表格 / 图表 / 洞察"]
  I -->|"写缓存"| C
  B --> J["Redis Token · SSE 进度推送"]
```

---

## 项目简介

Epilogue Admin 是一个基于 **Spring Boot 3 + Vue 3 + TypeScript** 的全栈后台管理系统，集成 AI 智能查询、文件分析、数据可视化等能力，适合作为毕业设计项目展示。

## 功能特性

- **AI 自然语言查询（NL2SQL）** — 输入自然语言，自动生成只读 SQL 并返回表格/图表/洞察
- **双判据语义缓存**（核心）— 在向量相似度召回基础上叠加 SQL 结构/实体一致性校验，抑制"语义相近但答案不同"的缓存误命中，在保证准确率的同时降低大模型调用成本与延迟
- AI 文件分析（图片 OCR、PDF 解析，Qwen-VL 多模态）
- SQL 安全校验（JSqlParser AST 白名单 + 只读数据源，防注入/越权）
- 用户认证与权限（自研 Redis Token 会话 + BCrypt + 登录限流）
- 数据大屏可视化、操作日志审计、文件管理、字典与参数配置
- 实时进度推送（SSE，短期一次性票据鉴权）

## 核心算法：双判据语义缓存匹配

传统 LLM 语义缓存以"向量相似度 + 固定阈值"作为唯一命中判据，在结构化查询场景下会误命中——例如"查询已完成的订单数"与"查询已取消的订单数"向量高度相似但答案相反。本项目提出**双判据匹配算法**：

1. **判据一（向量召回）**：以宽松阈值用 pgvector 近似最近邻检索召回 Top-K 候选，保证召回率；
2. **判据二（结构校验）**：比较查询在表/列/聚合、过滤谓词、AST 结构上的一致性，滤除答案不同的误命中候选。

判定阶段**不调用生成用大模型**（查询侧结构由本地词典抽取、候选侧结构在写缓存时预解析），因此不抵消降本目标。算法与实验设计详见 [docs/论文初稿.md](docs/论文初稿.md)。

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
# 需要本地安装 MySQL 8、Redis 7、RabbitMQ 3、PostgreSQL + pgvector
# 1) 创建数据库
mysql -u root -p -e "CREATE DATABASE epilogue_admin CHARACTER SET utf8mb4;"
# 2) 初始化表结构与实验数据
mysql -u root -p epilogue_admin < src/main/resources/db/schema.sql
mysql -u root -p epilogue_admin < src/main/resources/db/biz_order.sql   # NL2SQL 实验业务表
psql -U postgres -d epilogue_vector -f src/main/resources/db/pgvector-init.sql  # 语义缓存向量表

# 3) 配置环境变量（复制样例并填入真实值，切勿提交真实密钥）
cp .env.example .env   # 按需 export，或在启动命令中注入

# 4) 启动后端
mvn spring-boot:run
# 或
mvn clean package -DskipTests
java -jar target/epilogue-admin-1.0-SNAPSHOT.jar
```

> 环境变量清单见 [.env.example](.env.example)：数据库、只读库、pgvector、Redis、RabbitMQ 连接及 DeepSeek / Qwen-VL / Embedding 三个大模型密钥。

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
# 后端：全部单元测试（含 JaCoCo 覆盖率门槛校验，当前门槛 30%，实测约 60%）
mvn test
# 覆盖率报告
open target/site/jacoco/index.html

# 前端：Vitest 单元测试
cd frontend && npm run test
```

持续集成：`.workflow/` 下提供 Gitee Go 流水线（master 推送与 PR 触发，跑后端测试与前端构建），需在 Gitee 仓库「流水线」中启用。

## 部署文档

详见 [docs/deploy.md](docs/deploy.md)

## 许可证

MIT License

# Epilogue Admin

<p align="center">
  <b>把「能不能复用这条缓存」变成一个可判定的结构问题。</b><br/>
  <sub>AI 数据管理工作台 · 自然语言 → 只读 SQL → 双判据语义缓存 → 表格 / 图表 / 洞察</sub>
</p>

<p align="center">
  <a href="https://github.com/zhaojiaxing-coder/epilogue-admin"><img src="https://img.shields.io/github/stars/zhaojiaxing-coder/epilogue-admin?style=flat-square&logo=github&label=Stars" alt="GitHub Stars"></a>
  <a href="https://github.com/zhaojiaxing-coder/epilogue-admin"><img src="https://img.shields.io/github/forks/zhaojiaxing-coder/epilogue-admin?style=flat-square&logo=github&label=Forks" alt="GitHub Forks"></a>
  <img src="https://img.shields.io/badge/License-MIT-2F74C0?style=flat-square" alt="License">
  <br/>
  <img src="https://img.shields.io/badge/Java-17-2F74C0?style=flat-square&logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Vue-3-42B883?style=flat-square&logo=vuedotjs&logoColor=white" alt="Vue">
  <img src="https://img.shields.io/badge/PostgreSQL-pgvector-4169E1?style=flat-square&logo=postgresql&logoColor=white" alt="PostgreSQL pgvector">
  <img src="https://img.shields.io/badge/MySQL-8-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL 8">
</p>

<p align="center">
  <sub>45 个后端测试类 · JaCoCo 覆盖率门槛 30% · 双判据缓存 · AST 白名单 + 只读数据源</sub>
</p>

---

## What is Epilogue Admin

Epilogue Admin 是一个 **AI 数据管理工作台**：用户用自然语言提问，系统生成只读 SQL，并返回表格、图表与文字洞察。它最核心的设计是**双判据语义缓存**——pgvector 负责"像"，SQL 结构校验负责"同"，只有两者都通过才复用缓存结果，避免「已完成订单数」复用到「已取消订单数」这类语义近、答案反的误命中。

## 目录

- [为什么做这个](#为什么做这个)
- [双判据缓存](#双判据缓存)
- [与相似方案对比](#与相似方案对比)
- [核心能力](#核心能力)
- [技术架构](#技术架构)
- [快速启动](#快速启动)
- [测试与 CI](#测试与-ci)
- [项目结构](#项目结构)
- [FAQ](#faq)
- [Roadmap](#roadmap)
- [设计文档](#设计文档)
- [边界](#边界)
- [License](#license)

## 为什么做这个

LLM 语义缓存常被当成"向量相似度 + 固定阈值"的开关。放到结构化查询场景里，这个开关会误判：

> 「查询**已完成**的订单数」和「查询**已取消**的订单数」——向量空间里高度相似，答案却相反。

缓存一旦命中错误条目，用户拿到的就是别人的答案，而且看起来完全合理。反过来，把阈值收紧到能挡住这类误命中，缓存又几乎不再命中，降本目标落空。

Epilogue Admin 把这个问题拆成两条判据：**向量召回负责"像"，结构校验负责"同"**。只有两条都通过，缓存才命中。关键约束是——判定阶段不调用生成 SQL 的大模型，否则省下的调用成本会被判定成本抵消。

## 请求链路

```mermaid
flowchart LR
  Q["自然语言问题"] --> R{"双判据缓存"}
  R -->|"判据一：pgvector 宽松 Top-K"| C["候选缓存条目"]
  C -->|"判据二：表/列/聚合/谓词/AST 比对"| D{"结构一致？"}
  D -->|"是"| E["直接返回缓存结果<br/>不调生成大模型"]
  D -->|"否"| F["LLM 生成只读 SQL"]
  F --> G["JSqlParser AST 白名单"]
  G --> H["只读数据源执行"]
  H --> I["表格 / 图表 / 洞察"]
  I -->|"写入缓存时预存结构"| R
```

## 双判据缓存

**判据一（召回）**：用 pgvector 做近似最近邻检索，阈值放宽，只保证候选不遗漏。

**判据二（结构校验）**：比较查询与候选在三个维度上的一致性：

| 子判据 | 比较内容 | 拦截的问题 |
| --- | --- | --- |
| `J_ent` | 涉及的表、列、聚合（COUNT/SUM/AVG） | 「订单数」命中「订单总额」 |
| `J_pred` | 过滤字段与取值、时间范围 | 「已完成」命中「已取消」 |
| `J_struct` | AST 骨架与分组维度 | 「按天」命中「按月」 |

查询侧的预期结构由**本地词典与规则**抽取（表/指标/维度/过滤条件槽位），候选侧的结构在**写入缓存时**就用 JSqlParser 预解析落库。也就是说，判定期只做"两个结构对象求相似"，毫秒级、零付费 API、不调用生成用大模型。

抽取覆盖度不足时，系统降级为只使用判据一，并把这次查询视为未命中，不会为了命中而放宽结构校验。设计与取舍见 [`docs/判据二-无LLM结构获取设计.md`](docs/判据二-无LLM结构获取设计.md)、[`docs/双判据算法实现方案.md`](docs/双判据算法实现方案.md)。

## 与相似方案对比

| 能力 | 纯 NL2SQL 工具 | 向量语义缓存 | Epilogue Admin |
| --- | --- | --- | --- |
| 缓存复用判定 | 通常不做缓存 | 只比向量距离 | 向量召回 + 表/列/聚合/谓词/AST 结构校验 |
| 语义近、答案反的误命中 | — | 阈值两难：放松则错、收紧则失效 | 结构不一致直接判未命中 |
| 命中判定成本 | 每次调用生成模型 | 一次 embedding | 本地规则 + 预存结构，零生成调用 |
| 只读安全 | 依赖提示词约束 | 不涉及 | AST 白名单 + 独立只读数据源 + 会话只读 |
| 访问控制 | 视实现 | 不涉及 | NL2SQL 要求管理员，历史按用户隔离 |

## 核心能力

**自然语言 → 只读 SQL**
- 自然语言生成只读查询，返回表格、图表与文字洞察
- 查询历史与结果回放

**查询安全边界**
- JSqlParser AST 白名单：拒绝非 SELECT、系统表、越权表列
- 独立只读数据源：即使生成结果异常，也无法写入
- 命中判定与 SQL 执行共用同一份表/列目录

**AI 文件分析**
- 图片 OCR 与 PDF 解析，走 Qwen-VL 多模态
- 分析结果结构化落库，可继续追问

**工作台能力**
- 自研 Redis Token 会话 + BCrypt + 登录失败限流
- 菜单、字典、参数、操作日志审计
- 数据大屏与 SSE 实时进度推送（短期一次性票据鉴权）

## 技术架构

```mermaid
flowchart TB
  subgraph FE["前端 · Vue 3"]
    V["页面 / Pinia / ECharts"]
  end
  subgraph BE["后端 · Spring Boot 3"]
    A["auth · 身份与权限"]
    AI["ai · NL2SQL / 文件分析"]
    S["system · 菜单 / 日志 / 配置"]
    N["notification · SSE"]
  end
  subgraph DATA["基础设施"]
    M[("MySQL 8<br/>业务数据")]
    R[("Redis 7<br/>会话 / 限流")]
    P[("PostgreSQL<br/>pgvector 缓存")]
    MQ[("RabbitMQ<br/>异步任务")]
  end
  V -->|"REST / SSE"| BE
  AI --> P
  AI -->|"只读连接"| M
  S --> M
  R --> BE
  MQ --> AI
```

## 技术栈

| 层级 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.5、MyBatis-Plus 3.5 |
| 前端 | Vue 3、TypeScript 5.6、Element Plus、Vite、ECharts |
| 数据 | MySQL 8（业务）、PostgreSQL + pgvector（语义缓存） |
| 中间件 | Redis 7（会话 / 限流）、RabbitMQ 3（异步） |
| 安全 | JSqlParser AST 白名单、只读数据源、Redis Token、BCrypt |
| 文档 | Knife4j / OpenAPI |

## 快速启动

### Docker Compose（推荐）

```bash
git clone https://github.com/zhaojiaxing-coder/epilogue-admin.git
cd epilogue-admin
docker-compose up --build
```

| 服务 | 地址 |
| --- | --- |
| 前端 | http://localhost:8088 |
| 后端 API | http://localhost:18080 |
| API 文档 | http://localhost:18080/doc.html |

### 本地开发

前置：JDK 17、Node 20、MySQL 8、Redis 7、RabbitMQ 3、PostgreSQL + pgvector。

```bash
# 1) 初始化业务库
mysql -u root -p -e "CREATE DATABASE epilogue_admin CHARACTER SET utf8mb4;"
mysql -u root -p epilogue_admin < src/main/resources/db/schema.sql
mysql -u root -p epilogue_admin < src/main/resources/db/biz_order.sql

# 2) 初始化语义缓存向量表
psql -U postgres -d epilogue_vector -f src/main/resources/db/pgvector-init.sql

# 3) 注入环境变量
cp .env.example .env

# 4) 启动后端
mvn spring-boot:run

# 5) 启动前端
cd frontend && npm install && npm run dev
```

默认账号：`admin / admin123`。

### 环境变量

| 变量 | 说明 |
| --- | --- |
| `DB_*` | MySQL 业务库连接 |
| `DB_READONLY_*` | NL2SQL 执行用的只读连接 |
| `PGVECTOR_*` | 语义缓存向量库 |
| `REDIS_*` / `RABBITMQ_*` | 会话、限流与异步任务 |
| `DEEPSEEK_API_KEY` | NL2SQL 生成 |
| `QWEN_VL_API_KEY` | 多模态文件分析 |
| `AI_EMBEDDING_API_KEY` | 缓存向量编码 |

完整清单见 [`.env.example`](.env.example)；真实密钥只通过环境变量注入，不入库。

## 测试与 CI

```bash
# 后端：45 个测试类，JaCoCo 门槛 30%
mvn test
open target/site/jacoco/index.html

# 前端：类型检查 + 构建 + Vitest
cd frontend && npm run build && npm run test
```

持续集成：GitHub Actions 在 master 推送与 PR 时运行后端测试（MySQL service）与前端构建。

## 项目结构

```text
src/main/java/com/epilogue/admin/
  common/          异常、工具、安全基座
  config/          Spring 与中间件配置
  modules/
    auth/          登录、身份、权限
    ai/            NL2SQL、Agent 编排、文件分析
    content/       表格数据、文件、数据大屏
    notification/  通知与 SSE
    system/        菜单、字典、参数、操作日志
frontend/src/
  api/  router/  stores/  views/  components/  composables/
```

## 设计文档

- [文档索引](docs/README.md)：按目标找文档
- [快速开始](docs/quickstart.md)：Docker / 本地启动与缓存验证
- [数据流](docs/data-flow.md)：查询链路、外发数据与安全落点
- [架构导航](docs/architecture/README.md)：模块边界与新功能接入路由
- [双判据算法实现方案](docs/双判据算法实现方案.md)
- [判据二：无 LLM 结构获取设计](docs/判据二-无LLM结构获取设计.md)
- [部署说明](docs/deploy.md)

## 边界

- 语义缓存只服务只读查询；写操作不经过缓存。
- 判据二的槽位抽取依赖数据目录与词典覆盖度；覆盖不足时降级为仅判据一，不牺牲正确性换命中率。
- 当前按单机部署设计，SSE 与异步任务不假设多实例广播。

## FAQ

**双判据缓存怎么防误命中？**
判据一用 pgvector 做宽松 Top-K 召回，只保证候选不遗漏；判据二比较候选与当前查询的表、列、聚合、谓词和 AST 骨架。任一结构不一致就判未命中，继续走生成链路。结构抽取覆盖不足时降级为"视为未命中"，不为命中率牺牲正确性。

**命中判定为什么不调用大模型？**
判定期只做两个已结构化对象的相似度比较：查询侧的结构由本地词典与规则抽取，候选侧的结构在写缓存时用 JSqlParser 预解析落库。如果判定期再调一次生成模型，省下的调用成本会被判定成本抵消，缓存就失去意义。

**只读安全怎么保证？**
四层：AST 白名单拒绝非 SELECT 与越权表列；独立只读数据源；连接会话强制只读；NL2SQL 直查接口要求管理员角色。白名单之外，数据库账号本身也没有写权限。

**支持哪些数据库？**
当前业务库是 MySQL 8，语义缓存用 PostgreSQL + pgvector，查询方言受 AST 白名单约束。多数据源适配在 Roadmap 中。

**缓存没命中时怎么办？**
走正常 NL2SQL 链路：大模型生成只读 SQL → AST 白名单校验 → 只读数据源执行 → 结果返回并写入缓存。下次相同结构的查询才可能命中。

**为什么需要 pgvector？**
缓存需要先做语义召回，再交给结构校验；没有向量召回就退化为精确文本匹配，相似问法的命中率会明显下降。向量库只参与召回，不参与最终判定。

**可以只用文件分析，不用 NL2SQL 吗？**
可以。AI 查询与文件分析是独立入口，文件分析不依赖双判据缓存，只需要多模态模型与对象存储配置。

**部署最小依赖是什么？**
Docker Compose 一键起全部服务；本地开发至少需要 MySQL 8、Redis 7；启用语义缓存时再加 PostgreSQL/pgvector，启用异步任务时再加 RabbitMQ。

## Roadmap

- [ ] 多数据源适配（PostgreSQL、ClickHouse）与方言白名单
- [ ] 查询结果分页与大数据量导出
- [ ] 缓存命中率、成本与延迟仪表盘
- [ ] 多实例部署下的 SSE 广播与票据共享
- [ ] Prompt 版本管理与评测门禁

## License

[MIT](LICENSE)

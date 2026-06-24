# epilogue-admin AI 模块说明

> 本文档面向后端开发、前端联调、测试验证和后续维护人员，说明 `com.epilogue.admin.modules.ai` 模块的业务能力、代码结构、核心链路、安全边界、接口协议、配置项和扩展方式。

## 1. 模块定位

AI 模块为后台管理系统提供三类智能能力：

1. **自然语言查数（NL2SQL）**：用户输入自然语言问题，系统识别意图、生成只读 SQL、执行查询、推荐图表、生成摘要洞察并保存历史。主入口在 `AiQueryController` 的 `/api/ai/query`、`/api/ai/query-stream` 与短期任务流接口，见 `src/main/java/com/epilogue/admin/modules/ai/controller/AiQueryController.java:78`。
2. **多 Agent 编排**：先做意图识别，再根据意图路由到 NL2SQL、日志分析、文件分析引导或通用帮助 Agent。意图识别入口见 `src/main/java/com/epilogue/admin/modules/ai/query/IntentRecognizer.java:35`，Agent 计划生成入口见 `src/main/java/com/epilogue/admin/modules/ai/query/AgentOrchestrator.java:17`。
3. **文件智能分析**：支持图片和 PDF 上传，通过多模态模型提取 OCR、内容描述与摘要，并记录分析历史。入口见 `src/main/java/com/epilogue/admin/modules/ai/controller/AiFileController.java:43`，实现见 `src/main/java/com/epilogue/admin/modules/ai/service/AiFileServiceImpl.java:65`。

模块同时提供：

- Redis 精确缓存与语义缓存。
- PostgreSQL + pgvector 语义相似度检索。
- JSqlParser AST 级 SQL 安全校验。
- 澄清式对话，问题过于模糊时先返回追问选项。
- SQL 自动修复，校验或执行失败时由模型修复并重新过安全闸门。
- 基于结果集字段和值类型的图表推荐。
- Redis Lua 滑动窗口限流。
- SSE 流式进度推送。
- 查询历史、文件分析历史、工具调用轨迹与可观测性指标持久化。

## 2. 目录结构

```text
src/main/java/com/epilogue/admin/modules/ai
├── config/        # AI 相关数据源配置：只读 MySQL、pgvector PostgreSQL
├── constant/      # AI 协议、状态、图表、缓存层级、链路阶段常量/枚举
├── controller/    # HTTP API：查询、文件分析、历史记录
├── dto/           # 请求/响应 DTO
├── mapper/        # MyBatis-Plus Mapper
├── model/         # 持久化模型与运行结果模型
├── provider/      # 外部模型能力封装：DeepSeek、Embedding、Qwen-VL、图片压缩
├── query/         # NL2SQL、Agent、缓存、数据目录、图表推断、SQL 安全
├── runtime/       # 运行态能力：指标、短期任务注册表、限流器、工具调用轨迹
└── service/       # 业务服务：查询、文件分析、历史管理
```

### 2.1 controller

| 类 | 说明 |
| --- | --- |
| `AiQueryController` | 自然语言查询、SSE 流式查询、短期任务创建和任务状态查询，主路由为 `/api/ai`，见 `src/main/java/com/epilogue/admin/modules/ai/controller/AiQueryController.java:54`。 |
| `AiFileController` | 文件上传分析接口，主路由为 `/api/ai/file/analyze`。 |
| `AiQueryHistoryController` | 查询历史分页、删除、清空。 |
| `AiFileAnalysisHistoryController` | 文件分析历史分页、删除、清空。 |

### 2.2 query

| 类 | 说明 |
| --- | --- |
| `IntentRecognizer` | 基于关键词打分的轻量级意图识别器，避免每次分类都调用 LLM。 |
| `AgentOrchestrator` | 将意图转换为 Agent 执行计划。 |
| `AgentRuntime` | 执行非 NL2SQL Agent，包括日志分析、通用帮助和文件分析引导，见 `src/main/java/com/epilogue/admin/modules/ai/query/AgentRuntime.java:86`。 |
| `AiQueryCacheService` | Redis 精确缓存、Redis 语义缓存、pgvector 语义检索协调。 |
| `AiQueryVectorRepository` | PostgreSQL + pgvector 向量读写，语义检索阈值和 TopK 来自配置。 |
| `AiDataCatalog` | NL2SQL 可见表、字段说明和安全白名单的单一目录，见 `src/main/java/com/epilogue/admin/modules/ai/query/AiDataCatalog.java:42`。 |
| `SqlSafetyValidator` | SQL 安全闸门，只允许单条 SELECT、白名单表、禁止敏感字段/危险函数/`SELECT *`，见 `src/main/java/com/epilogue/admin/modules/ai/query/SqlSafetyValidator.java:78`。 |
| `ClarificationAdvisor` | 判断问题是否缺少指标、范围或对象，并返回澄清问题与候选追问。 |
| `ChartTypeDetector` | 结合 SQL、字段名、字段值类型和结果行数推断 `TABLE`、`LINE`、`BAR`、`PIE`。 |

### 2.3 provider

| 类 | 说明 |
| --- | --- |
| `DeepSeekProvider` | 调用 DeepSeek Chat API 生成 SQL、修复 SQL 和生成数据洞察。 |
| `DeepSeekEmbeddingProvider` | 调用 Embedding 能力，将自然语言问题转为向量。 |
| `QwenVlProvider` | 调用 Qwen-VL 多模态模型分析图片/PDF，入口见 `src/main/java/com/epilogue/admin/modules/ai/provider/QwenVlProvider.java:61`。 |
| `ImageCompressionUtil` | 上传图片进入模型前的压缩工具，降低多模态请求体积。 |

### 2.4 runtime

| 类 | 说明 |
| --- | --- |
| `RateLimiter` | Redis Lua 滑动窗口限流器，查询和文件分析分 scope 限流，见 `src/main/java/com/epilogue/admin/modules/ai/runtime/RateLimiter.java:74`。 |
| `AiQueryTaskRegistry` | 短期 query task 注册表，用于解决 EventSource URL 暴露登录 Token 的问题。 |
| `AiMetricsService` | Micrometer 指标、大屏内存快照和 `ai_metric_event` 指标事件持久化。 |
| `ToolCallTrace` | 记录工具调用名称、耗时、状态和附加信息，返回给前端与历史记录。 |

## 3. 核心业务链路

### 3.1 同步自然语言查询

接口：`POST /api/ai/query`

主流程：

```text
用户问题
  ↓
限流校验 RateLimiter
  ↓
IntentRecognizer 识别意图
  ↓
AgentOrchestrator 生成 AgentPlan
  ↓
ClarificationAdvisor 判断是否需要澄清
  ├─ 问题模糊          → 返回 CLARIFICATION 响应和候选追问
  └─ 问题明确          → 继续执行
        ↓
AgentRuntime 尝试执行非 NL2SQL Agent
  ├─ LOG_ANALYSIS      → 直接查询操作日志并生成规则洞察
  ├─ GENERAL_HELP      → 返回系统能力说明
  ├─ FILE_ANALYSIS     → 返回文件上传入口指引
  └─ DATA_QUERY/CHART  → 继续 NL2SQL 主链路
        ↓
Redis 精确缓存 EXACT
        ↓ 未命中
Redis/pgvector 语义缓存 SEMANTIC
        ↓ 未命中
DeepSeek 生成 SQL
        ↓
SqlSafetyValidator 安全校验和 LIMIT 规范化
  ├─ 校验失败          → DeepSeek 修复 SQL 后重新校验
  └─ 校验通过          → 继续执行
        ↓
只读 JdbcTemplate 执行 SQL
  ├─ 执行失败          → DeepSeek 修复 SQL、重新校验并重试一次
  └─ 执行成功          → 继续分析
        ↓
ChartTypeDetector 结合结果集推荐图表
        ↓
DeepSeek 生成 summary/insights/suggestions
        ↓
写缓存、写 pgvector、写查询历史、记录指标
        ↓
返回 Nl2SqlResponse
```

关键实现位置：

- 查询服务主入口：`src/main/java/com/epilogue/admin/modules/ai/service/AiQueryServiceImpl.java:102`
- 精确缓存检查：`src/main/java/com/epilogue/admin/modules/ai/service/AiQueryServiceImpl.java:140`
- 语义缓存检查：`src/main/java/com/epilogue/admin/modules/ai/service/AiQueryServiceImpl.java:158`
- 澄清式对话判断：`src/main/java/com/epilogue/admin/modules/ai/query/ClarificationAdvisor.java`
- LLM 生成和修复 SQL：`src/main/java/com/epilogue/admin/modules/ai/provider/DeepSeekProvider.java`
- SQL 安全校验：`src/main/java/com/epilogue/admin/modules/ai/query/SqlSafetyValidator.java`
- 只读查询执行与失败修复：`src/main/java/com/epilogue/admin/modules/ai/service/AiQueryServiceImpl.java`
- 图表推荐：`src/main/java/com/epilogue/admin/modules/ai/query/ChartTypeDetector.java`
- 查询历史保存：`src/main/java/com/epilogue/admin/modules/ai/service/AiQueryServiceImpl.java:400`

### 3.2 SSE 流式查询

模块提供两种流式方式：

1. `GET /api/ai/query-stream?question=...`：直接用 query 参数订阅。
2. 推荐方式：
   - `POST /api/ai/query-tasks` 创建短期 `taskId`。
   - `GET /api/ai/query-tasks/{taskId}/stream` 用 `taskId` 建立 SSE。

推荐短期任务方式的原因：浏览器 `EventSource` 不方便设置自定义鉴权 Header，直接把 Token 放 URL 有泄露风险；短期 `taskId` 可以通过普通鉴权请求创建，再由 SSE 使用一次性任务订阅。

SSE 响应会设置：

- `Cache-Control: no-cache`
- `X-Accel-Buffering: no`

配置位置见 `src/main/java/com/epilogue/admin/modules/ai/controller/AiQueryController.java:163`。

#### SSE 事件

| 事件名 | 说明 | 数据字段 |
| --- | --- | --- |
| `connected` | SSE 连接建立 | `message`, `progress`, 可选 `taskId` |
| `progress` | 阶段进度 | `stage`, `message`, `progress`, `payload` |
| `done` | 查询完成 | `stage`, `message`, `progress`, `result`, 可选 `taskId` |
| `failed` | 查询失败 | `stage`, `message`, `progress`, 可选 `taskId` |

事件名、字段名、阶段名统一定义在 `src/main/java/com/epilogue/admin/modules/ai/constant/AiSseConstants.java:8` 和 `src/main/java/com/epilogue/admin/modules/ai/constant/AiPipelineStage.java:8`。

### 3.3 文件分析

接口：`POST /api/ai/file/analyze`

处理流程：

```text
MultipartFile
  ↓
Content-Type 白名单校验
  ↓
文件大小校验（最大 10MB）
  ↓
读取文件字节并计算 SHA-256
  ↓
魔数校验，防止伪造 Content-Type
  ↓
图片压缩（仅 image/*）
  ↓
Base64 编码
  ↓
Qwen-VL 分析 OCR/描述/摘要
  ↓
解析 JSON；失败则降级为文本摘要
  ↓
生成后端真实工具调用轨迹 toolCalls
  ↓
写文件分析历史、记录指标
  ↓
返回 FileAnalysisResponse
```

安全相关实现：

- 文件类型白名单：`src/main/java/com/epilogue/admin/modules/ai/service/AiFileServiceImpl.java:35`
- 单文件大小上限：`src/main/java/com/epilogue/admin/modules/ai/service/AiFileServiceImpl.java:40`
- 魔数校验：`src/main/java/com/epilogue/admin/modules/ai/service/AiFileServiceImpl.java:138`
- 工具调用轨迹：`src/main/java/com/epilogue/admin/modules/ai/service/AiFileServiceImpl.java:72`
- 历史保存：`src/main/java/com/epilogue/admin/modules/ai/service/AiFileServiceImpl.java:183`

## 4. 意图类型与 Agent

| 意图 | 触发场景 | 主 Agent | 当前执行方式 |
| --- | --- | --- | --- |
| `DATA_QUERY` | 统计、查询、排行、分布、金额、数量等问题 | `NL2SQL_AGENT` | 走 NL2SQL 主链路 |
| `CHART_GENERATION` | 图表、趋势、柱状图、折线图、饼图、可视化 | `CHART_AGENT` | 走 NL2SQL 主链路并强化图表推荐 |
| `LOG_ANALYSIS` | 日志、失败、异常、报错、接口耗时、trace | `LOG_ANALYSIS_AGENT` | `AgentRuntime` 直接查询操作日志并生成规则洞察 |
| `FILE_ANALYSIS` | 文件、上传、附件、图片、文档解析 | `FILE_ANALYSIS_AGENT` | 文本查询接口返回上传入口指引，真实分析走文件接口 |
| `GENERAL_HELP` | 未命中明确业务关键词或通用咨询 | `GENERAL_AGENT` | 返回系统 AI 能力说明 |

意图关键词规则见 `src/main/java/com/epilogue/admin/modules/ai/query/IntentRecognizer.java:18`。

## 5. 缓存设计

AI 查询结果来源/缓存层级统一定义在 `AiCacheLevel`：

| 层级 | 含义 | 存储 | 典型来源 |
| --- | --- | --- | --- |
| `EXACT` | 精确缓存命中，自然语言问题 Hash 完全一致 | Redis `ai:query:exact:{hash}` | 重复问题 |
| `SEMANTIC` | 语义缓存命中，向量相似问题复用结果 | Redis `ai:query:semantic:{hash}` + pgvector | 相似表达 |
| `LLM` | 缓存未命中，实时调用模型生成 SQL | 无直接缓存来源，生成后回写缓存 | 新问题 |
| `AGENT` | Agent 规则直出，不走 NL2SQL | 运行时生成并写历史 | 日志分析、通用帮助、文件分析引导 |
| `CLARIFICATION` | 问题缺少关键信息，需要用户补充 | 运行时生成并写历史 | “最近怎么样”“看一下数据”等模糊问题 |

缓存协调入口见 `src/main/java/com/epilogue/admin/modules/ai/query/AiQueryCacheService.java:54`。pgvector 语义查询见 `src/main/java/com/epilogue/admin/modules/ai/query/AiQueryVectorRepository.java:48`。

## 6. SQL 安全边界

NL2SQL 链路并不信任模型输出，所有候选 SQL 都必须经过 `SqlSafetyValidator`：

1. SQL 不能为空。
2. 移除注释后禁止多语句和分号拼接。
3. 只允许单条 `SELECT`。
4. 禁止 `SELECT *`。
5. 禁止查询敏感字段，例如 `password`、`detail_json`。
6. 禁止访问系统库，例如 `information_schema`、`mysql`、`performance_schema`、`sys`。
7. 禁止危险函数，例如 `SLEEP`、`BENCHMARK`、`LOAD_FILE`、`GET_LOCK` 等。
8. 只允许访问 `AiDataCatalog.queryableTables()` 白名单表。
9. 强制追加或修正 `LIMIT`，最大值来自 `ai.nl2sql.cache.max-results`。

安全校验入口见 `src/main/java/com/epilogue/admin/modules/ai/query/SqlSafetyValidator.java:78`，白名单数据目录见 `src/main/java/com/epilogue/admin/modules/ai/query/AiDataCatalog.java:13`。

## 7. 数据表

### 7.1 MySQL 表

| 表名 | 说明 |
| --- | --- |
| `ai_query_history` | 保存自然语言问题、生成 SQL、查询结果裁剪、图表类型、缓存层级、意图、Agent 计划、工具调用、洞察、状态和失败原因。表结构见 `src/main/resources/db/schema.sql:206`。 |
| `ai_file_analysis_history` | 保存文件名、类型、大小、SHA-256、OCR、描述、摘要、耗时、状态和失败原因。表结构见 `src/main/resources/db/schema.sql:255`。 |
| `ai_metric_event` | 保存 LLM、缓存、意图、工具调用、Pipeline、SQL 安全、失败、SSE 等指标事件，用于审计、趋势统计和大屏分析。 |

NL2SQL 允许查询的业务表包括：

- `table_data`
- `sys_user`
- `sys_menu`
- `sys_operation_log`
- `sys_file`
- `sys_dict_type`
- `sys_dict_data`
- `sys_config`
- `sys_notification`
- `ai_query_history`
- `ai_file_analysis_history`
- `ai_metric_event`（仅用于聚合指标查询，禁止读取 `detail_json` 明细）

### 7.2 PostgreSQL + pgvector 表

语义缓存使用 `ai_query_embedding`，DDL 见 `src/main/resources/db/pgvector-init.sql`。Docker Compose 首次启动 PostgreSQL 时会自动创建 `vector` 扩展、缓存表和 `ivfflat` 索引。

## 8. 接口清单

### 8.1 查询接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `POST` | `/api/ai/query` | 同步自然语言查询。 |
| `GET` | `/api/ai/query-stream?question=...` | 直接 SSE 查询流。 |
| `POST` | `/api/ai/query-tasks` | 创建短期 SSE 查询任务。 |
| `GET` | `/api/ai/query-tasks/{taskId}` | 查询短期任务状态。 |
| `GET` | `/api/ai/query-tasks/{taskId}/stream` | 通过短期任务订阅 SSE 查询流。 |

同步查询请求体示例：

```json
{
  "question": "按分类统计项目金额，并按金额从高到低排序"
}
```

同步查询响应核心字段：

```json
{
  "question": "按分类统计项目金额，并按金额从高到低排序",
  "generatedSql": "SELECT category, SUM(amount) AS total_amount FROM table_data GROUP BY category ORDER BY total_amount DESC LIMIT 500",
  "rows": [],
  "columns": ["category", "total_amount"],
  "chartType": "BAR",
  "cacheLevel": "LLM",
  "executionTimeMs": 1234,
  "summary": "已按分类汇总项目金额。",
  "insights": ["科技分类金额最高"],
  "suggestions": ["按月份查看金额趋势"],
  "confidence": 0.83,
  "requiresClarification": false,
  "clarificationQuestion": null,
  "clarificationOptions": [],
  "intent": {},
  "agentPlan": {},
  "toolCalls": []
}
```

如果问题过于模糊，接口会返回正常响应而不是错误：

```json
{
  "question": "最近怎么样",
  "generatedSql": null,
  "rows": [],
  "columns": [],
  "chartType": "TABLE",
  "cacheLevel": "CLARIFICATION",
  "summary": "你想优先分析哪个方向？",
  "requiresClarification": true,
  "clarificationQuestion": "你想优先分析哪个方向？",
  "clarificationOptions": ["按分类统计金额总和", "查看最近 30 天数据趋势", "查看最近失败的操作日志"]
}
```

### 8.2 文件分析接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `POST` | `/api/ai/file/analyze` | 上传图片或 PDF 并分析。 |

限制：

- 支持类型：`image/png`、`image/jpeg`、`image/jpg`、`image/gif`、`image/webp`、`application/pdf`。
- 单文件最大：10MB。
- 会校验文件头魔数，Content-Type 与真实文件不匹配会拒绝。
- 响应包含后端真实 `toolCalls`，前端用于展示文件校验、输入预处理、模型分析和结果解析链路。

### 8.3 历史接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/ai/query-history/list` | 查询当前用户的 AI 查询历史。 |
| `DELETE` | `/api/ai/query-history/{id}` | 删除当前用户自己的某条查询历史。 |
| `DELETE` | `/api/ai/query-history/clear` | 清空当前用户查询历史。 |
| `GET` | `/api/ai/file-history/list` | 查询当前用户的文件分析历史。 |
| `DELETE` | `/api/ai/file-history/{id}` | 删除当前用户自己的某条文件分析历史。 |
| `DELETE` | `/api/ai/file-history/clear` | 清空当前用户文件分析历史。 |

历史服务会检查用户上下文，缺少用户上下文时返回空列表或拒绝删除，越权访问会记录指标。

## 9. 配置项

配置位于 `src/main/resources/application.yml:92`。

| 配置 | 默认值 | 说明 |
| --- | --- | --- |
| `ai.deepseek.api-key` | `${DEEPSEEK_API_KEY:sk-your-api-key}` | DeepSeek API Key。 |
| `ai.deepseek.base-url` | `https://api.deepseek.com` | DeepSeek API Base URL。 |
| `ai.deepseek.model` | `deepseek-chat` | SQL 与洞察生成模型。 |
| `ai.deepseek.timeout` | `60s` | DeepSeek 请求超时。 |
| `ai.deepseek.embedding.base-url` | `https://api.deepseek.com` | Embedding Base URL。 |
| `ai.deepseek.embedding.api-key` | `${DEEPSEEK_API_KEY:sk-your-api-key}` | Embedding API Key。 |
| `ai.deepseek.embedding.model` | `deepseek-chat` | Embedding 模型名。 |
| `ai.qwen-vl.api-key` | `${QWEN_VL_API_KEY:sk-your-api-key}` | Qwen-VL API Key。 |
| `ai.qwen-vl.base-url` | `https://dashscope.aliyuncs.com/compatible-mode/v1` | Qwen-VL Base URL。 |
| `ai.qwen-vl.model` | `qwen-vl-max` | 文件分析多模态模型。 |
| `ai.qwen-vl.timeout` | `120s` | Qwen-VL 请求超时。 |
| `ai.nl2sql.cache.exact-ttl` | `3600` | 精确缓存 TTL，单位秒。 |
| `ai.nl2sql.cache.semantic-ttl` | `7200` | 语义缓存 TTL，单位秒。 |
| `ai.nl2sql.cache.max-results` | `500` | 查询最大返回行数，同时用于 SQL LIMIT 规范化。 |
| `ai.nl2sql.cache.semantic-threshold` | `0.85` | pgvector 语义命中阈值。 |
| `ai.nl2sql.cache.semantic-topk` | `3` | pgvector 候选 TopK。 |
| `ai.ratelimit.file-analysis.max-requests` | `5` | 文件分析窗口内最大请求数。 |
| `ai.ratelimit.file-analysis.window-seconds` | `60` | 文件分析限流窗口秒数。 |
| `ai.history.retention-days` | `30` | 历史保留天数配置。 |
| `ai.history.cleanup-cron` | `0 0 3 * * ?` | 历史清理 Cron 配置。 |

`RateLimiter` 代码还支持查询接口限流默认值：`query.max-requests=20`、`query.window-seconds=60`，见 `src/main/java/com/epilogue/admin/modules/ai/runtime/RateLimiter.java:41`。

## 10. 可观测性

### 10.1 Micrometer 指标

`AiMetricsService` 注册的主要指标包括：

| 指标 | 说明 |
| --- | --- |
| `ai.llm.call.total` | LLM 调用总数。 |
| `ai.llm.call.success` | LLM 调用成功数。 |
| `ai.llm.call.failure` | LLM 调用失败数。 |
| `ai.llm.call.latency` | LLM 调用延迟。 |
| `ai.cache.hit` | 缓存命中次数，按 `level` 区分 `EXACT` / `SEMANTIC`。 |
| `ai.cache.miss` | 缓存未命中次数。 |
| `ai.token.consumed` | Token 消耗总量预留指标。 |

### 10.2 指标事件持久化

除 Micrometer 运行时指标外，`AiMetricsService` 会将关键事件写入 `ai_metric_event`：

- `LLM`：SQL 生成、SQL 修复、洞察生成、文件模型调用。
- `CACHE`：精确缓存、语义缓存命中和未命中。
- `INTENT`：意图识别类型、置信度和执行耗时。
- `TOOL`：工具调用名称、状态和耗时。
- `PIPELINE`：查询链路阶段进度、状态和耗时。
- `SQL_SAFETY`：SQL 安全拦截原因。
- `AI_FAILURE`、`SECURITY`、`SSE`：失败、越权和流式连接异常。

事件持久化失败只记录 warning，不会中断用户查询。

### 10.3 大屏快照

`snapshot()` 会返回：

- AI 查询总数。
- 意图平均置信度。
- 工具调用数。
- Pipeline 日志数。
- 缓存命中率。
- SQL 安全拦截数。
- 历史越权拦截数。
- AI/LLM/SSE 失败数。
- 查询趋势、置信度趋势。
- 意图分布、工具状态分布。
- 最近 Pipeline 日志。

## 11. 安全设计

1. **鉴权与用户隔离**：查询和历史接口使用当前登录用户上下文；历史删除/清空只操作当前用户数据。
2. **SSE Token 防泄露**：推荐短期 `taskId` 方案，避免将登录 Token 放入 EventSource URL。
3. **SQL 只读执行**：模型只负责生成候选 SQL，最终执行前必须通过 AST 安全校验。
4. **只读数据源**：查询执行使用 `readOnlyJdbcTemplate`，由 `ReadOnlyDataSourceConfig` 提供。
5. **表/字段白名单**：只允许查询 `AiDataCatalog` 中声明的业务表，并禁止敏感字段。
6. **文件魔数校验**：避免仅依赖 Content-Type，降低伪造上传风险。
7. **限流**：Redis Lua 滑动窗口限制高频 AI 请求；Redis 异常时默认放行，避免限流基础设施故障影响主业务。
8. **历史裁剪**：查询历史只保存前 20 行结果，避免大结果集长期落库。

## 12. 常量与枚举

常量统一放在 `constant` 包，避免魔法值散落：

| 类 | 说明 |
| --- | --- |
| `AiCacheLevel` | `EXACT`、`SEMANTIC`、`LLM`、`AGENT`、`CLARIFICATION`。 |
| `AiChartType` | `TABLE`、`LINE`、`BAR`、`PIE`。 |
| `AiHistoryStatus` | `SUCCESS`、`FAILURE`，并支持从 `OperationStatus` 转换。 |
| `AiPipelineStage` | 查询、澄清、SQL 修复、Agent、SSE 链路阶段和默认进度。 |
| `AiSseConstants` | SSE Header、事件名、字段名和标准阶段名。 |

## 13. 本地开发与验证

### 13.1 必要依赖

- JDK 17。
- MySQL：主库和只读库可指向同一实例，建议生产上使用真实只读账号。
- Redis：缓存、限流依赖。
- PostgreSQL + pgvector：语义缓存可选；异常时会降级跳过，不阻塞主查询。
- DeepSeek API Key：NL2SQL、数据洞察、Embedding。
- Qwen-VL API Key：文件分析。

### 13.2 推荐环境变量

```bash
export DB_USERNAME=root
export DB_PASSWORD=your-password
export DB_READONLY_USERNAME=readonly_user
export DB_READONLY_PASSWORD=readonly-password
export REDIS_HOST=localhost
export REDIS_PORT=6379
export PGVECTOR_HOST=localhost
export PGVECTOR_DB=epilogue_vector
export PGVECTOR_USERNAME=postgres
export PGVECTOR_PASSWORD=your-password
export DEEPSEEK_API_KEY=sk-xxx
export QWEN_VL_API_KEY=sk-xxx
```

### 13.3 测试

```bash
mvn test
```

当前已有 AI 相关测试覆盖：

- SQL 安全校验。
- Schema Context。
- 查询任务注册表。
- AI 指标快照。
- 澄清式对话判断。
- 结果集驱动图表推荐。
- 文件分析服务。
- 查询历史与文件历史权限边界。
- 指标事件表聚合查询与敏感明细字段拦截。

测试文件位于 `src/test/java/com/epilogue/admin/modules/ai`。

## 14. 扩展指南

### 14.1 新增可查询业务表

1. 在 `AiDataCatalog.queryableTables()` 中加入表名。
2. 在 `AiDataCatalog.schemaContext()` 中补充表说明、字段说明、典型问题和示例。
3. 如存在敏感字段，加入 `forbiddenColumns()`。
4. 为 `SqlSafetyValidator` 增加必要测试。

### 14.2 新增意图类型

1. 在 `IntentType` 中新增枚举。
2. 在 `IntentRecognizer` 中增加关键词或识别规则。
3. 在 `AgentOrchestrator` 中增加 Agent 计划。
4. 如需要直出结果，在 `AgentRuntime.tryExecute()` 中增加执行分支。
5. 在 `AiMetricsService.displayName()` 中增加展示名称。
6. 更新前端展示文案和测试用例。

### 14.3 新增图表类型

1. 在 `AiChartType` 中新增枚举。
2. 在 `ChartTypeDetector` 中增加推断规则。
3. 确保前端图表组件支持该类型。
4. 更新接口文档与前端类型定义。

### 14.4 新增外部模型供应商

1. 新建 `provider` 类封装鉴权、请求、响应解析和重试策略。
2. 通过配置注入 `base-url`、`api-key`、`model`、`timeout`。
3. 将调用成功/失败写入 `AiMetricsService.recordLlmCall()`。
4. 失败时抛出统一 `ServiceException` 或明确业务异常。
5. 为降级路径保留可用响应，避免模型故障导致整条链路不可用。

## 15. 常见问题

### 15.1 为什么 LLM 生成的 SQL 还要二次校验？

模型输出不可完全信任。即使 Prompt 中限制“只生成 SELECT”，仍可能输出多语句、系统表访问、敏感字段或危险函数，因此必须通过 `SqlSafetyValidator` 进行结构化安全校验。

### 15.2 为什么 SQL 修复后还要重新校验？

SQL 修复仍然是模型输出，不能直接执行。修复后的 SQL 必须再次经过 AST 安全校验和 LIMIT 规范化；执行失败只重试一次，避免无限循环和资源消耗。

### 15.3 为什么模糊问题返回澄清而不是直接猜测？

“最近怎么样”“看一下数据”这类问题缺少指标和对象，直接生成 SQL 容易产生错误查询。澄清式响应把用户选择前置，降低模型误判，也能在历史中沉淀用户意图。

### 15.4 pgvector 不可用会影响查询吗？

不会阻塞主流程。语义检索和向量保存异常都会记录 warning 并降级跳过，查询仍可继续走 LLM 实时生成。

### 15.5 为什么查询历史只保存前 20 行？

为了控制历史表体积和敏感数据扩散面。完整结果仍在本次响应中返回，历史只保存裁剪后的样本和原始行数。

### 15.6 文件分析为什么要校验魔数？

Content-Type 可以被客户端伪造。魔数校验通过文件头验证真实类型，避免伪装文件进入模型或后续处理链路。

### 15.7 为什么限流器 Redis 异常时默认放行？

限流属于保护性基础设施。若 Redis 故障时默认拒绝，会导致 AI 功能不可用；当前选择默认放行，保证业务可用性，同时记录错误日志。

## 16. 维护注意事项

- 不要在业务代码中散落 `EXACT`、`SEMANTIC`、`SUCCESS`、`TABLE`、SSE 字段名等魔法值，应使用 `constant` 包中的枚举/常量。
- 不要使用 `java.util.Date`；时间类型统一使用 `java.time`。
- 新增 SQL 能力时必须先补安全测试，再放开数据目录。
- 新增文件类型时必须同步补 Content-Type 白名单、魔数校验和测试。
- 修改 SSE 协议字段时需要同步前端 EventSource 消费逻辑。
- 修改模型 Prompt 后需要验证：SQL 安全、空结果、模型返回非 JSON、网络异常、限流、历史落库等路径。

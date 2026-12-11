# 数据流

一次自然语言查询从进入到返回，经过哪些组件、数据落在哪里、哪些内容会离开本机。本文只描述代码中真实存在的路径。

## 1. 入口与鉴权

| 端点 | 方法 | 鉴权 | 代码位置 |
| --- | --- | --- | --- |
| `/api/ai/query` | POST | `@RequireAdmin` + 频控 | `AiQueryController.java:79` |
| `/api/ai/query-tasks` | POST | `@RequireAdmin` + 频控，绑定当前用户 | `AiQueryController.java:92` |
| `/api/ai/query-tasks/{taskId}` | GET | 需登录，校验任务归属 | `AiQueryController.java:106` |
| `/api/ai/query-tasks/{taskId}/stream` | GET (SSE) | 不携带登录 token，仅凭短期不可猜 `taskId` | `AiQueryController.java:117` |

`@RequireAdmin` 由 `AdminAuthorizationAspect` 在方法执行前校验管理员角色；普通用户返回 403。SSE 端点被 `WebMvcConfig` 排除鉴权，任务在创建时已完成鉴权并绑定用户。

## 2. 查询主链路

入口：`AiQueryServiceImpl.query(question, progressListener)`（`AiQueryServiceImpl.java:110`）。

```text
自然语言问题
  │
  ├─ 1. 意图识别        intentRecognizer.recognize          :118
  ├─ 2. Agent 编排      agentOrchestrator.plan              :130
  ├─ 3. 澄清判断        clarificationAdvisor.advise         :140
  ├─ 4. Agent 路由执行  agentRuntime.tryExecute             :150
  ├─ 5. 精确缓存        cacheService.findByExactMatch       :160
  ├─ 6. 语义缓存        cacheService.findBySemanticSimilarity :178
  ├─ 7. 生成 SQL        deepSeekProvider.generateSql        :200
  ├─ 8. 安全校验        sqlSafetyValidator.validateAndNormalize :212
  ├─ 9. 只读执行        readOnlyJdbcTemplate.queryForList   :213 / :393
  ├─ 10. 图表 + 洞察    chartTypeDetector / applyDataInsight :225 / :236
  ├─ 11. 写缓存         save / saveEmbedding                :250 / :256
  └─ 12. 历史落库       saveHistory                         :259
```

第 3 步若判定需要澄清，直接返回澄清问题，不进入 SQL 生成。第 4 步若路由到专门 Agent 并成功执行，同样直接返回。

## 3. 缓存判定

### 精确匹配（第 1 层）

`AiQueryCacheService.findByExactMatch`（`AiQueryCacheService.java:81`）以问题 SHA-256 为 key 查 Redis（前缀 `ai:query:exact:`，TTL 由 `exact-ttl` 控制，默认 3600 秒）。

### 语义相似（第 2 层）

`findBySemanticSimilarity`（`AiQueryCacheService.java:92`）先查 Redis 语义层（前缀 `ai:query:semantic:`），未命中再走 pgvector：

1. `embeddingProvider.embed(question)` 生成查询向量（`AiQueryCacheService.java:105`）。
2. 启用双判据时调用 `findByDualCriteria`（`AiQueryCacheService.java:127`）：
   - 判据一：`vectorRepository.findTopKCandidates(embedding, theta1, topk)` 宽松召回（`:142`）。
   - 判据二：对每个候选比较结构，`dualCriteriaMatcher.isHit(sim, qSkeleton, candSkeleton)`（`:147`）。
3. 未启用双判据时退化为纯向量相似度查询（`:108`）。

判据二的结构比较在 `DualCriteriaMatcher.isHit`（`DualCriteriaMatcher.java:97`）：

- 先判硬冲突：聚合/分组/谓词集合非空且不相交，或「一方带过滤、另一方不带」（`:66`、`:75`）→ 直接不命中。
- 无硬冲突时，用 `alpha * J_ent + beta * J_pred + gamma * J_ast` 计算结构分，与 `theta2` 比较。

查询侧结构由 `IntentSkeletonExtractor` 用本地词典与规则抽取；候选侧结构在写缓存时已由 `SqlSkeletonExtractor` 预解析并落库（`AiQueryCacheService.java:180` 起），判定期不再解析 SQL。

**降级**：查询侧结构抽取置信度低于 `min-extract-confidence` 时，只用判据一 + 保守阈值 `fallback-theta1`（`AiQueryCacheService.java:131`）；宁可不命中，也不放宽结构校验。

缓存键与阈值均来自 `application.yml` 的 `ai.nl2sql.cache.*`。

## 4. SQL 安全与执行

`SqlSafetyValidator.validateAndNormalize`（`SqlSafetyValidator.java:78`）依次检查：

| 检查 | 位置 |
| --- | --- |
| 空 SQL、多语句/分号拼接 | `:80`、`:86` |
| `SELECT INTO` 文件导出 | `:91` |
| `FOR UPDATE` / `LOCK IN SHARE MODE` | `:95` |
| `SELECT *` | `:100` |
| 敏感列（密码、密钥配置、上传正文等） | `:105` |
| 危险函数 | `:114` |
| 仅单条、仅 `SELECT` | `:121`、`:126` |
| 系统库、未授权表 | `:155`、`:161` |

校验不通过时，`validateSqlWithRepair`（`AiQueryServiceImpl.java:315`）把问题、表结构、失败 SQL 与原因交给模型修复一次；修复后仍不通过则返回错误，不执行。

执行走独立只读数据源 `readOnlyJdbcTemplate`（`AiQueryServiceImpl.java:393`），Hikari 连接强制 `setReadOnly(true)`（`ReadOnlyDataSourceConfig.java:57`）。结果超过 `max-results`（默认 500）时截断（`:394`）。

## 5. SSE 流式链路

1. 前端 `POST /api/ai/query-tasks` 创建任务：`AiQueryTaskRegistry.create` 生成 UUID `taskId` 并绑定当前用户（`AiQueryTaskRegistry.java:32`、`:39`）。
2. 前端用 `taskId` 订阅 `GET /api/ai/query-tasks/{taskId}/stream`；`taskRegistry.start` 原子地把任务从待执行切到运行中（`:54`），避免重复订阅。
3. 查询过程中 `emitProgress` 按 `AiPipelineStage` 推送阶段；异常时 `taskRegistry.fail` 记录原因（`AiQueryServiceImpl.java:264` 起）。
4. 前端也可轮询 `GET /api/ai/query-tasks/{taskId}` 获取状态，服务端校验任务归属（`AiQueryController.java:106`）。

SSE 的状态保存在单机内存（`AiQueryTaskRegistry`），多实例部署需要额外的共享方案。

## 6. 外发到模型的数据

| 场景 | 外发内容 | 发送方 | 代码位置 |
| --- | --- | --- | --- |
| SQL 生成 | 自然语言问题 + 表结构目录（表名/列名/说明/常见问题，**不含行数据**） | DeepSeek | `DeepSeekProvider.java:165`；目录见 `AiDataCatalog.schemaContext` |
| SQL 自动修复 | 问题 + 表结构 + 错误信息 + 失败 SQL | DeepSeek | `AiQueryServiceImpl.java:341`、`:375` |
| 结果洞察 | 问题 + 推荐图表 + SQL + 列名 + **前 20 行结果样本** | DeepSeek | `DeepSeekProvider.java:308`；样本上限 `AiQueryServiceImpl.java:54` |
| 查询向量化 | 查询文本 | DashScope `text-embedding-v3` | `application.yml:109` |
| 文件分析 | 文件 Base64 内容 + MIME + 文件名 | Qwen-VL | `QwenVlProvider.java:86` |

**不出本机**：完整结果集（仅前 20 行样本进入洞察）、Redis 缓存内容、pgvector 向量库、MySQL 业务数据（SQL 在只读连接上本地执行）。

## 7. 数据落点

| 存储 | 内容 | 代码位置 |
| --- | --- | --- |
| Redis | 精确缓存（`ai:query:exact:`）、语义缓存（`ai:query:semantic:`） | `AiQueryCacheService.java:81`、`:92` |
| pgvector | 问题向量 + SQL 结构指纹 + 结果快照 | `AiQueryCacheService.java:180` 起 |
| MySQL | `ai_query_history`、`ai_metric_event`、`ai_file_analysis_history` | `AiQueryServiceImpl.java:528` 起 |

## 8. 边界一览

- 缓存只服务只读查询；写操作不经过缓存。
- 判据二依赖数据目录与词典覆盖度；覆盖不足时降级为不命中。
- 外发到生成模型的是问题、表结构与最多 20 行样本，不是完整结果集。
- SSE 与任务状态按单机内存设计。

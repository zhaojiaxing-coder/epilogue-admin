# AI 模块 Reference

用于 NL2SQL、Agent 编排、意图识别、模型供应商、文件分析、AI 前后端协议任务。

## 先看哪里

- 查询入口：`modules/ai/controller/AiQueryController.java`
- 查询主链路：`modules/ai/service/AiQueryServiceImpl.java`
- 意图识别：`modules/ai/query/IntentRecognizer.java`
- Agent 计划：`modules/ai/query/AgentOrchestrator.java`
- 非 NL2SQL Agent：`modules/ai/query/AgentRuntime.java`
- 数据目录和白名单：`modules/ai/query/AiDataCatalog.java`
- SQL 安全：`modules/ai/query/SqlSafetyValidator.java`
- 图表推断：`modules/ai/query/ChartTypeDetector.java`
- 模型供应商：`modules/ai/provider`
- 前端查询页：`frontend/src/views/ai/AiQueryView.vue`

## 查询主链路

```text
question
  -> IntentRecognizer
  -> AgentOrchestrator
  -> ClarificationAdvisor
  -> AgentRuntime.tryExecute
  -> exact cache
  -> semantic cache
  -> DeepSeek generate SQL
  -> SqlSafetyValidator
  -> readOnlyJdbcTemplate
  -> ChartTypeDetector
  -> DeepSeek insights
  -> cache / embedding / history / metrics
```

`DATA_QUERY` 和 `CHART_GENERATION` 继续走 NL2SQL。`LOG_ANALYSIS`、`GENERAL_HELP`、`FILE_ANALYSIS` 由 `AgentRuntime` 规则直出或引导。

## 新增 AI 意图

1. 在 `IntentType` 增加意图、标签和目标 Agent。
2. 在 `IntentRecognizer` 增加关键词或识别规则。
3. 在 `AgentOrchestrator` 增加 `AgentPlan`。
4. 如果不走 NL2SQL，在 `AgentRuntime.tryExecute()` 增加执行分支。
5. 在 `AiMetricsService` 增加默认分布和展示名。
6. 更新 `modules/ai/README.md`。
7. 同步前端 `AiQueryView.vue` 的阶段、标签和展示 fallback。
8. 补意图识别、执行分支或集成测试。

## 新增可查询数据

1. `AiDataCatalog.queryableTables()` 增加表名。
2. `AiDataCatalog.schemaContext()` 增加字段说明、典型问题和示例。
3. `AiDataCatalog.forbiddenColumns()` 增加敏感字段。
4. `SqlSafetyValidatorTest` 覆盖允许/拒绝边界。
5. `SchemaContextProviderTest` 覆盖 prompt 可见性。

## 新增图表类型

1. `AiChartType` 增加枚举。
2. `ChartTypeDetector` 增加推断规则。
3. `AiQueryView.vue` 增加 ECharts option。
4. 处理未知 chartType fallback 为表格。
5. 补 `ChartTypeDetectorTest`。

## 新增模型供应商

- 新 provider 只封装鉴权、请求、响应解析和错误转换。
- `base-url`、`api-key`、`model`、`timeout` 必须来自配置。
- provider 记录 LLM 成功/失败指标，不保存业务历史。
- 业务 fallback 放 service 层。
- 日志禁止输出 API Key、完整大文件、完整敏感 prompt。

## 文件分析

修改文件类型或输出字段时同步：

- `AiFileServiceImpl`：Content-Type、文件大小、魔数、预处理、历史保存。
- `QwenVlProvider`：模型调用和 JSON 解析。
- `AiFileAnalysisResult` / `FileAnalysisResponse`。
- `schema.sql` 的 `ai_file_analysis_history`。
- `AiFileView.vue`。
- 文件服务测试覆盖伪造类型、超大文件、模型异常。

## 常见坑

- 后端新增 `AiPipelineStage` 后忘记前端 `stageStepMap`。
- 后端新增 `AiCacheLevel` 后前端显示成裸枚举或历史标签错误。
- prompt 允许的表和 SQL 安全白名单不一致。
- 规则 Agent 返回结果但没保存 `intent`、`agentPlan`、`toolCalls`。
- 缓存命中结果要重新应用本次 intent 和 agentPlan，避免复用旧上下文。

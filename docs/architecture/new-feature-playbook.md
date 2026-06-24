# 新功能接入清单

本文档用于新增功能前快速确认落点，避免跨模块随手修改。

## 1. 后端业务能力

1. 在 `src/main/java/com/epilogue/admin/modules/<domain>` 下延续既有分层。
2. Controller 只处理 HTTP 协议、参数校验和 DTO 转换。
3. Service 承载业务流程、权限判断和事务边界。
4. Mapper 只做数据访问，不写业务分支。
5. 新增表时同步模型、Mapper、`schema.sql` 和必要测试。

## 2. 前端页面

1. 页面放在 `frontend/src/views/<domain>`。
2. 可复用组件放在 `frontend/src/components`。
3. 新增页面必须同步路由、菜单种子数据和权限守卫。
4. 复杂列表使用稳定列宽、加载态和空态，避免布局跳动。

## 3. AI 能力

1. 新增意图：改 `IntentType`、`IntentRecognizer`、`AgentOrchestrator` 和前端展示。
2. 新增 SQL 能力：先补 `AiDataCatalog` 和 `SqlSafetyValidator` 测试，再放开查询。
3. 新增模型调用：封装在 `provider`，成功/失败写入 `AiMetricsService`。
4. 新增响应字段：同步 DTO、运行结果模型、历史落库、前端渲染和 README。
5. 新增链路阶段：同步 `AiPipelineStage`、SSE 进度和前端步骤条。

## 4. 数据库变更

1. 初始化脚本放在 `src/main/resources/db/schema.sql`。
2. PostgreSQL/pgvector 独立脚本放在 `src/main/resources/db/pgvector-init.sql`。
3. 只读账号授权放在 `src/main/resources/db/mysql-readonly.sql`。
4. 敏感字段必须加入 SQL 安全黑名单或从 AI 数据目录中隐藏。

## 5. 验证

按改动范围选择最小验证：

- 后端编译：`mvn -DskipTests compile`
- 后端相关单测：`mvn -Dtest=<TestClass> test`
- 前端构建：`cd frontend && npm run build`
- 格式检查：`git diff --check`

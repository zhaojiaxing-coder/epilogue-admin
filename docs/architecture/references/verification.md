# 验证 Reference

用于选择测试、构建和交付前检查命令。

## 默认命令

```bash
mvn test
cd frontend && npm run build
cd frontend && npm run lint
```

## 按改动面选择

- 后端 service、mapper、SQL 安全、历史权限：跑 `mvn test`。
- 前端页面、路由、类型、样式：跑 `cd frontend && npm run build`。
- 前端代码风格或 TS/Vue 结构：跑 `cd frontend && npm run lint`。
- 只改 Markdown/架构文档：可不跑构建，但最终说明未运行。

## AI 模块重点测试

- `SqlSafetyValidatorTest`：SQL 白名单、敏感字段、危险函数、多语句。
- `SchemaContextProviderTest`：AI prompt 可见表和敏感字段提示。
- `ChartTypeDetectorTest`：图表类型推断。
- `ClarificationAdvisorTest`：模糊问题澄清。
- AI service/controller 测试：历史、SSE、限流、失败路径。
- 文件分析测试：类型白名单、魔数、模型失败、历史保存。

## 提交前检查

1. `git status --short` 确认只包含预期文件。
2. `git diff --stat` 检查改动规模是否符合任务。
3. 检查新增协议字段是否有前后端同步。
4. 检查新增数据字段是否有 schema/model/test 同步。
5. 检查新增 AI 能力是否有前端 fallback 和安全测试。

## 不能验证时

最终说明必须包含：

- 未运行的命令。
- 原因，例如依赖缺失、服务不可用、网络限制、任务只改文档。
- 已做的替代检查，例如 `git diff`、局部文件检查。

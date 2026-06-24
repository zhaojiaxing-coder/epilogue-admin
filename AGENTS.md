# Epilogue Admin Agent Skill

本文件是 AI 编码 agent 的入口。先用它判断任务类型，再按需读取 `docs/architecture/references/` 中的细节文件。不要一开始加载所有文档。

## 快速识别

- 后端业务/API/权限/事务：读 `docs/architecture/references/backend.md`。
- 前端页面/路由/菜单/交互：读 `docs/architecture/references/frontend.md`。
- AI 查询/NL2SQL/Agent/模型/文件分析：读 `docs/architecture/references/ai.md`。
- 数据库/schema/字段/初始化数据：读 `docs/architecture/references/data.md`。
- 测试、构建、交付前检查：读 `docs/architecture/references/verification.md`。
- 不确定改动面：先读 `docs/architecture/README.md`，再读 `docs/architecture/new-feature-playbook.md`。

## 工作流程

1. 复述任务类型和将要读取的 reference。
2. 只读取相关 reference；不要为了小任务全仓扫描。
3. 按模块边界修改代码，避免顺手重构无关文件。
4. 协议变化必须同时检查后端 DTO/常量、前端消费、历史落库和测试。
5. 完成后运行最小必要验证；未运行要说明原因。

## 硬约束

- `common/` 只放跨模块基础设施，不放业务流程。
- `controller` 不直接访问 mapper，不承载核心业务逻辑。
- 后端菜单不等于前端路由；新增页面必须同步两边。
- AI 模块新增 stage、cache level、chart type、response field 时必须同步 `frontend/src/views/ai`。
- 数据库变更必须同步 `schema.sql`、model、测试和前端展示面。

## 常用命令

- 后端测试：`mvn test`
- 前端构建：`cd frontend && npm run build`
- 前端 lint：`cd frontend && npm run lint`

# Agent 工作约定

本文件是 AI 编码 agent 进入仓库后的第一入口。目标是让新需求能按固定路径落到项目里，减少先全仓搜索再猜结构的成本。

## 项目形态

- 后端：Spring Boot 3 / Java 17 / MyBatis Plus，源码在 `src/main/java/com/epilogue/admin`。
- 前端：Vue 3 / TypeScript / Element Plus / Pinia / Vue Router，源码在 `frontend/src`。
- 数据库脚本：`src/main/resources/db/schema.sql`，Docker 相关文件在根目录和 `frontend/`。
- 架构说明：先读 `docs/architecture/README.md`，新增功能按 `docs/architecture/new-feature-playbook.md` 执行。

## 后端边界

- `common/` 只放跨模块基础设施：响应、异常、安全、日志、工具类。
- `config/` 只放 Spring / 数据源 / Web / 缓存等配置。
- `modules/<domain>/controller` 只处理 HTTP 协议、鉴权注解、DTO 转换。
- `modules/<domain>/service` 承载业务流程和事务边界。
- `modules/<domain>/mapper` 只做 MyBatis Plus 数据访问。
- `modules/<domain>/model` 是持久化模型或运行结果模型。
- `modules/<domain>/dto` 是接口输入输出对象，不要把 controller 里的 Map 当长期协议。

新增业务模块时，优先复制既有模块结构：`controller` / `service` / `mapper` / `model` / `dto` / 对应测试。不要把新业务塞进 `common` 或现有无关模块。

## AI 模块边界

AI 相关代码集中在 `src/main/java/com/epilogue/admin/modules/ai`：

- `controller/`：查询、文件分析、历史接口。
- `service/`：完整业务链路，负责历史、缓存、指标、异常收敛。
- `query/`：NL2SQL、意图识别、Agent 编排、数据目录、SQL 安全、图表推断。
- `provider/`：外部模型调用封装。
- `runtime/`：限流、任务注册、工具轨迹、指标快照。
- `constant/`：前后端协议枚举和链路阶段。

修改 AI 协议字段、阶段、缓存层级、图表类型时，必须同步检查 `frontend/src/views/ai` 的消费逻辑。

## 前端边界

- `frontend/src/router/index.ts` 是真实路由表。
- `frontend/src/stores/app.ts` 拉取后端动态菜单，但菜单不等于动态路由。
- `frontend/src/api/index.ts` 只放 Axios 实例和通用拦截，不放业务 API 拼装。
- 页面放在 `frontend/src/views/<domain>`，复用逻辑放在 `frontend/src/composables`。
- 公共 UI 组件放在 `frontend/src/components`，不要把业务查询逻辑塞进公共组件。

新增页面时，至少同步：路由、菜单种子数据、权限守卫、页面组件、必要 API 调用。

## 快速接入流程

1. 先判断需求类型：后端业务模块 / 前端页面 / AI 能力 / 数据库变更 / 部署配置。
2. 按 `docs/architecture/new-feature-playbook.md` 找对应清单。
3. 只改相关模块，避免跨模块顺手重构。
4. 新增协议枚举或字段时，后端 DTO、前端类型/渲染、历史落库、测试一起改。
5. 新增数据库字段或表时，同步模型、mapper 使用点、初始化 SQL 和测试数据。
6. 完成后运行最小验证命令；如果没跑，最终说明原因。

## 验证命令

- 后端单测：`mvn test`
- 前端构建：`cd frontend && npm run build`
- 前端 lint：`cd frontend && npm run lint`

优先跑与改动相关的测试。大范围架构或协议改动再跑全量验证。

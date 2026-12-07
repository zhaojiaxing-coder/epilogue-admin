# Epilogue Admin 项目约定

技术栈：Java 17 · Spring Boot 3.5.14 · MyBatis-Plus · MySQL 8 · Spring Security + JWT · Vue 3.4 + Vite 5.4 + Element Plus 2.7

本文件是 AI 编码 agent 的入口：先用它判断任务类型，再按需读取 `docs/architecture/references/` 中的细节文件。**不要一开始加载所有文档。**

## Commands

```bash
mvn test                                              # 后端全量测试
mvn test -Dtest=XxxTest                               # 单个测试类
mvn -q test-compile                                   # 编译测试（改完先跑，比跑测试快）
npm --prefix frontend run dev                         # 前端开发服务
npm --prefix frontend run build                       # 类型检查 + 前端构建
npm --prefix frontend run lint                        # 前端 lint
npm --prefix frontend run test                        # 前端 Vitest（单次执行）
```

命令从仓库根执行，前端脚本以 `frontend/package.json` 为准。`build` 已包含
`vue-tsc --noEmit`；不使用可能临时下载包的 `npx` 来替代仓库已有脚本。

## 按任务读参考（不要全仓扫描）

| 任务类型 | 先读 |
|---|---|
| 后端业务 / API / 权限 / 事务 | `docs/architecture/references/backend.md` |
| 前端页面 / 路由 / 菜单 / 交互 | `docs/architecture/references/frontend.md` |
| AI 查询 / NL2SQL / Agent / 模型 / 文件分析 | `docs/architecture/references/ai.md` |
| 数据库 / schema / 字段 / 初始化数据 | `docs/architecture/references/data.md` |
| 测试、构建、交付前检查 | `docs/architecture/references/verification.md` |
| 不确定改动面 | 先读 `docs/architecture/README.md`，再读 `docs/architecture/new-feature-playbook.md` |

## 工作流程

架构降熵或连接生命周期任务：先读 `docs/governance/PROGRESS.md` 与 `docs/governance/TASKS.md`，再按需读该目录的 ADR；未运行的守卫不视为验收通过。

1. 复述任务类型和将要读取的 reference。
2. 只读取相关 reference；不要为了小任务全仓扫描。
3. 按模块边界修改代码，避免顺手重构无关文件。
4. 协议变化必须同时检查后端 DTO/常量、前端消费、历史落库和测试。
5. 完成后运行最小必要验证；未运行要说明原因。

## ✅ Always

- `common/` 只放跨模块基础设施，不放业务流程。
- 数据库变更必须同步 `schema.sql`、model、测试和前端展示面（改完跑测试验证）。
- 新增页面必须同步后端菜单与前端路由两边。

## ⚠️ Ask first

- 改 `docs/architecture/references/` 下的现行参考文档
- 动 `schema.sql` 的表结构（已有库需评估迁移）
- 新增第三方依赖

## 🚫 Never

- `controller` 直接访问 mapper，或在 controller 里写核心业务逻辑。
- AI 模块新增 stage / cache level / chart type / response field 时不同步 `frontend/src/views/ai`。
- `git add -A` / `git add .`（工作区可能有其他 agent 的未完成改动）。
- 密钥写进仓库（一律环境变量）。

## 验证本文件生效

新开一个 agent 会话，先问一句：「你加载了哪些项目指令文件？这个仓库跑后端测试用什么命令？」——答不上 `mvn test` 或上面 Commands 区里的命令，说明本文件没被加载，先解决加载问题再开始干活。

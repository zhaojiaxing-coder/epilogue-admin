# 新功能接入 Playbook

用于从需求快速定位改动面。先选择场景，再读取列出的 reference。

## 场景路由

| 需求类型 | 必读 reference | 常见文件 |
| --- | --- | --- |
| 新增后端 API / 业务模块 | `references/backend.md`, `references/data.md`, `references/verification.md` | `modules/<domain>`, `schema.sql`, `src/test/java` |
| 新增前端页面 / 菜单 | `references/frontend.md`, `references/data.md`, `references/verification.md` | `frontend/src/router`, `frontend/src/views`, `sys_menu` |
| 新增 AI 查询能力 | `references/ai.md`, `references/frontend.md`, `references/verification.md` | `modules/ai/query`, `AiQueryServiceImpl`, `AiQueryView.vue` |
| 新增可查询数据 | `references/ai.md`, `references/data.md`, `references/verification.md` | `AiDataCatalog`, `SqlSafetyValidatorTest`, `schema.sql` |
| 新增文件分析能力 | `references/ai.md`, `references/data.md`, `references/frontend.md` | `AiFileServiceImpl`, `QwenVlProvider`, `AiFileView.vue` |
| 修改前后端协议 | `references/backend.md`, `references/frontend.md`, `references/verification.md` | DTO、常量、Vue 消费点、历史模型 |
| 修改数据库字段 | `references/data.md`, `references/backend.md`, `references/frontend.md` | `schema.sql`, model, mapper 使用点, 页面字段 |

## 通用执行顺序

1. 写下任务类型和将要读取的 reference。
2. 查找同域已有实现，优先复用本仓模式。
3. 先改数据结构和 DTO，再改 service/controller，最后改前端展示。
4. 对 AI 或 SSE 协议，先确认前端 fallback，再增加后端枚举。
5. 补测试或更新既有测试。
6. 按 `references/verification.md` 选择最小验证命令。

## 新功能最小完成定义

- 用户入口可见：页面、菜单、API 或命令入口已接上。
- 权限边界清楚：普通用户和管理员行为明确。
- 数据边界清楚：schema、model、DTO 和前端字段一致。
- 失败路径清楚：参数错误、权限错误、外部服务失败有明确响应。
- AI 接入清楚：若影响 AI，prompt、SQL 安全、前端展示和历史均同步。
- 验证结果清楚：最终说明跑了什么，没跑什么。

## 需要先停下确认的情况

- 需求会改变认证、角色、权限模型。
- 需求会暴露新的敏感数据给 NL2SQL。
- 需求需要删除表、清空数据或迁移生产数据。
- 前后端协议不兼容且没有旧数据 fallback。
- 外部模型供应商、API Key 或部署环境不明确。

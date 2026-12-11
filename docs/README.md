# 文档索引

Epilogue Admin 的文档地图。根目录 [README](../README.md) 负责项目定位与快速总览，本目录放深入说明。

## 按目标找文档

| 我想… | 看这篇 |
| --- | --- |
| 把项目跑起来 | [quickstart.md](quickstart.md) |
| 看一次查询内部如何流转、数据去了哪里 | [data-flow.md](data-flow.md) |
| 理解双判据缓存的结构判定 | [判据二-无LLM结构获取设计.md](判据二-无LLM结构获取设计.md)、[双判据算法实现方案.md](双判据算法实现方案.md) |
| 接入新模块或改动后端分层 | [architecture/README.md](architecture/README.md) |
| 做部署与运维 | [deploy.md](deploy.md) |
| 提交代码或 PR | [../CONTRIBUTING.md](../CONTRIBUTING.md) |
| 报告安全问题 | [../SECURITY.md](../SECURITY.md) |
| 看版本变更 | [../CHANGELOG.md](../CHANGELOG.md) |
| 让 AI 工具快速了解项目 | [llms.txt](llms.txt) |

## 推荐阅读顺序

**第一次接触项目**

1. 根目录 [README](../README.md)：定位、对比、FAQ、Roadmap
2. [quickstart.md](quickstart.md)：起服务并跑通一次查询
3. [data-flow.md](data-flow.md)：知道每一步发生什么

**准备修改代码**

1. [architecture/README.md](architecture/README.md)：模块边界与接入方式
2. [data-flow.md](data-flow.md)：NL2SQL 与缓存链路
3. [判据二-无LLM结构获取设计.md](判据二-无LLM结构获取设计.md)：结构校验的约束与降级
4. [../CONTRIBUTING.md](../CONTRIBUTING.md)：测试与 PR 流程

**做架构或安全评审**

1. [data-flow.md](data-flow.md)：外发数据清单与安全落点
2. [../SECURITY.md](../SECURITY.md)：只读边界、越权面与部署建议
3. [architecture/](architecture/)：模块职责、参考文档与验证方式

## 文档清单

| 文档 | 内容 |
| --- | --- |
| [quickstart.md](quickstart.md) | Docker Compose / 本地开发、初始化、成功判据、缓存拒命中验证 |
| [data-flow.md](data-flow.md) | 鉴权、缓存判定、SQL 校验、只读执行、SSE、外发数据 |
| [判据二-无LLM结构获取设计.md](判据二-无LLM结构获取设计.md) | 查询侧结构抽取、候选侧预解析、硬冲突与降级 |
| [双判据算法实现方案.md](双判据算法实现方案.md) | 缓存匹配算法与实现细节 |
| [权限模块-RBAC-ABAC增强设计.md](权限模块-RBAC-ABAC增强设计.md) | 权限模型设计 |
| [SOLID架构审查报告.md](SOLID架构审查报告.md) | 架构审查记录 |
| [后端审查与修复报告.md](后端审查与修复报告.md) | 后端问题与修复记录 |
| [architecture/README.md](architecture/README.md) | 架构导航、新功能接入路由 |
| [deploy.md](deploy.md) | 部署说明 |
| [governance/](governance/) | 任务与进展记录 |
| [experiment/](experiment/) | 双判据实验数据 |
| [llms.txt](llms.txt) | 面向 LLM 的项目摘要与文档索引 |

## 维护约定

- 新增对外接口时，同时更新 [data-flow.md](data-flow.md) 的链路与外发表。
- 新增部署依赖或环境变量时，同时更新 [quickstart.md](quickstart.md) 与 [../.env.example](../.env.example)。
- 文档中的代码位置使用 `文件:行号`，方便跳转与核对。

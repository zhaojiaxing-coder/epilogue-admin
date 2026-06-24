# 架构地图

本文档描述项目的结构边界和新增能力的落点。它不是业务说明书，而是给开发者和 AI agent 用的导航图。

## 总体分层

```text
frontend/src
  api/              通用请求实例
  router/           前端真实路由
  stores/           Pinia 状态
  views/            页面
  components/       跨页面组件
  composables/      可复用组合式逻辑

src/main/java/com/epilogue/admin
  common/           跨模块基础设施
  config/           Spring 和中间件配置
  modules/
    auth/           登录、用户身份、个人信息
    system/         菜单、字典、配置、操作日志
    content/        表格数据、文件、数据大屏
    notification/   通知和 SSE 推送
    ai/             NL2SQL、Agent 编排、文件分析、AI 历史
```

后端按领域模块分包，前端按页面域分目录。新增内容优先落到既有领域模块；只有存在独立生命周期和独立接口面时才新增 `modules/<domain>`。

## 依赖方向

- `controller -> service -> mapper/model`。
- `controller` 不直接访问 mapper。
- `service` 可以组合同模块 mapper，也可以调用其他模块 service；跨模块直接访问 mapper 前先确认是否破坏业务边界。
- `common` 不能依赖任何 `modules` 包。
- `provider` 只封装外部模型/API，不写业务编排。
- `runtime` 只放运行态基础设施，不写具体业务页面逻辑。

## 后端模块标准形状

```text
modules/<domain>/
  controller/       HTTP API、参数校验、响应转换
  service/          业务流程、事务、权限内聚
  mapper/           MyBatis Plus Mapper
  model/            持久化模型、运行模型
  dto/              请求/响应 DTO
```

不是每个模块都必须有全部目录。目录是否存在由业务需要决定，避免空壳包。

## AI 模块结构

```text
modules/ai/
  controller/       /api/ai 查询、文件分析、历史接口
  service/          查询主链路、文件分析主链路、历史服务
  query/            意图识别、Agent 计划、NL2SQL、SQL 安全、图表推断
  provider/         DeepSeek、Embedding、Qwen-VL 等模型供应商
  runtime/          限流、任务注册、指标、工具调用轨迹
  constant/         AI 前后端协议常量
```

当前 AI 查询主链路在 `AiQueryServiceImpl` 中串联：意图识别、Agent 计划、澄清、非 NL2SQL Agent、缓存、SQL 生成、安全校验、执行、洞察、缓存和历史。

这条链路的扩展风险点是协议同步：新增意图、阶段、缓存层级、图表类型或工具轨迹字段时，必须同步前端 `AiQueryView.vue` 的展示逻辑。

## 前端结构

前端菜单和路由是两个概念：

- 菜单：后端 `sys_menu` 表和 `/api/system/menu/routes` 提供显示项。
- 路由：`frontend/src/router/index.ts` 决定哪些路径能被 Vue 加载。

新增页面时只加菜单不够，必须同时加路由和页面组件。权限类页面还要更新路由守卫里的权限路径。

## 数据结构

- 初始化 SQL：`src/main/resources/db/schema.sql`。
- 持久化模型：对应 `modules/<domain>/model`。
- MyBatis Plus mapper：对应 `modules/<domain>/mapper`。
- 前端列表/表单字段：对应 `frontend/src/views/<domain>`。

数据库变更必须把初始化脚本、模型字段、测试和前端展示作为一个整体处理。

## 结构优化原则

- 用模块边界减少搜索空间，让 agent 先定位再改代码。
- 用 DTO 和常量稳定协议，不让字符串散落到 controller、service 和前端页面里。
- 用测试锁住安全边界，例如 SQL 安全、历史权限、文件魔数校验。
- 用文档记录新增能力的落点，避免每次从全仓反推架构。

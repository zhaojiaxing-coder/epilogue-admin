# 架构导航

本目录是项目级 agent skill 的细节层。入口是根目录 `AGENTS.md`；这里负责按任务类型渐进式披露上下文。

## 目录

```text
docs/architecture/
  README.md                    当前导航
  new-feature-playbook.md      新功能接入路由
  references/
    backend.md                 后端模块、API、权限、事务
    frontend.md                Vue 页面、路由、菜单、状态、交互
    ai.md                      NL2SQL、Agent、模型、文件分析
    data.md                    schema、model、初始化数据、AI 数据安全
    verification.md            测试、构建、交付前检查
```

## 加载策略

1. 先读 `AGENTS.md` 判断任务类型。
2. 任务是新增功能时读 `new-feature-playbook.md`。
3. 只读相关 reference：
   - API 或后端流程：`references/backend.md`
   - 前端页面或菜单：`references/frontend.md`
   - AI 能力或协议：`references/ai.md`
   - 数据库或字段：`references/data.md`
   - 验证策略：`references/verification.md`
4. 如果任务跨端，按实际改动面读取多个 reference。

## 项目地图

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

## 架构原则

- 先定位模块，再改代码。
- 让协议字段集中在 DTO、常量或类型定义，不散落字符串。
- 后端按 `controller -> service -> mapper/model` 流动。
- 前端菜单和路由分开维护。
- AI 协议变化必须同步后端、前端、历史、测试。
- 数据库变化必须同步 schema、model、前端展示和测试。

# 后端 Reference

用于后端 API、业务模块、权限、事务、服务编排类任务。

## 先看哪里

- 入口类：`src/main/java/com/epilogue/admin/EpilogueAdminApplication.java`
- 公共基础：`src/main/java/com/epilogue/admin/common`
- Spring 配置：`src/main/java/com/epilogue/admin/config`
- 业务模块：`src/main/java/com/epilogue/admin/modules/<domain>`
- 测试：`src/test/java/com/epilogue/admin/modules/<domain>`

## 模块标准形状

```text
modules/<domain>/
  controller/       HTTP API、参数校验、响应转换
  service/          业务流程、事务、权限内聚
  mapper/           MyBatis Plus Mapper
  model/            持久化模型、运行模型
  dto/              请求/响应 DTO
```

不是每个模块都必须有所有目录。按业务需要创建，避免空壳包。

## 依赖方向

- `controller -> service -> mapper/model`
- `controller` 不直接访问 mapper。
- `service` 可以调用同模块 mapper；跨模块优先调用对方 service。
- `common` 不能依赖 `modules`。
- `config` 不放业务分支逻辑。

## 新增 API 清单

1. 新增或复用 request/response DTO。
2. 在 service 中实现业务流程和事务边界。
3. 在 controller 中添加接口、校验注解、权限注解和 `ApiResponse` 包装。
4. 需要审计时添加 `@OperationLog`。
5. 需要管理员权限时添加 `@RequireAdmin` 或复用现有权限工具。
6. 补 service 测试；有鉴权/参数/异常行为时补 controller 测试。

## 常见落点

- 用户和登录：`modules/auth`
- 菜单、字典、配置、操作日志：`modules/system`
- 表格数据、文件、数据大屏：`modules/content`
- 通知和 SSE：`modules/notification`
- AI 查询和文件分析：`modules/ai`

## 常见坑

- 不要把查询参数和响应字段长期放在 `Map<String,Object>` 中，稳定协议应建 DTO。
- 不要在 controller 写事务或复杂业务分支。
- 不要把某个业务模块的 helper 放进 `common`，除非至少两个模块复用且无业务语义。
- 不要绕过 service 直接访问其他模块 mapper。
- 修改角色、权限、登录态时，同时检查 `SecurityUtils`、认证拦截器、前端路由守卫。

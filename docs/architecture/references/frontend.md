# 前端 Reference

用于 Vue 页面、路由、菜单、状态管理、交互和可视化任务。

## 先看哪里

- 路由：`frontend/src/router/index.ts`
- 请求实例：`frontend/src/api/index.ts`
- 全局状态：`frontend/src/stores`
- 页面：`frontend/src/views/<domain>`
- 公共组件：`frontend/src/components`
- 可复用逻辑：`frontend/src/composables`
- 全局样式：`frontend/src/assets/styles`

## 路由和菜单

菜单和路由是两套系统：

- 后端菜单：`sys_menu` 表和 `/api/system/menu/routes` 控制侧边栏显示。
- 前端路由：`frontend/src/router/index.ts` 控制 Vue 是否能加载页面。

新增页面至少同步：

1. 新建页面组件。
2. 添加前端路由。
3. 更新 `schema.sql` 中 `sys_menu` 种子数据。
4. 管理员页面更新路由守卫权限路径。
5. 侧边栏图标必须来自 Element Plus icons 中已导入的图标，或同步导入。

## 页面组织

- 页面放在 `views/<domain>`。
- 只被一个页面使用的局部组件可放页面附近；跨页面复用再放 `components`。
- 表格分页、导出、防抖、SSE 等逻辑优先放 `composables`。
- API 调用使用 `request` 实例，不要另建 axios。

## AI 页面同步点

修改 AI 后端协议时检查 `frontend/src/views/ai/AiQueryView.vue`：

- `stageStepMap`：SSE 阶段映射。
- cache label/tag：缓存层级文案。
- `chartOption`：图表类型渲染。
- result panel：summary、insights、suggestions、toolCalls、agentPlan。
- history drawer：历史字段兼容。

修改文件分析协议时检查 `frontend/src/views/ai/AiFileView.vue`。

## 常见坑

- 只加后端菜单不加前端路由，页面会 404。
- 只加路由不加菜单，页面可访问但侧边栏不可见。
- 普通用户权限要在后端和前端双层兜底，前端守卫不能替代后端鉴权。
- 新增响应字段要处理空值和老历史数据。
- 长文本、SQL、toolCalls 要允许换行或横向滚动，避免撑破移动端布局。

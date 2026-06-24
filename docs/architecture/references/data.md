# 数据 Reference

用于 schema、模型字段、初始化数据、白名单和数据权限任务。

## 先看哪里

- MySQL 初始化：`src/main/resources/db/schema.sql`
- 只读库初始化：`src/main/resources/db/mysql-readonly.sql`
- pgvector 初始化：`src/main/resources/db/pgvector-init.sql`
- 持久化模型：`src/main/java/com/epilogue/admin/modules/<domain>/model`
- Mapper：`src/main/java/com/epilogue/admin/modules/<domain>/mapper`
- AI 可见数据目录：`src/main/java/com/epilogue/admin/modules/ai/query/AiDataCatalog.java`

## 数据库变更清单

1. 更新 `schema.sql`。
2. 更新对应 model 字段和类型。
3. 更新 service/controller DTO 或前端字段。
4. 更新测试数据或断言。
5. 如果表可被 NL2SQL 查询，同步 `AiDataCatalog` 和 SQL 安全测试。
6. 如果涉及权限或用户隔离，补越权测试。

## 字段约定

- 主键通常为 `BIGINT AUTO_INCREMENT`。
- 常规时间字段使用 `create_time`、`update_time`，Java 侧使用 `java.time`。
- 软删字段使用 `del_flag`，遵守 MyBatis Plus 全局逻辑删除配置。
- 状态字段优先复用已有枚举或常量，不要散落魔法字符串。

## 种子数据

- 菜单种子在 `sys_menu` 插入语句中维护。
- 新增前端页面时菜单 path 应和前端 route path 一致。
- 示例业务数据用于演示和测试，避免放真实敏感信息。

## AI 数据安全

- 默认不要把新表暴露给 NL2SQL。
- 只有确认可读、可展示、无敏感字段后再加入 `AiDataCatalog.queryableTables()`。
- 密码、密钥、token、凭证、隐私字段必须加入 `forbiddenColumns()` 或避免出现在 schema context。
- `SqlSafetyValidator` 是模型输出进入数据库前的最后闸门，放开白名单必须补测试。

## 常见坑

- 只改 schema 不改 model，运行时字段为空或映射失败。
- 只改 model 不改 schema，部署初始化失败。
- 菜单 path、component 和前端 route 不一致。
- 新增敏感字段后忘记从 AI prompt 和 SQL 白名单中屏蔽。

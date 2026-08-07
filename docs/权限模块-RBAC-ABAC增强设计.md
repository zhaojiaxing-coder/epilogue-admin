# 权限模块 RBAC + ABAC 增强设计

> 版本：v1 草案　｜　作者：epilogue　｜　适用分支：master
>
> 本文档描述 epilogue-admin 权限模块从「轻量级 RBAC + 手写所有权校验」演进为
> 「基于权限点的 RBAC + 基于数据范围的 ABAC」的完整设计。先给出现状与问题，
> 再给出目标模型、数据库设计、代码结构、分阶段落地方案，最后给出论文写作对应表。

---

## 1. 现状与问题

### 1.1 现状（as-is）

当前权限体系由两层构成：

| 层次 | 机制 | 关键类 |
|------|------|--------|
| 认证 | 每请求校验 Bearer Token，注入登录用户上下文 | `AuthenticationInterceptor`、`AuthenticationContextHolder` |
| 授权（粗粒度） | 方法级 `@RequireAdmin` 注解 + AOP 前置切面 | `RequireAdmin`、`AdminAuthorizationAspect`、`SecurityUtils.requireAdmin()` |
| 授权（数据级） | 各 Service 手写 `userId` 过滤 | `AiQueryHistoryServiceImpl.listPage/delete/clear` |
| 菜单可见性 | 按角色过滤 `ADMIN_ONLY_PATHS` | `MenuServiceImpl.getRoutes(role)` |

角色模型极简：`sys_user.role` 单字符串字段，取值 `系统管理员` / `普通用户`，
判定逻辑集中在 `RoleConstants.isAdminRole()`。

### 1.2 问题（why change）

1. **RBAC 只有「管理员 / 非管理员」一档**，无法表达「某角色能做 A 但不能做 B」。
   所有受限接口只能一刀切地贴 `@RequireAdmin`，权限粒度 = 角色数量 = 2。
2. **数据级隔离是手写的、散落的**。`AiQueryHistoryServiceImpl` 里每个方法都重复
   `SecurityUtils.getUserId()` + `wrapper.eq(userId)`，其它模块（文件、通知）
   若要做同样隔离只能复制粘贴，无统一机制，易漏、难测。
3. **概念与论文措辞不匹配**。若论文声称「RBAC + ABAC」，当前实现里 ABAC 仅有
   `AiQueryController.getQueryTask()` 一处 owner 校验，撑不起该表述。

### 1.3 设计目标（to-be）

- **RBAC 做实但不过度**：引入「权限点（permission）」这一层，用
  `@RequirePermission("system:user:add")` 取代/补充 `@RequireAdmin`，
  使授权粒度细化到「操作」而非「角色」。角色数量仍保持精简（2~3 个够用），
  避免为演示系统堆砌企业级角色中台。
- **ABAC 通用化**：抽象出「数据范围（data scope）」机制，用
  `@DataScope` 注解统一表达「本人可见 / 全部可见」，把散落的 owner 过滤
  收敛为一个可复用、可测试的组件。判定输入为
  **主体属性（角色、userId）× 资源属性（创建人 createBy）**。
- **向后兼容**：`@RequireAdmin` 保留可用；`admin` 账号自动拥有全部权限点、
  全局数据范围，现有行为不回归。

---

## 2. 目标模型总览

```
              ┌─────────────────────────────────────────────┐
              │                  一次请求                     │
              └─────────────────────────────────────────────┘
                                │
              ┌─────────────────▼─────────────────┐
              │ 1. 认证层 AuthenticationInterceptor │  已存在
              │    校验 Token → 注入 LoginUser 上下文 │
              └─────────────────┬─────────────────┘
                                │
        ┌───────────────────────┼───────────────────────┐
        │                       │                        │
┌───────▼────────┐   ┌──────────▼──────────┐   ┌─────────▼──────────┐
│ 2a. RBAC 授权   │   │ 2b. ABAC 数据范围     │   │ 2c. 菜单/按钮可见性  │
│ @RequirePermission│  │ @DataScope           │   │ 按权限点过滤菜单     │
│ 判定：用户是否拥有 │   │ 判定：主体属性 × 资源  │   │ （RBAC 的 UI 投影）  │
│ 该权限点          │   │ 属性 → 可见数据集合    │   │                    │
└────────────────┘   └─────────────────────┘   └────────────────────┘
        粗粒度：能不能进这个接口        细粒度：能看到接口里的哪些行
```

**分工原则（论文可直接引用）：**

- **RBAC 负责「功能可达性」**——你能否调用某个操作（增删改查某类资源）。
  以「角色 → 权限点」映射实现，粗粒度、静态、可预先枚举。
- **ABAC 负责「数据可见性」**——同一个操作下，你能看到/修改哪些具体记录。
  以「主体属性 × 资源属性」运行时判定实现，细粒度、动态、依赖数据内容。

二者正交组合：一个用户先过 RBAC（能不能进），再过 ABAC（能看多少）。

---

## 3. RBAC 详细设计

### 3.1 数据模型

新增 3 张表，`sys_user.role` 字段保留（作为角色的显示名/兼容旧逻辑），
新增 `sys_user_role` 建立用户与角色的关联（为将来多角色留口，当前一人一角色）。

```
sys_role            角色表        (id, role_key, role_name, data_scope, status, ...)
sys_permission      权限点表      (id, perm_key, perm_name, type, ...)
sys_role_permission 角色-权限关联 (role_id, permission_id)
sys_user_role       用户-角色关联 (user_id, role_id)
```

- `sys_role.role_key`：机读标识，如 `admin`、`user`。
- `sys_role.data_scope`：该角色默认数据范围（见第 4 章），如 `ALL` / `SELF`。
- `sys_permission.perm_key`：权限点标识，采用 `模块:资源:操作` 三段式，例如：
  - `system:user:list` / `system:user:add` / `system:user:edit` / `system:user:delete`
  - `system:config:*`、`system:dict:*`、`monitor:operlog:list`
  - `ai:query:use`、`ai:history:list`
- `sys_permission.type`：`MENU`（菜单/页面）或 `BUTTON`（操作按钮/接口），
  用于前端同时驱动菜单渲染与按钮显隐。

> **为什么保留 `sys_user.role` 字符串**：避免大改现有 `RoleConstants`、
> `MenuServiceImpl`、`UserProfileResponse` 等一堆依赖点；新表作为「权威来源」，
> 旧字段降级为冗余展示字段，登录时由角色表回填，保证一致。

### 3.2 权限装载

登录成功后，除签发 Token 外，解析该用户的权限点集合与数据范围，随
`LoginUser`/上下文一起缓存（Redis Token 已有，附带即可），避免每次请求查库：

```
User → sys_user_role → sys_role → sys_role_permission → sys_permission
                              └→ data_scope
```

`admin`（role_key = admin）特判：拥有通配权限 `*:*:*` 与 `ALL` 数据范围，
不必逐条配置，兼容现状。

### 3.3 授权注解与切面

新增注解 `@RequirePermission`，与现有 `@RequireAdmin` 并存：

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {
    String value();                       // 单权限点，如 "system:user:add"
    Logical logical() default Logical.AND; // 多权限点时的与/或（预留）
}
```

切面 `PermissionAuthorizationAspect`（与 `AdminAuthorizationAspect` 同包）：

```java
@Before("@annotation(requirePermission)")
public void before(RequirePermission requirePermission) {
    if (!SecurityUtils.hasPermission(requirePermission.value())) {
        throw new ServiceException(ErrorCode.FORBIDDEN);
    }
}
```

`SecurityUtils` 扩展：

```java
public static boolean hasPermission(String perm);  // 通配 * 匹配 + admin 短路
public static Set<String> getPermissions();         // 取上下文权限集
```

### 3.4 菜单/按钮联动

`MenuServiceImpl.getRoutes(role)` 的硬编码 `ADMIN_ONLY_PATHS` 改为
「按用户权限点过滤菜单」：菜单表增加 `perm_key` 列，只有拥有对应权限点的用户
才返回该菜单。前端按钮显隐同理，`/user/info` 接口下发 `permissions` 数组。

---

## 4. ABAC 详细设计

### 4.1 核心概念

ABAC 判定三要素在本系统的落地映射：

| ABAC 要素 | 本系统取值来源 |
|-----------|----------------|
| 主体属性 Subject | 登录用户的 `userId`、角色的 `data_scope` |
| 资源属性 Resource | 数据行的「创建人」字段 `create_by` |
| 环境属性 Environment | （预留，如时间/IP，本期不实现，论文可作为展望） |
| 动作 Action | 由 RBAC 权限点已表达，ABAC 只收窄数据集 |

数据范围枚举 `DataScopeType`：

```java
public enum DataScopeType {
    ALL,   // 全部数据（管理员）
    SELF   // 仅本人创建的数据
    // DEPT 部门范围留作展望，本系统无部门模型
}
```

### 4.2 数据归属字段：`create_by`

当前 `BaseEntity` 只有 `id/createTime/updateTime/delFlag`，**缺少创建人字段**。
新增 `createBy`（`Long`，存 userId），并由 `MybatisMetaObjectHandler.insertFill`
自动回填当前登录用户 id：

```java
// BaseEntity 增加
@TableField(fill = FieldFill.INSERT)
private Long createBy;

// MybatisMetaObjectHandler.insertFill 增加
this.strictInsertFill(metaObject, "createBy", Long.class,
        AuthenticationContextHolder.getCurrentUserId());
```

对已有独立字段的表（如 `ai_query_history.user_id`），ABAC 组件允许配置
「归属字段名」，兼容 `user_id` 与 `create_by` 两种命名，不强制改表。

### 4.3 `@DataScope` 注解与织入方式

**设计取舍**：RuoYi 式 `@DataScope` 依赖在 SQL 里拼 `${params.dataScope}`，
对 MyBatis-Plus 的 LambdaQueryWrapper 不友好。本系统数据量小、查询走
Wrapper，采用更简单、更可测的方案——**在 Service 层用一个工具方法把数据范围
条件加到 Wrapper 上**，`@DataScope` 仅作声明与文档标注，真正生效靠显式调用
`DataScopeHelper.apply(wrapper, ownerColumn)`：

```java
// 用法示例：AiQueryHistoryServiceImpl.listPage 改造后
LambdaQueryWrapper<AiQueryHistory> wrapper = new LambdaQueryWrapper<>();
DataScopeHelper.apply(wrapper, AiQueryHistory::getUserId); // 自动按当前用户数据范围收窄
wrapper.orderByDesc(AiQueryHistory::getCreateTime);
```

`DataScopeHelper.apply` 逻辑：

```
1. 取当前用户数据范围 scope = SecurityUtils.getDataScope()
2. scope == ALL  → 不加任何条件（管理员看全部）
3. scope == SELF → wrapper.eq(ownerColumn, currentUserId)
4. 无登录上下文 → 加一个恒假条件（eq(ownerColumn, -1)），安全兜底：返回空
```

> **单条资源的所有权校验**（如按 id 改/删他人数据）由配套方法
> `DataScopeHelper.checkOwnership(entity)` 统一处理，取代
> `AiQueryController.getQueryTask()` 里的手写 if，抛 `ForbiddenException`。

### 4.4 落地目标（本期改造点）

| 模块 | 改造前 | 改造后 |
|------|--------|--------|
| AI 查询历史 | 手写 `userId` 过滤（3 处） | `DataScopeHelper.apply`，删掉重复代码 |
| AI 文件分析历史 | 同上 | 同上 |
| AI 查询任务所有权 | Controller 手写 if | `DataScopeHelper.checkOwnership` |
| 文件管理 sys_file | 无隔离（uploader 仅展示） | 可选：SELF 范围下按上传人过滤 |

论文里可用「AI 查询历史」作为 ABAC 主案例，画出「不同用户看到不同历史集合」
的判定流程图。

---

## 5. 数据库变更

本地环境、迁移无风险，直接修改 `src/main/resources/db/schema.sql`，
并在 `docs/migrations/` 留一份增量脚本 `V2__rbac_abac.sql` 备查/复现。

### 5.1 新增表（DDL 摘要）

```sql
-- 角色表
CREATE TABLE sys_role (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    role_key    VARCHAR(50)  NOT NULL UNIQUE COMMENT '角色标识，如 admin/user',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色显示名',
    data_scope  VARCHAR(20)  DEFAULT 'SELF' COMMENT '数据范围：ALL/SELF',
    status      CHAR(1)      DEFAULT '0' COMMENT '状态：0正常，1停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag    CHAR(1)      DEFAULT '0'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限点表
CREATE TABLE sys_permission (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '权限ID',
    perm_key    VARCHAR(100) NOT NULL UNIQUE COMMENT '权限标识 模块:资源:操作',
    perm_name   VARCHAR(100) NOT NULL COMMENT '权限名称',
    type        VARCHAR(20)  DEFAULT 'BUTTON' COMMENT 'MENU/BUTTON',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限点表';

-- 角色-权限关联
CREATE TABLE sys_role_permission (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 用户-角色关联
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';
```

### 5.2 存量表变更

```sql
-- 数据归属字段（供 ABAC SELF 范围过滤）
ALTER TABLE table_data ADD COLUMN create_by BIGINT DEFAULT NULL COMMENT '创建人ID';
ALTER TABLE sys_file   ADD COLUMN create_by BIGINT DEFAULT NULL COMMENT '创建人ID';
-- ai_query_history / ai_file_analysis_history 已有 user_id，作为归属字段直接复用
```

### 5.3 初始化数据

```sql
-- 角色
INSERT INTO sys_role (role_key, role_name, data_scope) VALUES
('admin', '系统管理员', 'ALL'),
('user',  '普通用户',  'SELF');

-- 权限点（示例，实际按接口清单补全）
INSERT INTO sys_permission (perm_key, perm_name, type) VALUES
('system:user:list',   '用户查询', 'BUTTON'),
('system:user:add',    '用户新增', 'BUTTON'),
('system:user:edit',   '用户编辑', 'BUTTON'),
('system:user:delete', '用户删除', 'BUTTON'),
('system:config:list', '参数查询', 'MENU'),
('monitor:operlog:list','操作日志', 'MENU'),
('ai:query:use',       'AI 查询',  'BUTTON'),
('ai:history:list',    'AI 历史',  'BUTTON');

-- admin 拥有全部；user 仅拥有非管理类
-- (role_permission、user_role 关联略，见迁移脚本)
```

---

## 6. 代码结构与新增/改动清单

新增代码集中在 `common/security` 下，模块自洽、影响面可控。

```
common/security/
├── annotation/
│   ├── RequireAdmin.java          （已存在，保留）
│   ├── RequirePermission.java     （新增）
│   └── DataScope.java             （新增，声明式标注）
├── aop/
│   ├── AdminAuthorizationAspect.java       （已存在）
│   └── PermissionAuthorizationAspect.java  （新增）
├── datascope/
│   ├── DataScopeType.java         （新增枚举 ALL/SELF）
│   └── DataScopeHelper.java       （新增，apply/checkOwnership）
└── (SecurityUtils 扩展 hasPermission/getPermissions/getDataScope)

modules/system/  （RBAC 元数据管理，可选后台维护接口）
├── model/       Role / Permission
├── mapper/      RoleMapper / PermissionMapper
└── service/     PermissionResolveService（登录时装载权限）
```

**改动清单：**

| 文件 | 改动 |
|------|------|
| `BaseEntity.java` | 增 `createBy` 字段 + `@TableField(fill=INSERT)` |
| `MybatisMetaObjectHandler.java` | `insertFill` 回填 `createBy` |
| `SecurityUtils.java` | 增 `hasPermission/getPermissions/getDataScope` |
| `AuthenticationContextHolder`/`LoginUser` | 携带权限集与数据范围 |
| `AuthServiceImpl.login` | 登录时装载权限点 + 数据范围 |
| `MenuServiceImpl.getRoutes` | 硬编码路径 → 按权限点过滤 |
| `AiQueryHistoryServiceImpl` | 手写 userId 过滤 → `DataScopeHelper.apply` |
| `AiQueryController.getQueryTask` | 手写 if → `DataScopeHelper.checkOwnership` |
| `schema.sql` + 迁移脚本 | 新表 + 存量表加列 + 初始化数据 |

---

## 7. 分阶段落地计划

采用 TDD，每阶段先写测试再实现，保证不回归。

- **阶段 0：数据库与基础字段**
  改 `schema.sql`、加 `create_by`、扩展 `MetaObjectHandler`。跑一遍现有测试确认绿。

- **阶段 1：RBAC 权限点**
  新增 3 表模型/Mapper、`PermissionResolveService`、登录装载、
  `@RequirePermission` + 切面、`SecurityUtils.hasPermission`。
  用 `UserController` 的接口从 `@RequireAdmin` 迁一部分到 `@RequirePermission` 验证。

- **阶段 2：ABAC 数据范围**
  `DataScopeType`、`DataScopeHelper`、`@DataScope`；
  改造 `AiQueryHistoryServiceImpl`、`AiFileAnalysisHistoryServiceImpl`、
  `AiQueryController.getQueryTask`。补单测：管理员看全部 / 普通用户看本人 / 无上下文兜底空。

- **阶段 3：前端联动（可选）**
  `/user/info` 下发 `permissions`；菜单/按钮按权限点显隐。

- **阶段 4：文档与论文**
  更新 README 权限章节、补论文对应描述与配图。

每阶段完成后单独提交，commit message 说明动机与影响面。

---

## 8. 论文写作对应表

| 论文表述 | 对应实现证据 |
|----------|--------------|
| 「采用 RBAC 实现功能级访问控制」 | 权限点三段式命名、`@RequirePermission` + AOP 切面、角色-权限关联表 |
| 「权限校验与业务逻辑解耦，声明式授权」 | `@RequirePermission`/`@RequireAdmin` 注解 + `@Before` 切面，业务方法零侵入 |
| 「采用 ABAC 实现数据级访问控制」 | `DataScopeHelper` 基于「主体数据范围 × 资源创建人」运行时收窄查询 |
| 「RBAC 与 ABAC 正交组合」 | 请求先过权限点（能否进），再过数据范围（看多少），第 2 章分工图 |
| 「安全兜底设计」 | 无登录上下文时数据范围返回空集、时序安全登录、Token 刷新策略 |
| 展望 | 环境属性（时间/IP）ABAC、部门级 DEPT 数据范围、多角色 |

**建议论文措辞（收敛、可自证）：**
> 系统在授权层采用 RBAC 与 ABAC 相结合的双层模型：以基于权限点的 RBAC
> 控制操作级的功能可达性，以基于数据范围的 ABAC 控制记录级的数据可见性，
> 二者通过 Spring AOP 声明式织入，与业务逻辑解耦。

---

## 9. 风险与非目标

- **非目标**：不引入多租户、不实现完整策略引擎（如 XACML/OPA）、
  不做字段级脱敏——对本系统属过度设计。
- **风险点**：登录装载权限若走库，需注意缓存一致性（角色改权限后需失效重载）；
  本期权限点较少，可在角色/权限变更处 `@CacheEvict`，与现有 `menus` 缓存一致。
- **兼容性**：`admin` 全通配短路，`@RequireAdmin` 保留，存量接口零回归。
```

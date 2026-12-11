# Contributing to Epilogue Admin

感谢你愿意改进 Epilogue Admin。这份指南覆盖本地环境、测试入口与提交约定。

## 环境要求

| 依赖 | 版本 | 用途 |
| --- | --- | --- |
| JDK | 17+ | 后端 |
| Maven | 3.9+（或使用 `mvnw`） | 构建 |
| Node.js | 20+ | 前端 |
| Docker | 24+ | 中间件（推荐） |

## 本地启动

### 1. 启动中间件

```bash
docker compose up -d mysql redis rabbitmq pgvector
```

### 2. 初始化数据库

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS epilogue_admin CHARACTER SET utf8mb4;"
mysql -u root -p epilogue_admin < src/main/resources/db/schema.sql
mysql -u root -p epilogue_admin < src/main/resources/db/biz_order.sql
psql -U postgres -d epilogue_vector -f src/main/resources/db/pgvector-init.sql
```

### 3. 配置环境变量

```bash
cp .env.example .env
# 填入本地连接信息与大模型密钥
```

真实密钥只放在 `.env`，该文件已被 `.gitignore` 忽略。

### 4. 启动应用

```bash
# 后端，默认 18080
./mvnw spring-boot:run

# 前端，默认 5173
cd frontend && npm install && npm run dev
```

默认管理员账号：`admin / admin123`，首次本地登录后请立即修改。

## 测试

```bash
# 后端测试 + JaCoCo 覆盖率（门槛 30%）
./mvnw test
open target/site/jacoco/index.html

# 前端类型检查、构建与 Vitest
cd frontend && npm run build && npm run test

# 前端 lint
cd frontend && npm run lint
```

提交 PR 前请至少跑完后端测试与前端构建；若改动涉及 NL2SQL 或权限模块，请补充对应测试。

## 代码约定

- 后端按 `modules/<域>/{controller,service,impl,mapper,model}` 分层，跨模块调用走 service 接口。
- 查询用 MyBatis-Plus 参数化构造，禁止拼接用户输入到 SQL。
- 新增对外接口时同步 Knife4j 注解与权限声明；管理接口使用 `@RequireAdmin`。
- 前端开启 TypeScript strict，新增 API 类型放在 `frontend/src/api/types.ts`。
- 提交信息使用 `<type>(可选 scope): 中文摘要`，例如 `feat(ai): 增加查询结果导出`。

## 提交 PR

1. 从 `master` 拉出特性分支：`feat/<scope>-<short-desc>` 或 `fix/<scope>-<short-desc>`。
2. 只提交与本次改动相关的文件，不夹带格式化全仓或无关依赖升级。
3. PR 描述写清：改了什么、为什么、如何验证。
4. 确保 CI 通过（后端测试 + 前端构建）。

## 安全

发现安全问题时不要开公开 issue，请按 [SECURITY.md](SECURITY.md) 的渠道私下报告。

## 许可证

提交代码即表示你同意以 [MIT](LICENSE) 许可证发布。

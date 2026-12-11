# 快速开始

两种启动方式：Docker Compose 一键起全部服务，或本地分别启动。

## 前置条件

| 方式 | 依赖 |
| --- | --- |
| Docker Compose | Docker 24+、Docker Compose v2 |
| 本地开发 | JDK 17、Maven 3.9+、Node.js 20+、MySQL 8、Redis 7 |

启用 AI 查询还需要一个大模型密钥（DeepSeek 生成 + DashScope embedding）。不配密钥时可以浏览工作台、管理菜单与查看历史，但无法生成新 SQL。

## 方式一：Docker Compose

```bash
git clone https://github.com/zhaojiaxing-coder/epilogue-admin.git
cd epilogue-admin

# 可选：填入真实模型密钥
cp .env.example .env

docker compose up -d --build
```

Compose 会启动 MySQL、Redis、RabbitMQ、pgvector、后端与前端。数据库表与 pgvector 扩展由容器初始化脚本自动创建。

**导入实验数据**（双判据缓存验证需要）：`biz_order` 表不会自动初始化，需要手动导入：

```bash
docker exec -i epilogue-mysql mysql -uroot -proot123 epilogue_admin \
  < src/main/resources/db/biz_order.sql
```

访问地址：

| 服务 | 地址 |
| --- | --- |
| 前端 | http://localhost:8088 |
| 后端 API | http://localhost:18080 |
| API 文档 | http://localhost:18080/doc.html |
| 健康检查 | http://localhost:18080/actuator/health |

默认管理员：`admin / admin123`。

## 方式二：本地开发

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
# 至少填写 DB_*、DB_READONLY_*、PGVECTOR_*、DEEPSEEK_API_KEY、QWEN_VL_API_KEY
```

`DB_READONLY_*` 应指向只读账号；若与主库账号相同，启动时会输出安全告警（`ReadOnlyDataSourceConfig.java:57` 起）。

### 4. 启动

```bash
# 后端，默认 18080
./mvnw spring-boot:run

# 前端，默认 5173
cd frontend && npm install && npm run dev
```

## 成功判据

1. `GET /actuator/health` 返回 `{"status":"UP"}`。
2. 浏览器打开前端，用 `admin / admin123` 登录成功。
3. 进入「AI 智能查询」，输入「已完成订单数」，返回非空结果并展示表格/图表。
4. 普通用户账号调用 `POST /api/ai/query` 返回 403——NL2SQL 只对管理员开放。

## 验证：双判据缓存拒绝误命中

这个步骤验证核心设计：语义接近但答案不同的查询不会复用缓存。

### 准备

```bash
BASE=http://localhost:18080

# 1) 登录，取 token
TOKEN=$(curl -s -X POST "$BASE/api/login" \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' \
  | python3 -c 'import sys,json;print(json.load(sys.stdin)["data"]["token"])')

# 2) 查询辅助函数
ask() {
  curl -s -X POST "$BASE/api/ai/query" \
    -H "Authorization: Bearer $TOKEN" \
    -H 'Content-Type: application/json' \
    -d "{\"question\":\"$1\"}"
}
```

`biz_order` 有 3000 行，`status` 枚举包含 `已完成`、`已取消`、`进行中`、`待付款`、`已退款`，分布不均。

### 步骤与预期

```bash
# 第 1 次：已完成订单数 → 走大模型生成
ask "已完成订单数" | python3 -c 'import sys,json;d=json.load(sys.stdin)["data"];print(d["cacheLevel"],d["generatedSql"])'
# 预期 cacheLevel = LLM，SQL 含 status='已完成'

# 第 2 次：已取消订单数 → 语义相近，但必须拒命中
ask "已取消订单数" | python3 -c 'import sys,json;d=json.load(sys.stdin)["data"];print(d["cacheLevel"],d["generatedSql"])'
# 预期 cacheLevel = LLM，SQL 含 status='已取消'
# 若这里返回 EXACT/SEMANTIC 且 SQL 仍是「已完成」，说明缓存误命中

# 第 3 次：重复已完成订单数 → 精确命中
ask "已完成订单数" | python3 -c 'import sys,json;d=json.load(sys.stdin)["data"];print(d["cacheLevel"])'
# 预期 cacheLevel = EXACT（Redis 精确缓存）
```

### 查看判定过程

```bash
# 后端日志中应出现
#   双判据命中: sim=...
#   精确匹配缓存命中: hash=...
#   语义相似度缓存命中(Redis): hash=...
docker logs epilogue-backend 2>&1 | grep -E "双判据|缓存命中|EXACT_CACHE|SEMANTIC_CACHE"
```

### 排查

| 现象 | 检查点 |
| --- | --- |
| 第二次仍命中了「已完成」结果 | 确认 `ai.nl2sql.cache.dual.enabled=true`；查看日志中结构抽取置信度是否低于 `min-extract-confidence` |
| 第三次没有 EXACT | 第一次查询可能走了 Agent 路由或澄清分支，未写入缓存；换一个明确的数据查询再试 |
| 全部返回 LLM | 未配置模型密钥，或 `DEEPSEEK_API_KEY` 无效 |
| 403 | 当前登录账号不是管理员；NL2SQL 接口要求管理员 |

清空缓存重试：

```bash
docker exec -it epilogue-redis redis-cli FLUSHDB
```

## 下一步

- 了解查询内部如何流转：[数据流](data-flow.md)
- 理解双判据的结构比较：[判据二设计](判据二-无LLM结构获取设计.md)、[算法实现](双判据算法实现方案.md)
- 部署说明：[deploy.md](deploy.md)

# Changelog

本项目的重要变更记录，格式参考 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)，版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [Unreleased]

## [0.1.0] - 2026-12-11

首个公开版本：AI 数据管理工作台，NL2SQL 与双判据语义缓存。

### Added

- 双判据语义缓存：pgvector 宽松召回 + 表/列/聚合/谓词/AST 结构校验，命中判定不调用生成大模型。
- 自然语言查询：只读 SQL 生成、表格 / 图表 / 文字洞察、查询历史回放。
- AI 文件分析：图片 OCR 与 PDF 解析，结果结构化落库并可继续追问。
- 身份与权限：自研 Redis Token 会话、BCrypt、登录失败限流、用户自助注册与忘记密码。
- 系统管理：菜单、字典、参数、操作日志审计。
- 数据大屏与 SSE 实时进度推送（短期一次性票据鉴权）。

### Security

- NL2SQL 直查接口收紧为管理员权限，普通用户不可调用。
- 只读数据源强制会话只读；主库与只读账号相同时输出告警。
- JSqlParser AST 白名单拦截非 SELECT、系统表、越权表列与持锁查询。
- 敏感列黑名单覆盖密钥配置与用户上传正文。
- 修复登录态失效与一批安全审查问题。

### Changed

- 前端开启 TypeScript strict，消除类型逃逸。
- Service 实现类统一迁移到 `service/impl` 子包。

### Fixed

- 修复建表缺列、菜单状态落库、配置页与个人中心取数等 9 处功能缺陷。
- 修复 Knife4j API 文档因 springdoc 版本冲突导致的 500。
- 收敛 SSE 连接生命周期，阻止失效重连。

### Tests

- 扩充核心模块单元测试，JaCoCo 覆盖率门槛提升至 30%。
- 双判据缓存与 SQL 安全校验补充针对性用例。

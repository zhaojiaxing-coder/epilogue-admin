-- =============================================
-- MySQL 只读账号初始化脚本
-- Docker Compose 首次初始化 MySQL 时执行，用于 NL2SQL 只读数据源。
-- =============================================

CREATE USER IF NOT EXISTS 'epilogue_readonly'@'%' IDENTIFIED BY 'readonly123';
GRANT SELECT ON epilogue_admin.* TO 'epilogue_readonly'@'%';
FLUSH PRIVILEGES;

-- =============================================
-- epilogue-admin 数据库初始化脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS epilogue_admin
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE epilogue_admin;

-- =============================================
-- 系统用户表
-- =============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    avatar      VARCHAR(200) DEFAULT NULL COMMENT '头像URL',
    status      CHAR(1)      DEFAULT '0' COMMENT '状态：0=正常，1=停用',
    role        VARCHAR(50)  DEFAULT '普通用户' COMMENT '角色',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag    CHAR(1)      DEFAULT '0' COMMENT '删除标记：0=正常，2=已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 插入默认管理员（密码 admin123 的 BCrypt 哈希值）
INSERT INTO sys_user (username, password, nickname, email, phone, status, role)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '系统管理员', 'admin@example.com', '13800000000', '0', '超级管理员');

-- =============================================
-- 业务数据表（CRUD 演示用）
-- =============================================
DROP TABLE IF EXISTS table_data;
CREATE TABLE table_data (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name        VARCHAR(100)   NOT NULL COMMENT '名称',
    category    VARCHAR(50)    DEFAULT NULL COMMENT '分类',
    amount      DECIMAL(12,2)  DEFAULT 0.00 COMMENT '金额',
    status      VARCHAR(20)    DEFAULT NULL COMMENT '状态',
    date        DATE           DEFAULT NULL COMMENT '日期',
    create_time DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag    CHAR(1)        DEFAULT '0' COMMENT '删除标记：0=正常，2=已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务数据表';

-- 插入示例数据
INSERT INTO table_data (name, category, amount, status, date) VALUES
('项目 Alpha',   '科技', 12500.00, '已完成', '2024-01-15'),
('项目 Beta',    '教育',  8800.00, '进行中', '2024-02-20'),
('项目 Gamma',   '金融', 32000.00, '待审核', '2024-03-10'),
('项目 Delta',   '医疗', 15600.00, '已完成', '2024-04-05'),
('项目 Epsilon', '科技',  4200.00, '进行中', '2024-05-18'),
('项目 Zeta',    '教育', 19800.00, '待审核', '2024-06-22'),
('项目 Eta',     '金融', 27500.00, '已完成', '2024-07-30'),
('项目 Theta',   '医疗',  6300.00, '进行中', '2024-08-12'),
('项目 Iota',    '科技', 41000.00, '待审核', '2024-09-25'),
('项目 Kappa',   '教育',  9500.00, '已完成', '2024-10-08');

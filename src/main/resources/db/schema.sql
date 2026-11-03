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
    password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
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
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '系统管理员', 'admin@example.com', '13800000000', '0', '系统管理员');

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

-- =============================================
-- 系统菜单表（前端动态菜单）
-- =============================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜单ID',
    parent_id   BIGINT       DEFAULT 0 COMMENT '父菜单ID',
    title       VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    path        VARCHAR(100) NOT NULL COMMENT '路由路径',
    component   VARCHAR(100) DEFAULT NULL COMMENT '前端组件路径',
    icon        VARCHAR(50)  DEFAULT NULL COMMENT '菜单图标',
    sort        INT          DEFAULT 0 COMMENT '排序',
    hidden      TINYINT(1)   DEFAULT 0 COMMENT '是否隐藏：0显示，1隐藏',
    status      CHAR(1)      DEFAULT '0' COMMENT '状态：0正常，1停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag    CHAR(1)      DEFAULT '0' COMMENT '删除标记：0正常，2删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统菜单表';

INSERT INTO sys_menu (title, path, component, icon, sort, hidden, status) VALUES
('系统首页', '/dashboard', 'dashboard/DashboardView', 'Odometer', 1, 0, '0'),
('数据列表', '/table', 'table/TableView', 'List', 2, 0, '0'),
('表单页面', '/form', 'form/FormView', 'Edit', 3, 0, '0'),
('操作日志', '/operation-log', 'system/OperationLogView', 'Document', 4, 0, '0'),
('文件管理', '/file', 'system/FileManagerView', 'Folder', 5, 0, '0'),
('字典管理', '/dict', 'system/DictView', 'Collection', 6, 0, '0'),
('参数配置', '/config', 'system/ConfigView', 'Setting', 7, 0, '0'),
('AI 智能查询', '/ai-query', 'ai/AiQueryView', 'ChatDotRound', 8, 0, '0'),
('AI 文件分析', '/ai-file', 'ai/AiFileView', 'Picture', 9, 0, '0'),
('数据大屏', '/data-screen', 'data-screen/DataScreenView', 'DataAnalysis', 10, 0, '0'),
('个人中心', '/profile', 'profile/ProfileView', 'User', 99, 0, '0');

-- =============================================
-- 操作日志表
-- =============================================
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    title          VARCHAR(100) DEFAULT NULL COMMENT '模块标题',
    business_type  VARCHAR(30)  DEFAULT NULL COMMENT '业务类型',
    method         VARCHAR(200) DEFAULT NULL COMMENT '方法名称',
    request_method VARCHAR(10)  DEFAULT NULL COMMENT '请求方式',
    request_uri    VARCHAR(255) DEFAULT NULL COMMENT '请求URI',
    operator_name  VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
    operator_ip    VARCHAR(50)  DEFAULT NULL COMMENT '操作IP',
    params         TEXT         DEFAULT NULL COMMENT '请求参数',
    result         TEXT         DEFAULT NULL COMMENT '返回结果',
    status         CHAR(1)      DEFAULT '0' COMMENT '状态：0成功，1失败',
    error_msg      TEXT         DEFAULT NULL COMMENT '错误信息',
    cost_time      BIGINT       DEFAULT 0 COMMENT '耗时毫秒',
    create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_operation_log_time (create_time),
    INDEX idx_operation_log_operator (operator_name),
    INDEX idx_operation_log_type (business_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- =============================================
-- 文件管理表
-- =============================================
DROP TABLE IF EXISTS sys_file;
CREATE TABLE sys_file (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '文件ID',
    original_name  VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_name      VARCHAR(255) NOT NULL COMMENT '存储文件名',
    file_path      VARCHAR(500) NOT NULL COMMENT '相对路径',
    file_url       VARCHAR(500) NOT NULL COMMENT '访问URL',
    extension      VARCHAR(20)  DEFAULT NULL COMMENT '扩展名',
    content_type   VARCHAR(100) DEFAULT NULL COMMENT 'MIME类型',
    file_size      BIGINT       DEFAULT 0 COMMENT '文件大小',
    uploader       VARCHAR(50)  DEFAULT NULL COMMENT '上传人',
    create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag       CHAR(1)      DEFAULT '0' COMMENT '删除标记：0正常，2删除',
    INDEX idx_file_name (original_name),
    INDEX idx_file_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件管理表';

-- =============================================
-- 字典类型与字典数据表
-- =============================================
DROP TABLE IF EXISTS sys_dict_data;
DROP TABLE IF EXISTS sys_dict_type;
CREATE TABLE sys_dict_type (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '字典类型ID',
    dict_name   VARCHAR(100) NOT NULL COMMENT '字典名称',
    dict_type   VARCHAR(100) NOT NULL UNIQUE COMMENT '字典类型',
    status      CHAR(1)      DEFAULT '0' COMMENT '状态：0正常，1停用',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag    CHAR(1)      DEFAULT '0' COMMENT '删除标记：0正常，2删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表';

CREATE TABLE sys_dict_data (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '字典数据ID',
    dict_type   VARCHAR(100) NOT NULL COMMENT '字典类型',
    label       VARCHAR(100) NOT NULL COMMENT '字典标签',
    value       VARCHAR(100) NOT NULL COMMENT '字典键值',
    sort        INT          DEFAULT 0 COMMENT '排序',
    status      CHAR(1)      DEFAULT '0' COMMENT '状态：0正常，1停用',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag    CHAR(1)      DEFAULT '0' COMMENT '删除标记：0正常，2删除',
    INDEX idx_dict_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典数据表';

INSERT INTO sys_dict_type (dict_name, dict_type, status, remark) VALUES
('系统状态', 'sys_status', '0', '通用状态字典'),
('业务分类', 'business_category', '0', '演示业务分类'),
('业务状态', 'business_status', '0', '演示业务状态');

INSERT INTO sys_dict_data (dict_type, label, value, sort, status) VALUES
('sys_status', '正常', '0', 1, '0'),
('sys_status', '停用', '1', 2, '0'),
('business_category', '科技', '科技', 1, '0'),
('business_category', '教育', '教育', 2, '0'),
('business_category', '金融', '金融', 3, '0'),
('business_category', '医疗', '医疗', 4, '0'),
('business_status', '已完成', '已完成', 1, '0'),
('business_status', '进行中', '进行中', 2, '0'),
('business_status', '待审核', '待审核', 3, '0');

-- =============================================
-- 参数配置表
-- =============================================
DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '参数ID',
    config_name  VARCHAR(100) NOT NULL COMMENT '参数名称',
    config_key   VARCHAR(100) NOT NULL UNIQUE COMMENT '参数键名',
    config_value VARCHAR(500) DEFAULT NULL COMMENT '参数键值',
    config_type  CHAR(1)      DEFAULT 'N' COMMENT '是否系统内置：Y是，N否',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag     CHAR(1)      DEFAULT '0' COMMENT '删除标记：0正常，2删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='参数配置表';

INSERT INTO sys_config (config_name, config_key, config_value, config_type, remark) VALUES
('系统名称', 'sys.name', '通用后台管理系统', 'Y', '显示在浏览器标题和侧边栏'),
('文件上传大小限制', 'file.maxSize', '10MB', 'Y', '系统文件上传大小限制'),
('默认主题', 'ui.defaultTheme', 'blue', 'N', '前端默认主题');

-- =============================================
-- AI 查询历史表
-- =============================================
DROP TABLE IF EXISTS ai_query_history;
CREATE TABLE ai_query_history (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '历史ID',
    user_id      BIGINT       DEFAULT NULL COMMENT '用户ID',
    query_text   VARCHAR(500) NOT NULL COMMENT '自然语言查询',
    generated_sql TEXT        DEFAULT NULL COMMENT '生成的SQL',
    query_result  TEXT        DEFAULT NULL COMMENT '查询结果JSON',
    chart_type   VARCHAR(30)  DEFAULT NULL COMMENT '图表类型',
    cache_level  VARCHAR(20)  DEFAULT NULL COMMENT '缓存层级',
    intent_type  VARCHAR(50)  DEFAULT NULL COMMENT 'AI识别意图类型',
    agent_plan_json TEXT      DEFAULT NULL COMMENT 'Agent编排计划JSON',
    tool_calls_json TEXT      DEFAULT NULL COMMENT '工具调用轨迹JSON',
    summary      TEXT         DEFAULT NULL COMMENT 'AI结果摘要',
    insights_json TEXT        DEFAULT NULL COMMENT 'AI洞察JSON',
    suggestions_json TEXT     DEFAULT NULL COMMENT 'AI推荐追问JSON',
    confidence   DECIMAL(5,4) DEFAULT NULL COMMENT 'AI置信度',
    row_count    INT          DEFAULT 0 COMMENT '原始结果行数',
    duration_ms  BIGINT       DEFAULT NULL COMMENT '执行耗时毫秒',
    status       VARCHAR(20)  DEFAULT 'SUCCESS' COMMENT '执行状态：SUCCESS/FAILURE',
    error_message TEXT        DEFAULT NULL COMMENT '失败原因',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_ai_query_user (user_id),
    INDEX idx_ai_query_status (status),
    INDEX idx_ai_query_intent (intent_type),
    INDEX idx_ai_query_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI查询历史表';

-- =============================================
-- AI 查询向量缓存表
-- =============================================
-- PostgreSQL + pgvector 初始化脚本见 src/main/resources/db/pgvector-init.sql。

-- =============================================
-- AI 文件分析历史表
-- =============================================
DROP TABLE IF EXISTS ai_file_analysis_history;
CREATE TABLE ai_file_analysis_history (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '文件分析历史ID',
    user_id       BIGINT       DEFAULT NULL COMMENT '用户ID',
    file_name     VARCHAR(255) DEFAULT NULL COMMENT '文件名',
    file_type     VARCHAR(100) DEFAULT NULL COMMENT '文件MIME类型',
    file_size     BIGINT       DEFAULT 0 COMMENT '文件大小字节',
    file_hash     VARCHAR(64)  DEFAULT NULL COMMENT '文件SHA-256摘要',
    ocr_text      MEDIUMTEXT   DEFAULT NULL COMMENT 'OCR识别文本',
    description   MEDIUMTEXT   DEFAULT NULL COMMENT '内容描述',
    summary       TEXT         DEFAULT NULL COMMENT '摘要',
    duration_ms   BIGINT       DEFAULT NULL COMMENT '分析耗时毫秒',
    status        VARCHAR(20)  DEFAULT 'SUCCESS' COMMENT '执行状态：SUCCESS/FAILURE',
    error_message TEXT         DEFAULT NULL COMMENT '失败原因',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_ai_file_user (user_id),
    INDEX idx_ai_file_hash (file_hash),
    INDEX idx_ai_file_status (status),
    INDEX idx_ai_file_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI文件分析历史表';

-- =============================================
-- AI 指标事件表
-- =============================================
DROP TABLE IF EXISTS ai_metric_event;
CREATE TABLE ai_metric_event (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '指标事件ID',
    user_id     BIGINT       DEFAULT NULL COMMENT '用户ID',
    event_type  VARCHAR(50)  NOT NULL COMMENT '事件类型：LLM/CACHE/INTENT/TOOL/PIPELINE等',
    event_name  VARCHAR(200) DEFAULT NULL COMMENT '事件名称',
    operator    VARCHAR(100) DEFAULT NULL COMMENT '执行者或工具名称',
    status      VARCHAR(20)  DEFAULT NULL COMMENT '状态：SUCCESS/FAILURE',
    level       VARCHAR(30)  DEFAULT NULL COMMENT '缓存层级或事件等级',
    latency_ms  BIGINT       DEFAULT NULL COMMENT '耗时毫秒',
    detail_json TEXT         DEFAULT NULL COMMENT '事件详情JSON',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_ai_metric_type_time (event_type, create_time),
    INDEX idx_ai_metric_user_time (user_id, create_time),
    INDEX idx_ai_metric_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI指标事件表';

-- =============================================
-- 通知表
-- =============================================
DROP TABLE IF EXISTS sys_notification;
CREATE TABLE sys_notification (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '通知ID',
    title       VARCHAR(200) NOT NULL COMMENT '通知标题',
    content     TEXT COMMENT '通知内容',
    type        VARCHAR(30)  DEFAULT 'INFO' COMMENT '通知类型',
    target_role VARCHAR(50)  DEFAULT NULL COMMENT '目标角色',
    target_user BIGINT       DEFAULT NULL COMMENT '目标用户ID',
    is_read     TINYINT(1)   DEFAULT 0 COMMENT '是否已读',
    read_time   DATETIME     DEFAULT NULL COMMENT '阅读时间',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_notification_user (target_user, is_read),
    INDEX idx_notification_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

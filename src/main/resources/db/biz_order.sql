-- =============================================
-- biz_order 业务订单表（双判据算法实验主表）
-- 设计要点：多个"语义相近但取值不同"的枚举字段（status/region/category/channel）
-- 与多个可聚合数值字段（amount/quantity），便于构造"陷阱对"（向量相近但答案不同）。
-- 造数使用 MySQL 8 的递归 CTE + 伪随机，枚举分布不均以使聚合结果有区分度。
-- =============================================

USE epilogue_admin;

-- 造数递归 3000 行，默认 cte_max_recursion_depth=1000 会中止。
SET SESSION cte_max_recursion_depth = 4000;

DROP TABLE IF EXISTS biz_order;
CREATE TABLE biz_order (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    order_no      VARCHAR(32)  NOT NULL COMMENT '订单号',
    customer_name VARCHAR(50)  DEFAULT NULL COMMENT '客户名',
    category      VARCHAR(20)  NOT NULL COMMENT '分类：数码/家电/服饰/食品',
    region        VARCHAR(20)  NOT NULL COMMENT '地区：华东/华北/华南/西部',
    status        VARCHAR(20)  NOT NULL COMMENT '状态：已完成/已取消/进行中/待付款/已退款',
    channel       VARCHAR(10)  NOT NULL COMMENT '渠道：线上/线下',
    amount        DECIMAL(12,2) NOT NULL COMMENT '订单金额',
    quantity      INT          NOT NULL COMMENT '数量',
    create_time   DATETIME     NOT NULL COMMENT '下单时间',
    pay_time      DATETIME     DEFAULT NULL COMMENT '支付时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务订单表(实验)';

-- 造数：3000 行，枚举分布不均
INSERT INTO biz_order (order_no, customer_name, category, region, status, channel, amount, quantity, create_time, pay_time)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 3000
)
SELECT
    CONCAT('NO', LPAD(n, 8, '0')),
    CONCAT('客户', FLOOR(RAND(n) * 500)),
    ELT(1 + FLOOR(RAND(n*2) * 4), '数码', '家电', '服饰', '食品'),
    ELT(1 + FLOOR(RAND(n*3) * 4), '华东', '华北', '华南', '西部'),
    -- 状态分布不均：已完成偏多
    ELT(1 + FLOOR(POW(RAND(n*5), 1.5) * 5), '已完成', '进行中', '待付款', '已取消', '已退款'),
    ELT(1 + FLOOR(RAND(n*7) * 2), '线上', '线下'),
    ROUND(50 + RAND(n*11) * 9950, 2),
    1 + FLOOR(RAND(n*13) * 20),
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND(n*17) * 365) DAY),
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND(n*19) * 365) DAY)
FROM seq;

-- 常用索引
CREATE INDEX idx_biz_order_status   ON biz_order (status);
CREATE INDEX idx_biz_order_category ON biz_order (category);
CREATE INDEX idx_biz_order_region   ON biz_order (region);
CREATE INDEX idx_biz_order_create   ON biz_order (create_time);

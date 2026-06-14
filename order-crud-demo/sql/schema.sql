-- 创建数据库
CREATE DATABASE IF NOT EXISTS ecommerce DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ecommerce;

-- 订单表
DROP TABLE IF EXISTS `t_order`;
CREATE TABLE `t_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `total_amount` DECIMAL(10, 2) NOT NULL COMMENT '订单总金额',
    `pay_amount` DECIMAL(10, 2) NOT NULL COMMENT '实付金额',
    `freight_amount` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '运费',
    `discount_amount` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '优惠金额',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态：0-待支付，1-已支付，2-已发货，3-已完成，4-已取消，5-已退款',
    `payment_type` TINYINT DEFAULT NULL COMMENT '支付方式：1-支付宝，2-微信，3-银行卡',
    `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `delivery_time` DATETIME DEFAULT NULL COMMENT '发货时间',
    `receive_time` DATETIME DEFAULT NULL COMMENT '收货时间',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
    `receiver_address` VARCHAR(255) NOT NULL COMMENT '收货地址',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 订单项表
DROP TABLE IF EXISTS `t_order_item`;
CREATE TABLE `t_order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单项ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `product_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    `product_price` DECIMAL(10, 2) NOT NULL COMMENT '商品单价',
    `quantity` INT NOT NULL COMMENT '购买数量',
    `total_amount` DECIMAL(10, 2) NOT NULL COMMENT '小计金额',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单项表';

-- 插入测试数据
INSERT INTO `t_order` (`order_no`, `user_id`, `total_amount`, `pay_amount`, `freight_amount`, `discount_amount`, `status`, `payment_type`, `receiver_name`, `receiver_phone`, `receiver_address`, `remark`) VALUES
('ORD202401010001', 1001, 599.00, 579.00, 10.00, 30.00, 1, 1, '张三', '13800138000', '北京市朝阳区xxx街道xxx小区1号楼101', '请尽快发货'),
('ORD202401010002', 1002, 1299.00, 1299.00, 0.00, 0.00, 2, 2, '李四', '13900139000', '上海市浦东新区xxx路xxx号', NULL),
('ORD202401010003', 1001, 299.00, 299.00, 0.00, 0.00, 0, NULL, '张三', '13800138000', '北京市朝阳区xxx街道xxx小区1号楼101', NULL);

INSERT INTO `t_order_item` (`order_id`, `order_no`, `product_id`, `product_name`, `product_image`, `product_price`, `quantity`, `total_amount`) VALUES
(1, 'ORD202401010001', 2001, 'iPhone 15 手机壳', 'http://example.com/image1.jpg', 59.00, 1, 59.00),
(1, 'ORD202401010001', 2002, '数据线套装', 'http://example.com/image2.jpg', 39.00, 2, 78.00),
(1, 'ORD202401010001', 2003, '蓝牙耳机', 'http://example.com/image3.jpg', 452.00, 1, 452.00),
(2, 'ORD202401010002', 2004, '机械键盘', 'http://example.com/image4.jpg', 799.00, 1, 799.00),
(2, 'ORD202401010002', 2005, '鼠标垫', 'http://example.com/image5.jpg', 99.00, 1, 99.00),
(2, 'ORD202401010002', 2006, '显示器支架', 'http://example.com/image6.jpg', 401.00, 1, 401.00);
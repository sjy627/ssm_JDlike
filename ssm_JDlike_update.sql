/*
 数据库更新脚本 - 增加库存管理和订单功能
*/

USE `jdlike_ssm`;

-- 1. 修改goods表，增加库存相关字段
ALTER TABLE `goods` 
ADD COLUMN `stock` INT DEFAULT 100 COMMENT '商品库存数量',
ADD COLUMN `stock_warning_threshold` INT DEFAULT 10 COMMENT '库存预警阈值';

-- 更新现有商品库存数据
UPDATE `goods` SET `stock` = 100, `stock_warning_threshold` = 10;

-- 2. 创建订单表
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `orderid` bigint(20) NOT NULL AUTO_INCREMENT,
  `userid` bigint(20) NOT NULL COMMENT '用户ID',
  `order_no` varchar(100) COLLATE utf8_bin NOT NULL COMMENT '订单编号',
  `total_amount` float DEFAULT 0 COMMENT '订单总金额',
  `status` varchar(20) COLLATE utf8_bin DEFAULT 'pending' COMMENT '订单状态：pending-待处理，paid-已支付，shipped-已发货，completed-已完成，cancelled-已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `shipping_address` varchar(200) COLLATE utf8_bin DEFAULT NULL COMMENT '收货地址',
  `receiver_name` varchar(100) COLLATE utf8_bin DEFAULT NULL COMMENT '收货人姓名',
  `receiver_phone` varchar(20) COLLATE utf8_bin DEFAULT NULL COMMENT '收货人电话',
  PRIMARY KEY (`orderid`),
  UNIQUE KEY `order_no` (`order_no`),
  KEY `userid` (`userid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin COMMENT='订单表';

-- 3. 创建订单详情表
DROP TABLE IF EXISTS `order_detail`;
CREATE TABLE `order_detail` (
  `detailid` bigint(20) NOT NULL AUTO_INCREMENT,
  `orderid` bigint(20) NOT NULL COMMENT '订单ID',
  `goodsid` bigint(20) NOT NULL COMMENT '商品ID',
  `goodsname` varchar(100) COLLATE utf8_bin DEFAULT NULL COMMENT '商品名称',
  `goodsprice` float DEFAULT NULL COMMENT '商品单价',
  `quantity` int(11) DEFAULT 1 COMMENT '购买数量',
  `subtotal` float DEFAULT NULL COMMENT '小计金额',
  PRIMARY KEY (`detailid`),
  KEY `orderid` (`orderid`),
  KEY `goodsid` (`goodsid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin COMMENT='订单详情表';

-- 4. 创建库存变动记录表
DROP TABLE IF EXISTS `stock_log`;
CREATE TABLE `stock_log` (
  `logid` bigint(20) NOT NULL AUTO_INCREMENT,
  `goodsid` bigint(20) NOT NULL COMMENT '商品ID',
  `change_type` varchar(20) COLLATE utf8_bin NOT NULL COMMENT '变动类型：reduce-扣减，add-增加，adjust-调整',
  `change_quantity` int(11) NOT NULL COMMENT '变动数量',
  `before_stock` int(11) NOT NULL COMMENT '变动前库存',
  `after_stock` int(11) NOT NULL COMMENT '变动后库存',
  `order_no` varchar(100) COLLATE utf8_bin DEFAULT NULL COMMENT '关联订单号',
  `operator` varchar(100) COLLATE utf8_bin DEFAULT NULL COMMENT '操作人',
  `remark` varchar(200) COLLATE utf8_bin DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`logid`),
  KEY `goodsid` (`goodsid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin COMMENT='库存变动记录表';

-- 5. 创建销售统计视图
DROP VIEW IF EXISTS `sales_statistics`;
CREATE VIEW `sales_statistics` AS
SELECT 
  DATE(o.create_time) as sale_date,
  COUNT(*) as order_count,
  SUM(o.total_amount) as total_sales,
  SUM(od.quantity) as total_quantity
FROM orders o
LEFT JOIN order_detail od ON o.orderid = od.orderid
WHERE o.status != 'cancelled'
GROUP BY DATE(o.create_time);

-- 6. 插入测试订单数据（用于演示统计功能）
-- 注意：实际使用时，这些数据应该通过下单流程产生

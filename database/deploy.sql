-- =====================================================
-- 车站售票系统 - 数据库部署脚本
-- MySQL 8.0+
-- 部署日期：2026-03-14
-- =====================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -----------------------------------------------------
-- 1. 用户管理模块 - 数据库表
-- -----------------------------------------------------

-- 用户表
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户 ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码 (加密)',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
  `gender` TINYINT DEFAULT 0 COMMENT '性别 0-未知 1-男 2-女',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像 URL',
  `role` TINYINT DEFAULT 1 COMMENT '角色 1-旅客 2-车站员 3-管理员',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_id_card` (`id_card`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户地址表
DROP TABLE IF EXISTS `t_user_address`;
CREATE TABLE `t_user_address` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址 ID',
  `user_id` BIGINT NOT NULL COMMENT '用户 ID',
  `province` VARCHAR(50) DEFAULT NULL COMMENT '省',
  `city` VARCHAR(50) DEFAULT NULL COMMENT '市',
  `district` VARCHAR(50) DEFAULT NULL COMMENT '区',
  `detail_address` VARCHAR(200) DEFAULT NULL COMMENT '详细地址',
  `receiver_name` VARCHAR(50) DEFAULT NULL COMMENT '收件人',
  `receiver_phone` VARCHAR(20) DEFAULT NULL COMMENT '收件人电话',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认 0-否 1-是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- -----------------------------------------------------
-- 2. 车次管理模块 - 数据库表
-- -----------------------------------------------------

-- 车次信息表
DROP TABLE IF EXISTS `t_train`;
CREATE TABLE `t_train` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '车次 ID',
  `train_code` VARCHAR(20) NOT NULL COMMENT '车次编号 如 G1234',
  `train_type` TINYINT DEFAULT 1 COMMENT '车次类型 1-高铁 2-动车 3-普快 4-特快',
  `start_station` VARCHAR(50) NOT NULL COMMENT '始发站',
  `end_station` VARCHAR(50) NOT NULL COMMENT '终点站',
  `start_time` TIME DEFAULT NULL COMMENT '发车时间',
  `end_time` TIME DEFAULT NULL COMMENT '到达时间',
  `duration` INT DEFAULT NULL COMMENT '运行时长 (分钟)',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0-停运 1-运营中',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_train_code` (`train_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车次信息表';

-- 站点信息表 (车次途经站点)
DROP TABLE IF EXISTS `t_train_station`;
CREATE TABLE `t_train_station` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录 ID',
  `train_id` BIGINT NOT NULL COMMENT '车次 ID',
  `station_name` VARCHAR(50) NOT NULL COMMENT '站点名称',
  `station_order` INT NOT NULL COMMENT '站点顺序',
  `arrival_time` TIME DEFAULT NULL COMMENT '到达时间',
  `departure_time` TIME DEFAULT NULL COMMENT '发车时间',
  `stop_duration` INT DEFAULT NULL COMMENT '停车时长 (分钟)',
  `distance` INT DEFAULT 0 COMMENT '距始发站距离 (公里)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_train_id` (`train_id`),
  KEY `idx_station_name` (`station_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车次站点表';

-- 票价表
DROP TABLE IF EXISTS `t_ticket_price`;
CREATE TABLE `t_ticket_price` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '票价 ID',
  `train_id` BIGINT NOT NULL COMMENT '车次 ID',
  `from_station` VARCHAR(50) NOT NULL COMMENT '出发站',
  `to_station` VARCHAR(50) NOT NULL COMMENT '到达站',
  `seat_type` TINYINT NOT NULL COMMENT '座位类型 1-二等座 2-一等座 3-商务座 4-硬座 5-硬卧 6-软卧',
  `price` DECIMAL(10,2) NOT NULL COMMENT '票价',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_train_id` (`train_id`),
  KEY `idx_route` (`from_station`, `to_station`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='票价表';

-- 余票表
DROP TABLE IF EXISTS `t_ticket_stock`;
CREATE TABLE `t_ticket_stock` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '库存 ID',
  `train_id` BIGINT NOT NULL COMMENT '车次 ID',
  `train_date` DATE NOT NULL COMMENT '发车日期',
  `from_station` VARCHAR(50) NOT NULL COMMENT '出发站',
  `to_station` VARCHAR(50) NOT NULL COMMENT '到达站',
  `seat_type` TINYINT NOT NULL COMMENT '座位类型',
  `total_stock` INT NOT NULL DEFAULT 0 COMMENT '总票额',
  `available_stock` INT NOT NULL DEFAULT 0 COMMENT '剩余票数',
  `locked_stock` INT NOT NULL DEFAULT 0 COMMENT '锁定票数',
  `sold_stock` INT NOT NULL DEFAULT 0 COMMENT '已售票数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_route` (`train_id`, `train_date`, `from_station`, `to_station`, `seat_type`),
  KEY `idx_train_date` (`train_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='余票库存表';

-- -----------------------------------------------------
-- 3. 票务服务模块 - 数据库表
-- -----------------------------------------------------

-- 座位表
DROP TABLE IF EXISTS `t_seat`;
CREATE TABLE `t_seat` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '座位 ID',
  `train_id` BIGINT NOT NULL COMMENT '车次 ID',
  `carriage_no` INT NOT NULL COMMENT '车厢号',
  `seat_no` VARCHAR(10) NOT NULL COMMENT '座位号 如 01A',
  `seat_type` TINYINT NOT NULL COMMENT '座位类型',
  `seat_level` TINYINT DEFAULT 1 COMMENT '座位等级 1-普通 2-优选',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_train_id` (`train_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位表';

-- 电子客票表
DROP TABLE IF EXISTS `t_e_ticket`;
CREATE TABLE `t_e_ticket` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '电子票 ID',
  `ticket_no` VARCHAR(32) NOT NULL COMMENT '电子票号',
  `order_id` BIGINT NOT NULL COMMENT '订单 ID',
  `user_id` BIGINT NOT NULL COMMENT '用户 ID',
  `train_id` BIGINT NOT NULL COMMENT '车次 ID',
  `train_code` VARCHAR(20) NOT NULL COMMENT '车次编号',
  `train_date` DATE NOT NULL COMMENT '乘车日期',
  `from_station` VARCHAR(50) NOT NULL COMMENT '出发站',
  `to_station` VARCHAR(50) NOT NULL COMMENT '到达站',
  `carriage_no` INT NOT NULL COMMENT '车厢号',
  `seat_no` VARCHAR(10) NOT NULL COMMENT '座位号',
  `seat_type` TINYINT NOT NULL COMMENT '座位类型',
  `price` DECIMAL(10,2) NOT NULL COMMENT '票价',
  `passenger_name` VARCHAR(50) NOT NULL COMMENT '乘车人姓名',
  `passenger_id_card` VARCHAR(18) NOT NULL COMMENT '乘车人身份证',
  `status` TINYINT DEFAULT 0 COMMENT '状态 0-未使用 1-已使用 2-已退票 3-已改签',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '出票时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ticket_no` (`ticket_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_train_date` (`train_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子客票表';

-- -----------------------------------------------------
-- 4. 订单管理模块 - 数据库表
-- -----------------------------------------------------

-- 订单表
DROP TABLE IF EXISTS `t_order`;
CREATE TABLE `t_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单 ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户 ID',
  `train_id` BIGINT NOT NULL COMMENT '车次 ID',
  `train_code` VARCHAR(20) NOT NULL COMMENT '车次编号',
  `train_date` DATE NOT NULL COMMENT '乘车日期',
  `from_station` VARCHAR(50) NOT NULL COMMENT '出发站',
  `to_station` VARCHAR(50) NOT NULL COMMENT '到达站',
  `departure_time` DATETIME NOT NULL COMMENT '发车时间',
  `arrival_time` DATETIME DEFAULT NULL COMMENT '到达时间',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
  `ticket_count` INT NOT NULL DEFAULT 1 COMMENT '票数',
  `seat_type` TINYINT NOT NULL COMMENT '座位类型',
  `order_status` TINYINT DEFAULT 0 COMMENT '订单状态 0-待支付 1-已支付 2-已出票 3-已取消 4-已退票 5-已改签',
  `payment_method` TINYINT DEFAULT 0 COMMENT '支付方式 0-未支付 1-支付宝 2-微信 3-银行卡',
  `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `ticket_time` DATETIME DEFAULT NULL COMMENT '出票时间',
  `cancel_time` DATETIME DEFAULT NULL COMMENT '取消时间',
  `cancel_reason` VARCHAR(200) DEFAULT NULL COMMENT '取消/退票原因',
  `refund_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '退款金额',
  `refund_time` DATETIME DEFAULT NULL COMMENT '退款时间',
  `refund_status` TINYINT DEFAULT 0 COMMENT '退款状态 0-无 1-申请中 2-审核中 3-已完成 4-已驳回',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_train_date` (`train_date`),
  KEY `idx_order_status` (`order_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单详情表 (一个订单可能包含多张票)
DROP TABLE IF EXISTS `t_order_item`;
CREATE TABLE `t_order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '详情 ID',
  `order_id` BIGINT NOT NULL COMMENT '订单 ID',
  `passenger_name` VARCHAR(50) NOT NULL COMMENT '乘车人姓名',
  `passenger_id_card` VARCHAR(18) NOT NULL COMMENT '乘车人身份证',
  `passenger_type` TINYINT DEFAULT 1 COMMENT '乘客类型 1-成人 2-儿童 3-学生 4-残疾军人',
  `ticket_price` DECIMAL(10,2) NOT NULL COMMENT '票单价',
  `carriage_no` INT DEFAULT NULL COMMENT '车厢号',
  `seat_no` VARCHAR(10) DEFAULT NULL COMMENT '座位号',
  `ticket_no` VARCHAR(32) DEFAULT NULL COMMENT '电子票号',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单详情表';

-- 改签记录表
DROP TABLE IF EXISTS `t_order_change`;
CREATE TABLE `t_order_change` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '改签 ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '原订单编号',
  `new_order_no` VARCHAR(32) NOT NULL COMMENT '新订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户 ID',
  `train_id` BIGINT NOT NULL COMMENT '新车次 ID',
  `train_code` VARCHAR(20) NOT NULL COMMENT '新车次编号',
  `train_date` DATE NOT NULL COMMENT '新乘车日期',
  `from_station` VARCHAR(50) NOT NULL COMMENT '新出发站',
  `to_station` VARCHAR(50) NOT NULL COMMENT '新到达站',
  `price_diff` DECIMAL(10,2) DEFAULT 0 COMMENT '差价 正数补钱 负数退款',
  `change_fee` DECIMAL(10,2) DEFAULT 0 COMMENT '改签手续费',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0-失败 1-成功',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '改签时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='改签记录表';

-- -----------------------------------------------------
-- 5. 后台管理模块 - 数据库表
-- -----------------------------------------------------

-- 系统管理员表
DROP TABLE IF EXISTS `t_admin`;
CREATE TABLE `t_admin` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '管理员 ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `role` TINYINT DEFAULT 2 COMMENT '角色 2-车站员 3-管理员 4-超级管理员',
  `department` VARCHAR(50) DEFAULT NULL COMMENT '部门',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 车次调度表
DROP TABLE IF EXISTS `t_train_schedule`;
CREATE TABLE `t_train_schedule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '调度 ID',
  `train_id` BIGINT NOT NULL COMMENT '车次 ID',
  `schedule_date` DATE NOT NULL COMMENT '调度日期',
  `train_type` TINYINT DEFAULT 1 COMMENT '车次类型',
  `start_station` VARCHAR(50) NOT NULL COMMENT '始发站',
  `end_station` VARCHAR(50) NOT NULL COMMENT '终点站',
  `start_time` TIME DEFAULT NULL COMMENT '发车时间',
  `end_time` TIME DEFAULT NULL COMMENT '到达时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0-停运 1-正常 2-临时加开',
  `reason` VARCHAR(200) DEFAULT NULL COMMENT '调度原因',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人 ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_train_id` (`train_id`),
  KEY `idx_schedule_date` (`schedule_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车次调度表';

-- 运营统计表
DROP TABLE IF EXISTS `t_operation_stat`;
CREATE TABLE `t_operation_stat` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '统计 ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `train_count` INT DEFAULT 0 COMMENT '车次数',
  `passenger_count` INT DEFAULT 0 COMMENT '旅客人数',
  `ticket_count` INT DEFAULT 0 COMMENT '售票数',
  `refund_count` INT DEFAULT 0 COMMENT '退票数',
  `change_count` INT DEFAULT 0 COMMENT '改签数',
  `total_revenue` DECIMAL(12,2) DEFAULT 0 COMMENT '总收入',
  `order_count` INT DEFAULT 0 COMMENT '订单数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运营统计表';

-- 操作日志表
DROP TABLE IF EXISTS `t_operation_log`;
CREATE TABLE `t_operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志 ID',
  `operator_id` BIGINT NOT NULL COMMENT '操作人 ID',
  `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
  `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型',
  `operation_module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
  `operation_content` TEXT COMMENT '操作内容',
  `request_params` TEXT COMMENT '请求参数',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP 地址',
  `execute_time` INT DEFAULT 0 COMMENT '执行时长 (ms)',
  `status` TINYINT DEFAULT 1 COMMENT '状态 0-失败 1-成功',
  `error_msg` VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_operator_id` (`operator_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 黑名单表
DROP TABLE IF EXISTS `t_blacklist`;
CREATE TABLE `t_blacklist` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` BIGINT NOT NULL COMMENT '用户 ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `reason` VARCHAR(500) DEFAULT NULL COMMENT '列入原因',
  `operator` VARCHAR(50) DEFAULT NULL COMMENT '操作人',
  `expire_time` DATETIME DEFAULT NULL COMMENT '解禁时间',
  `status` TINYINT DEFAULT 1 COMMENT '状态 1-黑名单 0-已解禁',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_username` (`username`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='黑名单表';

-- 公告表
DROP TABLE IF EXISTS `t_notice`;
CREATE TABLE `t_notice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告 ID',
  `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content` TEXT COMMENT '公告内容',
  `notice_type` TINYINT DEFAULT 1 COMMENT '公告类型 1-系统公告 2-运营公告 3-维护通知',
  `priority` TINYINT DEFAULT 0 COMMENT '优先级 0-普通 1-重要 2-紧急',
  `publish_status` TINYINT DEFAULT 0 COMMENT '发布状态 0-草稿 1-已发布 2-已下架',
  `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `author` VARCHAR(50) DEFAULT NULL COMMENT '发布人',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_publish_status` (`publish_status`),
  KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 乘客信息表
DROP TABLE IF EXISTS `t_passenger`;
CREATE TABLE `t_passenger` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '乘客 ID',
  `user_id` BIGINT NOT NULL COMMENT '用户 ID',
  `name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `id_card` VARCHAR(18) NOT NULL COMMENT '身份证号',
  `passenger_type` TINYINT DEFAULT 1 COMMENT '乘客类型 1-成人 2-儿童 3-学生 4-残疾军人',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_id_card` (`id_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乘客信息表';

-- -----------------------------------------------------
-- 初始化数据
-- -----------------------------------------------------

-- 默认管理员账号 (密码：admin123)
INSERT INTO `t_admin` (`username`, `password`, `real_name`, `role`, `department`)
VALUES ('admin', 'admin123', '系统管理员', 4, '技术部');

-- 测试用户账号 (密码均为 user123)
INSERT INTO `t_user` (`username`, `password`, `real_name`, `id_card`, `phone`, `role`, `status`) VALUES
('user1', 'user123', '张三', '110101199001011234', '13800138001', 1, 1),
('user2', 'user123', '李四', '110101199002021234', '13800138002', 1, 1),
('user22', 'user123', '王五', '110101199003031234', '13800138003', 1, 1);

-- 测试车次
INSERT INTO `t_train` (`train_code`, `train_type`, `start_station`, `end_station`, `start_time`, `end_time`, `duration`, `status`) VALUES
('G101', 1, '北京南', '上海虹桥', '06:00:00', '11:28:00', 328, 1),
('G102', 1, '上海虹桥', '北京南', '07:00:00', '12:28:00', 328, 1),
('K101', 3, '北京站', '上海站', '18:00:00', '08:00:00', 840, 1);

-- 测试车次站点
INSERT INTO `t_train_station` (`train_id`, `station_name`, `station_order`, `arrival_time`, `departure_time`, `stop_duration`) VALUES
(1, '北京南', 1, NULL, '06:00:00', NULL),
(1, '天津南', 2, '06:30:00', '06:32:00', 2),
(1, '济南西', 3, '07:30:00', '07:32:00', 2),
(1, '南京南', 4, '09:30:00', '09:32:00', 2),
(1, '上海虹桥', 5, '11:28:00', NULL, NULL);

-- -----------------------------------------------------
-- 余票数据（15 天）
-- -----------------------------------------------------

-- G101 次列车余票（北京南 - 上海虹桥）
INSERT INTO `t_ticket_stock` (`train_id`, `train_date`, `from_station`, `to_station`, `seat_type`, `total_stock`, `available_stock`, `locked_stock`, `sold_stock`) VALUES
(1, '2026-03-14', '北京南', '上海虹桥', 1, 100, 75, 0, 0),
(1, '2026-03-14', '北京南', '上海虹桥', 2, 100, 60, 0, 0),
(1, '2026-03-14', '北京南', '上海虹桥', 3, 100, 40, 0, 0),
(1, '2026-03-15', '北京南', '上海虹桥', 1, 100, 80, 0, 0),
(1, '2026-03-15', '北京南', '上海虹桥', 2, 100, 65, 0, 0),
(1, '2026-03-15', '北京南', '上海虹桥', 3, 100, 45, 0, 0),
(1, '2026-03-16', '北京南', '上海虹桥', 1, 100, 90, 0, 0),
(1, '2026-03-16', '北京南', '上海虹桥', 2, 100, 70, 0, 0),
(1, '2026-03-16', '北京南', '上海虹桥', 3, 100, 50, 0, 0),
(1, '2026-03-17', '北京南', '上海虹桥', 1, 100, 85, 0, 0),
(1, '2026-03-17', '北京南', '上海虹桥', 2, 100, 60, 0, 0),
(1, '2026-03-17', '北京南', '上海虹桥', 3, 100, 40, 0, 0),
(1, '2026-03-18', '北京南', '上海虹桥', 1, 100, 75, 0, 0),
(1, '2026-03-18', '北京南', '上海虹桥', 2, 100, 55, 0, 0),
(1, '2026-03-18', '北京南', '上海虹桥', 3, 100, 35, 0, 0),
(1, '2026-03-19', '北京南', '上海虹桥', 1, 100, 95, 0, 0),
(1, '2026-03-19', '北京南', '上海虹桥', 2, 100, 75, 0, 0),
(1, '2026-03-19', '北京南', '上海虹桥', 3, 100, 55, 0, 0),
(1, '2026-03-20', '北京南', '上海虹桥', 1, 100, 80, 0, 0),
(1, '2026-03-20', '北京南', '上海虹桥', 2, 100, 65, 0, 0),
(1, '2026-03-20', '北京南', '上海虹桥', 3, 100, 45, 0, 0),
(1, '2026-03-21', '北京南', '上海虹桥', 1, 100, 85, 0, 0),
(1, '2026-03-21', '北京南', '上海虹桥', 2, 100, 60, 0, 0),
(1, '2026-03-21', '北京南', '上海虹桥', 3, 100, 40, 0, 0),
(1, '2026-03-22', '北京南', '上海虹桥', 1, 100, 90, 0, 0),
(1, '2026-03-22', '北京南', '上海虹桥', 2, 100, 70, 0, 0),
(1, '2026-03-22', '北京南', '上海虹桥', 3, 100, 50, 0, 0),
(1, '2026-03-23', '北京南', '上海虹桥', 1, 100, 75, 0, 0),
(1, '2026-03-23', '北京南', '上海虹桥', 2, 100, 55, 0, 0),
(1, '2026-03-23', '北京南', '上海虹桥', 3, 100, 35, 0, 0),
(1, '2026-03-24', '北京南', '上海虹桥', 1, 100, 80, 0, 0),
(1, '2026-03-24', '北京南', '上海虹桥', 2, 100, 60, 0, 0),
(1, '2026-03-24', '北京南', '上海虹桥', 3, 100, 40, 0, 0),
(1, '2026-03-25', '北京南', '上海虹桥', 1, 100, 85, 0, 0),
(1, '2026-03-25', '北京南', '上海虹桥', 2, 100, 65, 0, 0),
(1, '2026-03-25', '北京南', '上海虹桥', 3, 100, 45, 0, 0),
(1, '2026-03-26', '北京南', '上海虹桥', 1, 100, 90, 0, 0),
(1, '2026-03-26', '北京南', '上海虹桥', 2, 100, 70, 0, 0),
(1, '2026-03-26', '北京南', '上海虹桥', 3, 100, 50, 0, 0),
(1, '2026-03-27', '北京南', '上海虹桥', 1, 100, 95, 0, 0),
(1, '2026-03-27', '北京南', '上海虹桥', 2, 100, 75, 0, 0),
(1, '2026-03-27', '北京南', '上海虹桥', 3, 100, 55, 0, 0),
(1, '2026-03-28', '北京南', '上海虹桥', 1, 100, 80, 0, 0),
(1, '2026-03-28', '北京南', '上海虹桥', 2, 100, 65, 0, 0),
(1, '2026-03-28', '北京南', '上海虹桥', 3, 100, 45, 0, 0);

-- G102 次列车余票（上海虹桥 - 北京南）
INSERT INTO `t_ticket_stock` (`train_id`, `train_date`, `from_station`, `to_station`, `seat_type`, `total_stock`, `available_stock`, `locked_stock`, `sold_stock`) VALUES
(2, '2026-03-14', '上海虹桥', '北京南', 1, 100, 70, 0, 0),
(2, '2026-03-14', '上海虹桥', '北京南', 2, 100, 55, 0, 0),
(2, '2026-03-14', '上海虹桥', '北京南', 3, 100, 35, 0, 0),
(2, '2026-03-15', '上海虹桥', '北京南', 1, 100, 85, 0, 0),
(2, '2026-03-15', '上海虹桥', '北京南', 2, 100, 60, 0, 0),
(2, '2026-03-15', '上海虹桥', '北京南', 3, 100, 40, 0, 0),
(2, '2026-03-16', '上海虹桥', '北京南', 1, 100, 90, 0, 0),
(2, '2026-03-16', '上海虹桥', '北京南', 2, 100, 70, 0, 0),
(2, '2026-03-16', '上海虹桥', '北京南', 3, 100, 50, 0, 0),
(2, '2026-03-17', '上海虹桥', '北京南', 1, 100, 75, 0, 0),
(2, '2026-03-17', '上海虹桥', '北京南', 2, 100, 55, 0, 0),
(2, '2026-03-17', '上海虹桥', '北京南', 3, 100, 35, 0, 0),
(2, '2026-03-18', '上海虹桥', '北京南', 1, 100, 80, 0, 0),
(2, '2026-03-18', '上海虹桥', '北京南', 2, 100, 60, 0, 0),
(2, '2026-03-18', '上海虹桥', '北京南', 3, 100, 40, 0, 0),
(2, '2026-03-19', '上海虹桥', '北京南', 1, 100, 85, 0, 0),
(2, '2026-03-19', '上海虹桥', '北京南', 2, 100, 65, 0, 0),
(2, '2026-03-19', '上海虹桥', '北京南', 3, 100, 45, 0, 0),
(2, '2026-03-20', '上海虹桥', '北京南', 1, 100, 90, 0, 0),
(2, '2026-03-20', '上海虹桥', '北京南', 2, 100, 70, 0, 0),
(2, '2026-03-20', '上海虹桥', '北京南', 3, 100, 50, 0, 0),
(2, '2026-03-21', '上海虹桥', '北京南', 1, 100, 78, 0, 0),
(2, '2026-03-21', '上海虹桥', '北京南', 2, 100, 58, 0, 0),
(2, '2026-03-21', '上海虹桥', '北京南', 3, 100, 38, 0, 0),
(2, '2026-03-22', '上海虹桥', '北京南', 1, 100, 93, 0, 0),
(2, '2026-03-22', '上海虹桥', '北京南', 2, 100, 73, 0, 0),
(2, '2026-03-22', '上海虹桥', '北京南', 3, 100, 53, 0, 0),
(2, '2026-03-23', '上海虹桥', '北京南', 1, 100, 82, 0, 0),
(2, '2026-03-23', '上海虹桥', '北京南', 2, 100, 62, 0, 0),
(2, '2026-03-23', '上海虹桥', '北京南', 3, 100, 42, 0, 0),
(2, '2026-03-24', '上海虹桥', '北京南', 1, 100, 88, 0, 0),
(2, '2026-03-24', '上海虹桥', '北京南', 2, 100, 68, 0, 0),
(2, '2026-03-24', '上海虹桥', '北京南', 3, 100, 48, 0, 0),
(2, '2026-03-25', '上海虹桥', '北京南', 1, 100, 85, 0, 0),
(2, '2026-03-25', '上海虹桥', '北京南', 2, 100, 65, 0, 0),
(2, '2026-03-25', '上海虹桥', '北京南', 3, 100, 45, 0, 0),
(2, '2026-03-26', '上海虹桥', '北京南', 1, 100, 90, 0, 0),
(2, '2026-03-26', '上海虹桥', '北京南', 2, 100, 70, 0, 0),
(2, '2026-03-26', '上海虹桥', '北京南', 3, 100, 50, 0, 0),
(2, '2026-03-27', '上海虹桥', '北京南', 1, 100, 78, 0, 0),
(2, '2026-03-27', '上海虹桥', '北京南', 2, 100, 58, 0, 0),
(2, '2026-03-27', '上海虹桥', '北京南', 3, 100, 38, 0, 0),
(2, '2026-03-28', '上海虹桥', '北京南', 1, 100, 93, 0, 0),
(2, '2026-03-28', '上海虹桥', '北京南', 2, 100, 73, 0, 0),
(2, '2026-03-28', '上海虹桥', '北京南', 3, 100, 53, 0, 0);

-- K101 次列车余票（北京站 - 上海站）
INSERT INTO `t_ticket_stock` (`train_id`, `train_date`, `from_station`, `to_station`, `seat_type`, `total_stock`, `available_stock`, `locked_stock`, `sold_stock`) VALUES
(3, '2026-03-14', '北京站', '上海站', 4, 100, 80, 0, 0),
(3, '2026-03-14', '北京站', '上海站', 5, 100, 60, 0, 0),
(3, '2026-03-14', '北京站', '上海站', 6, 100, 40, 0, 0),
(3, '2026-03-15', '北京站', '上海站', 4, 100, 85, 0, 0),
(3, '2026-03-15', '北京站', '上海站', 5, 100, 65, 0, 0),
(3, '2026-03-15', '北京站', '上海站', 6, 100, 45, 0, 0),
(3, '2026-03-16', '北京站', '上海站', 4, 100, 90, 0, 0),
(3, '2026-03-16', '北京站', '上海站', 5, 100, 70, 0, 0),
(3, '2026-03-16', '北京站', '上海站', 6, 100, 50, 0, 0),
(3, '2026-03-17', '北京站', '上海站', 4, 100, 75, 0, 0),
(3, '2026-03-17', '北京站', '上海站', 5, 100, 55, 0, 0),
(3, '2026-03-17', '北京站', '上海站', 6, 100, 35, 0, 0),
(3, '2026-03-18', '北京站', '上海站', 4, 100, 80, 0, 0),
(3, '2026-03-18', '北京站', '上海站', 5, 100, 60, 0, 0),
(3, '2026-03-18', '北京站', '上海站', 6, 100, 40, 0, 0),
(3, '2026-03-19', '北京站', '上海站', 4, 100, 85, 0, 0),
(3, '2026-03-19', '北京站', '上海站', 5, 100, 65, 0, 0),
(3, '2026-03-19', '北京站', '上海站', 6, 100, 45, 0, 0),
(3, '2026-03-20', '北京站', '上海站', 4, 100, 90, 0, 0),
(3, '2026-03-20', '北京站', '上海站', 5, 100, 70, 0, 0),
(3, '2026-03-20', '北京站', '上海站', 6, 100, 50, 0, 0),
(3, '2026-03-21', '北京站', '上海站', 4, 100, 75, 0, 0),
(3, '2026-03-21', '北京站', '上海站', 5, 100, 55, 0, 0),
(3, '2026-03-21', '北京站', '上海站', 6, 100, 35, 0, 0),
(3, '2026-03-22', '北京站', '上海站', 4, 100, 95, 0, 0),
(3, '2026-03-22', '北京站', '上海站', 5, 100, 75, 0, 0),
(3, '2026-03-22', '北京站', '上海站', 6, 100, 55, 0, 0),
(3, '2026-03-23', '北京站', '上海站', 4, 100, 82, 0, 0),
(3, '2026-03-23', '北京站', '上海站', 5, 100, 62, 0, 0),
(3, '2026-03-23', '北京站', '上海站', 6, 100, 42, 0, 0),
(3, '2026-03-24', '北京站', '上海站', 4, 100, 88, 0, 0),
(3, '2026-03-24', '北京站', '上海站', 5, 100, 68, 0, 0),
(3, '2026-03-24', '北京站', '上海站', 6, 100, 48, 0, 0),
(3, '2026-03-25', '北京站', '上海站', 4, 100, 85, 0, 0),
(3, '2026-03-25', '北京站', '上海站', 5, 100, 65, 0, 0),
(3, '2026-03-25', '北京站', '上海站', 6, 100, 45, 0, 0),
(3, '2026-03-26', '北京站', '上海站', 4, 100, 90, 0, 0),
(3, '2026-03-26', '北京站', '上海站', 5, 100, 70, 0, 0),
(3, '2026-03-26', '北京站', '上海站', 6, 100, 50, 0, 0),
(3, '2026-03-27', '北京站', '上海站', 4, 100, 78, 0, 0),
(3, '2026-03-27', '北京站', '上海站', 5, 100, 58, 0, 0),
(3, '2026-03-27', '北京站', '上海站', 6, 100, 38, 0, 0),
(3, '2026-03-28', '北京站', '上海站', 4, 100, 93, 0, 0),
(3, '2026-03-28', '北京站', '上海站', 5, 100, 73, 0, 0),
(3, '2026-03-28', '北京站', '上海站', 6, 100, 53, 0, 0);

-- 票价数据
INSERT INTO `t_ticket_price` (`train_id`, `from_station`, `to_station`, `seat_type`, `price`) VALUES
(1, '北京南', '上海虹桥', 1, 553.00),
(1, '北京南', '上海虹桥', 2, 933.00),
(1, '北京南', '上海虹桥', 3, 1748.00),
(2, '上海虹桥', '北京南', 1, 553.00),
(2, '上海虹桥', '北京南', 2, 933.00),
(2, '上海虹桥', '北京南', 3, 1748.00),
(3, '北京站', '上海站', 4, 156.00),
(3, '北京站', '上海站', 5, 278.00),
(3, '北京站', '上海站', 6, 427.00);

-- 公告数据
INSERT INTO `t_notice` (`title`, `content`, `notice_type`, `priority`, `publish_status`, `publish_time`, `author`) VALUES
('系统维护通知', '尊敬的用户：系统将于 2026 年 3 月 20 日凌晨 02:00-04:00 进行例行维护，届时可能影响部分功能使用。请您合理安排购票时间。', 3, 1, 1, '2026-03-10 10:00:00', '技术部'),
('车站售票系统上线公告', '尊敬的用户：车站售票系统已于 2026 年 3 月正式上线运营。用户可以在线查询车次、余票信息，并进行购票、退票、改签等操作。感谢您的支持！', 1, 1, 1, '2026-03-01 09:00:00', '系统管理员');

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- 部署完成！
-- 默认账号:
--   管理员：admin / admin123
--   测试用户：user1, user2, user22 / user123
-- =====================================================

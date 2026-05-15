-- ----------------------------
-- 报销行程信息表
-- ----------------------------
DROP TABLE IF EXISTS `t_cy_reimb_trip_info`;
CREATE TABLE `t_cy_reimb_trip_info` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `application_id` varchar(64) NOT NULL COMMENT '报销申请ID',
  `trip_type` varchar(10) DEFAULT '1' COMMENT '交通工具（1火车 2飞机 3汽车）',
  `departure_city` varchar(50) DEFAULT NULL COMMENT '出发地',
  `destination_city` varchar(50) DEFAULT NULL COMMENT '目的地',
  `departure_time` datetime DEFAULT NULL COMMENT '出发时间（精确到小时）',
  `arrival_time` datetime DEFAULT NULL COMMENT '到达时间（精确到小时）',
  `train_flight_number` varchar(50) DEFAULT NULL COMMENT '车次/航班号',
  `seat_info` varchar(100) DEFAULT NULL COMMENT '座位号/舱位',
  `ticket_price` decimal(10,2) DEFAULT '0.00' COMMENT '票价',
  `receipt_id` varchar(64) DEFAULT NULL COMMENT '关联的票据ID',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1删除）',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_application_id` (`application_id`),
  KEY `idx_receipt_id` (`receipt_id`),
  KEY `idx_departure_time` (`departure_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销行程信息表';

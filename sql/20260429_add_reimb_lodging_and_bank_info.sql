CREATE TABLE IF NOT EXISTS `t_cy_reimb_lodging_info` (
  `id` varchar(64) NOT NULL,
  `application_id` varchar(64) NOT NULL,
  `location` varchar(100) DEFAULT NULL,
  `location_code` varchar(100) DEFAULT NULL,
  `hotel_name` varchar(200) DEFAULT NULL,
  `check_in_date` date DEFAULT NULL,
  `check_out_date` date DEFAULT NULL,
  `receipt_ids` text,
  `receipt_count` int DEFAULT 0,
  `status` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_lodging_application_id` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `t_cy_member_bank_info` (
  `id` varchar(64) NOT NULL,
  `member_id` varchar(64) NOT NULL,
  `account_name` varchar(100) DEFAULT NULL,
  `bank_name` varchar(200) DEFAULT NULL,
  `bank_card_no` varchar(100) DEFAULT NULL,
  `is_default` char(1) DEFAULT '1',
  `status` char(1) DEFAULT '0',
  `create_by` varchar(64) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_default_bank` (`member_id`,`is_default`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE `t_cy_reimb_application`
  ADD COLUMN `project_name` varchar(200) DEFAULT NULL COMMENT '项目名称',
  ADD COLUMN `project_code` varchar(100) DEFAULT NULL COMMENT '项目编码',
  ADD COLUMN `bank_account_name` varchar(100) DEFAULT NULL COMMENT '收款账户名称',
  ADD COLUMN `bank_name` varchar(200) DEFAULT NULL COMMENT '收款开户银行',
  ADD COLUMN `bank_card_no` varchar(100) DEFAULT NULL COMMENT '收款银行卡号',
  ADD COLUMN `loan_amount` decimal(18,2) DEFAULT 0.00 COMMENT '借款金额';

ALTER TABLE `t_cy_reimb_trip_info`
  ADD COLUMN `receipt_ids` text COMMENT '关联票据ID列表JSON',
  ADD COLUMN `receipt_count` int DEFAULT 0 COMMENT '关联票据数量';

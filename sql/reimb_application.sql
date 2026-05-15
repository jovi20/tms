-- 报销申请表
CREATE TABLE `t_cy_reimb_application` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `application_no` varchar(64) NOT NULL COMMENT '申请单号',
  `company_id` varchar(64) NOT NULL COMMENT '企业ID',
  `company_name` varchar(200) DEFAULT NULL COMMENT '企业名称',
  `employee_id` varchar(64) NOT NULL COMMENT '员工ID',
  `employee_name` varchar(100) DEFAULT NULL COMMENT '员工姓名',
  `title` varchar(200) DEFAULT NULL COMMENT '报销标题',
  `reimb_type` varchar(20) NOT NULL COMMENT '报销类型',
  `departure_city` varchar(50) DEFAULT NULL COMMENT '出发地',
  `destination_city` varchar(50) DEFAULT NULL COMMENT '目的地',
  `start_date` date DEFAULT NULL COMMENT '开始日期',
  `end_date` date DEFAULT NULL COMMENT '结束日期',
  `days` int DEFAULT NULL COMMENT '出差天数',
  `reason` text COMMENT '出差事由',
  
  -- 金额信息
  `receipt_total_amount` decimal(10,2) DEFAULT '0.00' COMMENT '票据总额',
  `reimburse_amount` decimal(10,2) DEFAULT '0.00' COMMENT '报销金额',
  `subsidy_amount` decimal(10,2) DEFAULT '0.00' COMMENT '补助金额',
  `total_amount` decimal(10,2) DEFAULT '0.00' COMMENT '总金额（报销+补助）',
  
  -- 规则校验结果
  `validation_status` varchar(20) DEFAULT 'normal' COMMENT '校验状态：normal-正常，over-超标',
  `reimburse_validation_status` varchar(20) DEFAULT 'normal' COMMENT '报销校验状态：normal-正常，over-超标',
  `subsidy_validation_status` varchar(20) DEFAULT 'normal' COMMENT '补助校验状态：normal-正常，over-超标',
  `max_reimburse_amount` decimal(10,2) DEFAULT '0.00' COMMENT '最大报销限额',
  `max_subsidy_amount` decimal(10,2) DEFAULT '0.00' COMMENT '最大补助限额',
  `validation_detail` text COMMENT '校验详情JSON',
  
  -- 票据状态
  `has_unverified_receipt` tinyint(1) DEFAULT '0' COMMENT '是否有未验真票据：0-否，1-是',
  `need_mail_receipt` tinyint(1) DEFAULT '0' COMMENT '是否需要邮寄票据：0-否，1-是',
  `unverified_receipt_ids` text COMMENT '未验真票据ID列表JSON',
  
  -- 审批状态
  `status` varchar(20) DEFAULT 'draft' COMMENT '状态：draft-草稿，submitted-已提交，approved-已通过，rejected-已拒绝，cancelled-已取消',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `approve_time` datetime DEFAULT NULL COMMENT '审批时间',
  `approver_id` varchar(64) DEFAULT NULL COMMENT '审批人ID',
  `approve_remark` text COMMENT '审批意见',
  
  -- 审计字段
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `remark` text COMMENT '备注',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_application_no` (`application_no`),
  KEY `idx_company_id` (`company_id`),
  KEY `idx_employee_id` (`employee_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销申请表';

-- 报销申请类目明细表
CREATE TABLE `t_cy_reimb_category_detail` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `application_id` varchar(64) NOT NULL COMMENT '申请单ID',
  `category_code` varchar(50) NOT NULL COMMENT '类目编码',
  `category_name` varchar(100) NOT NULL COMMENT '类目名称',
  `config_type` varchar(10) DEFAULT NULL COMMENT '配置类型：1-补助，2-限额',
  
  -- 票据信息
  `receipt_ids` text COMMENT '票据ID列表JSON',
  `receipt_count` int DEFAULT '0' COMMENT '票据数量',
  `receipt_total_amount` decimal(10,2) DEFAULT '0.00' COMMENT '票据总额',
  
  -- 限额信息
  `limit_per_day` decimal(10,2) DEFAULT '0.00' COMMENT '每天限额',
  `policy_max_amount` decimal(10,2) DEFAULT '0.00' COMMENT '政策最大额',
  `actual_max_amount` decimal(10,2) DEFAULT '0.00' COMMENT '实际最大额（min(政策限额,票据金额)）',
  
  -- 补助信息
  `subsidy_per_day` decimal(10,2) DEFAULT '0.00' COMMENT '每天补助额',
  `manual_subsidy_amount` decimal(10,2) DEFAULT '0.00' COMMENT '手动输入补助金额',
  
  -- 审计字段
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  PRIMARY KEY (`id`),
  KEY `idx_application_id` (`application_id`),
  KEY `idx_category_code` (`category_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销申请类目明细表';

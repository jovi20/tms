CREATE TABLE IF NOT EXISTS `t_cy_employee_info` (
  `employee_id` varchar(64) NOT NULL COMMENT '员工ID',
  `employee_name` varchar(100) DEFAULT NULL COMMENT '员工姓名',
  `id_card_no` varchar(64) DEFAULT NULL COMMENT '身份证号',
  `company_id` varchar(64) DEFAULT NULL COMMENT '企业ID',
  `company_name` varchar(200) DEFAULT NULL COMMENT '企业名称',
  `department_id` varchar(64) DEFAULT NULL COMMENT '部门ID',
  `department_name` varchar(200) DEFAULT NULL COMMENT '部门名称',
  `subject_name` varchar(200) DEFAULT NULL COMMENT '主体名称',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`employee_id`),
  KEY `idx_company_id` (`company_id`),
  KEY `idx_department_id` (`department_id`),
  KEY `idx_employee_name` (`employee_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工信息快照表';

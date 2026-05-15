-- ----------------------------
-- 报销申请流程记录表
-- ----------------------------
DROP TABLE IF EXISTS `cy_reimb_process_log`;
CREATE TABLE `cy_reimb_process_log` (
  `id` varchar(64) NOT NULL COMMENT '主键ID',
  `application_id` varchar(64) NOT NULL COMMENT '报销申请ID',
  `application_no` varchar(64) DEFAULT NULL COMMENT '申请单号',
  `process_type` varchar(20) NOT NULL COMMENT '流程类型：submit-提交，approveB-业务员审批，approveC-客户审批，rejectB-业务员拒绝，rejectC-客户拒绝，cancel-取消，finish-完成',
  `from_status` varchar(20) DEFAULT NULL COMMENT '变更前状态',
  `to_status` varchar(20) NOT NULL COMMENT '变更后状态',
  `operator_id` varchar(64) DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(100) DEFAULT NULL COMMENT '操作人姓名',
  `operator_role` varchar(50) DEFAULT NULL COMMENT '操作人角色：employee-员工，business-业务员，customer-客户',
  `operate_time` datetime NOT NULL COMMENT '操作时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注/审批意见',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_application_id` (`application_id`),
  KEY `idx_application_no` (`application_no`),
  KEY `idx_operate_time` (`operate_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报销申请流程记录表';

-- 管理端纸质报销扫码上传的单据关联表
CREATE TABLE IF NOT EXISTS `t_cy_paper_receipt_upload` (
  `id` varchar(64) NOT NULL COMMENT '主键UUID',
  `connection_id` varchar(64) NOT NULL COMMENT '扫码连接ID',
  `manager_user_id` varchar(64) DEFAULT NULL COMMENT '管理人员ID',
  `manager_user_name` varchar(100) DEFAULT NULL COMMENT '管理人员账号',
  `receipt_id` varchar(64) NOT NULL COMMENT '票据ID',
  `reimb_application_id` varchar(64) DEFAULT NULL COMMENT '关联报销申请ID',
  `status` varchar(10) NOT NULL DEFAULT '0' COMMENT '状态：0-待绑定 1-已绑定 2-已忽略',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_connection_id` (`connection_id`),
  KEY `idx_manager_user_id` (`manager_user_id`),
  KEY `idx_receipt_id` (`receipt_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='纸质报销扫码单据上传关联表';

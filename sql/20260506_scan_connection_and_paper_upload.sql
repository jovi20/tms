-- 扫描连接表
CREATE TABLE IF NOT EXISTS `t_cy_scan_connection` (
  `id` varchar(64) NOT NULL COMMENT '主键UUID',
  `connection_code` varchar(32) NOT NULL COMMENT '连接码(用于二维码)',
  `user_id` varchar(64) DEFAULT NULL COMMENT 'PC端用户ID',
  `user_name` varchar(100) DEFAULT NULL COMMENT 'PC端用户名',
  `member_id` varchar(64) DEFAULT NULL COMMENT '手机端员工ID(扫描后填入)',
  `member_name` varchar(100) DEFAULT NULL COMMENT '手机端员工姓名',
  `company_id` varchar(64) DEFAULT NULL COMMENT '企业ID',
  `company_name` varchar(200) DEFAULT NULL COMMENT '企业名称',
  `status` varchar(10) NOT NULL DEFAULT '0' COMMENT '状态: 0-待连接 1-已连接 2-已过期',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_connection_code` (`connection_code`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='扫描连接表';

-- 纸质报销单上传表
CREATE TABLE IF NOT EXISTS `t_cy_paper_reimb_upload` (
  `id` varchar(64) NOT NULL COMMENT '主键UUID',
  `connection_id` varchar(64) NOT NULL COMMENT '连接ID',
  `member_id` varchar(64) DEFAULT NULL COMMENT '员工ID',
  `member_name` varchar(100) DEFAULT NULL COMMENT '员工姓名',
  `company_id` varchar(64) DEFAULT NULL COMMENT '企业ID',
  `company_name` varchar(200) DEFAULT NULL COMMENT '企业名称',
  `image_url` varchar(500) NOT NULL COMMENT '报销单图片URL',
  `reimb_application_id` varchar(64) DEFAULT NULL COMMENT '关联的报销申请ID',
  `status` varchar(10) NOT NULL DEFAULT '0' COMMENT '状态: 0-待处理 1-已创建报销 2-已忽略',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_connection_id` (`connection_id`),
  KEY `idx_member_id` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='纸质报销单上传表';

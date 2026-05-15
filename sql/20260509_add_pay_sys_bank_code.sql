-- 银行卡信息和报销申请增加联行号字段
ALTER TABLE `t_cy_member_bank_info`
ADD COLUMN `pay_sys_bank_code` varchar(64) DEFAULT NULL COMMENT '联行号' AFTER `bank_name`;

ALTER TABLE `t_cy_reimb_application`
ADD COLUMN `pay_sys_bank_code` varchar(64) DEFAULT NULL COMMENT '收款联行号' AFTER `bank_name`;

-- 报销申请表增加数据来源字段
ALTER TABLE `t_cy_reimb_application`
ADD COLUMN `data_source` varchar(20) DEFAULT '员工' COMMENT '数据来源：员工-员工端录入，其他待扩展';

-- 将已有数据的数据来源默认为员工
UPDATE `t_cy_reimb_application` SET `data_source` = '员工' WHERE `data_source` IS NULL;

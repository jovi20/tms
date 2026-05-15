-- 更新数据来源字段注释，添加"线下纸质"选项
ALTER TABLE `t_cy_reimb_application`
MODIFY COLUMN `data_source` varchar(20) DEFAULT NULL COMMENT '数据来源：员工-员工端录入，线下纸质-线下纸质单据';

-- 说明：
-- 1. 员工：通过移动端/客户端自助提交的报销单
-- 2. 线下纸质：由管理员手动录入的纸质报销单

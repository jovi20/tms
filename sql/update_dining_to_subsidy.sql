-- ----------------------------
-- 将餐饮类目改为出差补贴类目
-- ----------------------------

-- 1. 如果已有餐饮的字典数据，更新为出差补贴
UPDATE sys_dict_data SET dict_sort = 4, dict_label = '出差补贴', remark = '出差补贴' 
WHERE dict_type = 'cl_reimb_category' AND dict_value = 'dining';

-- 2. 如果没有餐饮的字典数据，则新增出差补贴的字典数据
INSERT INTO sys_dict_data VALUES(402, 4, '出差补贴', 'dining', 'cl_reimb_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '出差补贴')
ON DUPLICATE KEY UPDATE dict_sort = 4, dict_label = '出差补贴', remark = '出差补贴';

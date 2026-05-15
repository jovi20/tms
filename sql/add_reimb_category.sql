-- ----------------------------
-- 政策配置表增加报销类目字段
-- ----------------------------

-- 1. 增加reimb_category字段
ALTER TABLE t_cy_company_policy_config 
ADD COLUMN reimb_category varchar(50) DEFAULT NULL COMMENT '报销类目（字典：cl_reimb_category）' AFTER reimb_type;

-- 2. 删除旧的唯一索引
ALTER TABLE t_cy_company_policy_config DROP INDEX uk_company_reimb;

-- 3. 添加新的唯一索引（包含类目）
ALTER TABLE t_cy_company_policy_config 
ADD UNIQUE KEY uk_company_reimb_category (company_id, reimb_type, reimb_category);

-- 4. 为已有数据设置默认类目（如果有数据的话）
UPDATE t_cy_company_policy_config SET reimb_category = 'transport' WHERE reimb_category IS NULL AND reimb_type = 'travel';

-- ----------------------------
-- 添加差旅报销类目字典
-- ----------------------------
INSERT INTO sys_dict_type VALUES(105, '差旅报销类目', 'cl_reimb_category', '0', 'admin', sysdate(), '', NULL, '差旅报销的细分类目');
INSERT INTO sys_dict_data VALUES(400, 1, '交通', 'transport', 'cl_reimb_category', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, '交通费');
INSERT INTO sys_dict_data VALUES(404, 2, '市内交通', 'local_transport', 'cl_reimb_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '市内交通');
INSERT INTO sys_dict_data VALUES(401, 3, '住宿', 'accommodation', 'cl_reimb_category', '', 'primary', 'Y', '0', 'admin', sysdate(), '', NULL, '住宿费');
INSERT INTO sys_dict_data VALUES(402, 4, '出差补贴', 'dining', 'cl_reimb_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '出差补贴');
INSERT INTO sys_dict_data VALUES(405, 5, '不买卧铺补贴', 'no_sleeper_subsidy', 'cl_reimb_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '不买卧铺补贴');
INSERT INTO sys_dict_data VALUES(406, 6, '其他', 'other', 'cl_reimb_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', NULL, '其他');

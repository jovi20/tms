-- 手机端帮助与反馈字典
INSERT INTO sys_dict_type(dict_id, dict_name, dict_type, status, create_by, create_time, remark)
SELECT COALESCE(MAX(dict_id), 0) + 1, '帮助与反馈', 'mobile_help_feedback', '0', 'admin', NOW(), '手机端我的页面帮助与反馈'
FROM sys_dict_type
WHERE NOT EXISTS (
    SELECT 1 FROM sys_dict_type WHERE dict_type = 'mobile_help_feedback'
);

INSERT INTO sys_dict_data(dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT COALESCE(MAX(dict_code), 0) + 1, 1, '快递纸质票据', 'express_paper_receipt', 'mobile_help_feedback', '', 'primary', 'Y', '0', 'admin', NOW(), '纸质票据请在提交报销后按页面提示邮寄至公司指定地址。寄出后请保留快递单号，便于财务核对。'
FROM sys_dict_data
WHERE NOT EXISTS (
    SELECT 1 FROM sys_dict_data WHERE dict_type = 'mobile_help_feedback' AND dict_value = 'express_paper_receipt'
);

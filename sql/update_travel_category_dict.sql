-- ----------------------------
-- Complete travel reimbursement category dictionary.
-- Chinese literals are written with UTF-8 hex to avoid client charset damage.
-- ----------------------------

SET NAMES utf8mb4;

INSERT INTO sys_dict_type
    (dict_name, dict_type, status, create_by, create_time, remark)
SELECT CONVERT(UNHEX('E5B7AEE69785E68AA5E99480E7B1BBE79BAE') USING utf8mb4),
       'cl_reimb_category',
       '0',
       'admin',
       sysdate(),
       CONVERT(UNHEX('E5B7AEE69785E68AA5E99480E79A84E7BB86E58886E7B1BBE79BAE') USING utf8mb4)
WHERE NOT EXISTS (
    SELECT 1 FROM sys_dict_type WHERE dict_type = 'cl_reimb_category'
);

UPDATE sys_dict_type
SET dict_name = CONVERT(UNHEX('E5B7AEE69785E68AA5E99480E7B1BBE79BAE') USING utf8mb4),
    status = '0',
    remark = CONVERT(UNHEX('E5B7AEE69785E68AA5E99480E79A84E7BB86E58886E7B1BBE79BAE') USING utf8mb4),
    update_by = 'admin',
    update_time = sysdate()
WHERE dict_type = 'cl_reimb_category';

UPDATE sys_dict_data
SET dict_sort = CASE dict_value
        WHEN 'transport' THEN 1
        WHEN 'local_transport' THEN 2
        WHEN 'accommodation' THEN 3
        WHEN 'dining' THEN 4
        WHEN 'no_sleeper_subsidy' THEN 5
        WHEN 'other' THEN 6
        ELSE dict_sort
    END,
    dict_label = CASE dict_value
        WHEN 'transport' THEN CONVERT(UNHEX('E4BAA4E9809A') USING utf8mb4)
        WHEN 'local_transport' THEN CONVERT(UNHEX('E5B882E58685E4BAA4E9809A') USING utf8mb4)
        WHEN 'accommodation' THEN CONVERT(UNHEX('E4BD8FE5AEBF') USING utf8mb4)
        WHEN 'dining' THEN CONVERT(UNHEX('E587BAE5B7AEE8A1A5E8B4B4') USING utf8mb4)
        WHEN 'no_sleeper_subsidy' THEN CONVERT(UNHEX('E4B88DE4B9B0E58DA7E993BAE8A1A5E8B4B4') USING utf8mb4)
        WHEN 'other' THEN CONVERT(UNHEX('E585B6E4BB96') USING utf8mb4)
        ELSE dict_label
    END,
    list_class = 'primary',
    status = '0',
    update_by = 'admin',
    update_time = sysdate(),
    remark = CASE dict_value
        WHEN 'transport' THEN CONVERT(UNHEX('E4BAA4E9809AE8B4B9') USING utf8mb4)
        WHEN 'local_transport' THEN CONVERT(UNHEX('E5B882E58685E4BAA4E9809A') USING utf8mb4)
        WHEN 'accommodation' THEN CONVERT(UNHEX('E4BD8FE5AEBFE8B4B9') USING utf8mb4)
        WHEN 'dining' THEN CONVERT(UNHEX('E587BAE5B7AEE8A1A5E8B4B4') USING utf8mb4)
        WHEN 'no_sleeper_subsidy' THEN CONVERT(UNHEX('E4B88DE4B9B0E58DA7E993BAE8A1A5E8B4B4') USING utf8mb4)
        WHEN 'other' THEN CONVERT(UNHEX('E585B6E4BB96') USING utf8mb4)
        ELSE remark
    END
WHERE dict_type = 'cl_reimb_category'
  AND dict_value IN ('transport', 'local_transport', 'accommodation', 'dining', 'no_sleeper_subsidy', 'other');

INSERT INTO sys_dict_data
    (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 1,
       CONVERT(UNHEX('E4BAA4E9809A') USING utf8mb4),
       'transport',
       'cl_reimb_category',
       '',
       'primary',
       'Y',
       '0',
       'admin',
       sysdate(),
       CONVERT(UNHEX('E4BAA4E9809AE8B4B9') USING utf8mb4)
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cl_reimb_category' AND dict_value = 'transport');

INSERT INTO sys_dict_data
    (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 2,
       CONVERT(UNHEX('E5B882E58685E4BAA4E9809A') USING utf8mb4),
       'local_transport',
       'cl_reimb_category',
       '',
       'primary',
       'N',
       '0',
       'admin',
       sysdate(),
       CONVERT(UNHEX('E5B882E58685E4BAA4E9809A') USING utf8mb4)
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cl_reimb_category' AND dict_value = 'local_transport');

INSERT INTO sys_dict_data
    (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 3,
       CONVERT(UNHEX('E4BD8FE5AEBF') USING utf8mb4),
       'accommodation',
       'cl_reimb_category',
       '',
       'primary',
       'Y',
       '0',
       'admin',
       sysdate(),
       CONVERT(UNHEX('E4BD8FE5AEBFE8B4B9') USING utf8mb4)
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cl_reimb_category' AND dict_value = 'accommodation');

INSERT INTO sys_dict_data
    (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 4,
       CONVERT(UNHEX('E587BAE5B7AEE8A1A5E8B4B4') USING utf8mb4),
       'dining',
       'cl_reimb_category',
       '',
       'primary',
       'N',
       '0',
       'admin',
       sysdate(),
       CONVERT(UNHEX('E587BAE5B7AEE8A1A5E8B4B4') USING utf8mb4)
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cl_reimb_category' AND dict_value = 'dining');

INSERT INTO sys_dict_data
    (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 5,
       CONVERT(UNHEX('E4B88DE4B9B0E58DA7E993BAE8A1A5E8B4B4') USING utf8mb4),
       'no_sleeper_subsidy',
       'cl_reimb_category',
       '',
       'primary',
       'N',
       '0',
       'admin',
       sysdate(),
       CONVERT(UNHEX('E4B88DE4B9B0E58DA7E993BAE8A1A5E8B4B4') USING utf8mb4)
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cl_reimb_category' AND dict_value = 'no_sleeper_subsidy');

INSERT INTO sys_dict_data
    (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
SELECT 6,
       CONVERT(UNHEX('E585B6E4BB96') USING utf8mb4),
       'other',
       'cl_reimb_category',
       '',
       'primary',
       'N',
       '0',
       'admin',
       sysdate(),
       CONVERT(UNHEX('E585B6E4BB96') USING utf8mb4)
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'cl_reimb_category' AND dict_value = 'other');

UPDATE t_cy_company_travel_category c
JOIN sys_dict_data d
  ON d.dict_type = 'cl_reimb_category'
 AND d.dict_value = c.category_code
 AND d.status = '0'
SET c.category_name = d.dict_label,
    c.sort_order = d.dict_sort,
    c.update_by = 'admin',
    c.update_time = sysdate();

-- 票据冗余员工姓名、企业名称，便于管理端筛选
ALTER TABLE t_cy_receipt_info
    ADD COLUMN employee_name varchar(100) NULL COMMENT '员工姓名' AFTER employee_id,
    ADD COLUMN company_name varchar(200) NULL COMMENT '企业名称' AFTER employee_name;

UPDATE t_cy_receipt_info r
SET r.employee_name = r.employee_name,
    r.company_name = r.company_name
WHERE 1 = 0;

-- 历史数据需从员工/企业基础库回填；应用上传新票据时会自动写入 employee_name、company_name。

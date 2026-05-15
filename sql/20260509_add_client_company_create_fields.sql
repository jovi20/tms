-- 企业配置表增加员工移动端新建/重新提交字段展示开关
SET @has_show_project_name := (
    SELECT COUNT(1)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_client_company_config'
      AND COLUMN_NAME = 'show_project_name'
);
SET @add_show_project_name_sql := IF(
    @has_show_project_name = 0,
    'ALTER TABLE t_client_company_config ADD COLUMN show_project_name char(1) DEFAULT ''0'' COMMENT ''移动端新建报销是否展示项目名称（0否 1是）'' AFTER tax_rate',
    'SELECT 1'
);
PREPARE add_show_project_name_stmt FROM @add_show_project_name_sql;
EXECUTE add_show_project_name_stmt;
DEALLOCATE PREPARE add_show_project_name_stmt;

SET @has_show_project_code := (
    SELECT COUNT(1)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_client_company_config'
      AND COLUMN_NAME = 'show_project_code'
);
SET @add_show_project_code_sql := IF(
    @has_show_project_code = 0,
    'ALTER TABLE t_client_company_config ADD COLUMN show_project_code char(1) DEFAULT ''0'' COMMENT ''移动端新建报销是否展示项目编号（0否 1是）'' AFTER show_project_name',
    'SELECT 1'
);
PREPARE add_show_project_code_stmt FROM @add_show_project_code_sql;
EXECUTE add_show_project_code_stmt;
DEALLOCATE PREPARE add_show_project_code_stmt;

SET @has_show_loan_amount := (
    SELECT COUNT(1)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_client_company_config'
      AND COLUMN_NAME = 'show_loan_amount'
);
SET @add_show_loan_amount_sql := IF(
    @has_show_loan_amount = 0,
    'ALTER TABLE t_client_company_config ADD COLUMN show_loan_amount char(1) DEFAULT ''0'' COMMENT ''移动端新建报销是否展示借款金额（0否 1是）'' AFTER show_project_code',
    'SELECT 1'
);
PREPARE add_show_loan_amount_stmt FROM @add_show_loan_amount_sql;
EXECUTE add_show_loan_amount_stmt;
DEALLOCATE PREPARE add_show_loan_amount_stmt;

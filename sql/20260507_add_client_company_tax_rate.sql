-- 企业配置表增加税率字段，按百分数存储，例如 6 表示 6%
SET @has_tax_rate := (
    SELECT COUNT(1)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_client_company_config'
      AND COLUMN_NAME = 'tax_rate'
);
SET @add_tax_rate_sql := IF(
    @has_tax_rate = 0,
    'ALTER TABLE t_client_company_config ADD COLUMN tax_rate decimal(10,2) DEFAULT NULL COMMENT ''企业税率（%）'' AFTER subject_name',
    'SELECT 1'
);
PREPARE add_tax_rate_stmt FROM @add_tax_rate_sql;
EXECUTE add_tax_rate_stmt;
DEALLOCATE PREPARE add_tax_rate_stmt;

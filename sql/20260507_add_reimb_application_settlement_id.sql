-- 报销申请表增加结算单关联字段
SET @has_settlement_id := (
    SELECT COUNT(1)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_cy_reimb_application'
      AND COLUMN_NAME = 'settlement_id'
);
SET @add_settlement_id_sql := IF(
    @has_settlement_id = 0,
    'ALTER TABLE t_cy_reimb_application ADD COLUMN settlement_id varchar(64) DEFAULT NULL COMMENT ''结算单ID'' AFTER data_source',
    'SELECT 1'
);
PREPARE add_settlement_id_stmt FROM @add_settlement_id_sql;
EXECUTE add_settlement_id_stmt;
DEALLOCATE PREPARE add_settlement_id_stmt;

SET @has_settlement_id_index := (
    SELECT COUNT(1)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_cy_reimb_application'
      AND INDEX_NAME = 'idx_reimb_application_settlement'
);
SET @add_settlement_id_index_sql := IF(
    @has_settlement_id_index = 0,
    'ALTER TABLE t_cy_reimb_application ADD INDEX idx_reimb_application_settlement (settlement_id)',
    'SELECT 1'
);
PREPARE add_settlement_id_index_stmt FROM @add_settlement_id_index_sql;
EXECUTE add_settlement_id_index_stmt;
DEALLOCATE PREPARE add_settlement_id_index_stmt;

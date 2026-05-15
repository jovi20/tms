-- 票据表增加数据来源字段
SET @receipt_data_source_employee = CONVERT(0xE59198E5B7A5 USING utf8mb4);
SET @receipt_data_source_paper = CONVERT(0xE7BABFE4B88BE7BAB8E8B4A8 USING utf8mb4);

SET @receipt_data_source_column_count = (
    SELECT COUNT(1)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 't_cy_receipt_info'
      AND COLUMN_NAME = 'data_source'
);

SET @receipt_data_source_sql = IF(
    @receipt_data_source_column_count = 0,
    'ALTER TABLE `t_cy_receipt_info` ADD COLUMN `data_source` varchar(20) DEFAULT NULL COMMENT ''receipt data source'' AFTER `company_name`',
    'SELECT 1'
);
PREPARE receipt_data_source_stmt FROM @receipt_data_source_sql;
EXECUTE receipt_data_source_stmt;
DEALLOCATE PREPARE receipt_data_source_stmt;

-- 历史票据默认按员工端票据处理
UPDATE `t_cy_receipt_info`
SET `data_source` = @receipt_data_source_employee
WHERE `data_source` IS NULL
   OR `data_source` = ''
   OR HEX(`data_source`) IN ('3F3F', 'C3A5E28098CB9CC3A5C2B7C2A5');

-- 已经通过纸质报销扫码上传关联表产生的票据标记为线下纸质
UPDATE `t_cy_receipt_info` r
INNER JOIN `t_cy_paper_receipt_upload` u ON u.`receipt_id` = r.`id`
SET r.`data_source` = @receipt_data_source_paper
WHERE r.`status` = '0'
   OR HEX(r.`data_source`) IN ('3F3F3F3F', 'C3A7C2BAC2BFC3A4C2B8E280B9C3A7C2BAC2B8C3A8C2B4C2A8');

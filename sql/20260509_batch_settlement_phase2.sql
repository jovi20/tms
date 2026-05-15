-- 批次结算中心二期：审核、付款、退回与通知

SET @has_audit_by := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_batch_settlement' AND COLUMN_NAME = 'audit_by'
);
SET @sql := IF(@has_audit_by = 0,
    'ALTER TABLE t_batch_settlement ADD COLUMN audit_by varchar(64) DEFAULT NULL COMMENT ''审核人账号'' AFTER status,
        ADD COLUMN audit_name varchar(100) DEFAULT NULL COMMENT ''审核人姓名'' AFTER audit_by,
        ADD COLUMN audit_time datetime DEFAULT NULL COMMENT ''审核时间'' AFTER audit_name,
        ADD COLUMN audit_remark varchar(500) DEFAULT NULL COMMENT ''审核意见'' AFTER audit_time,
        ADD COLUMN payment_by varchar(64) DEFAULT NULL COMMENT ''付款操作人账号'' AFTER audit_remark,
        ADD COLUMN payment_name varchar(100) DEFAULT NULL COMMENT ''付款操作人姓名'' AFTER payment_by,
        ADD COLUMN payment_time datetime DEFAULT NULL COMMENT ''付款操作时间'' AFTER payment_name,
        ADD COLUMN payment_remark varchar(500) DEFAULT NULL COMMENT ''付款备注'' AFTER payment_time,
        ADD COLUMN email_notice_status char(1) DEFAULT ''0'' COMMENT ''邮件通知状态：0未发送 1成功 2失败'' AFTER payment_remark,
        ADD COLUMN email_notice_time datetime DEFAULT NULL COMMENT ''邮件通知时间'' AFTER email_notice_status,
        ADD COLUMN email_notice_error varchar(500) DEFAULT NULL COMMENT ''邮件通知错误'' AFTER email_notice_time',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_detail_return := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_batch_settlement_detail' AND COLUMN_NAME = 'return_status'
);
SET @sql := IF(@has_detail_return = 0,
    'ALTER TABLE t_batch_settlement_detail ADD COLUMN pay_sys_bank_code varchar(64) DEFAULT NULL COMMENT ''联行号'' AFTER bank_name,
        ADD COLUMN return_status char(1) DEFAULT ''0'' COMMENT ''是否已退回员工：0否 1是'' AFTER paper_image_url,
        ADD COLUMN return_by varchar(64) DEFAULT NULL COMMENT ''退回人账号'' AFTER return_status,
        ADD COLUMN return_name varchar(100) DEFAULT NULL COMMENT ''退回人姓名'' AFTER return_by,
        ADD COLUMN return_time datetime DEFAULT NULL COMMENT ''退回时间'' AFTER return_name,
        ADD COLUMN return_remark varchar(500) DEFAULT NULL COMMENT ''退回意见'' AFTER return_time,
        ADD COLUMN payment_status varchar(32) DEFAULT ''normal'' COMMENT ''付款明细状态'' AFTER return_remark,
        ADD COLUMN payment_return_reason varchar(500) DEFAULT NULL COMMENT ''付款退回原因'' AFTER payment_status,
        ADD COLUMN payment_return_time datetime DEFAULT NULL COMMENT ''付款退回时间'' AFTER payment_return_reason',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_unique_detail_application := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_batch_settlement_detail' AND INDEX_NAME = 'uk_batch_settlement_application'
);
SET @sql := IF(@has_unique_detail_application > 0,
    'ALTER TABLE t_batch_settlement_detail DROP INDEX uk_batch_settlement_application',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_detail_application_idx := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_batch_settlement_detail' AND INDEX_NAME = 'idx_batch_settlement_detail_application'
);
SET @sql := IF(@has_detail_application_idx = 0,
    'ALTER TABLE t_batch_settlement_detail ADD INDEX idx_batch_settlement_detail_application (application_id)',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_settlement_create_idx := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 't_batch_settlement' AND INDEX_NAME = 'idx_batch_settlement_create_time'
);
SET @sql := IF(@has_settlement_create_idx = 0,
    'ALTER TABLE t_batch_settlement ADD INDEX idx_batch_settlement_create_time (create_time)',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS t_batch_settlement_log (
    id varchar(64) NOT NULL COMMENT '主键ID',
    settlement_id varchar(64) NOT NULL COMMENT '结算单ID',
    settlement_no varchar(64) DEFAULT NULL COMMENT '结算单号',
    action_type varchar(64) DEFAULT NULL COMMENT '操作类型',
    from_status varchar(32) DEFAULT NULL COMMENT '变更前状态',
    to_status varchar(32) DEFAULT NULL COMMENT '变更后状态',
    operator_id varchar(64) DEFAULT NULL COMMENT '操作人账号',
    operator_name varchar(100) DEFAULT NULL COMMENT '操作人姓名',
    operator_role varchar(32) DEFAULT NULL COMMENT '操作角色',
    remark varchar(500) DEFAULT NULL COMMENT '备注',
    create_time datetime DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_batch_settlement_log_settlement (settlement_id),
    KEY idx_batch_settlement_log_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='批次结算单操作日志表';

-- 管理端菜单与权限
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2304, '结算单查询', 2300, 2, '/chengyun/batchSettlement/query', 'menuItem', 'C', '0', '1', 'chengyun:batchSettlement:query:view', 'fa fa-search', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2304);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2305, '结算单查询列表', 2304, 1, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:query:list', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2305);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2310, '失败批次处理', 2300, 3, '/chengyun/batchSettlement/failed', 'menuItem', 'C', '0', '1', 'chengyun:batchSettlement:failed:view', 'fa fa-warning', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2310);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2311, '失败批次列表', 2310, 1, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:failed:list', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2311);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2312, '失败批次退回员工', 2310, 2, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:failed:return', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2312);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2320, '发起付款申请', 2300, 4, '/chengyun/batchSettlement/paymentApply', 'menuItem', 'C', '0', '1', 'chengyun:batchSettlement:paymentApply:view', 'fa fa-credit-card', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2320);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2321, '付款申请列表', 2320, 1, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:paymentApply:list', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2321);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2322, '发起付款', 2320, 2, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:paymentApply:start', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2322);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2323, '付款完成', 2320, 3, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:paymentApply:finish', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2323);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2324, '付款退回', 2320, 4, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:paymentApply:return', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2324);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2325, '付款退回员工', 2320, 5, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:paymentApply:returnEmployee', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2325);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2326, '导出付款明细', 2320, 6, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:paymentApply:export', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2326);

INSERT INTO sys_role_menu(role_id, menu_id)
SELECT source.role_id, target.menu_id
FROM (
    SELECT DISTINCT role_id FROM sys_role_menu WHERE menu_id IN (2300, 2301, 2302, 2303)
) source
CROSS JOIN (
    SELECT 2304 AS menu_id UNION ALL SELECT 2305 UNION ALL SELECT 2310 UNION ALL SELECT 2311 UNION ALL SELECT 2312
    UNION ALL SELECT 2320 UNION ALL SELECT 2321 UNION ALL SELECT 2322 UNION ALL SELECT 2323 UNION ALL SELECT 2324
    UNION ALL SELECT 2325 UNION ALL SELECT 2326
) target
WHERE NOT EXISTS (
    SELECT 1 FROM sys_role_menu existing
    WHERE existing.role_id = source.role_id AND existing.menu_id = target.menu_id
);

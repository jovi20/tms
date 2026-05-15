-- 收到纸质票视同验真
ALTER TABLE t_cy_receipt_info
    MODIFY COLUMN verify_status char(1) DEFAULT '0' COMMENT '验证状态（0未验证 1已验证 2验证失败 3收到纸质票）';

UPDATE t_cy_receipt_info
SET verify_status = '3'
WHERE mail_status = '1'
  AND verify_status <> '3';

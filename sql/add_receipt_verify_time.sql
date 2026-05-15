-- 票据最近验真时间
ALTER TABLE t_cy_receipt_info
    ADD COLUMN verify_time datetime NULL COMMENT '最近验真时间' AFTER verify_status;

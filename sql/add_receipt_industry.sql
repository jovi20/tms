-- 添加票据行业字段
ALTER TABLE t_cy_receipt_info 
ADD COLUMN receipt_industry VARCHAR(50) COMMENT '票据行业（1住宿 2其他）' AFTER receipt_category;

-- 添加索引
CREATE INDEX idx_receipt_industry ON t_cy_receipt_info(receipt_industry);

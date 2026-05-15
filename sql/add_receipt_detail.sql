-- ----------------------------
-- 为票据信息表添加发票明细节段
-- ----------------------------
ALTER TABLE t_cy_receipt_info 
ADD COLUMN detail_list TEXT COMMENT '增值税发票明细（JSON格式数组）' AFTER ocr_data,
ADD COLUMN detail_count INT DEFAULT 0 COMMENT '发票明细行数' AFTER detail_list;

-- 添加索引优化查询
CREATE INDEX idx_employee_status ON t_cy_receipt_info(employee_id, use_status);
CREATE INDEX idx_invoice_date ON t_cy_receipt_info(invoice_date);

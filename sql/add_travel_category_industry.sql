-- 为差旅类目表添加关联票据行业字段
ALTER TABLE t_cy_company_travel_category 
ADD COLUMN receipt_industries VARCHAR(100) COMMENT '关联票据行业（1酒店 3交通 2其他，多个用逗号分隔）' AFTER sort_order;

-- 示例数据：住宿类目关联酒店和其他行业
UPDATE t_cy_company_travel_category 
SET receipt_industries = '1,2' 
WHERE category_code = 'accommodation';

-- 示例数据：交通类目关联交通和其他行业
UPDATE t_cy_company_travel_category 
SET receipt_industries = '3,2' 
WHERE category_code = 'transport';

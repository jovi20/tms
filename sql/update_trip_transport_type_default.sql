-- 行程交通工具默认火车
ALTER TABLE t_cy_reimb_trip_info
    MODIFY COLUMN trip_type varchar(10) DEFAULT '1' COMMENT '交通工具（1火车 2飞机 3汽车）';

UPDATE t_cy_reimb_trip_info
SET trip_type = '1'
WHERE trip_type IS NULL OR trip_type = '';

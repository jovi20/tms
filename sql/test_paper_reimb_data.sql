-- 纸质报销单功能测试数据
-- 用于验证纸质报销单查询过滤是否正确

-- 1. 插入一条测试的纸质报销单
INSERT INTO t_cy_reimb_application (
    id,
    application_no,
    company_id,
    company_name,
    employee_id,
    employee_name,
    title,
    reimb_type,
    departure_city,
    destination_city,
    start_date,
    end_date,
    days,
    reason,
    receipt_total_amount,
    reimburse_amount,
    subsidy_amount,
    total_amount,
    validation_status,
    has_unverified_receipt,
    need_mail_receipt,
    data_source,
    status,
    submit_time,
    create_by,
    create_time,
    del_flag
) VALUES (
    'TEST_PAPER_001',
    'PR202605060001',
    'COMPANY_TEST_001',
    '测试公司',
    'EMP_TEST_001',
    '张三',
    '纸质报销单测试',
    'travel',
    '北京',
    '上海',
    '2026-05-01',
    '2026-05-03',
    3,
    '出差测试',
    1000.00,
    800.00,
    200.00,
    1000.00,
    'normal',
    0,
    0,
    '线下纸质',
    'submitted',
    NOW(),
    'admin',
    NOW(),
    '0'
);

-- 2. 插入一条员工端报销单作为对比
INSERT INTO t_cy_reimb_application (
    id,
    application_no,
    company_id,
    company_name,
    employee_id,
    employee_name,
    title,
    reimb_type,
    departure_city,
    destination_city,
    start_date,
    end_date,
    days,
    reason,
    receipt_total_amount,
    reimburse_amount,
    subsidy_amount,
    total_amount,
    validation_status,
    has_unverified_receipt,
    need_mail_receipt,
    data_source,
    status,
    submit_time,
    create_by,
    create_time,
    del_flag
) VALUES (
    'TEST_EMPLOYEE_001',
    'EM202605060001',
    'COMPANY_TEST_001',
    '测试公司',
    'EMP_TEST_001',
    '李四',
    '员工端报销单测试',
    'travel',
    '北京',
    '广州',
    '2026-05-02',
    '2026-05-04',
    3,
    '出差测试',
    1200.00,
    1000.00,
    200.00,
    1200.00,
    'normal',
    0,
    0,
    '员工',
    'submitted',
    NOW(),
    'employee',
    NOW(),
    '0'
);

-- 3. 验证查询
SELECT '=== 所有报销单 ===' AS query_type;
SELECT id, application_no, employee_name, data_source, status
FROM t_cy_reimb_application
WHERE id IN ('TEST_PAPER_001', 'TEST_EMPLOYEE_001');

SELECT '=== 纸质报销单（应该只有一条） ===' AS query_type;
SELECT id, application_no, employee_name, data_source, status
FROM t_cy_reimb_application
WHERE data_source = '线下纸质'
AND id IN ('TEST_PAPER_001', 'TEST_EMPLOYEE_001');

SELECT '=== 员工报销单（应该只有一条） ===' AS query_type;
SELECT id, application_no, employee_name, data_source, status
FROM t_cy_reimb_application
WHERE data_source = '员工'
AND id IN ('TEST_PAPER_001', 'TEST_EMPLOYEE_001');

-- 4. 清理测试数据（执行完测试后取消注释）
-- DELETE FROM t_cy_reimb_application WHERE id IN ('TEST_PAPER_001', 'TEST_EMPLOYEE_001');

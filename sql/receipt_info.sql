-- ----------------------------
-- 票据信息表
-- ----------------------------
drop table if exists t_cy_receipt_info;
create table t_cy_receipt_info (
    id              varchar(64)     not null                comment '主键ID',
    company_id      varchar(64)     not null                comment '公司ID',
    employee_id     varchar(64)     not null                comment '员工ID',
    employee_name   varchar(100)                            comment '员工姓名',
    company_name    varchar(200)                            comment '企业名称',
    data_source     varchar(20)     default '员工'           comment '数据来源：员工-员工端上传，线下纸质-管理端纸质上传',
    receipt_type    varchar(50)                             comment '票据类型（字典：cy_receipt_type）',
    receipt_category varchar(50)                            comment '票据分类（字典：cy_receipt_category）',
    verify_status   char(1)         default '0'             comment '验证状态（0未验证 1已验证 2验证失败 3收到纸质票）',
    verify_time     datetime                                comment '最近验真时间',
    mail_status     char(1)         default '0'             comment '邮寄状态（0未邮寄 1已邮寄）',
    use_status      char(1)         default '0'             comment '使用状态（0待报销 1已报销 2异常票据）',
    invoice_code    varchar(50)                             comment '发票代码',
    invoice_number  varchar(50)     not null                comment '发票号码（唯一标识）',
    invoice_date    date                                    comment '开票日期',
    amount          decimal(10,2)                           comment '金额',
    tax_amount      decimal(10,2)                           comment '税额',
    total_amount    decimal(10,2)                           comment '价税合计',
    seller_name     varchar(200)                            comment '销方名称',
    buyer_name      varchar(200)                            comment '购方名称',
    invoice_address varchar(500)                            comment '发票地址',
    image_url       varchar(500)    not null                comment '票据图片URL',
    ocr_data        text                                    comment 'OCR识别原始数据（JSON格式）',
    status          char(1)         default '0'             comment '状态（0正常 1删除）',
    create_by       varchar(64)     default ''              comment '创建者',
    create_time     datetime                                comment '创建时间',
    update_by       varchar(64)     default ''              comment '更新者',
    update_time     datetime                                comment '更新时间',
    remark          varchar(500)    default null            comment '备注',
    primary key (id),
    unique key uk_invoice_number (invoice_number)
) engine=innodb default charset=utf8mb4 comment='票据信息表';

create table if not exists t_cy_reimb_attachment (
    id varchar(32) not null comment 'primary key',
    application_id varchar(32) default null comment 'reimbursement application id',
    upload_token varchar(64) default null comment 'mobile temporary upload token',
    connection_id varchar(32) default null comment 'paper scan connection id',
    company_id varchar(64) default null comment 'company id',
    employee_id varchar(64) default null comment 'employee id',
    file_name varchar(255) default null comment 'original file name',
    file_url varchar(512) not null comment 'file url',
    file_size bigint default null comment 'file size bytes',
    source varchar(32) default null comment 'employee or paper_scan',
    del_flag char(1) not null default '0' comment '0 normal, 2 deleted',
    create_time datetime default null comment 'create time',
    primary key (id),
    key idx_reimb_attachment_application (application_id),
    key idx_reimb_attachment_token (upload_token),
    key idx_reimb_attachment_connection (connection_id)
) engine=InnoDB default charset=utf8mb4 comment='reimbursement attachment';

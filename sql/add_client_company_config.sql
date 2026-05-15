-- 客户端企业配置与登录账号
CREATE TABLE IF NOT EXISTS t_client_company_config (
    id varchar(64) NOT NULL COMMENT '主键ID',
    company_id varchar(64) NOT NULL COMMENT '企业ID',
    company_name varchar(200) NOT NULL COMMENT '企业名称快照',
    subject_name varchar(200) DEFAULT NULL COMMENT '主体名称快照',
    tax_rate decimal(10,2) DEFAULT NULL COMMENT '企业税率（%）',
    show_project_name char(1) DEFAULT '0' COMMENT '移动端新建报销是否展示项目名称（0否 1是）',
    show_project_code char(1) DEFAULT '0' COMMENT '移动端新建报销是否展示项目编号（0否 1是）',
    show_loan_amount char(1) DEFAULT '0' COMMENT '移动端新建报销是否展示借款金额（0否 1是）',
    status char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
    del_flag char(1) DEFAULT '0' COMMENT '删除标志（0存在 1删除）',
    create_by varchar(64) DEFAULT '' COMMENT '创建者',
    create_time datetime DEFAULT NULL COMMENT '创建时间',
    update_by varchar(64) DEFAULT '' COMMENT '更新者',
    update_time datetime DEFAULT NULL COMMENT '更新时间',
    remark varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_client_company_config_company (company_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户端企业配置表';

CREATE TABLE IF NOT EXISTS t_client_company_account (
    id varchar(64) NOT NULL COMMENT '主键ID',
    config_id varchar(64) NOT NULL COMMENT '企业配置ID',
    company_id varchar(64) NOT NULL COMMENT '企业ID',
    login_name varchar(64) NOT NULL COMMENT '登录账号',
    password varchar(100) NOT NULL COMMENT '登录密码',
    salt varchar(20) DEFAULT NULL COMMENT '盐加密',
    user_name varchar(100) DEFAULT NULL COMMENT '联系人',
    mobile varchar(20) DEFAULT NULL COMMENT '手机号',
    email varchar(100) DEFAULT NULL COMMENT '邮箱',
    status char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
    del_flag char(1) DEFAULT '0' COMMENT '删除标志（0存在 1删除）',
    create_by varchar(64) DEFAULT '' COMMENT '创建者',
    create_time datetime DEFAULT NULL COMMENT '创建时间',
    update_by varchar(64) DEFAULT '' COMMENT '更新者',
    update_time datetime DEFAULT NULL COMMENT '更新时间',
    remark varchar(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_client_company_account_login (login_name),
    KEY idx_client_company_account_company (company_id),
    KEY idx_client_company_account_config (config_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户端企业登录账号表';

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2110, '企业配置', 2001, 2, '/system/companyConfig', '', 'C', '0', '1', 'system:companyConfig:view', 'fa fa-building-o', 'admin', NOW(), '客户端企业配置菜单'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2110);

UPDATE sys_menu SET parent_id = 2001, order_num = 2 WHERE menu_id = 2110;

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2111, '企业配置查询', 2110, 1, '#', '', 'F', '0', '1', 'system:companyConfig:list', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2111);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2112, '企业账号维护', 2110, 2, '#', '', 'F', '0', '1', 'system:companyConfig:account', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2112);

-- 员工安卓 App 登录认证字段
alter table t_cy_employee_info
    add column mobile varchar(20) default null comment '员工手机号' after subject_name,
    add column app_password varchar(100) default null comment '员工App登录密码' after mobile,
    add column app_salt varchar(16) default null comment '员工App密码盐' after app_password,
    add column app_force_reset char(1) default '1' comment '员工App是否强制重置密码：1是，0否' after app_salt,
    add column app_pwd_update_time datetime default null comment '员工App密码更新时间' after app_force_reset,
    add column app_last_login_time datetime default null comment '员工App最后登录时间' after app_pwd_update_time;

create index idx_cy_employee_mobile_name on t_cy_employee_info (mobile, employee_name);

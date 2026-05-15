-- ----------------------------
-- 企业差旅报销类目配置表
-- ----------------------------
drop table if exists t_cy_company_travel_category;
create table t_cy_company_travel_category (
    id              varchar(64)     not null                comment '主键ID',
    company_id      varchar(64)     not null                comment '企业ID',
    policy_id       varchar(64)     not null                comment '政策配置ID（关联t_cy_company_policy_config）',
    category_code   varchar(50)     not null                comment '类目编码（字典：cl_reimb_category）',
    category_name   varchar(50)     not null                comment '类目名称',
    enabled         char(1)         default '1'             comment '是否启用（0停用 1启用）',
    config_type     char(1)                                 comment '配置类型（1补助 2限额）',
    amount          decimal(10,2)                           comment '补助金额（config_type=1时有效）',
    limit_type      char(1)                                 comment '限额类型（1统一限额 2城市限额，config_type=2时有效）',
    unified_limit   decimal(10,2)                           comment '统一限额金额（limit_type=1时有效）',
    sort_order      int(4)          default 0               comment '排序',
    create_by       varchar(64)     default ''              comment '创建者',
    create_time     datetime                                comment '创建时间',
    update_by       varchar(64)     default ''              comment '更新者',
    update_time     datetime                                comment '更新时间',
    primary key (id),
    unique key uk_company_category (company_id, category_code),
    key idx_policy_id (policy_id)
) engine=innodb comment = '企业差旅报销类目配置表';

-- ----------------------------
-- 说明：
-- 1. t_cy_company_policy_config: 企业政策配置主表，每个企业每种报销类型一条记录
-- 2. t_cy_company_travel_category: 差旅类目配置表，每个类目一条记录，存储具体配置
-- 3. t_cy_company_policy_city_limit: 城市限额明细表，关联到 travel_category 表
-- 4. 只有 enabled=1 的类目才会显示在配置界面
-- ----------------------------

-- ----------------------------
-- 1、企业政策配置主表
-- ----------------------------
drop table if exists t_cy_company_policy_config;
create table t_cy_company_policy_config (
    id              varchar(64)     not null                comment '主键ID',
    company_id      varchar(64)     not null                comment '企业ID',
    reimb_type      varchar(50)     not null                comment '报销类型（字典：cl_reimb_type）',
    status          char(1)         default '0'             comment '状态（0正常 1停用）',
    create_by       varchar(64)     default ''              comment '创建者',
    create_time     datetime                                comment '创建时间',
    update_by       varchar(64)     default ''              comment '更新者',
    update_time     datetime                                comment '更新时间',
    remark          varchar(500)    default null            comment '备注',
    primary key (id),
    unique key uk_company_reimb_type (company_id, reimb_type)
) engine=innodb comment = '企业政策配置主表';

-- ----------------------------
-- 2、企业政策配置-城市限额明细表
-- ----------------------------
drop table if exists t_cy_company_policy_city_limit;
create table t_cy_company_policy_city_limit (
    id              varchar(64)     not null                comment '主键ID',
    category_id     varchar(64)     not null                comment '类目配置ID（关联t_cy_company_travel_category）',
    city_type_name  varchar(50)     not null                comment '城市类型名称（企业自定义，如：一线城市）',
    city_type_code  varchar(50)     not null                comment '城市类型编码（字典：cy_city_type）',
    limit_amount    decimal(10,2)   not null                comment '限额金额',
    sort_order      int(4)          default 0               comment '排序',
    create_by       varchar(64)     default ''              comment '创建者',
    create_time     datetime                                comment '创建时间',
    update_by       varchar(64)     default ''              comment '更新者',
    update_time     datetime                                comment '更新时间',
    primary key (id),
    key idx_category_id (category_id)
) engine=innodb comment = '企业政策配置-城市限额明细表';

-- ----------------------------
-- 3、企业政策配置-城市关联表
-- ----------------------------
drop table if exists t_cy_company_policy_city_rel;
create table t_cy_company_policy_city_rel (
    id              varchar(64)     not null                comment '主键ID',
    city_limit_id   varchar(64)     not null                comment '城市限额ID',
    city_code       varchar(20)     not null                comment '城市编码（字典：cy_city_list）',
    city_name       varchar(50)     not null                comment '城市名称',
    create_by       varchar(64)     default ''              comment '创建者',
    create_time     datetime                                comment '创建时间',
    primary key (id),
    unique key uk_city_limit_city (city_limit_id, city_code),
    key idx_city_code (city_code)
) engine=innodb comment = '企业政策配置-城市关联表';

-- ----------------------------
-- 4、初始化字典数据 - 报销类型
-- ----------------------------
insert into sys_dict_type values(100, '报销类型', 'cl_reimb_type', '0', 'admin', sysdate(), '', null, '报销类型列表');
insert into sys_dict_data values(100, 1, '差旅报销', 'travel', 'cl_reimb_type', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '差旅报销');

-- ----------------------------
-- 5、初始化字典数据 - 差旅报销类目
-- ----------------------------
insert into sys_dict_type values(105, '差旅报销类目', 'cl_reimb_category', '0', 'admin', sysdate(), '', null, '差旅报销的细分类目');
insert into sys_dict_data values(400, 1, '交通', 'transport', 'cl_reimb_category', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '交通费');
insert into sys_dict_data values(404, 2, '市内交通', 'local_transport', 'cl_reimb_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '市内交通');
insert into sys_dict_data values(401, 3, '住宿', 'accommodation', 'cl_reimb_category', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '住宿费');
insert into sys_dict_data values(402, 4, '出差补贴', 'dining', 'cl_reimb_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '出差补贴');
insert into sys_dict_data values(405, 5, '不买卧铺补贴', 'no_sleeper_subsidy', 'cl_reimb_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '不买卧铺补贴');
insert into sys_dict_data values(406, 6, '其他', 'other', 'cl_reimb_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '其他');

-- ----------------------------
-- 5、初始化字典数据 - 城市类型
-- ----------------------------
insert into sys_dict_type values(101, '城市类型', 'cy_city_type', '0', 'admin', sysdate(), '', null, '城市分类类型');
insert into sys_dict_data values(101, 1, '一线城市', 'tier1', 'cy_city_type', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '一线城市');
insert into sys_dict_data values(102, 2, '二线城市', 'tier2', 'cy_city_type', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '二线城市');
insert into sys_dict_data values(103, 3, '三线城市', 'tier3', 'cy_city_type', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '三线城市');
insert into sys_dict_data values(104, 4, '其他城市', 'other', 'cy_city_type', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '其他城市');

-- ----------------------------
-- 6、初始化字典数据 - 一线城市列表
-- ----------------------------
insert into sys_dict_type values(103, '一线城市', 'cy_tier1_cities', '0', 'admin', sysdate(), '', null, '一线城市列表');
insert into sys_dict_data values(200, 1, '北京', 'beijing', 'cy_tier1_cities', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '北京市');
insert into sys_dict_data values(201, 2, '上海', 'shanghai', 'cy_tier1_cities', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '上海市');
insert into sys_dict_data values(202, 3, '广州', 'guangzhou', 'cy_tier1_cities', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '广州市');
insert into sys_dict_data values(203, 4, '深圳', 'shenzhen', 'cy_tier1_cities', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '深圳市');

-- ----------------------------
-- 7、初始化字典数据 - 城市列表（全国主要城市）
-- ----------------------------
insert into sys_dict_type values(102, '城市列表', 'cy_city_list', '0', 'admin', sysdate(), '', null, '全国城市列表');
-- 直辖市
insert into sys_dict_data values(300, 1, '北京', 'beijing', 'cy_city_list', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '北京市');
insert into sys_dict_data values(301, 2, '上海', 'shanghai', 'cy_city_list', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '上海市');
insert into sys_dict_data values(302, 3, '天津', 'tianjin', 'cy_city_list', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '天津市');
insert into sys_dict_data values(303, 4, '重庆', 'chongqing', 'cy_city_list', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '重庆市');

-- 广东省
insert into sys_dict_data values(304, 5, '广州', 'guangzhou', 'cy_city_list', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '广州市');
insert into sys_dict_data values(305, 6, '深圳', 'shenzhen', 'cy_city_list', '', 'primary', 'Y', '0', 'admin', sysdate(), '', null, '深圳市');
insert into sys_dict_data values(306, 7, '珠海', 'zhuhai', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '珠海市');
insert into sys_dict_data values(307, 8, '佛山', 'foshan', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '佛山市');
insert into sys_dict_data values(308, 9, '东莞', 'dongguan', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '东莞市');

-- 浙江省
insert into sys_dict_data values(309, 10, '杭州', 'hangzhou', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '杭州市');
insert into sys_dict_data values(310, 11, '宁波', 'ningbo', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '宁波市');
insert into sys_dict_data values(311, 12, '温州', 'wenzhou', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '温州市');

-- 江苏省
insert into sys_dict_data values(312, 13, '南京', 'nanjing', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '南京市');
insert into sys_dict_data values(313, 14, '苏州', 'suzhou', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '苏州市');
insert into sys_dict_data values(314, 15, '无锡', 'wuxi', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '无锡市');

-- 四川省
insert into sys_dict_data values(315, 16, '成都', 'chengdu', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '成都市');

-- 湖北省
insert into sys_dict_data values(316, 17, '武汉', 'wuhan', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '武汉市');

-- 陕西省
insert into sys_dict_data values(317, 18, '西安', 'xian', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '西安市');

-- 山东省
insert into sys_dict_data values(318, 19, '济南', 'jinan', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '济南市');
insert into sys_dict_data values(319, 20, '青岛', 'qingdao', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '青岛市');

-- 河南省
insert into sys_dict_data values(320, 21, '郑州', 'zhengzhou', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '郑州市');

-- 湖南省
insert into sys_dict_data values(321, 22, '长沙', 'changsha', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '长沙市');

-- 河北省
insert into sys_dict_data values(322, 23, '石家庄', 'shijiazhuang', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '石家庄市');

-- 福建省
insert into sys_dict_data values(323, 24, '福州', 'fuzhou', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '福州市');
insert into sys_dict_data values(324, 25, '厦门', 'xiamen', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '厦门市');

-- 安徽省
insert into sys_dict_data values(325, 26, '合肥', 'hefei', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '合肥市');

-- 江西省
insert into sys_dict_data values(326, 27, '南昌', 'nanchang', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '南昌市');

-- 辽宁省
insert into sys_dict_data values(327, 28, '沈阳', 'shenyang', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '沈阳市');
insert into sys_dict_data values(328, 29, '大连', 'dalian', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '大连市');

-- 吉林省
insert into sys_dict_data values(329, 30, '长春', 'changchun', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '长春市');

-- 黑龙江省
insert into sys_dict_data values(330, 31, '哈尔滨', 'harbin', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '哈尔滨市');

-- 云南省
insert into sys_dict_data values(331, 32, '昆明', 'kunming', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '昆明市');

-- 贵州省
insert into sys_dict_data values(332, 33, '贵阳', 'guiyang', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '贵阳市');

-- 广西壮族自治区
insert into sys_dict_data values(333, 34, '南宁', 'nanning', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '南宁市');

-- 海南省
insert into sys_dict_data values(334, 35, '海口', 'haikou', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '海口市');

-- 甘肃省
insert into sys_dict_data values(335, 36, '兰州', 'lanzhou', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '兰州市');

-- 新疆维吾尔自治区
insert into sys_dict_data values(336, 37, '乌鲁木齐', 'urumqi', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '乌鲁木齐市');

-- 宁夏回族自治区
insert into sys_dict_data values(337, 38, '银川', 'yinchuan', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '银川市');

-- 青海省
insert into sys_dict_data values(338, 39, '西宁', 'xining', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '西宁市');

-- 内蒙古自治区
insert into sys_dict_data values(339, 40, '呼和浩特', 'huhehaote', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '呼和浩特市');

-- 山西省
insert into sys_dict_data values(340, 41, '太原', 'taiyuan', 'cy_city_list', '', 'default', 'Y', '0', 'admin', sysdate(), '', null, '太原市');

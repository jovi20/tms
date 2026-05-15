-- 城市表
CREATE TABLE IF NOT EXISTS `t_cy_city` (
  `city_code` varchar(30) NOT NULL COMMENT '城市编码',
  `city_short_name` varchar(100) NOT NULL COMMENT '城市简称（不含省/市/自治区等后缀）',
  `city_full_name` varchar(100) NOT NULL COMMENT '城市全称',
  `parent_code` varchar(30) DEFAULT NULL COMMENT '上级城市编码',
  `parent_name` varchar(100) DEFAULT NULL COMMENT '上级城市名称',
  `city_level` tinyint NOT NULL COMMENT '城市等级（1省/直辖市,2市,3区）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`city_code`),
  KEY `idx_parent_code` (`parent_code`),
  KEY `idx_city_level` (`city_level`),
  KEY `idx_city_short_name` (`city_short_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='城市表';

-- 初始化说明：本环境已从诚运HR从库 ctrl_cyhr2.t_cy_city 初始化 3523 条行政区划数据。
-- 如需在其他环境初始化，请先将 ctrl_cyhr2.t_cy_city 导入到临时表 city_import_tmp.t_cy_city，
-- 再执行以下转换 SQL。

INSERT INTO `t_cy_city` (`city_code`, `city_short_name`, `city_full_name`, `parent_code`, `parent_name`, `city_level`, `create_time`)
SELECT
    s.id,
    CASE
        WHEN s.id LIKE '%0000' THEN regexp_replace(regexp_replace(regexp_replace(regexp_replace(regexp_replace(s.name, '特别行政区$', ''), '壮族自治区$', ''), '回族自治区$', ''), '维吾尔自治区$', ''), '(省|市|自治区)$', '')
        WHEN s.id LIKE '%00' THEN regexp_replace(s.name, '(地区|自治州|盟|市)$', '')
        ELSE regexp_replace(regexp_replace(regexp_replace(regexp_replace(s.name, concat('^', coalesce(s.ref_province_nm, '')), ''), concat('^', coalesce(p.name, '')), ''), concat('^', coalesce(p.cityname, ''), '市?'), ''), '(特别行政区|自治州|自治县|自治旗|市辖区|新区|开发区|地区|街道|镇|乡|区|县|旗|市|盟|特区|林区)$', '')
    END AS city_short_name,
    s.name AS city_full_name,
    CASE
        WHEN s.id LIKE '%0000' THEN NULL
        WHEN s.id LIKE '%00' THEN concat(substr(s.id, 1, 2), '0000')
        ELSE concat(substr(s.id, 1, 4), '00')
    END AS parent_code,
    CASE
        WHEN s.id LIKE '%0000' THEN NULL
        ELSE p.name
    END AS parent_name,
    CASE
        WHEN s.id LIKE '%0000' THEN 1
        WHEN s.id LIKE '%00' THEN 2
        ELSE 3
    END AS city_level,
    sysdate()
FROM city_import_tmp.t_cy_city s
LEFT JOIN city_import_tmp.t_cy_city p ON p.id = CASE
    WHEN s.id LIKE '%0000' THEN NULL
    WHEN s.id LIKE '%00' THEN concat(substr(s.id, 1, 2), '0000')
    ELSE concat(substr(s.id, 1, 4), '00')
END
ON DUPLICATE KEY UPDATE
    `city_short_name` = VALUES(`city_short_name`),
    `city_full_name` = VALUES(`city_full_name`),
    `parent_code` = VALUES(`parent_code`),
    `parent_name` = VALUES(`parent_name`),
    `city_level` = VALUES(`city_level`);

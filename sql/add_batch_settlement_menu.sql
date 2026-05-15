-- 批次结算中心菜单

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2300, '批次结算中心', 0, 6, '#', 'menuItem', 'M', '0', '1', '', 'fa fa-calculator', 'admin', NOW(), '批次结算中心目录'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2300);

UPDATE sys_menu
SET menu_name = '批次结算中心',
    parent_id = 0,
    order_num = 6,
    url = '#',
    target = 'menuItem',
    menu_type = 'M',
    visible = '0',
    is_refresh = '1',
    perms = '',
    icon = 'fa fa-calculator',
    update_by = 'admin',
    update_time = NOW(),
    remark = '批次结算中心目录'
WHERE menu_id = 2300;

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2301, '创建批次结算单', 2300, 1, '/chengyun/batchSettlement/create', 'menuItem', 'C', '0', '1', 'chengyun:batchSettlement:create:view', 'fa fa-plus-square', 'admin', NOW(), '创建批次结算单菜单'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2301);

UPDATE sys_menu
SET menu_name = '创建批次结算单',
    parent_id = 2300,
    order_num = 1,
    url = '/chengyun/batchSettlement/create',
    target = 'menuItem',
    menu_type = 'C',
    visible = '0',
    is_refresh = '1',
    perms = 'chengyun:batchSettlement:create:view',
    icon = 'fa fa-plus-square',
    update_by = 'admin',
    update_time = NOW(),
    remark = '创建批次结算单菜单'
WHERE menu_id = 2301;

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2302, '创建批次结算单列表', 2301, 1, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:create:list', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2302);

UPDATE sys_menu
SET parent_id = 2301,
    order_num = 1,
    visible = '0',
    is_refresh = '1',
    perms = 'chengyun:batchSettlement:create:list',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2302;

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2303, '发起批次结算单', 2301, 2, '#', '', 'F', '0', '1', 'chengyun:batchSettlement:create:launch', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2303);

UPDATE sys_menu
SET parent_id = 2301,
    order_num = 2,
    visible = '0',
    is_refresh = '1',
    perms = 'chengyun:batchSettlement:create:launch',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id = 2303;

INSERT INTO sys_role_menu(role_id, menu_id)
SELECT source.role_id, target.menu_id
FROM (
    SELECT DISTINCT role_id
    FROM sys_role_menu
    WHERE menu_id IN (2002, 2210, 2100)
) source
CROSS JOIN (
    SELECT 2300 AS menu_id
    UNION ALL SELECT 2301
    UNION ALL SELECT 2302
    UNION ALL SELECT 2303
) target
WHERE NOT EXISTS (
    SELECT 1
    FROM sys_role_menu existing
    WHERE existing.role_id = source.role_id
      AND existing.menu_id = target.menu_id
);

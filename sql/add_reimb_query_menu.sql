-- 报销单查询菜单，挂在“报销单工作台”下面
-- 当前库里“报销单工作台”的 menu_id 为 2002

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2210, '报销单查询', 2002, 3, '/chengyun/reimbQuery', 'menuItem', 'C', '0', '1', 'chengyun:reimbQuery:view', 'fa fa-search', 'admin', NOW(), '报销单查询菜单'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2210);

UPDATE sys_menu
SET menu_name = '报销单查询',
    parent_id = 2002,
    order_num = 3,
    url = '/chengyun/reimbQuery',
    target = 'menuItem',
    menu_type = 'C',
    visible = '0',
    is_refresh = '1',
    perms = 'chengyun:reimbQuery:view',
    icon = 'fa fa-search',
    update_by = 'admin',
    update_time = NOW(),
    remark = '报销单查询菜单'
WHERE menu_id = 2210;

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2211, '报销单查询列表', 2210, 1, '#', '', 'F', '0', '1', 'chengyun:reimbQuery:list', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2211);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2212, '报销单查询详情', 2210, 2, '#', '', 'F', '0', '1', 'chengyun:reimbQuery:detail', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2212);

UPDATE sys_menu
SET parent_id = 2210,
    visible = '0',
    is_refresh = '1',
    update_by = 'admin',
    update_time = NOW()
WHERE menu_id IN (2211, 2212);

INSERT INTO sys_role_menu(role_id, menu_id)
SELECT source.role_id, target.menu_id
FROM (
    SELECT DISTINCT role_id
    FROM sys_role_menu
    WHERE menu_id IN (2002, 2003)
) source
CROSS JOIN (
    SELECT 2210 AS menu_id
    UNION ALL SELECT 2211
    UNION ALL SELECT 2212
) target
WHERE NOT EXISTS (
    SELECT 1
    FROM sys_role_menu existing
    WHERE existing.role_id = source.role_id
      AND existing.menu_id = target.menu_id
);

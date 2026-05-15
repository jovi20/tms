-- 管理端票据中心菜单
UPDATE sys_menu SET menu_name = '工作台' WHERE menu_name = '首页' AND url = '/system/main';

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2100, '票据中心', 0, 5, '#', '', 'M', '0', '1', '', 'fa fa-ticket', 'admin', NOW(), '票据中心目录'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2100);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2101, '纸质票管理', 2100, 1, '/chengyun/paperReceipt', '', 'C', '0', '1', 'chengyun:paperReceipt:view', 'fa fa-envelope-o', 'admin', NOW(), '纸质票管理菜单'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2101);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2102, '票据管理', 2100, 2, '/chengyun/receiptManage', '', 'C', '0', '1', 'chengyun:receiptManage:view', 'fa fa-list-alt', 'admin', NOW(), '票据管理菜单'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2102);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2103, '纸质票查询', 2101, 1, '#', '', 'F', '0', '1', 'chengyun:paperReceipt:list', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2103);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2104, '标记已收到纸质票', 2101, 2, '#', '', 'F', '0', '1', 'chengyun:paperReceipt:markReceived', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2104);

INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2105, '票据查询', 2102, 1, '#', '', 'F', '0', '1', 'chengyun:receiptManage:list', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2105);

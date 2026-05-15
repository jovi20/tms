-- 添加纸质报销单审核菜单（在报销单工作台下面）
-- 假设报销单工作台的菜单ID为2000，需要根据实际情况调整

-- 1. 查找"报销单工作台"菜单的ID和parent_id
-- SELECT menu_id, menu_name, parent_id FROM sys_menu WHERE menu_name LIKE '%报销%' AND menu_type = 'M' LIMIT 5;

-- 2. 插入纸质报销单审核菜单（作为报销单工作台的子菜单）
-- 注意：请将下面的 parent_id 替换为实际的"报销单工作台"菜单ID
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2200, '纸质报销单', 2000, 2, '/chengyun/paperReimbAudit', '', 'C', '0', '1', 'chengyun:paperReimbAudit:view', 'fa fa-file-text-o', 'admin', NOW(), '纸质报销单审核菜单'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2200);

-- 3. 插入功能权限按钮
-- 查看列表
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2201, '纸质报销单查询', 2200, 1, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:list', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2201);

-- 查看详情
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2202, '纸质报销单详情', 2200, 2, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:detail', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2202);

-- 审批权限
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2203, '纸质报销单审批', 2200, 3, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:approve', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2203);

-- 导出权限
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2204, '纸质报销单导出', 2200, 4, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:export', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2204);

-- 查看所有列表权限
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2205, '查看所有纸质报销单', 2200, 5, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:listAll', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2205);

-- 更新票据纸质状态权限
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
SELECT 2206, '更新票据纸质状态', 2200, 6, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:updateReceiptPaperStatus', '#', 'admin', NOW(), ''
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE menu_id = 2206);

-- 说明：
-- 1. 执行前请先查询sys_menu表，找到"报销单工作台"的实际menu_id，替换上面SQL中的parent_id(2000)
-- 2. 如果menu_id 2200-2206已被占用，请修改为其他可用的ID
-- 3. 执行后需要给相应的角色分配这些菜单权限

-- ========================================
-- 纸质报销单菜单配置 - 完整执行脚本
-- ========================================
-- 使用前请先查询"报销单工作台"的menu_id
-- 查询SQL: SELECT menu_id, menu_name, parent_id FROM sys_menu WHERE menu_name LIKE '%工作台%' OR menu_name LIKE '%报销%';
-- ========================================

-- 步骤1: 查找"报销单工作台"或类似菜单的ID（执行后手动记录）
SELECT '=== 请从下面结果中找到报销相关工作台的menu_id ===' AS step;
SELECT menu_id, menu_name, parent_id, url, menu_type
FROM sys_menu
WHERE menu_name LIKE '%工作台%'
   OR menu_name LIKE '%报销%'
   OR menu_name LIKE '%审核%'
ORDER BY menu_id;

-- 步骤2: 假设找到的"报销单工作台" menu_id = 2000（请根据实际情况修改下面的2000）
-- 如果实际ID不是2000，请在执行前替换所有出现的2000为实际ID

-- 删除可能存在的旧数据（可选，防止重复执行）
DELETE FROM sys_menu WHERE menu_id IN (2200, 2201, 2202, 2203, 2204, 2205, 2206);

-- 步骤3: 插入纸质报销单主菜单
INSERT INTO sys_menu(
    menu_id, menu_name, parent_id, order_num, url, target,
    menu_type, visible, is_refresh, perms, icon,
    create_by, create_time, remark
) VALUES (
    2200, '纸质报销单', 2000, 2, '/chengyun/paperReimbAudit', '',
    'C', '0', '1', 'chengyun:paperReimbAudit:view', 'fa fa-file-text-o',
    'admin', NOW(), '纸质报销单审核菜单'
);

-- 步骤4: 插入功能权限按钮
-- 查看列表
INSERT INTO sys_menu(
    menu_id, menu_name, parent_id, order_num, url, target,
    menu_type, visible, is_refresh, perms, icon,
    create_by, create_time, remark
) VALUES (
    2201, '纸质报销单查询', 2200, 1, '#', '',
    'F', '0', '1', 'chengyun:paperReimbAudit:list', '#',
    'admin', NOW(), ''
);

-- 查看详情
INSERT INTO sys_menu(
    menu_id, menu_name, parent_id, order_num, url, target,
    menu_type, visible, is_refresh, perms, icon,
    create_by, create_time, remark
) VALUES (
    2202, '纸质报销单详情', 2200, 2, '#', '',
    'F', '0', '1', 'chengyun:paperReimbAudit:detail', '#',
    'admin', NOW(), ''
);

-- 审批权限
INSERT INTO sys_menu(
    menu_id, menu_name, parent_id, order_num, url, target,
    menu_type, visible, is_refresh, perms, icon,
    create_by, create_time, remark
) VALUES (
    2203, '纸质报销单审批', 2200, 3, '#', '',
    'F', '0', '1', 'chengyun:paperReimbAudit:approve', '#',
    'admin', NOW(), ''
);

-- 导出权限
INSERT INTO sys_menu(
    menu_id, menu_name, parent_id, order_num, url, target,
    menu_type, visible, is_refresh, perms, icon,
    create_by, create_time, remark
) VALUES (
    2204, '纸质报销单导出', 2200, 4, '#', '',
    'F', '0', '1', 'chengyun:paperReimbAudit:export', '#',
    'admin', NOW(), ''
);

-- 查看所有列表权限
INSERT INTO sys_menu(
    menu_id, menu_name, parent_id, order_num, url, target,
    menu_type, visible, is_refresh, perms, icon,
    create_by, create_time, remark
) VALUES (
    2205, '查看所有纸质报销单', 2200, 5, '#', '',
    'F', '0', '1', 'chengyun:paperReimbAudit:listAll', '#',
    'admin', NOW(), ''
);

-- 更新票据纸质状态权限
INSERT INTO sys_menu(
    menu_id, menu_name, parent_id, order_num, url, target,
    menu_type, visible, is_refresh, perms, icon,
    create_by, create_time, remark
) VALUES (
    2206, '更新票据纸质状态', 2200, 6, '#', '',
    'F', '0', '1', 'chengyun:paperReimbAudit:updateReceiptPaperStatus', '#',
    'admin', NOW(), ''
);

-- 步骤5: 验证插入结果
SELECT '=== 验证：新插入的纸质报销单菜单 ===' AS step;
SELECT menu_id, menu_name, parent_id, perms, menu_type
FROM sys_menu
WHERE menu_id BETWEEN 2200 AND 2206
ORDER BY menu_id;

SELECT '=== 完成！请重启应用并分配角色权限 ===' AS result;

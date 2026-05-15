-- 隐藏默认若依入口和系统工具
UPDATE sys_menu
SET visible = '1'
WHERE menu_name IN ('若依官网', '实例演示', '系统工具')
   OR url LIKE '%ruoyi.vip%';

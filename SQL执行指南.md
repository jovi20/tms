# 纸质报销单功能 - SQL执行指南

## 重要说明

由于系统中没有安装MySQL命令行工具，需要您手动在MySQL客户端中执行SQL脚本。

## 方法一：使用Navicat/MySQL Workbench等图形化工具（推荐）

### 步骤1：连接数据库
- 主机：localhost
- 端口：3306
- 用户名：root
- 密码：<CHANGE_ME_DB_PASSWORD>
- 数据库：reimb-server

### 步骤2：查询报销工作台菜单ID
打开查询窗口，执行以下SQL：

```sql
SELECT menu_id, menu_name, parent_id, url, menu_type
FROM sys_menu
WHERE menu_name LIKE '%工作台%'
   OR menu_name LIKE '%报销%'
   OR menu_name LIKE '%审核%'
ORDER BY menu_id;
```

**记录查询结果中的"报销单工作台"或类似菜单的`menu_id`值**

### 步骤3：修改并执行菜单配置SQL

打开文件：`sql/execute_paper_reimb_menu.sql`

找到这一行（大约在第28行）：
```sql
INSERT INTO sys_menu(..., '纸质报销单', 2000, 2, ...
```

将 `2000` 替换为您在步骤2中查到的实际menu_id。

然后执行整个SQL文件。

### 步骤4：验证结果
执行以下SQL验证是否成功：

```sql
SELECT menu_id, menu_name, parent_id, perms
FROM sys_menu
WHERE menu_id BETWEEN 2200 AND 2206;
```

应该看到7条记录。

---

## 方法二：使用命令行（如果安装了MySQL）

如果您后续安装了MySQL命令行工具，可以执行：

```bash
# 1. 先查询menu_id
mysql -h localhost -P 3306 -u root -p<CHANGE_ME_DB_PASSWORD> reimb-server -e "SELECT menu_id, menu_name FROM sys_menu WHERE menu_name LIKE '%工作台%';"

# 2. 根据查询结果修改 execute_paper_reimb_menu.sql 中的 parent_id

# 3. 执行SQL
mysql -h localhost -P 3306 -u root -p<CHANGE_ME_DB_PASSWORD> reimb-server < sql/execute_paper_reimb_menu.sql
```

---

## 方法三：分步执行（最安全）

如果担心一次性执行出错，可以分步执行：

### 第1步：查询父菜单ID
```sql
SELECT menu_id, menu_name, parent_id FROM sys_menu
WHERE menu_name LIKE '%工作台%' OR menu_name LIKE '%报销%';
```

假设查到的ID是 `2000`

### 第2步：插入主菜单
```sql
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
VALUES (2200, '纸质报销单', 2000, 2, '/chengyun/paperReimbAudit', '', 'C', '0', '1', 'chengyun:paperReimbAudit:view', 'fa fa-file-text-o', 'admin', NOW(), '纸质报销单审核菜单');
```

### 第3步：插入权限按钮
```sql
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, url, target, menu_type, visible, is_refresh, perms, icon, create_by, create_time, remark)
VALUES
(2201, '纸质报销单查询', 2200, 1, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:list', '#', 'admin', NOW(), ''),
(2202, '纸质报销单详情', 2200, 2, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:detail', '#', 'admin', NOW(), ''),
(2203, '纸质报销单审批', 2200, 3, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:approve', '#', 'admin', NOW(), ''),
(2204, '纸质报销单导出', 2200, 4, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:export', '#', 'admin', NOW(), ''),
(2205, '查看所有纸质报销单', 2200, 5, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:listAll', '#', 'admin', NOW(), ''),
(2206, '更新票据纸质状态', 2200, 6, '#', '', 'F', '0', '1', 'chengyun:paperReimbAudit:updateReceiptPaperStatus', '#', 'admin', NOW(), '');
```

### 第4步：验证
```sql
SELECT * FROM sys_menu WHERE menu_id >= 2200 AND menu_id <= 2206;
```

---

## 执行后的操作

### 1. 分配角色权限
登录系统后台：
1. 进入 **系统管理** → **角色管理**
2. 选择需要授权的角色（如：管理员、财务人员等）
3. 点击 **修改** → **菜单权限**
4. 勾选 **纸质报销单** 及其子权限
5. 保存

### 2. 重启应用
```bash
# Windows
ry.bat

# Linux
./ry.sh
```

### 3. 验证功能
1. 登录系统
2. 在左侧菜单中找到 **报销单工作台**
3. 展开后应该能看到 **纸质报销单** 子菜单
4. 点击进入，测试查看、审批等功能

---

## 常见问题

### Q1: menu_id 2200-2206 已被占用怎么办？
**A:** 修改SQL中的menu_id为其他未被占用的ID，例如 2300-2306

### Q2: 找不到"报销单工作台"菜单怎么办？
**A:** 执行以下SQL查找所有相关菜单：
```sql
SELECT menu_id, menu_name, parent_id FROM sys_menu WHERE menu_type IN ('M', 'C') ORDER BY menu_id;
```
找到合适的父级菜单ID即可

### Q3: 执行SQL报错"Duplicate entry"怎么办？
**A:** 说明菜单已存在，可以先删除再插入：
```sql
DELETE FROM sys_menu WHERE menu_id IN (2200, 2201, 2202, 2203, 2204, 2205, 2206);
```
然后重新执行插入SQL

### Q4: 如何确认数据源字段已存在？
**A:** 执行以下SQL检查：
```sql
DESC t_cy_reimb_application;
-- 或者
SHOW COLUMNS FROM t_cy_reimb_application LIKE 'data_source';
```

---

## 联系支持

如有问题，请查看：
- 完整实施文档：`纸质报销单功能实施说明.md`
- 测试数据SQL：`sql/test_paper_reimb_data.sql`


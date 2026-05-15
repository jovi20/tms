# 项目规范 (Project Conventions)

## 技术栈

- **后端**: Java 8 + Spring Boot 2.5.15 + Shiro + MyBatis + MySQL
- **前端PC端**: Thymeleaf + Bootstrap 3 + jQuery + Layui(含laydate)
- **前端移动端**: 原生HTML/CSS/JS + Bootstrap 3 CSS
- **基础框架**: 若依(RuoYi) v4.8.1 非前后端分离版

---

## 日期控件规范

### PC端：使用 laydate

laydate 随 Layui 在 `include :: footer` 中全局加载，所有PC端页面可直接使用，无需额外引入。

```html
<!-- HTML -->
<input type="text" id="startDateInput" class="form-control" placeholder="选择开始日期" readonly />

<!-- JS -->
<script>
layui.use('laydate', function() {
    var laydate = layui.laydate;

    // 普通日期选择
    laydate.render({
        elem: '#startDateInput',
        theme: 'molv',
        trigger: 'click'
    });

    // 日期范围联动（开始-结束）
    var startDate = laydate.render({
        elem: '#startDateInput',
        theme: 'molv',
        trigger: 'click',
        done: function(value, date) {
            endDate.config.min.year = date.year;
            endDate.config.min.month = date.month - 1;
            endDate.config.min.date = date.date;
        }
    });

    var endDate = laydate.render({
        elem: '#endDateInput',
        theme: 'molv',
        trigger: 'click',
        done: function(value, date) {
            startDate.config.max.year = date.year;
            startDate.config.max.month = date.month - 1;
            startDate.config.max.date = date.date;
        }
    });

    // 日期时间选择（含时分）
    laydate.render({
        elem: '#datetimeInput',
        type: 'datetime',
        theme: 'molv',
        trigger: 'click'
    });
});
</script>
```

**注意**：
- PC端**禁止**使用 `input[type="date"]` 原生日期控件
- PC端**禁止**使用 `bootstrap-datetimepicker`（已废弃，仅demo页保留）
- 日期输入框必须设置 `readonly` 属性，强制通过 laydate 选择

### 移动端：使用 common-datepicker

公共移动日期控件位于 `static/mobile/js/common-datepicker.js` + `static/mobile/css/common-datepicker.css`。
详细API文档见 `static/mobile/DATEPICKER_README.md`。

```html
<!-- head 中引入CSS -->
<link rel="stylesheet" href="/mobile/css/common-datepicker.css">

<!-- body 中放置弹出层HTML（每个页面必须包含） -->
<div class="overlay" id="overlay" onclick="closeAllPopups()"></div>
<div class="date-popup" id="datePopup">
    <div class="date-popup-header">
        <span onclick="prevMonth()">‹</span>
        <span id="currentYearMonth"></span>
        <span onclick="nextMonth()">›</span>
    </div>
    <div class="date-year-month">
        <div class="date-weekdays">
            <span>日</span><span>一</span><span>二</span><span>三</span><span>四</span><span>五</span><span>六</span>
        </div>
        <div class="date-grid" id="dateGrid"></div>
    </div>
    <div class="date-popup-footer">
        <button onclick="closeDatePicker()">取消</button>
        <button onclick="confirmDate()">确定</button>
    </div>
</div>

<!-- 触发器 -->
<div class="date-picker">
    <div class="date-trigger" onclick="openDatePicker('startDate', 'startDateText')">
        <span id="startDateText" class="placeholder">选择日期</span>
    </div>
</div>

<!-- body 结束前引入JS -->
<script src="/mobile/js/common-datepicker.js"></script>

<!-- 含小时选择的日期时间 -->
<div class="date-trigger" onclick="openDatePicker('departureTime', 'departureTimeText', true)">
    <span id="departureTimeText" class="placeholder">选择时间</span>
</div>
```

**注意**：
- 移动端**禁止**使用 `input[type="date"]` 原生日期控件
- 移动端**禁止**使用 laydate（不支持移动端触摸操作）
- 每个使用日期的移动页面必须包含完整的 `datePopup` HTML结构
- `openDatePicker(field, displayElementId, enableHour, initialValue)` 第三个参数传 `true` 启用小时选择

---

## 图片预览规范

- 所有图片预览功能必须与企业端报销单审批页面保持一致，统一参考 `ruoyi-admin/src/main/resources/templates/client/reimb-approval.html` 中的预览交互与样式实现
- 图片预览必须使用弹窗预览，支持放大、缩小、旋转、重置
- 图片预览弹框必须在当前可视区域水平、垂直居中显示，不得出现靠上、偏左或被页面布局挤偏的情况
- 图片预览应保持一致的工具栏布局与交互方式，避免各页面单独实现不同风格的预览组件
- 如预览内容包含 PDF，可沿用企业端报销单审批页面的处理方式；图片仍必须支持放大、缩小、旋转

**注意**：
- 新增图片预览需求时，优先复用企业端报销单审批中的现有预览逻辑，不再引入新的第三方图片预览方案
- PC端和移动端如涉及图片预览，均应以该交互标准为基准，保证用户体验一致

---

## 移动端页面规范

- 所有移动端路由使用 `@Anonymous` 注解（免登录）
- 移动端控制器位于 `com.ruoyi.web.controller.mobile` 包下
- 移动端模板位于 `templates/mobile/` 目录
- 移动端静态资源位于 `static/mobile/` 目录
- 移动端不使用 Thymeleaf 的 `include :: header/footer`，页面独立完整

## PC端页面规范

- 所有PC端路由需要 Shiro 权限控制
- PC端控制器位于 `com.ruoyi.web.controller.chengyun` 或 `com.ruoyi.web.controller.system` 包下
- PC端模板使用 `th:include="include :: header('页面标题')"` 和 `th:include="include :: footer"`
- 权限注解：`@RequiresPermissions("模块:功能:操作")`

## 企业端页面规范

- 企业端模板位于 `templates/client/` 目录，静态资源优先放在 `static/css/`、`static/js/` 中复用。
- 企业端左侧菜单必须保持统一风格，统一引用 `/css/client-rail.css`，并复用 `.layout`、`.rail`、`.brand`、`.company-block`、`.nav`、`.logout` 这一套结构与样式；不得在单个企业端页面单独改侧栏宽度、背景、圆角、字号、激活态或退出按钮位置。
- 企业端左侧菜单顺序统一为：工作台总览、报销单审批、账单审批、票据中心、企业资料；当前页面仅设置 `.active`，非当前可访问菜单必须配置对应跳转。

## 访问入口规范

- 官网首页：`/`，用于公司形象和产品介绍展示，允许匿名访问。
- 企业端登录：`/client/login`；访问 `/login` 时统一重定向到 `/client/login`。
- 管理端登录：`/admin/login`，复用现有管理端 `login.html`。
- 管理端首页：`/admin/index`，复用现有管理端首页模板；管理端登录成功后跳转到该地址。
- 员工端入口：`/mobile/*`。

## 数据库规范

- 主键使用 UUID（32位无横线）
- 软删除：`del_flag` 字段，`0`=正常，`2`=删除
- 状态字段：`status`，`0`=正常，`1`=停用
- 创建/更新时间：`create_time`/`update_time`，SQL中用 `sysdate()`
- 主库：`reimb-server`，从库：`ctrl_cyhr2`（诚运HR系统）
- 从库查询需使用 `@DataSource(DataSourceType.SLAVE)` 注解

## 业务域规范

- 报销申请：`CyReimbApplication` → `t_cy_reimb_application`
- 报销类目明细：`CyReimbCategoryDetail` → `t_cy_reimb_category_detail`
- 票据信息：`CyReceiptInfo` → `t_cy_receipt_info`
- 行程信息：`CyReimbTripInfo` → `t_cy_reimb_trip_info`
- 住宿信息：`CyReimbLodgingInfo` → `t_cy_reimb_lodging_info`
- 员工信息：`CyEmployeeInfo` → `t_cy_employee_info`（主库快照）
- 人员基本信息：`CyMemberInfoBasic` → `t_cy_member_info_basic`（从库）
- 公司基本信息：`CyCompanyInfoBasic` → `t_cy_company_info_basic`
- 客户端企业配置：`ClientCompanyConfig` → `t_client_company_config`
- 扫描连接：`CyScanConnection` → `t_cy_scan_connection`
- 纸质报销单上传：`CyPaperReimbUpload` → `t_cy_paper_reimb_upload`

## 报销单号生成规则

员工端提交格式：`CYSTAFFBXD` + `yyyyMMdd` + 8位序号（当日计数+1）
示例：`CYSTAFFBXD2026050700000001`

纸质报销单格式：`CYYWYBXD` + `yyyyMMdd` + 8位序号（当日计数+1）
示例：`CYYWYBXD2026050700000001`

## 票据验证状态

| 值 | 含义 |
|---|---|
| 0 | 未验证 |
| 1 | 已验真 |
| 2 | 验真失败 |
| 3 | 收到纸质票据 |
| 4 | 无需纸质票 |

## 票据使用状态

| 值 | 含义 |
|---|---|
| 0 | 可用 |
| 1 | 报销中 |
| 2 | 已报销 |
| 3 | 已退回 |

## 报销申请状态流转

```
draft → submitted → approvedB → approvedC → finished
                  → rejectedB    → rejectedC
submitted/approvedB/rejectedB/rejectedC → cancelled
```

| 值 | 含义 | 角色 |
|---|---|---|
| draft | 草稿 | 员工 |
| submitted | 已提交 | 员工 |
| approvedB | 业务审核通过 | 业务人员 |
| rejectedB | 业务审核拒绝 | 业务人员 |
| approvedC | 客户审批通过 | 客户企业 |
| rejectedC | 客户审批拒绝 | 客户企业 |
| cancelled | 已取消 | 员工/系统 |
| finished | 已完成 | 系统 |

## 票据类型与验真规则

增值税发票和电子发票需要验真（调用百望云API），其他票据直接标记为"收到纸质票据"(verifyStatus=3)。

| 类型值 | 名称 | 需验真 |
|---|---|---|
| 1 | 增值税专用发票 | 是 |
| 2 | 增值税普通发票 | 是 |
| 3 | 增值税电子普通发票 | 是 |
| 4 | 增值税电子专用发票 | 是 |
| 5 | 火车票 | 否(标记为纸质) |
| 6 | 机票 | 否(标记为纸质) |
| 7-21 | 其他票据 | 否(标记为纸质) |
| 998 | 非票据 | 否 |
| 999 | 未知类型 | 否 |

## 状态标记规范

所有状态显示需要使用醒目的颜色标记，具体规则如下：

### PC端状态标记

| 状态类型 | 颜色 | CSS类名 | 样式 |
|---|---|---|---|
| 未验证/待处理 | 黄色警告 | `.status-warning` | `background: #faad14; color: #fff;` |
| 不通过/失败/拒绝 | 红色错误 | `.status-danger` | `background: #ff4d4f; color: #fff;` |
| 存疑/可疑 | 橙色提醒 | `.status-warning` | `background: #fa8c16; color: #fff;` |
| 已通过/正常 | 绿色成功 | `.status-success` | `background: #52c41a; color: #fff;` |

```html
<!-- PC端状态标记示例 -->
<span th:class="${status == '0' ? 'label label-warning' : status == '2' ? 'label label-danger' : 'label label-success'}">
    <span th:text="${status == '0' ? '未验证' : status == '2' ? '验真失败' : '已验真'}"></span>
</span>
```

### 移动端状态标记

| 状态类型 | 颜色 | 样式 |
|---|---|---|
| 未验证/待处理 | 黄色 `#faad14` | 背景填充，白色文字，圆角 |
| 不通过/失败/拒绝 | 红色 `#ff4d4f` | 背景填充，白色文字，圆角 |
| 存疑/可疑 | 橙色 `#fa8c16` | 背景填充，白色文字，圆角 |
| 已通过/正常 | 绿色 `#52c41a` | 背景填充，白色文字，圆角 |

```html
<!-- 移动端状态标记示例 -->
<span class="status-badge status-warning">未验证</span>
<span class="status-badge status-danger">验真失败</span>
<span class="status-badge status-success">已验真</span>

<style>
.status-badge {
    display: inline-block;
    padding: 4px 10px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 500;
}
.status-badge.status-warning {
    background: #fffbe6;
    color: #faad14;
    border: 1px solid #ffe58f;
}
.status-badge.status-danger {
    background: #fff1f0;
    color: #ff4d4f;
    border: 1px solid #ffccc7;
}
.status-badge.status-success {
    background: #f6ffed;
    color: #52c41a;
    border: 1px solid #b7eb8f;
}
</style>
```

**注意**：
- 票据验真状态 `verifyStatus` 为 `0`(未验证) 或 `2`(验真失败) 时必须显示对应颜色标记
- 报销申请状态为 `rejectedB`/`rejectedC`(拒绝) 时必须显示红色标记
- 票据使用状态 `usedStatus` 为 `3`(已退回) 时必须显示黄色标记
- 状态标记必须在表格列表和详情页中一致应用

## 任务规划流转规范

项目规划任务统一存放在 `doc/task/` 目录，按状态分为：

- `doc/task/计划中/`：所有通过 Plan 模式创建的规划，在规划创建时只需要保存到此目录。
- `doc/task/进行中/`：开发人员确认规划无误并开始执行后，将对应任务从“计划中”移动到此目录。
- `doc/task/已完成/`：进行中的任务执行完成后，必须自动移动到此目录。
- `doc/task/已归档/`：开发人员确认已完成任务无需继续跟进后，可移动到此目录归档。

**注意**：
- Plan 模式生成的规划文件不得直接放入“进行中”“已完成”或“已归档”目录。
- 规划文件不得等到执行阶段再创建或保存，执行前必须已存在于“计划中”目录。
- 执行任务开始后，应先将对应规划从“计划中”移动到“进行中”，再以“进行中”目录中的规划为准。
- 任务完成后需要同步更新规划内容或状态说明，再移动到“已完成”目录。

## 编译与验证

### 安卓打包与环境

- 员工安卓 App 壳工程固定路径：`D:\工作\诚通互联\报销平台\mobile\android`
- 当前服务端仓库 `reimb-server` 内不包含 Android Gradle 工程，处理安卓图标、打包 APK 时默认直接进入上述目录，无需再次全局检索
- Android SDK 固定使用：`D:\android-sdk-reimb`
- 安卓构建默认使用工程自带 Gradle：`D:\工作\诚通互联\报销平台\mobile\android\.build-tools\gradle-8.7\bin\gradle.bat`
- 本机系统环境变量 `JAVA_HOME` 可能仍指向 `D:\其他软件\jdk1.7`，会导致 Android Gradle Plugin 8.5.2 构建失败；打包前应先清理或覆盖 `JAVA_HOME`，并使用 PATH 中已验证可用的 Java 17
- 推荐打包命令（PowerShell）：

```powershell
Remove-Item Env:JAVA_HOME -ErrorAction SilentlyContinue
$env:ANDROID_HOME = 'D:\android-sdk-reimb'
$env:ANDROID_SDK_ROOT = 'D:\android-sdk-reimb'
& '.\.build-tools\gradle-8.7\bin\gradle.bat' assembleDebug
```

- Debug APK 输出路径固定为：`D:\工作\诚通互联\报销平台\mobile\android\app\build\outputs\apk\debug\app-debug.apk`
- 如需校验 APK 元数据，可优先使用：`D:\android-sdk-reimb\build-tools\35.0.1\aapt.exe`
- 如需替换安卓启动图标，优先复用服务端图标源 `ruoyi-admin/src/main/resources/static/favicon.ico`，并同步生成 `mipmap-mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi` 下的 `ic_launcher.png` 与 `ic_launcher_round.png`

项目根目录执行：
```bash
mvn compile -q
```

编译通过即可，无需运行测试。

## 服务端口

- 应用端口：9001
- Redis：6379（密码：123456）
- MySQL主库：localhost:3306/reimb-server
- MySQL从库：<SLAVE_DB_HOST>:3306/<SLAVE_DB_NAME>


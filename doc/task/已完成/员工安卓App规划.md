# 员工安卓 App 第一版规划

## 摘要

- 第一版采用 H5 WebView 壳：安卓负责承载、权限、拍照/相册上传、返回键和内部 APK 打包，业务页面继续复用现有 `/mobile` H5。
- App 后端地址固定为 `http://<SERVER_HOST>:9001/`，安卓端仅对该主机开放 HTTP 明文访问。
- 登录改为 `手机号 + 姓名 + 密码`：姓名用于区分共用手机号员工；初始密码为身份证后六位，首次登录后强制重置密码；登录成功后签发 token。

## 关键改动

- 在 `mobile/android` 新建安卓项目，默认包名 `com.chengtong.reimb.employee`，应用名 `诚通报销`，主界面为 WebView，启动页加载 `/mobile/app-login`。
- WebView 开启 JavaScript、DOM Storage、文件选择；实现 `WebChromeClient.onShowFileChooser`，支持现有 H5 拍照/相册上传；Manifest 配置 `INTERNET`、`CAMERA`、FileProvider 和仅限 `<SERVER_HOST>` 的 cleartext 网络规则。
- 后端新增员工移动端认证能力：
  - `t_cy_employee_info` 增加 `mobile`、密码哈希、盐、是否强制重置、密码更新时间、最后登录时间等字段，`mobile` 不加唯一约束，增加 `(mobile, employee_name)` 查询索引。
  - 从 HR 从库 `t_cy_member_info_basic` 同表同步手机号到主库员工表；字段名实施时先用只读 `information_schema` 确认。
  - 新增 `/mobile/auth/login`、`/mobile/auth/resetPassword`、`/mobile/auth/logout`、`/mobile/auth/me`。
  - 登录时按 `手机号 + 姓名精确匹配` 定位员工；若匹配 0 条或多条，返回明确错误，不自动选择。
  - 初始密码取身份证后六位，字母 `x/X` 按大写归一比较；首次登录成功后 token 标记 `resetRequired=true`，只能访问重置密码接口。
  - token 存 Redis，默认有效期 7 天。
- H5 增加移动端登录页和重置密码页；新增公共 `mobile-auth.js`，在所有员工移动端页面加载，自动为 `fetch/XMLHttpRequest` 添加 `X-Mobile-Token` 和 `X-Mobile-Employee-Id`。
- mobile API 加 token 校验：凡读取或修改员工个人数据、票据、报销单、银行卡、附件的接口，都必须校验请求中的 `employeeId/memberId` 与 token 员工一致；页面渲染路由和公共字典/城市接口继续匿名可访问。

## 测试计划

- 后端执行 `mvn compile -q`。
- 安卓执行 `.\gradlew assembleDebug`，生成可内部安装的 debug APK。
- 真机验证：手机号 + 姓名 + 身份证后六位首次登录后必须进入重置密码；重置成功后进入首页。
- 验证多人共用手机号：同手机号不同姓名可分别登录；手机号姓名不匹配、多条重复匹配都不能进入系统。
- 验证核心 H5 流程：票据拍照/相册上传、票据列表、创建差旅报销、选择票据、提交、历史列表、详情、银行卡维护。
- 安全验证：无 token、错误 token、token 员工与请求 `employeeId` 不一致时，员工数据接口返回未登录或无权访问；退出登录后本地 token 清除。

## 假设与默认值

- 第一版只做安卓内部 APK，不上架应用商店。
- App 固定连接 `http://<SERVER_HOST>:9001/`，暂不做环境切换入口。
- 手机号位于 HR 从库 `t_cy_member_info_basic` 同表中；具体列名由实施时只读确认后映射。
- 姓名使用员工主数据中的完整姓名精确匹配，不做模糊搜索。
- H5 仍是员工端主要业务界面，不做原生页面重写。
- 正式开发开始时，先将本文件从 `doc/task/计划中/` 移动到 `doc/task/进行中/`，并以移动后的规划为准执行。

## 完成说明

- 已新增员工 App 登录、密码重置、Redis token session、`/mobile/**` token 拦截和员工数据归属校验。
- 已新增 H5 登录页、强制重置密码页和公共 `mobile-auth.js`，现有员工移动端页面会自动携带 token。
- 已新增员工表 App 登录字段迁移 SQL：`sql/20260509_employee_mobile_app_auth.sql`。
- 已在项目根目录 `mobile/android` 创建安卓 WebView 壳工程，固定加载 `http://<SERVER_HOST>:9001/mobile/app-login`，支持拍照/相册上传。
- 服务端已执行 `mvn compile -q` 并通过；当前机器未安装 Gradle/Android SDK，未能本地构建 APK。



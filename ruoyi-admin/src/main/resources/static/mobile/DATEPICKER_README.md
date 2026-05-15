# 移动端日期选择器公共插件使用指南

## 📁 文件位置

- **CSS样式**: `/static/mobile/css/common-datepicker.css`
- **JavaScript**: `/static/mobile/js/common-datepicker.js`

## 🚀 快速开始

### 1. 在HTML中引入文件

```html
<head>
    <!-- 引入公共日期选择器样式 -->
    <link rel="stylesheet" href="/mobile/css/common-datepicker.css">
</head>
<body>
    <!-- 页面内容 -->
    
    <!-- 引入公共日期选择器JS（在body底部） -->
    <script src="/mobile/js/common-datepicker.js"></script>
</body>
```

### 2. 添加HTML结构

```html
<!-- 遮罩层（必需） -->
<div class="overlay" id="overlay" onclick="closeAllPopups()"></div>

<!-- 日期选择弹窗（必需） -->
<div class="date-popup" id="datePopup">
    <div class="date-popup-header">
        <div class="date-popup-title" id="datePopupTitle">选择日期</div>
        <div class="date-popup-close" onclick="closeDatePicker()">×</div>
    </div>
    <div class="date-year-month">
        <button class="year-month-btn" onclick="changeMonth(-1)">◀ 上月</button>
        <div id="currentYearMonth"></div>
        <button class="year-month-btn" onclick="changeMonth(1)">下月 ▶</button>
    </div>
    <div class="date-weekdays">
        <div class="weekday">日</div>
        <div class="weekday">一</div>
        <div class="weekday">二</div>
        <div class="weekday">三</div>
        <div class="weekday">四</div>
        <div class="weekday">五</div>
        <div class="weekday">六</div>
    </div>
    <div class="date-grid" id="dateGrid"></div>
    <button class="date-confirm-btn" onclick="confirmDate('displayElementId', callback)">确认</button>
</div>

<!-- 日期触发器 -->
<div class="date-picker">
    <div class="date-trigger" onclick="openDatePicker('startDate', 'startDateText')">
        <span id="startDateText" class="placeholder">开始日期</span>
        <span class="calendar-icon">📅</span>
    </div>
</div>
```

### 3. 初始化（可选）

```javascript
// 如果有初始日期值，可以初始化
initDatePicker({
    startDateValue: '2026-04-28',  // 初始开始日期
    endDateValue: '2026-04-30',    // 初始结束日期
    onDateChange: function(date, dateStr) {
        console.log('日期改变:', dateStr);
    }
});
```

## 📖 API说明

### 核心函数

#### openDatePicker(field, displayElementId)
打开日期选择器

**参数**:
- `field`: 字段标识 ('startDate' 或 'endDate')
- `displayElementId`: 显示日期的元素ID

**示例**:
```javascript
openDatePicker('startDate', 'startDateText');
```

#### confirmDate(displayElementId, callback)
确认选择的日期

**参数**:
- `displayElementId`: 显示日期的元素ID（可选）
- `callback`: 确认后的回调函数，接收 (date, dateStr) 参数

**示例**:
```javascript
confirmDate('startDateText', function(date, dateStr) {
    console.log('选中的日期:', dateStr);
    // 更新天数等操作
});
```

#### closeDatePicker()
关闭日期选择器

#### formatDate(date)
格式化日期对象为字符串 (yyyy-MM-dd)

**参数**:
- `date`: Date对象

**返回**: 格式化的日期字符串

**示例**:
```javascript
var dateStr = formatDate(new Date());  // "2026-04-28"
```

#### calculateDays(startDate, endDate)
计算两个日期之间的天数

**参数**:
- `startDate`: 开始日期（Date对象）
- `endDate`: 结束日期（Date对象）

**返回**: 天数（包含首尾两天）

**示例**:
```javascript
var days = calculateDays(
    new Date('2026-04-28'), 
    new Date('2026-04-30')
);  // 3
```

### 配置对象

#### datePickerConfig
全局配置对象，包含以下属性：

```javascript
datePickerConfig.startDateValue   // 开始日期值（Date对象）
datePickerConfig.endDateValue     // 结束日期值（Date对象）
datePickerConfig.currentDate      // 当前显示的月份（Date对象）
datePickerConfig.selectedDate     // 当前选中的日期（Date对象）
```

## 🎨 功能特性

✅ **美观的弹窗设计** - 底部弹出，圆角设计  
✅ **滑动切换月份** - 支持上下滑动手势  
✅ **智能禁用日期** - 自动禁用不符合条件的日期  
✅ **高亮今天和选中日期** - 视觉反馈清晰  
✅ **双向约束** - 开始日期不能晚于结束日期，反之亦然  
✅ **触摸友好** - 专为移动端优化  

## 💡 使用示例

### 示例1: 简单的单日期选择

```html
<div class="date-picker">
    <div class="date-trigger" onclick="openDatePicker('singleDate', 'singleDateText')">
        <span id="singleDateText" class="placeholder">选择日期</span>
        <span class="calendar-icon">📅</span>
    </div>
</div>

<button class="date-confirm-btn" onclick="confirmDate('singleDateText')">确认</button>
```

### 示例2: 日期范围选择（差旅报销）

```html
<div class="date-range">
    <div class="date-picker">
        <div class="date-trigger" onclick="openDatePicker('startDate', 'startDateText')">
            <span id="startDateText" class="placeholder">开始日期</span>
            <span class="calendar-icon">📅</span>
        </div>
    </div>
    <div class="date-picker">
        <div class="date-trigger" onclick="openDatePicker('endDate', 'endDateText')">
            <span id="endDateText" class="placeholder">结束日期</span>
            <span class="calendar-icon">📅</span>
        </div>
    </div>
</div>

<button class="date-confirm-btn" onclick="confirmDate(null, function() {
    // 更新天数显示
    document.getElementById('days').value = calculateDays(
        datePickerConfig.startDateValue, 
        datePickerConfig.endDateValue
    );
})">确认</button>
```

### 示例3: 带初始值的日期选择

```javascript
// 页面加载时初始化
window.addEventListener('DOMContentLoaded', function() {
    initDatePicker({
        startDateValue: '2026-04-28',
        endDateValue: '2026-04-30'
    });
    
    // 更新显示
    updateDateDisplay('startDateText', datePickerConfig.startDateValue);
    updateDateDisplay('endDateText', datePickerConfig.endDateValue);
});
```

## ⚠️ 注意事项

1. **必须引入CSS和JS文件** - 否则样式和功能都不正常
2. **必须有overlay元素** - 用于点击关闭弹窗
3. **必须有datePopup元素** - 日期选择器的容器
4. **日期字段ID要唯一** - 避免冲突
5. **使用公共变量** - 通过 `datePickerConfig` 访问日期值

## 🔧 自定义样式

如果需要修改样式，可以在引入公共CSS后覆盖：

```css
/* 修改主题色 */
.date-cell.selected {
    background: linear-gradient(135deg, #yourColor1 0%, #yourColor2 100%);
}

.date-trigger.active {
    border-color: #yourColor;
}
```

## 📝 完整示例

参考文件: `/templates/mobile/reimb-edit.html`

这个页面展示了如何在实际项目中使用日期选择器插件。

---

**版本**: 1.0  
**更新日期**: 2026-04-28  
**作者**: Lingma AI Assistant

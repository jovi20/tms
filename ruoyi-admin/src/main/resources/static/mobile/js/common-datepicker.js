/**
 * 移动端日期选择器公共插件
 * 提供统一的日期选择功能
 * 
 * 使用方法：
 * 1. 在HTML中引入此JS文件和CSS文件
 * 2. 调用 initDatePicker(config) 初始化
 * 3. 配置参数说明见下方
 */

// 日期选择器全局变量
var datePickerConfig = {
    currentDatePicker: null,    // 当前操作的日期字段
    currentDate: new Date(),     // 当前显示的月份
    selectedDate: null,          // 选中的日期
    selectedHour: null,          // 选中的小时
    startDateValue: null,        // 开始日期值
    endDateValue: null,          // 结束日期值
    touchStartY: 0,              // 触摸开始位置
    touchEndY: 0,                // 触摸结束位置
    SWIPE_THRESHOLD: 50,         // 滑动阈值
    enableHourSelection: false   // 是否启用小时选择
};

/**
 * 初始化日期选择器
 * @param {Object} config - 配置对象
 * @param {string} config.startFieldId - 开始日期字段ID（可选）
 * @param {string} config.endFieldId - 结束日期字段ID（可选）
 * @param {Function} config.onDateChange - 日期改变回调函数（可选）
 * @param {string} config.startDateValue - 初始开始日期值（可选）
 * @param {string} config.endDateValue - 初始结束日期值（可选）
 */
function initDatePicker(config) {
    if (config.startDateValue) {
        datePickerConfig.startDateValue = new Date(config.startDateValue);
    }
    if (config.endDateValue) {
        datePickerConfig.endDateValue = new Date(config.endDateValue);
    }
    
    // 如果有初始值，更新显示
    if (config.startFieldId && datePickerConfig.startDateValue) {
        updateDateDisplay(config.startFieldId, datePickerConfig.startDateValue);
    }
    if (config.endFieldId && datePickerConfig.endDateValue) {
        updateDateDisplay(config.endFieldId, datePickerConfig.endDateValue);
    }
}

/**
 * 打开日期选择器
 * @param {string} field - 字段标识 ('startDate' 或 'endDate')
 * @param {string} displayElementId - 显示日期的元素ID
 * @param {boolean} enableHour - 是否启用小时选择（可选）
 * @param {string} initialValue - 初始值（可选，格式：yyyy-MM-dd HH）
 */
function openDatePicker(field, displayElementId, enableHour, initialValue) {
    datePickerConfig.currentDatePicker = field;
    datePickerConfig.enableHourSelection = enableHour || false;
    
    var popup = document.getElementById('datePopup');
    var overlay = document.getElementById('overlay');
    var title = document.getElementById('datePopupTitle');
    var tabs = document.getElementById('datetimeTabs');
    
    // 设置标题
    if (enableHour) {
        title.textContent = field === 'startDate' ? '选择出发时间' : '选择到达时间';
        // 显示Tab切换
        tabs.style.display = 'flex';
        
        // 如果有初始值，解析并设置
        if (initialValue && initialValue.trim() !== '') {
            // 解析格式：yyyy-MM-dd HH
            var parts = initialValue.split(' ');
            if (parts.length === 2) {
                var dateParts = parts[0].split('-');
                var hour = parseInt(parts[1]);
                
                datePickerConfig.currentDate = new Date(dateParts[0], dateParts[1] - 1, dateParts[2]);
                datePickerConfig.selectedDate = new Date(dateParts[0], dateParts[1] - 1, dateParts[2]);
                datePickerConfig.selectedHour = hour;
            }
        } else {
            // 没有初始值，设置默认时间为当天9点
            var now = new Date();
            datePickerConfig.currentDate = new Date(now.getFullYear(), now.getMonth(), now.getDate());
            datePickerConfig.selectedDate = new Date(now.getFullYear(), now.getMonth(), now.getDate());
            datePickerConfig.selectedHour = 9;  // 默认9点
        }
        
        // 更新Tab名称
        updateTabNames();
        
        // 默认显示日期Tab
        switchDateTimeTab('date');
    } else {
        title.textContent = field === 'startDate' ? '选择开始日期' : '选择结束日期';
        // 隐藏Tab切换
        tabs.style.display = 'none';
        
        // 从带小时的控件切换到纯日期控件时，强制回到日期视图
        var dateSection = document.getElementById('dateSection');
        var timeSection = document.getElementById('timeSection');
        if (dateSection) {
            dateSection.style.display = 'flex';
        }
        if (timeSection) {
            timeSection.style.display = 'none';
        }
        
        // 重置为当前日期
        datePickerConfig.currentDate = new Date();
        datePickerConfig.selectedDate = null;
        datePickerConfig.selectedHour = null;
    }
    
    // 渲染日历
    renderCalendar();
    
    popup.classList.add('show');
    overlay.classList.add('show');
    
    // 防止背景滚动
    document.body.classList.add('popup-open');
}

/**
 * 关闭日期选择器
 */
function closeDatePicker() {
    var popup = document.getElementById('datePopup');
    if (popup) {
        popup.classList.remove('show');
    }
    var overlay = document.getElementById('overlay');
    if (overlay) {
        overlay.classList.remove('show');
    }
    datePickerConfig.currentDatePicker = null;
    
    // 恢复背景滚动
    document.body.classList.remove('popup-open');
}

/**
 * 渲染日历
 */
function renderCalendar() {
    var year = datePickerConfig.currentDate.getFullYear();
    var month = datePickerConfig.currentDate.getMonth();
    
    // 更新年月显示
    var yearMonthEl = document.getElementById('currentYearMonth');
    if (yearMonthEl) {
        yearMonthEl.textContent = year + '年' + (month + 1) + '月';
    }
    
    var dateGrid = document.getElementById('dateGrid');
    if (!dateGrid) return;
    
    dateGrid.innerHTML = '';
    
    // 获取当月第一天和最后一天
    var firstDay = new Date(year, month, 1);
    var lastDay = new Date(year, month + 1, 0);
    
    // 获取第一天是星期几（0-6）
    var firstDayOfWeek = firstDay.getDay();
    
    // 获取上个月的最后几天
    var prevMonthLastDay = new Date(year, month, 0).getDate();
    for (var i = firstDayOfWeek - 1; i >= 0; i--) {
        var day = prevMonthLastDay - i;
        var cell = createDateCell(day, true);
        dateGrid.appendChild(cell);
    }
    
    // 获取当月的所有天
    var today = new Date();
    for (var day = 1; day <= lastDay.getDate(); day++) {
        var date = new Date(year, month, day);
        var isToday = date.toDateString() === today.toDateString();
        var isSelected = datePickerConfig.selectedDate && 
                        date.toDateString() === datePickerConfig.selectedDate.toDateString();
        
        // 判断是否应该禁用
        var isDisabled = false;
        if (datePickerConfig.currentDatePicker === 'startDate' && datePickerConfig.endDateValue) {
            // 选择开始日期时，不能晚于已选的结束日期
            isDisabled = date > datePickerConfig.endDateValue;
        } else if (datePickerConfig.currentDatePicker === 'endDate' && datePickerConfig.startDateValue) {
            // 选择结束日期时，不能早于已选的开始日期
            isDisabled = date < datePickerConfig.startDateValue;
        }
        
        var cell = createDateCell(day, false, isToday, isSelected, date, isDisabled);
        dateGrid.appendChild(cell);
    }
    
    // 获取下个月的前几天
    var totalCells = dateGrid.children.length;
    var remainingCells = 42 - totalCells;  // 6行 x 7列 = 42
    for (var day = 1; day <= remainingCells; day++) {
        var cell = createDateCell(day, true);
        dateGrid.appendChild(cell);
    }
    
    // 绑定触摸事件
    bindTouchEvents(dateGrid);
}

/**
 * 绑定触摸事件（支持滑动切换月份）
 */
function bindTouchEvents(element) {
    element.removeEventListener('touchstart', handleTouchStart);
    element.removeEventListener('touchend', handleTouchEnd);
    
    element.addEventListener('touchstart', handleTouchStart, { passive: true });
    element.addEventListener('touchend', handleTouchEnd, { passive: true });
}

/**
 * 触摸开始
 */
function handleTouchStart(e) {
    datePickerConfig.touchStartY = e.touches[0].clientY;
}

/**
 * 触摸结束
 */
function handleTouchEnd(e) {
    datePickerConfig.touchEndY = e.changedTouches[0].clientY;
    handleSwipe();
}

/**
 * 处理滑动
 */
function handleSwipe() {
    var swipeDistance = datePickerConfig.touchStartY - datePickerConfig.touchEndY;
    
    if (Math.abs(swipeDistance) > datePickerConfig.SWIPE_THRESHOLD) {
        if (swipeDistance > 0) {
            // 向上滑动 - 下个月
            changeMonth(1);
        } else {
            // 向下滑动 - 上个月
            changeMonth(-1);
        }
    }
}

/**
 * 创建日期单元格
 */
function createDateCell(day, isOtherMonth, isToday, isSelected, date, isDisabled) {
    var cell = document.createElement('div');
    cell.className = 'date-cell';
    cell.textContent = day;
    
    if (isOtherMonth) {
        cell.classList.add('other-month');
    } else if (!isDisabled) {
        cell.onclick = function() { selectDate(date); };
    }
    
    if (isToday) {
        cell.classList.add('today');
    }
    
    if (isSelected) {
        cell.classList.add('selected');
    }
    
    if (isDisabled) {
        cell.classList.add('disabled');
    }
    
    return cell;
}

/**
 * 选择日期
 */
function selectDate(date) {
    datePickerConfig.selectedDate = date;
    renderCalendar();  // 重新渲染以更新选中状态
    // 更新Tab名称
    if (datePickerConfig.enableHourSelection) {
        updateTabNames();
    }
}

/**
 * 切换日期/时间Tab
 * @param {string} tab - 'date' 或 'time'
 */
function switchDateTimeTab(tab) {
    var tabs = document.getElementById('datetimeTabs');
    var dateSection = document.getElementById('dateSection');
    var timeSection = document.getElementById('timeSection');
    
    if (!tabs) return;
    
    // 更新Tab样式
    var tabItems = tabs.querySelectorAll('.tab-item');
    tabItems.forEach(function(item) {
        if (item.dataset.tab === tab) {
            item.classList.add('active');
        } else {
            item.classList.remove('active');
        }
    });
    
    // 切换显示区域
    if (tab === 'date') {
        dateSection.style.display = 'flex';
        timeSection.style.display = 'none';
    } else if (tab === 'time') {
        dateSection.style.display = 'none';
        timeSection.style.display = 'flex';
        // 渲染小时选择器
        renderHourGrid();
    }
}

/**
 * 更新Tab名称显示已选择的值
 */
function updateTabNames() {
    var tabs = document.getElementById('datetimeTabs');
    if (!tabs) return;
    
    var tabItems = tabs.querySelectorAll('.tab-item');
    tabItems.forEach(function(item) {
        if (item.dataset.tab === 'date') {
            // 日期Tab显示已选日期
            if (datePickerConfig.selectedDate) {
                var dateStr = formatDate(datePickerConfig.selectedDate);
                item.textContent = '日期 ' + dateStr;
            } else {
                item.textContent = '日期';
            }
        } else if (item.dataset.tab === 'time') {
            // 时间Tab显示已选小时
            if (datePickerConfig.selectedHour !== null && datePickerConfig.selectedHour !== undefined) {
                var hourStr = String(datePickerConfig.selectedHour).padStart(2, '0') + ':00';
                item.textContent = '时间 ' + hourStr;
            } else {
                item.textContent = '时间';
            }
        }
    });
}

/**
 * 切换月份
 * @param {number} delta - 月份变化量（-1为上个月，1为下个月）
 */
function changeMonth(delta) {
    datePickerConfig.currentDate.setMonth(datePickerConfig.currentDate.getMonth() + delta);
    renderCalendar();
}

/**
 * 确认日期选择
 * @param {string} displayElementId - 显示日期的元素ID（可选，如果不传则自动推断）
 * @param {Function} callback - 确认后的回调函数（可选）
 */
function confirmDate(displayElementId, callback) {
    if (!datePickerConfig.selectedDate) {
        showToast('请选择日期');
        return;
    }

    var dateStr = formatDate(datePickerConfig.selectedDate);
    
    // 如果启用了小时选择，拼接小时
    if (datePickerConfig.enableHourSelection) {
        if (datePickerConfig.selectedHour === null) {
            showToast('请选择小时');
            return;
        }
        // 格式：yyyy-MM-dd HH
        dateStr = dateStr + ' ' + String(datePickerConfig.selectedHour).padStart(2, '0');
    }

    // 更新日期值
    if (datePickerConfig.currentDatePicker === 'startDate') {
        datePickerConfig.startDateValue = datePickerConfig.selectedDate;
    } else if (datePickerConfig.currentDatePicker === 'endDate') {
        datePickerConfig.endDateValue = datePickerConfig.selectedDate;
    }

    // 如果没有传入displayElementId，自动推断
    if (!displayElementId) {
        if (datePickerConfig.currentDatePicker === 'startDate') {
            displayElementId = 'startDateText';
        } else if (datePickerConfig.currentDatePicker === 'endDate') {
            displayElementId = 'endDateText';
        } else if (datePickerConfig.currentDatePicker === 'tripDepartureTime') {
            displayElementId = 'tripDepartureTimeText';
        } else if (datePickerConfig.currentDatePicker === 'tripArrivalTime') {
            displayElementId = 'tripArrivalTimeText';
        }
    }

    // 更新显示
    if (displayElementId) {
        updateDateDisplay(displayElementId, datePickerConfig.selectedDate, dateStr);
    }
    
    // 如果有对应的隐藏字段，也更新它（用于表单提交）
    var hiddenFieldId = null;
    if (datePickerConfig.currentDatePicker === 'startDate') {
        hiddenFieldId = 'startDate';
    } else if (datePickerConfig.currentDatePicker === 'endDate') {
        hiddenFieldId = 'endDate';
    } else if (datePickerConfig.currentDatePicker === 'tripDepartureTime') {
        hiddenFieldId = 'tripDepartureTime';
    } else if (datePickerConfig.currentDatePicker === 'tripArrivalTime') {
        hiddenFieldId = 'tripArrivalTime';
    }
    if (hiddenFieldId) {
        var hiddenField = document.getElementById(hiddenFieldId);
        if (hiddenField) {
            hiddenField.value = dateStr;
        }
    }

    closeDatePicker();
    
    // 执行回调
    if (callback && typeof callback === 'function') {
        callback(datePickerConfig.selectedDate, dateStr);
    }
}

/**
 * 更新日期显示
 * @param {string} elementId - 显示元素的ID
 * @param {Date} date - 日期对象
 * @param {string} customText - 自定义显示文本（可选）
 */
function updateDateDisplay(elementId, date, customText) {
    var el = document.getElementById(elementId);
    if (el) {
        if (customText) {
            el.textContent = customText;
        } else {
            el.textContent = formatDate(date);
        }
        el.classList.remove('placeholder');
    }
}

/**
 * 格式化日期
 * @param {Date} date - 日期对象
 * @returns {string} 格式化后的日期字符串 (yyyy-MM-dd)
 */
function formatDate(date) {
    if (!date) return '';
    var year = date.getFullYear();
    var month = String(date.getMonth() + 1).padStart(2, '0');
    var day = String(date.getDate()).padStart(2, '0');
    return year + '-' + month + '-' + day;
}

/**
 * 计算两个日期之间的天数
 * @param {Date} startDate - 开始日期
 * @param {Date} endDate - 结束日期
 * @returns {number} 天数
 */
function calculateDays(startDate, endDate) {
    if (!startDate || !endDate) return 0;
    var diffTime = Math.abs(endDate - startDate);
    var diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;
    return diffDays;
}

/**
 * 关闭所有弹窗（日期和城市）
 */
function closeAllPopups() {
    closeDatePicker();
    if (typeof closeCityPicker === 'function') {
        closeCityPicker();
    }
}

/**
 * 渲染小时格子
 */
function renderHourGrid() {
    var hourGrid = document.getElementById('hourGrid');
    if (!hourGrid) return;
    
    hourGrid.innerHTML = '';
    
    // 生成0-23小时
    for (var hour = 0; hour < 24; hour++) {
        var cell = document.createElement('div');
        cell.className = 'hour-cell';
        cell.textContent = String(hour).padStart(2, '0') + ':00';
        
        if (datePickerConfig.selectedHour === hour) {
            cell.classList.add('selected');
        }
        
        cell.onclick = function(h) {
            return function() { selectHour(h); };
        }(hour);
        
        hourGrid.appendChild(cell);
    }
}

/**
 * 选择小时
 * @param {number} hour - 小时值（0-23）
 */
function selectHour(hour) {
    datePickerConfig.selectedHour = hour;
    renderHourGrid();  // 重新渲染以更新选中状态
    // 更新Tab名称
    updateTabNames();
}

/**
 * 显示Toast提示（如果页面中没有定义）
 */
if (typeof showToast === 'undefined') {
    function showToast(message, duration) {
        duration = duration || 2000;
        var toast = document.getElementById('toast');
        if (!toast) {
            // 如果没有toast元素，创建一个临时的
            toast = document.createElement('div');
            toast.id = 'toast';
            toast.style.cssText = 'position:fixed;top:50%;left:50%;transform:translate(-50%,-50%);background:rgba(0,0,0,0.75);color:white;padding:16px 24px;border-radius:8px;font-size:15px;z-index:10000;text-align:center;max-width:80%;';
            document.body.appendChild(toast);
        }
        toast.textContent = message;
        toast.style.opacity = '1';
        toast.style.visibility = 'visible';
        setTimeout(function() {
            toast.style.opacity = '0';
            toast.style.visibility = 'hidden';
        }, duration);
    }
}

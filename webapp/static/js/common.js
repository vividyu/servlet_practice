// 公共 JavaScript 函数

// 确认删除对话框
function confirmDelete(message) {
    return confirm(message || '确定要删除吗？');
}

// 表单验证
function validateForm(formId) {
    const form = document.getElementById(formId);
    const inputs = form.querySelectorAll('[required]');
    
    for (let input of inputs) {
        if (!input.value.trim()) {
            alert('请填写所有必填项！');
            input.focus();
            return false;
        }
    }
    
    return true;
}

// 文件大小验证
function validateFileSize(input, maxSizeMB) {
    if (input.files && input.files[0]) {
        const fileSize = input.files[0].size / 1024 / 1024; // MB
        if (fileSize > maxSizeMB) {
            alert('文件大小不能超过 ' + maxSizeMB + ' MB');
            input.value = '';
            return false;
        }
    }
    return true;
}

// 显示加载提示
function showLoading(message) {
    // 可以扩展为显示加载动画
    console.log(message || '加载中...');
}

// 隐藏加载提示
function hideLoading() {
    // 可以扩展为隐藏加载动画
    console.log('加载完成');
}

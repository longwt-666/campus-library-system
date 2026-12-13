// AI辅助：为破坏性操作提供统一的浏览器确认，已由开发者核对所有表单的CSRF令牌。
document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    form.addEventListener('submit', function (event) {
        if (!window.confirm(form.dataset.confirm)) event.preventDefault();
    });
});

// Shared JavaScript for every page.

// Ask before a destructive action: <button data-confirm="Cancel this payout?">
document.querySelectorAll('[data-confirm]').forEach(function (el) {
    el.addEventListener('click', function (e) {
        if (!confirm(el.dataset.confirm)) e.preventDefault();
    });
});

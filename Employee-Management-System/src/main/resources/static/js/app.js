/* =============================================
   EMS app.js — with Toast Notifications
   ============================================= */

document.addEventListener('DOMContentLoaded', () => {

    /* ── Sidebar toggle ─────────────────────── */
    const toggle  = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('sidebar');
    const main    = document.querySelector('.main-content');
    const topbar  = document.querySelector('.topbar');

    if (toggle) {
        toggle.addEventListener('click', () => {
            if (window.innerWidth <= 768) {
                sidebar.classList.toggle('mobile-open');
            } else {
                sidebar.classList.toggle('collapsed');
                main?.classList.toggle('collapsed');
                topbar?.classList.toggle('collapsed');
            }
        });
		
		
    }

    /* ── Live table search ──────────────────── */
    document.querySelectorAll('[data-search]').forEach(input => {
        const tbody = document.querySelector('#' + input.dataset.search + ' tbody');
        if (!tbody) return;
        input.addEventListener('input', () => {
            const q = input.value.toLowerCase();
            tbody.querySelectorAll('tr').forEach(row => {
                row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
            });
        });
    });

    /* ── Fade in content ────────────────────── */
    document.querySelector('.content-area')?.classList.add('fade-in');

    /* ── Auto-convert alert divs to toasts ──── */
    // success alerts
    document.querySelectorAll('.alert-success').forEach(el => {
        showToast('success', 'Success', el.textContent.trim());
        el.classList.add('alert-auto-hide');
    });
    // error / danger alerts
    document.querySelectorAll('.alert-danger').forEach(el => {
        showToast('error', 'Error', el.textContent.trim());
        el.classList.add('alert-auto-hide');
    });
    // info alerts
    document.querySelectorAll('.alert-info').forEach(el => {
        showToast('info', 'Info', el.textContent.trim());
        el.classList.add('alert-auto-hide');
    });
    // warning alerts
    document.querySelectorAll('.alert-warning').forEach(el => {
        showToast('warning', 'Warning', el.textContent.trim());
        el.classList.add('alert-auto-hide');
    });

});

/* =============================================
   TOAST SYSTEM
   ============================================= */

/**
 * Show a toast notification.
 * @param {'success'|'error'|'info'|'warning'} type
 * @param {string} title  - bold heading
 * @param {string} message - body text
 * @param {number} duration - ms before auto-dismiss (default 4000)
 */
function showToast(type, title, message, duration = 4000) {

    // icons for each type
    const icons = {
        success : '✅',
        error   : '❌',
        info    : 'ℹ️',
        warning : '⚠️'
    };

    // get or create the container
    let container = document.getElementById('ems-toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'ems-toast-container';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    // build toast element
    const toast = document.createElement('div');
    toast.className = `ems-toast toast-${type}`;
    toast.innerHTML = `
        <div class="toast-icon">${icons[type] || 'ℹ️'}</div>
        <div class="toast-body">
            <div class="toast-title">${title}</div>
            <div class="toast-msg">${message}</div>
        </div>
        <button class="toast-close" onclick="dismissToast(this.parentElement)">&#x2715;</button>
        <div class="toast-progress"></div>
    `;

    container.appendChild(toast);

    // trigger show animation
    requestAnimationFrame(() => {
        requestAnimationFrame(() => toast.classList.add('show'));
    });

    // auto dismiss
    setTimeout(() => dismissToast(toast), duration);
}

function dismissToast(toast) {
    if (!toast) return;
    toast.classList.remove('show');
    toast.classList.add('hide');
    setTimeout(() => toast.remove(), 350);
}
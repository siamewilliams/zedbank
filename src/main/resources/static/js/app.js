document.addEventListener('DOMContentLoaded', () => {
    initActiveNav();
    initSidebar();
    initAutoDismiss();
    initPasswordToggles();
    initConfirmActions();
    initPrint();
});

function initActiveNav() {
    const path = window.location.pathname;
    const links = Array.from(document.querySelectorAll('.sidebar-link'));
    let bestMatch = null;

    links.forEach(link => {
        const href = link.getAttribute('href');
        if (!href) return;
        const matches = path === href || path.startsWith(href.endsWith('/') ? href : href + '/');
        if (matches && (!bestMatch || href.length > bestMatch.href.length)) {
            bestMatch = { link, href };
        }
    });

    if (bestMatch) bestMatch.link.classList.add('active');
}

function initSidebar() {
    const shell = document.getElementById('appShell');
    const toggle = document.getElementById('sidebarToggle');
    const backdrop = document.getElementById('sidebarBackdrop');
    if (!shell || !toggle) return;

    const close = () => shell.classList.remove('sidebar-open');
    const open = () => shell.classList.add('sidebar-open');

    toggle.addEventListener('click', () => {
        shell.classList.toggle('sidebar-open');
    });

    if (backdrop) backdrop.addEventListener('click', close);

    shell.querySelectorAll('.sidebar-link').forEach(link => {
        link.addEventListener('click', () => {
            if (window.innerWidth <= 900) close();
        });
    });

    document.addEventListener('keydown', e => {
        if (e.key === 'Escape') close();
    });

    window.addEventListener('resize', () => {
        if (window.innerWidth > 900) close();
    });
}

function initAutoDismiss() {
    document.querySelectorAll('.alert.alert-success, .alert.alert-info').forEach(alert => {
        window.setTimeout(() => {
            if (!alert.isConnected) return;
            alert.classList.remove('show');
            window.setTimeout(() => alert.remove(), 250);
        }, 5000);
    });
}

function initPasswordToggles() {
    document.querySelectorAll('.toggle-pw').forEach(button => {
        button.addEventListener('click', () => {
            const targetId = button.getAttribute('data-target');
            const input = document.getElementById(targetId);
            if (!input) return;
            const isPassword = input.getAttribute('type') === 'password';
            input.setAttribute('type', isPassword ? 'text' : 'password');
            const icon = button.querySelector('i');
            if (icon) {
                icon.classList.toggle('bi-eye', !isPassword);
                icon.classList.toggle('bi-eye-slash', isPassword);
            }
        });
    });
}

function initConfirmActions() {
    document.querySelectorAll('[data-confirm]').forEach(el => {
        el.addEventListener('click', e => {
            const message = el.getAttribute('data-confirm') || 'Are you sure?';
            if (!window.confirm(message)) {
                e.preventDefault();
                e.stopPropagation();
            }
        });
    });
}

function initPrint() {
    document.querySelectorAll('[data-print]').forEach(btn => {
        btn.addEventListener('click', () => window.print());
    });
}

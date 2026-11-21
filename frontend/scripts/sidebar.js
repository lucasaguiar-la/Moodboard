(function () {
    function isSessionExpired() {
        var token = localStorage.getItem('jwtToken');
        if (!token) return true;
        try {
            var payload = JSON.parse(atob(token.split('.')[1]));
            if (!payload.exp) return false;
            return Date.now() >= payload.exp * 1000;
        } catch (e) {
            return true;
        }
    }

    function redirectToLoginIfExpired() {
        if (isSessionExpired()) {
            localStorage.removeItem('jwtToken');
            localStorage.removeItem('userId');
            if (!window.location.pathname.endsWith('login.html')) {
                window.location.href = 'login.html';
            }
        }
    }

    redirectToLoginIfExpired();
    document.addEventListener('visibilitychange', function () {
        if (document.visibilityState === 'visible') redirectToLoginIfExpired();
    });
    window.addEventListener('focus', redirectToLoginIfExpired);

    var root = document.getElementById('sidebar-root');
    if (!root) return;

    var links = [
        { href: 'notes.html',        label: I18N.t('nav.notes'),     icon: 'bi-journal-text' },
        { href: 'mood-history.html', label: I18N.t('nav.mood'),     icon: 'bi-graph-up' },
        { href: 'dashboard.html',    label: I18N.t('nav.dashboard'), icon: 'bi-fire' },
        { href: 'agenda.html',       label: I18N.t('common.agenda'),    icon: 'bi-calendar3' },
        { href: 'water.html',        label: I18N.t('nav.water'),      icon: 'bi-droplet-fill' },
        { href: 'groups.html',       label: I18N.t('nav.groups'),    icon: 'bi-people' }
    ];

    var current = window.location.pathname.split('/').pop() || '';

    function desktopLinks() {
        return links.map(function (l) {
            var active = (l.href === current) ? ' active' : '';
            return '<li>'
                +    '<a class="sidebar-link' + active + '" href="' + l.href + '">'
                +      '<i class="bi ' + l.icon + '"></i>'
                +      '<span class="sidebar-label">' + l.label + '</span>'
                +    '</a>'
                +  '</li>';
        }).join('');
    }

    function mobileLinks() {
        return links.map(function (l) {
            var active = (l.href === current) ? ' active' : '';
            return '<a class="mobile-nav-link' + active + '" href="' + l.href + '">'
                +    '<i class="bi ' + l.icon + '"></i><span>' + l.label + '</span>'
                +  '</a>';
        }).join('');
    }

    root.innerHTML =
        '<aside class="sidebar d-none d-lg-flex" aria-label="' + I18N.t('nav.aria') + '">'
        +   '<span class="sidebar-brand" title="Moodboard">'
        +     '<img src="../images/logo/logo/svg/moodboard-simbolo-pequeno-branco.svg" alt="" width="24" height="24">'
        +     '<span class="sidebar-label">Moodboard</span>'
        +   '</span>'
        +   '<ul class="sidebar-nav">' + desktopLinks() + '</ul>'
        +   '<div class="sidebar-spacer"></div>'
        +   '<button class="sidebar-link sidebar-logout" id="logout-button" type="button">'
        +     '<i class="bi bi-box-arrow-right"></i>'
        +     '<span class="sidebar-label">' + I18N.t('nav.logout') + '</span>'
        +   '</button>'
        + '</aside>'
        + '<div class="app-lang" data-lang-switcher></div>'
        + '<nav class="mobile-topbar d-flex d-lg-none">'
        +   '<span class="mobile-brand"><img src="../images/logo/logo/svg/moodboard-horizontal-branco.svg" alt="Moodboard" height="28"></span>'
        +   '<div class="ms-auto me-2" data-lang-switcher></div>'
        +   '<button class="mobile-toggler" type="button" data-bs-toggle="collapse" '
        +     'data-bs-target="#mobileNavLinks" aria-controls="mobileNavLinks" '
        +     'aria-expanded="false" aria-label="Abrir menu">'
        +     '<i class="bi bi-list"></i>'
        +   '</button>'
        + '</nav>'
        + '<div class="collapse mobile-collapse d-lg-none" id="mobileNavLinks">'
        +   mobileLinks()
        +   '<button class="mobile-nav-link mobile-logout" id="mobile-logout-button" type="button">'
        +     '<i class="bi bi-box-arrow-right"></i><span>' + I18N.t('nav.logout') + '</span>'
        +   '</button>'
        + '</div>';

    document.body.classList.add('has-sidebar');

    // Delega no #logout-button real para não duplicar/alterar o listener
    // que cada página já anexa no fim do body.
    var mobileLogout = document.getElementById('mobile-logout-button');
    if (mobileLogout) {
        mobileLogout.addEventListener('click', function () {
            var real = document.getElementById('logout-button');
            if (real) real.click();
        });
    }
})();

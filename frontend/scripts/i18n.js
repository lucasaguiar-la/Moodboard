// Internacionalização leve (pt / en), sem dependências.
// Dicionários em scripts/lang/pt.js e en.js (window.I18N_DICT.pt|en).
//  - HTML estático:  data-i18n="chave"  |  data-i18n-attr="placeholder:chave;title:chave"
//  - Vue:            {{ $t('chave') }}  |  :placeholder="$t('chave')"
//  - Seletor:        <button data-lang-switch="pt|en">
// Trocar o idioma grava a escolha em localStorage e recarrega a página.
(function () {
    var STORAGE_KEY = 'lang';
    var scriptSrc = document.currentScript && document.currentScript.src || '';
    var FLAGS_BASE = scriptSrc.replace(/scripts\/i18n\.js.*$/, 'images/flags/');
    var LANGS = [
        { code: 'pt', name: 'Português', flag: 'br.svg' },
        { code: 'en', name: 'English',   flag: 'us.svg' }
    ];
    var dict = window.I18N_DICT = window.I18N_DICT || {};

    function detect() {
        try {
            var saved = localStorage.getItem(STORAGE_KEY);
            if (saved === 'pt' || saved === 'en') return saved;
        } catch (e) { /* localStorage indisponível */ }
        var nav = (navigator.language || '').toLowerCase();
        return nav.indexOf('pt') === 0 ? 'pt' : 'en';
    }

    var lang = detect();

    function t(key, params) {
        var s = dict[lang] && dict[lang][key];
        if (s == null) s = dict.pt && dict.pt[key];
        if (s == null) return key;
        if (params) {
            s = s.replace(/\{(\w+)\}/g, function (m, name) {
                return params[name] != null ? params[name] : m;
            });
        }
        return s;
    }

    function locale() { return lang === 'pt' ? 'pt-BR' : 'en-US'; }

    // ----- datas: inglês = padrão EUA (MM/DD/YYYY, hora 12 h); português = DD/MM/YYYY ou por extenso -----
    function toDate(v) {
        if (v instanceof Date) return v;
        if (typeof v === 'string') {
            var m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(v);
            if (m) return new Date(+m[1], +m[2] - 1, +m[3]);   // data pura: sem deslocamento de fuso
        }
        return new Date(v);
    }
    function pad(n) { return (n < 10 ? '0' : '') + n; }
    // style: 'long' (pt: "21 de novembro de 2026") | 'short' (pt: 21/11/2026). Em inglês sempre MM/DD/YYYY.
    function formatDate(v, style) {
        if (!v) return '';
        var d = toDate(v);
        if (isNaN(d.getTime())) return '';
        if (lang === 'en') return pad(d.getMonth() + 1) + '/' + pad(d.getDate()) + '/' + d.getFullYear();
        if (style === 'short') return pad(d.getDate()) + '/' + pad(d.getMonth() + 1) + '/' + d.getFullYear();
        return d.toLocaleDateString('pt-BR', { day: 'numeric', month: 'long', year: 'numeric' });
    }
    function formatDateWithWeekday(v) {
        var d = toDate(v);
        if (isNaN(d.getTime())) return '';
        if (lang === 'en') return d.toLocaleDateString('en-US', { weekday: 'long' }) + ', ' + formatDate(d);
        return d.toLocaleDateString('pt-BR', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' });
    }
    function formatTime(v) {
        if (!v) return '';
        var d = toDate(v);
        if (isNaN(d.getTime())) return '';
        return d.toLocaleTimeString(locale(), { hour: '2-digit', minute: '2-digit' });
    }

    function buildSwitchers(root) {
        var hosts = root.querySelectorAll('[data-lang-switcher]');
        for (var i = 0; i < hosts.length; i++) {
            var host = hosts[i];
            if (host.__i18nBuilt) continue;
            host.__i18nBuilt = true;
            host.classList.add('lang-switch');
            host.setAttribute('role', 'group');
            host.setAttribute('aria-label', t('nav.language'));
            host.innerHTML = LANGS.map(function (l) {
                return '<button type="button" data-lang-switch="' + l.code + '" title="' + l.name + '" aria-label="' + l.name + '">'
                    + '<img src="' + FLAGS_BASE + l.flag + '" alt="" width="20" height="15">'
                    + '<span>' + l.code.toUpperCase() + '</span></button>';
            }).join('');
        }
    }

    function setLang(next) {
        if (next !== 'pt' && next !== 'en') return;
        try { localStorage.setItem(STORAGE_KEY, next); } catch (e) { /* ignora */ }
        if (next !== lang) window.location.reload();
    }

    function apply(root) {
        root = root || document;
        buildSwitchers(root);
        document.documentElement.lang = lang === 'pt' ? 'pt-BR' : 'en';

        var texts = root.querySelectorAll('[data-i18n]');
        for (var i = 0; i < texts.length; i++) {
            texts[i].textContent = t(texts[i].getAttribute('data-i18n'));
        }
        var withAttrs = root.querySelectorAll('[data-i18n-attr]');
        for (var j = 0; j < withAttrs.length; j++) {
            withAttrs[j].getAttribute('data-i18n-attr').split(';').forEach(function (pair) {
                var idx = pair.indexOf(':');
                if (idx > 0) this.setAttribute(pair.slice(0, idx).trim(), t(pair.slice(idx + 1).trim()));
            }, withAttrs[j]);
        }
        var switches = root.querySelectorAll('[data-lang-switch]');
        for (var k = 0; k < switches.length; k++) {
            (function (btn) {
                var target = btn.getAttribute('data-lang-switch');
                btn.classList.toggle('active', target === lang);
                btn.setAttribute('aria-pressed', target === lang ? 'true' : 'false');
                if (!btn.__i18nBound) {
                    btn.__i18nBound = true;
                    btn.addEventListener('click', function () { setLang(target); });
                }
            })(switches[k]);
        }
    }

    window.I18N = { t: t, lang: lang, locale: locale, setLang: setLang, apply: apply,
                    formatDate: formatDate, formatDateWithWeekday: formatDateWithWeekday, formatTime: formatTime };
    if (window.Vue) window.Vue.prototype.$t = t;

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () { apply(); });
    } else {
        apply();
    }
})();

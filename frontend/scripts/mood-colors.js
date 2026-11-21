window.MOOD_COLORS = {
    feliz:    { base: '#FFD43B', text: '#212529', label: 'Felicidade',   icon: 'bi-sun' },
    amor:     { base: '#E85D75', text: '#FFFFFF', label: 'Amor',         icon: 'bi-heart' },
    calmo:    { base: '#72BFA3', text: '#212529', label: 'Calma',        icon: 'bi-water' },
    surpresa: { base: '#A78BFA', text: '#212529', label: 'Surpresa',     icon: 'bi-stars' },
    neutro:   { base: '#9CA3AF', text: '#212529', label: 'Neutralidade', icon: 'bi-dash-circle' },
    ansioso:  { base: '#F59E0B', text: '#212529', label: 'Ansiedade',    icon: 'bi-activity' },
    triste:   { base: '#4682B4', text: '#FFFFFF', label: 'Tristeza',     icon: 'bi-cloud-rain' },
    raiva:    { base: '#DC2626', text: '#FFFFFF', label: 'Raiva',        icon: 'bi-lightning-charge' }
};

window.MOOD_FALLBACK_COLOR = '#9CA3AF';

window.moodIcon = function (title) {
    const c = window.MOOD_COLORS[title];
    return c ? c.icon : 'bi-question-circle';
};

window.moodColor = function (title) {
    const c = window.MOOD_COLORS[title];
    return c ? c.base : window.MOOD_FALLBACK_COLOR;
};

window.moodLabel = function (title) {
    const c = window.MOOD_COLORS[title];
    if (!c) return title;
    return window.I18N ? window.I18N.t('mood.' + title) : c.label;
};

window.moodSoftBg = function (title, alpha) {
    const c = window.MOOD_COLORS[title];
    if (!c) return 'transparent';
    const h = c.base.replace('#', '');
    const r = parseInt(h.substring(0, 2), 16);
    const g = parseInt(h.substring(2, 4), 16);
    const b = parseInt(h.substring(4, 6), 16);
    return 'rgba(' + r + ',' + g + ',' + b + ',' + (alpha == null ? 0.14 : alpha) + ')';
};

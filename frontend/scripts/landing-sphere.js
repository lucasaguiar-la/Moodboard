// Esfera giratória com os ícones das emoções (pseudo-3D, sem bibliotecas).
// As cores vêm de mood-colors.js (mesma fonte das telas do app); os rostos são só desta vitrine.
(function () {
    var host = document.getElementById('emotion-sphere');
    if (!host || !window.MOOD_COLORS) return;

    var PER_MOOD = 3;            // 3 ícones por emoção (8 x 3 = 24)
    var TURN_SECONDS = 24;       // tempo de uma volta completa
    var TILT = 18 * Math.PI / 180;
    var PERSPECTIVE = 3;         // distância da câmera em raios da esfera
    var FILL = 0.80;             // fração do raio ocupada pelos pontos
    var ICON_SIZE = 0.115;       // tamanho do ícone em relação ao diâmetro da esfera
    var REACH = 0.30;            // raio de influência do ponteiro (fração do diâmetro)
    var PUSH = 0.75;             // quanto do raio de influência os rostos são empurrados
    var DRAG = 0.08;             // quanto o movimento rápido do ponteiro "arrasta" os rostos

    // Um rostinho por emoção; cada um se repete PER_MOOD vezes na esfera.
    var FACES = {
        feliz:    'bi-emoji-laughing',
        amor:     'bi-emoji-heart-eyes',
        calmo:    'bi-emoji-smile',
        surpresa: 'bi-emoji-smile-upside-down',
        neutro:   'bi-emoji-neutral',
        ansioso:  'bi-emoji-dizzy',
        triste:   'bi-emoji-frown',
        raiva:    'bi-emoji-angry'
    };

    var keys = Object.keys(window.MOOD_COLORS);
    var COUNT = keys.length * PER_MOOD;

    function randomUnitVector() {
        var z = Math.random() * 2 - 1;
        var t = Math.random() * 2 * Math.PI;
        var r = Math.sqrt(1 - z * z);
        return { x: r * Math.cos(t), y: z, z: r * Math.sin(t) };
    }
    function dot(a, b) { return a.x * b.x + a.y * b.y + a.z * b.z; }
    function angleBetween(a, b) { return Math.acos(Math.max(-1, Math.min(1, dot(a, b)))); }

    // Posições aleatórias, mas sem aglomerar: de vários candidatos sorteados,
    // fica o que está mais longe dos pontos já colocados (best-candidate).
    function scatter(count) {
        var pts = [];
        for (var n = 0; n < count; n++) {
            var best = null, bestGap = -1;
            for (var c = 0; c < 40; c++) {
                var cand = randomUnitVector();
                var gap = Math.PI;
                for (var q = 0; q < pts.length; q++) gap = Math.min(gap, angleBetween(cand, pts[q]));
                if (gap > bestGap) { bestGap = gap; best = cand; }
            }
            pts.push(best);
        }
        return pts;
    }

    function shuffle(arr) {
        for (var n = arr.length - 1; n > 0; n--) {
            var j = Math.floor(Math.random() * (n + 1));
            var tmp = arr[n]; arr[n] = arr[j]; arr[j] = tmp;
        }
        return arr;
    }

    var points = scatter(COUNT);
    var quota = {};
    keys.forEach(function (key) { quota[key] = PER_MOOD; });
    var placed = {};              // emoção -> pontos já usados
    var items = [];               // { el, ox, oy, vx, vy, k, c }

    points.forEach(function (pt) {
        // escolhe a emoção cuja cor está mais distante deste ponto (mistura as cores)
        var bestKey = null, bestGap = -1;
        shuffle(keys.slice()).forEach(function (key) {
            if (!quota[key]) return;
            var gap = Math.PI;
            (placed[key] || []).forEach(function (o) { gap = Math.min(gap, angleBetween(pt, o)); });
            if (gap > bestGap) { bestGap = gap; bestKey = key; }
        });
        quota[bestKey]--;
        (placed[bestKey] = placed[bestKey] || []).push(pt);

        var el = document.createElement('i');
        el.className = 'bi ' + FACES[bestKey];
        el.setAttribute('aria-hidden', 'true');
        el.style.color = window.MOOD_COLORS[bestKey].base;
        host.appendChild(el);

        // cada rosto tem uma "mola" levemente diferente: o movimento fica orgânico, não sincronizado
        var k = 55 + Math.random() * 40;
        items.push({ el: el, ox: 0, oy: 0, vx: 0, vy: 0, k: k, c: 2 * Math.sqrt(k) * (0.45 + Math.random() * 0.2) });
    });

    var size = 0;
    var radius = 0;
    var angle = 0;
    var last = 0;
    var rafId = null;
    var visible = true;
    var reduced = !!(window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches);

    // ponteiro (mouse ou dedo) em px, relativo ao centro da esfera
    var ptr = { active: false, x: 0, y: 0, vx: 0, vy: 0, t: 0 };

    function measure() {
        size = host.clientWidth;
        radius = (size / 2) * FILL;
        var fontSize = size * ICON_SIZE;
        for (var k = 0; k < items.length; k++) items[k].el.style.fontSize = fontSize + 'px';
    }

    // Um passo da física: cada rosto é empurrado para longe do ponteiro e volta por mola.
    function step(dt, base) {
        var reach = size * REACH;
        var maxDrag = size * 0.2;
        var energy = 0;
        for (var k = 0; k < items.length; k++) {
            var it = items[k];
            var tx = 0, ty = 0;
            if (ptr.active) {
                var dx = base[k].x - ptr.x, dy = base[k].y - ptr.y;
                var dist = Math.sqrt(dx * dx + dy * dy);
                if (dist < reach) {
                    var near = 1 - dist / reach;
                    if (dist < 0.001) { dx = Math.random() - 0.5; dy = Math.random() - 0.5; dist = Math.sqrt(dx * dx + dy * dy); }
                    tx = (dx / dist) * near * reach * PUSH + Math.max(-maxDrag, Math.min(maxDrag, ptr.vx * DRAG)) * near;
                    ty = (dy / dist) * near * reach * PUSH + Math.max(-maxDrag, Math.min(maxDrag, ptr.vy * DRAG)) * near;
                }
            }
            it.vx += (it.k * (tx - it.ox) - it.c * it.vx) * dt;
            it.vy += (it.k * (ty - it.oy) - it.c * it.vy) * dt;
            it.ox += it.vx * dt;
            it.oy += it.vy * dt;
            energy += Math.abs(it.ox) + Math.abs(it.oy) + (Math.abs(it.vx) + Math.abs(it.vy)) * 0.05;
        }
        ptr.vx *= 0.9; ptr.vy *= 0.9;   // o "arrasto" some quando o ponteiro para
        return energy;
    }

    function render(dt) {
        var cosA = Math.cos(angle), sinA = Math.sin(angle);
        var cosT = Math.cos(TILT), sinT = Math.sin(TILT);
        var base = [], depths = [];
        for (var k = 0; k < points.length; k++) {
            var p = points[k];
            // gira em Y
            var x1 = p.x * cosA + p.z * sinA;
            var z1 = -p.x * sinA + p.z * cosA;
            // inclina em X
            var y2 = p.y * cosT - z1 * sinT;
            var z2 = p.y * sinT + z1 * cosT;
            base.push({ x: x1 * radius, y: y2 * radius });
            depths.push(z2);
        }

        var energy = dt ? step(dt, base) : 0;

        for (var j = 0; j < items.length; j++) {
            var it = items[j];
            var x = base[j].x + it.ox, y = base[j].y + it.oy;
            var len = Math.sqrt(x * x + y * y);
            if (len > radius) { x *= radius / len; y *= radius / len; }   // nunca sai do vidro

            var depth = (depths[j] + 1) / 2;                          // 0 = fundo, 1 = frente
            var scale = PERSPECTIVE / (PERSPECTIVE - depths[j]);      // perspectiva só no tamanho do ícone
            it.el.style.transform = 'translate(-50%, -50%) translate(' +
                x.toFixed(2) + 'px,' + y.toFixed(2) + 'px) scale(' + scale.toFixed(3) + ')';
            it.el.style.opacity = (0.25 + 0.75 * depth).toFixed(3);
            it.el.style.zIndex = String(Math.round(depth * 100));
        }
        return energy;
    }

    function frame(now) {
        rafId = null;
        if (!visible || document.hidden) { last = 0; return; }
        var dt = last ? Math.min((now - last) / 1000, 0.05) : 0;
        last = now;
        if (!reduced) angle += dt * (2 * Math.PI / TURN_SECONDS);
        var energy = render(dt);
        // com movimento reduzido o laço só roda enquanto há interação ou rostos em movimento
        if (!reduced || ptr.active || energy > 0.05) rafId = requestAnimationFrame(frame);
        else last = 0;
    }

    function start() {
        if (rafId === null) rafId = requestAnimationFrame(frame);
    }

    // ----- ponteiro -----
    function setPointer(clientX, clientY) {
        var rect = host.getBoundingClientRect();
        var x = clientX - rect.left - rect.width / 2;
        var y = clientY - rect.top - rect.height / 2;
        var now = Date.now();
        if (ptr.active && ptr.t && now > ptr.t) {
            var dt = (now - ptr.t) / 1000;
            ptr.vx = Math.max(-2000, Math.min(2000, (x - ptr.x) / dt));
            ptr.vy = Math.max(-2000, Math.min(2000, (y - ptr.y) / dt));
        }
        ptr.x = x; ptr.y = y; ptr.t = now; ptr.active = true;
        start();
    }
    function releasePointer() {
        ptr.active = false; ptr.vx = 0; ptr.vy = 0; ptr.t = 0;
        start();
    }

    // mouse/caneta: pointer events (toque é tratado abaixo, sem bloquear a rolagem da página)
    host.addEventListener('pointermove', function (e) {
        if (e.pointerType === 'touch') return;
        setPointer(e.clientX, e.clientY);
    });
    host.addEventListener('pointerleave', function (e) {
        if (e.pointerType === 'touch') return;
        releasePointer();
    });
    function onTouch(e) {
        var t = e.touches && e.touches[0];
        if (t) setPointer(t.clientX, t.clientY); else releasePointer();
    }
    host.addEventListener('touchstart', onTouch, { passive: true });
    host.addEventListener('touchmove', onTouch, { passive: true });
    host.addEventListener('touchend', releasePointer, { passive: true });
    host.addEventListener('touchcancel', releasePointer, { passive: true });

    function refresh() { measure(); render(0); }
    measure();
    render(0);

    if (window.ResizeObserver) {
        new ResizeObserver(refresh).observe(host);
    } else {
        window.addEventListener('resize', refresh);
    }
    if (window.IntersectionObserver) {
        new IntersectionObserver(function (entries) {
            visible = entries[0].isIntersecting;
            if (visible) start();
        }).observe(host);
    }
    document.addEventListener('visibilitychange', function () { if (!document.hidden) start(); });
    if (!reduced) start();
})();

// Em páginas públicas (landing e login): se já existe uma sessão válida, vai direto para o app.
// O app instalado (PWA) abre em "/", então sem isso a pessoa cai na landing e acha que precisa logar de novo.
(function () {
    var token = localStorage.getItem('jwtToken');
    if (!token || !localStorage.getItem('userId')) return;
    try {
        var payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
        if (payload.exp && Date.now() >= payload.exp * 1000) return;
    } catch (e) {
        return;
    }
    window.location.replace('/screen/notes.html');
})();

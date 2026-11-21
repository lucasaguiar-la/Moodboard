new Vue({
    el: '#app',
    data: {
        userId: null,
        listId: null,
        history: [],
        errorMessage: ''
    },
    created() {
        this.userId = localStorage.getItem('userId');
        if (!this.userId) {
            window.location.href = 'login.html';
            return;
        }
        const params = new URLSearchParams(window.location.search);
        this.listId = params.get('listId');
        if (!this.listId) {
            window.location.href = 'groups.html';
            return;
        }
        this.loadHistory();
    },
    methods: {
        getAuthHeaders() {
            const token = localStorage.getItem('jwtToken');
            return {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            };
        },
        handleFetch(res) {
            if (res.status === 401) {
                localStorage.removeItem('jwtToken');
                localStorage.removeItem('userId');
                window.location.href = 'login.html';
                throw new Error(I18N.t('err.session'));
            }
            if (!res.ok) {
                throw new Error(I18N.t('err.server'));
            }
            return res;
        },
        loadHistory() {
            fetch(`/api/shared-lists/${this.listId}/history?userId=${this.userId}`, { headers: this.getAuthHeaders() })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(data => { this.history = data; })
                .catch(err => { this.errorMessage = err.message; });
        },
        formatDate(value) {
            return I18N.formatDate(value, 'short');
        },
        formatTime(value) {
            return I18N.formatTime(value);
        },
        goBack() {
            window.history.back();
        }
    }
});

document.getElementById('logout-button').addEventListener('click', () => {
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('userId');
    window.location.href = 'login.html';
});

new Vue({
    el: '#app',
    data: {
        email: '',
        password: '',
        rememberMe: false,
        errorMessage: ''
    },
    methods: {
        handleLogin() {
            this.errorMessage = '';
            const loginData = {
                email: this.email,
                password: this.password,
                rememberMe: this.rememberMe
            };

            fetch('/api/users/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(loginData)
            })
            .then(response => {
                if(!response.ok) {
                    throw new Error('Credenciais inválidas.');
                }
                return response.json();
            })
            .then(data => {
                localStorage.setItem('jwtToken', data.token);
                localStorage.setItem('userId', data.userId);
                window.location.href = 'notes.html';
            })
            .catch(error => {
                this.errorMessage = I18N.t('login.failed');
                console.error('Erro no login:', error);
            });
        }
    }
});
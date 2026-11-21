new Vue({
    el: '#app',
    data: {
        firstName: '',
        lastName: '',
        email: '',
        password: '',
        confirmPassword: '',
        errorMessage: ''
    },
    methods: {
        handleRegister() {
            this.errorMessage = '';

            if(this.password !== this.confirmPassword) {
                this.errorMessage = I18N.t('register.pw_mismatch');
                return;
            }

            const signupData = {
                firstName: this.firstName,
                lastName: this.lastName,
                email: this.email,
                password: this.password
            };

            fetch('/api/users/register', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(signupData)
            })
            .then(response => {
                if (!response.ok) {
                    throw new Error(I18N.t('register.failed'));
                }
                return response.json();
            })
            .then(data => {
                alert(I18N.t('register.success'));
                window.location.href = 'login.html';
            })
            .catch(error => {
                this.errorMessage = error.message;
                console.error('Error no registro:', error);
            });
        }
    }
});
new Vue({
    el: '#app',
    data: {
        userId: null,
        groupId: null,
        listId: null,
        list: null,
        items: [],
        newItemTitle: '',
        editingItemId: null,
        editingListName: false,
        listNameInput: '',
        errorMessage: ''
    },
    computed: {
        historyUrl() {
            return `shared-list-history.html?listId=${this.listId}`;
        },
        backUrl() {
            return this.groupId ? `group.html?groupId=${this.groupId}` : 'groups.html';
        }
    },
    created() {
        this.userId = localStorage.getItem('userId');
        if (!this.userId) {
            window.location.href = 'login.html';
            return;
        }
        const params = new URLSearchParams(window.location.search);
        this.groupId = params.get('groupId');
        this.listId = params.get('listId');
        if (!this.listId) {
            window.location.href = 'groups.html';
            return;
        }
        this.loadList();
        this.loadItems();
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
                throw new Error('Sessao expirada.');
            }
            if (!res.ok) {
                throw new Error('Erro no servidor. Tente novamente.');
            }
            return res;
        },
        loadList() {
            fetch(`/api/shared-lists/${this.listId}?userId=${this.userId}`, { headers: this.getAuthHeaders() })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(data => { this.list = data; })
                .catch(err => { this.errorMessage = err.message; });
        },
        loadItems() {
            fetch(`/api/shared-lists/${this.listId}/items?userId=${this.userId}`, { headers: this.getAuthHeaders() })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(data => { this.items = data; })
                .catch(err => { this.errorMessage = err.message; });
        },
        startEditListName() {
            this.listNameInput = this.list.name;
            this.editingListName = true;
        },
        cancelEditListName() {
            this.editingListName = false;
        },
        saveListName() {
            if (!this.listNameInput.trim()) return;
            fetch(`/api/shared-lists/${this.listId}`, {
                method: 'PUT',
                headers: this.getAuthHeaders(),
                body: JSON.stringify({ name: this.listNameInput.trim(), userId: parseInt(this.userId) })
            })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(updated => {
                    this.list = updated;
                    this.editingListName = false;
                })
                .catch(err => { this.errorMessage = err.message; });
        },
        deleteListAction() {
            if (!confirm('Deseja excluir esta lista e todos os seus itens?')) return;
            fetch(`/api/shared-lists/${this.listId}?userId=${this.userId}`, {
                method: 'DELETE',
                headers: this.getAuthHeaders()
            })
                .then(res => this.handleFetch(res))
                .then(() => { window.location.href = this.backUrl; })
                .catch(err => { this.errorMessage = err.message; });
        },
        openAddItem() {
            this.editingItemId = null;
            this.newItemTitle = '';
        },
        openEditItem(item) {
            this.editingItemId = item.id;
            this.newItemTitle = item.title;
            bootstrap.Modal.getOrCreateInstance(document.getElementById('addItemModal')).show();
        },
        closeItemModal() {
            this.editingItemId = null;
            this.newItemTitle = '';
            bootstrap.Modal.getOrCreateInstance(document.getElementById('addItemModal')).hide();
        },
        saveItem() {
            if (!this.newItemTitle.trim()) return;
            if (this.editingItemId) {
                fetch(`/api/shared-lists/items/${this.editingItemId}`, {
                    method: 'PUT',
                    headers: this.getAuthHeaders(),
                    body: JSON.stringify({ title: this.newItemTitle.trim(), userId: parseInt(this.userId) })
                })
                    .then(res => this.handleFetch(res))
                    .then(res => res.json())
                    .then(updated => {
                        const idx = this.items.findIndex(i => i.id === updated.id);
                        if (idx !== -1) this.items.splice(idx, 1, updated);
                        this.closeItemModal();
                    })
                    .catch(err => { this.errorMessage = err.message; });
            } else {
                this.addItem();
            }
        },
        addItem() {
            if (!this.newItemTitle.trim()) return;
            fetch('/api/shared-lists/items', {
                method: 'POST',
                headers: this.getAuthHeaders(),
                body: JSON.stringify({
                    title: this.newItemTitle.trim(),
                    listId: parseInt(this.listId),
                    userId: parseInt(this.userId)
                })
            })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(created => {
                    this.items.push(created);
                    this.closeItemModal();
                })
                .catch(err => { this.errorMessage = err.message; });
        },
        toggleItem(item) {
            if (item.completedToday) {
                fetch(`/api/shared-lists/items/${item.id}/complete/today?userId=${this.userId}`, {
                    method: 'DELETE',
                    headers: this.getAuthHeaders()
                })
                    .then(res => this.handleFetch(res))
                    .then(() => { item.completedToday = false; })
                    .catch(err => { this.errorMessage = err.message; });
            } else {
                fetch(`/api/shared-lists/items/${item.id}/complete?userId=${this.userId}`, {
                    method: 'POST',
                    headers: this.getAuthHeaders()
                })
                    .then(res => this.handleFetch(res))
                    .then(() => { item.completedToday = true; })
                    .catch(err => { this.errorMessage = err.message; });
            }
        },
        deleteItem(id) {
            if (!confirm('Deseja excluir este item? O histórico dele também será removido.')) return;
            fetch(`/api/shared-lists/items/${id}?userId=${this.userId}`, {
                method: 'DELETE',
                headers: this.getAuthHeaders()
            })
                .then(res => this.handleFetch(res))
                .then(() => { this.items = this.items.filter(i => i.id !== id); })
                .catch(err => { this.errorMessage = err.message; });
        }
    }
});

document.getElementById('logout-button').addEventListener('click', () => {
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('userId');
    window.location.href = 'login.html';
});

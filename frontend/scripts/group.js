new Vue({
    el: '#app',
    data: {
        userId: null,
        groupId: null,
        group: null,
        members: [],
        lists: [],
        newListName: '',
        editingListId: null,
        editingGroupName: false,
        groupNameInput: '',
        copied: false,
        errorMessage: ''
    },
    created() {
        this.userId = localStorage.getItem('userId');
        if (!this.userId) {
            window.location.href = 'login.html';
            return;
        }
        const params = new URLSearchParams(window.location.search);
        this.groupId = params.get('groupId');
        if (!this.groupId) {
            window.location.href = 'groups.html';
            return;
        }
        this.loadGroup();
        this.loadMembers();
        this.loadLists();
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
        loadGroup() {
            fetch(`/api/groups/${this.groupId}?userId=${this.userId}`, { headers: this.getAuthHeaders() })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(data => { this.group = data; })
                .catch(err => { this.errorMessage = err.message; });
        },
        loadMembers() {
            fetch(`/api/groups/${this.groupId}/members?userId=${this.userId}`, { headers: this.getAuthHeaders() })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(data => { this.members = data; })
                .catch(err => { this.errorMessage = err.message; });
        },
        loadLists() {
            fetch(`/api/shared-lists/group/${this.groupId}?userId=${this.userId}`, { headers: this.getAuthHeaders() })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(data => { this.lists = data; })
                .catch(err => { this.errorMessage = err.message; });
        },
        openCreateList() {
            this.editingListId = null;
            this.newListName = '';
        },
        openEditList(list) {
            this.editingListId = list.id;
            this.newListName = list.name;
            bootstrap.Modal.getOrCreateInstance(document.getElementById('addListModal')).show();
        },
        closeListModal() {
            this.editingListId = null;
            this.newListName = '';
            bootstrap.Modal.getOrCreateInstance(document.getElementById('addListModal')).hide();
        },
        saveList() {
            if (!this.newListName.trim()) return;
            if (this.editingListId) {
                fetch(`/api/shared-lists/${this.editingListId}`, {
                    method: 'PUT',
                    headers: this.getAuthHeaders(),
                    body: JSON.stringify({ name: this.newListName.trim(), userId: parseInt(this.userId) })
                })
                    .then(res => this.handleFetch(res))
                    .then(res => res.json())
                    .then(updated => {
                        const idx = this.lists.findIndex(l => l.id === updated.id);
                        if (idx !== -1) this.lists.splice(idx, 1, updated);
                        this.closeListModal();
                    })
                    .catch(err => { this.errorMessage = err.message; });
            } else {
                this.createList();
            }
        },
        createList() {
            if (!this.newListName.trim()) return;
            fetch('/api/shared-lists', {
                method: 'POST',
                headers: this.getAuthHeaders(),
                body: JSON.stringify({
                    name: this.newListName.trim(),
                    groupId: parseInt(this.groupId),
                    userId: parseInt(this.userId)
                })
            })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(created => {
                    this.lists.push(created);
                    this.closeListModal();
                })
                .catch(err => { this.errorMessage = err.message; });
        },
        deleteList(id) {
            if (!confirm('Deseja excluir esta lista e todos os seus itens?')) return;
            fetch(`/api/shared-lists/${id}?userId=${this.userId}`, {
                method: 'DELETE',
                headers: this.getAuthHeaders()
            })
                .then(res => this.handleFetch(res))
                .then(() => {
                    this.lists = this.lists.filter(l => l.id !== id);
                })
                .catch(err => { this.errorMessage = err.message; });
        },
        removeMember(memberUserId) {
            if (!confirm('Deseja remover este membro do grupo?')) return;
            fetch(`/api/groups/${this.groupId}/members/${memberUserId}?userId=${this.userId}`, {
                method: 'DELETE',
                headers: this.getAuthHeaders()
            })
                .then(res => this.handleFetch(res))
                .then(() => {
                    this.members = this.members.filter(m => m.userId !== memberUserId);
                })
                .catch(err => { this.errorMessage = err.message; });
        },
        copyInvite() {
            if (!this.group) return;
            navigator.clipboard.writeText(this.group.inviteCode)
                .then(() => {
                    this.copied = true;
                    setTimeout(() => { this.copied = false; }, 2000);
                })
                .catch(() => { this.errorMessage = 'Não foi possível copiar o código.'; });
        },
        listUrl(list) {
            return `shared-list.html?groupId=${this.groupId}&listId=${list.id}`;
        },
        isOwner() {
            return this.group && this.group.ownerId === parseInt(this.userId);
        },
        startEditGroupName() {
            this.groupNameInput = this.group.name;
            this.editingGroupName = true;
        },
        cancelEditGroupName() {
            this.editingGroupName = false;
        },
        saveGroupName() {
            if (!this.groupNameInput.trim()) return;
            fetch(`/api/groups/${this.groupId}`, {
                method: 'PUT',
                headers: this.getAuthHeaders(),
                body: JSON.stringify({ name: this.groupNameInput.trim(), userId: parseInt(this.userId) })
            })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(updated => {
                    this.group = updated;
                    this.editingGroupName = false;
                })
                .catch(err => { this.errorMessage = err.message; });
        },
        deleteGroupAction() {
            if (!confirm('Deseja excluir este grupo? Todas as listas, itens e histórico serão apagados.')) return;
            fetch(`/api/groups/${this.groupId}?userId=${this.userId}`, {
                method: 'DELETE',
                headers: this.getAuthHeaders()
            })
                .then(res => this.handleFetch(res))
                .then(() => { window.location.href = 'groups.html'; })
                .catch(err => { this.errorMessage = err.message; });
        }
    }
});

document.getElementById('logout-button').addEventListener('click', () => {
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('userId');
    window.location.href = 'login.html';
});

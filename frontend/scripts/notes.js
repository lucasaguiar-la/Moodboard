new Vue({
    el: '#app',
    data: {
        newNote: {
            text: '',
            mood: 'neutro',
            date: ''
        },
        moods: [
            { value: 'feliz' },
            { value: 'amor' },
            { value: 'calmo' },
            { value: 'surpresa' },
            { value: 'neutro' },
            { value: 'ansioso' },
            { value: 'triste' },
            { value: 'raiva' }
        ],
        memoriesOpen: false,
        moodFilter: 'todos',
        notes: [],
        moodTagsMap: {},
        userId: null,
        editingId: null,
        editContent: '',
        errorMessage: ''
    },
    created() {
        this.userId = localStorage.getItem('userId');
        if (!this.userId) {
            window.location.href = 'login.html';
            return;
        }
        // A data do registro sempre começa no dia atual; só texto e humor são rascunho.
        localStorage.removeItem('noteDraftDate');
        this.newNote.date = this.getTodayStr();
        const draftText = localStorage.getItem('noteDraftText');
        if (draftText) this.newNote.text = draftText;
        const draftMood = localStorage.getItem('noteDraftMood');
        if (draftMood) this.newNote.mood = draftMood;
        this.loadMoods();
        this.loadNotes();
    },
    computed: {
        filteredNotes() {
            const list = this.moodFilter === 'todos'
                ? this.notes
                : this.notes.filter(n => n.moods && n.moods[0] && n.moods[0].title === this.moodFilter);
            return list.slice().sort((a, b) => b.id - a.id);
        }
    },
    watch: {
        'newNote.text'(value) {
            if (value) {
                localStorage.setItem('noteDraftText', value);
            } else {
                localStorage.removeItem('noteDraftText');
            }
        },
        'newNote.mood'(value) {
            localStorage.setItem('noteDraftMood', value);
        }
    },
    methods: {
        getTodayStr() {
            const now = new Date();
            return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
        },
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
        loadMoods() {
            fetch(`/api/moods`, {
                headers: this.getAuthHeaders()
            })
            .then(res => this.handleFetch(res))
            .then(res => res.json())
            .then(moods => {
                moods.forEach(m => {
                    this.moodTagsMap[m.title] = m.id;
                });
            })
            .catch(err => { this.errorMessage = err.message; });
        },
        loadNotes() {
            fetch(`/api/notes/user/${this.userId}`, {
                headers: this.getAuthHeaders()
            })
            .then(res => this.handleFetch(res))
            .then(res => res.json())
            .then(notes => {
                this.notes = notes;
            })
            .catch(err => { this.errorMessage = err.message; });
        },
        addNote() {
            if (!this.newNote.text) return;

            const moodId = this.moodTagsMap[this.newNote.mood];
            const now = new Date();
            const time = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`;
            const [y, m, d] = this.newNote.date.split('-');
            const chosenDate = new Date(parseInt(y), parseInt(m) - 1, parseInt(d));
            const payload = {
                title: chosenDate.toLocaleDateString('pt-BR', { day: 'numeric', month: 'long', year: 'numeric' }),
                content: this.newNote.text,
                userId: parseInt(this.userId),
                moodIds: moodId ? [moodId] : [],
                createdAt: `${this.newNote.date}T${time}`
            };

            fetch(`/api/notes`, {
                method: 'POST',
                headers: this.getAuthHeaders(),
                body: JSON.stringify(payload)
            })
            .then(res => this.handleFetch(res))
            .then(res => res.json())
            .then(savedNote => {
                this.notes.push(savedNote);
                this.newNote.text = '';
                this.newNote.mood = 'neutro';
                this.newNote.date = this.getTodayStr();
                localStorage.removeItem('noteDraftText');
                localStorage.removeItem('noteDraftMood');
            })
            .catch(err => { this.errorMessage = err.message; });
        },
        formatDate(dateStr) {
            if (!dateStr) return '';
            const date = new Date(dateStr);
            return date.toLocaleDateString('pt-BR', { day: 'numeric', month: 'long', year: 'numeric' });
        },
        noteMoodTitle(note) {
            return note.moods && note.moods.length > 0 ? note.moods[0].title : null;
        },
        noteMoodIcon(note) {
            return window.moodIcon(this.noteMoodTitle(note));
        },
        noteMoodColor(note) {
            return window.moodColor(this.noteMoodTitle(note));
        },
        noteMoodLabel(note) {
            const title = this.noteMoodTitle(note);
            return title ? window.moodLabel(title) : 'Sem humor';
        },
        moodIcon(value) {
            return window.moodIcon(value);
        },
        moodColor(value) {
            return window.moodColor(value);
        },
        moodLabel(value) {
            return window.moodLabel(value);
        },
        moodBtnIconColor(value) {
            const c = window.MOOD_COLORS[value];
            if (!c) return window.MOOD_FALLBACK_COLOR;
            return this.newNote.mood === value ? c.text : c.base;
        },
        moodBtnStyle(value) {
            const c = window.MOOD_COLORS[value];
            if (!c) return {};
            const selected = this.newNote.mood === value;
            return {
                backgroundColor: selected ? c.base : window.moodSoftBg(value, 0.12),
                color: selected ? c.text : c.base,
                borderColor: c.base
            };
        },
        startEdit(note) {
            this.editingId = note.id;
            this.editContent = note.content;
        },
        cancelEdit() {
            this.editingId = null;
            this.editContent = '';
        },
        saveEdit(note) {
            fetch(`/api/notes/${note.id}`, {
                method: 'PUT',
                headers: this.getAuthHeaders(),
                body: JSON.stringify({ title: note.title, content: this.editContent })
            })
            .then(res => this.handleFetch(res))
            .then(res => res.json())
            .then(updated => {
                note.content = updated.content;
                this.cancelEdit();
            })
            .catch(err => { this.errorMessage = err.message; });
        },
        deleteNote(id) {
            if (!confirm('Deseja excluir esta nota?')) return;
            fetch(`/api/notes/${id}`, {
                method: 'DELETE',
                headers: this.getAuthHeaders()
            })
            .then(res => this.handleFetch(res))
            .then(() => {
                this.notes = this.notes.filter(n => n.id !== id);
            })
            .catch(err => { this.errorMessage = err.message; });
        }
    }
});

document.getElementById('logout-button').addEventListener('click', () => {
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('userId');
    window.location.href = 'login.html';
});

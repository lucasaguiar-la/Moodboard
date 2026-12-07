const BOTTLE_LITERS = 0.5;

new Vue({
    el: '#app',
    components: { draggable: window.vuedraggable },
    data: {
        currentYear: new Date().getFullYear(),
        currentMonth: new Date().getMonth() + 1,
        moodsByDate: {},
        eventsByDate: {},
        completionsByDate: {},
        waterByDate: {},
        selectedDay: null,
        newEventTitle: '',
        newEventTime: '',
        editingEventId: null,
        userId: null,
        errorMessage: ''
    },
    created() {
        this.userId = localStorage.getItem('userId');
        if (!this.userId) {
            window.location.href = 'login.html';
            return;
        }
        this.loadMonthData();
    },
    computed: {
        waterGoalBottles() {
            const goal = parseFloat(localStorage.getItem('waterDailyGoalLiters'));
            return (isNaN(goal) || goal <= 0 ? 2 : goal) / BOTTLE_LITERS;
        },
        monthName() {
            const name = new Date(this.currentYear, this.currentMonth - 1, 1)
                .toLocaleDateString(I18N.locale(), { month: 'long' });
            return name.charAt(0).toUpperCase() + name.slice(1);
        },
        weekdayHeaders() {
            return [0, 1, 2, 3, 4, 5, 6].map(i => I18N.t('agenda.wd' + i));
        },
        calendarDays() {
            const year = this.currentYear;
            const month = this.currentMonth;
            const firstDay = new Date(year, month - 1, 1).getDay();
            const daysInMonth = new Date(year, month, 0).getDate();
            const daysInPrevMonth = new Date(year, month - 1, 0).getDate();
            const today = new Date();
            const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;

            const cells = [];

            // Days from previous month
            for (let i = firstDay - 1; i >= 0; i--) {
                const day = daysInPrevMonth - i;
                const prevMonth = month - 1 === 0 ? 12 : month - 1;
                const prevYear = month - 1 === 0 ? year - 1 : year;
                const dateStr = `${prevYear}-${String(prevMonth).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
                cells.push({ day, dateStr, isCurrentMonth: false, isToday: false, mood: null, moods: [], events: [], completions: [], isStreakDay: false, waterGoalMet: false });
            }

            // Days of current month
            for (let d = 1; d <= daysInMonth; d++) {
                const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
                const moods = this.moodsByDate[dateStr] || [];
                const completions = this.completionsByDate[dateStr] || [];
                cells.push({
                    day: d,
                    dateStr,
                    isCurrentMonth: true,
                    isToday: dateStr === todayStr,
                    moods: moods,
                    mood: moods.length ? moods[moods.length - 1] : null,
                    events: this.eventsByDate[dateStr] || [],
                    completions: completions,
                    isStreakDay: completions.length > 0,
                    waterGoalMet: (this.waterByDate[dateStr] || 0) >= this.waterGoalBottles
                });
            }

            // Days from next month to fill last row
            const remaining = cells.length % 7 === 0 ? 0 : 7 - (cells.length % 7);
            for (let d = 1; d <= remaining; d++) {
                const nextMonth = month + 1 === 13 ? 1 : month + 1;
                const nextYear = month + 1 === 13 ? year + 1 : year;
                const dateStr = `${nextYear}-${String(nextMonth).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
                cells.push({ day: d, dateStr, isCurrentMonth: false, isToday: false, mood: null, moods: [], events: [], completions: [], isStreakDay: false, waterGoalMet: false });
            }

            return cells;
        },
        selectedDayLabel() {
            if (!this.selectedDay) return '';
            return I18N.formatDateWithWeekday(this.selectedDay.dateStr);
        }
    },
    methods: {
        moodIcon(title) {
            return window.moodIcon(title);
        },
        moodColor(title) {
            return window.moodColor(title);
        },
        moodLabel(title) {
            return window.moodLabel(title);
        },
        formatTime(dateStr) {
            return I18N.formatTime(dateStr);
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
                throw new Error(I18N.t('err.session'));
            }
            if (!res.ok) {
                throw new Error(I18N.t('err.server'));
            }
            return res;
        },
        loadMonthData() {
            const y = this.currentYear;
            const m = this.currentMonth;

            const moodsPromise = fetch(`/api/moods/user/${this.userId}?year=${y}&month=${m}`, {
                headers: this.getAuthHeaders()
            })
            .then(res => this.handleFetch(res))
            .then(res => res.json())
            .then(data => {
                const map = {};
                data.forEach(entry => {
                    const dateStr = entry.createdAt.substring(0, 10);
                    if (!entry.moods || entry.moods.length === 0) return;
                    if (!map[dateStr]) map[dateStr] = [];
                    map[dateStr].push({ ...entry.moods[0], createdAt: entry.createdAt });
                });
                Object.keys(map).forEach(d => map[d].sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt)));
                this.moodsByDate = map;
            });

            const eventsPromise = fetch(`/api/events/user/${this.userId}?year=${y}&month=${m}`, {
                headers: this.getAuthHeaders()
            })
            .then(res => this.handleFetch(res))
            .then(res => res.json())
            .then(data => {
                const map = {};
                data.forEach(event => {
                    const dateStr = event.eventDate;
                    if (!map[dateStr]) map[dateStr] = [];
                    map[dateStr].push(event);
                });
                this.eventsByDate = map;
            });

            const completionsPromise = fetch(`/api/activities/user/${this.userId}/completions?year=${y}&month=${m}`, {
                headers: this.getAuthHeaders()
            })
            .then(res => this.handleFetch(res))
            .then(res => res.json())
            .then(data => {
                const map = {};
                data.forEach(c => {
                    if (!map[c.completedDate]) map[c.completedDate] = [];
                    map[c.completedDate].push({ activityId: c.activityId, title: c.title });
                });
                this.completionsByDate = map;
            });

            const waterPromise = fetch(`/api/water/user/${this.userId}/month?year=${y}&month=${m}`, {
                headers: this.getAuthHeaders()
            })
            .then(res => this.handleFetch(res))
            .then(res => res.json())
            .then(data => {
                const map = {};
                data.forEach(w => { map[w.date] = w.quantity; });
                this.waterByDate = map;
            });

            Promise.all([moodsPromise, eventsPromise, completionsPromise, waterPromise]).catch(err => {
                this.errorMessage = err.message;
            });
        },
        prevMonth() {
            if (this.currentMonth === 1) {
                this.currentMonth = 12;
                this.currentYear--;
            } else {
                this.currentMonth--;
            }
            this.selectedDay = null;
            this.moodsByDate = {};
            this.eventsByDate = {};
            this.completionsByDate = {};
            this.waterByDate = {};
            this.loadMonthData();
        },
        nextMonth() {
            if (this.currentMonth === 12) {
                this.currentMonth = 1;
                this.currentYear++;
            } else {
                this.currentMonth++;
            }
            this.selectedDay = null;
            this.moodsByDate = {};
            this.eventsByDate = {};
            this.completionsByDate = {};
            this.waterByDate = {};
            this.loadMonthData();
        },
        selectDay(cell) {
            this.selectedDay = cell;
            this.newEventTitle = '';
            this.newEventTime = '';
            this.editingEventId = null;
        },
        openAddEvent() {
            this.editingEventId = null;
            this.newEventTitle = '';
            this.newEventTime = '';
        },
        openEditEvent(event) {
            this.editingEventId = event.id;
            this.newEventTitle = event.title;
            this.newEventTime = event.eventTime ? event.eventTime.substring(0, 5) : '';
            bootstrap.Modal.getOrCreateInstance(document.getElementById('addEventModal')).show();
        },
        closeEventModal() {
            this.editingEventId = null;
            this.newEventTitle = '';
            this.newEventTime = '';
            bootstrap.Modal.getOrCreateInstance(document.getElementById('addEventModal')).hide();
        },
        saveEvent() {
            if (this.editingEventId) {
                fetch(`/api/events/${this.editingEventId}`, {
                    method: 'PUT',
                    headers: this.getAuthHeaders(),
                    body: JSON.stringify({
                        title: this.newEventTitle.trim(),
                        description: null,
                        eventDate: this.selectedDay.dateStr,
                        eventTime: this.newEventTime || null
                    })
                })
                .then(res => this.handleFetch(res))
                .then(res => res.json())
                .then(updated => {
                    const list = this.eventsByDate[this.selectedDay.dateStr] || [];
                    const idx = list.findIndex(e => e.id === updated.id);
                    if (idx !== -1) list.splice(idx, 1, updated);
                    this.closeEventModal();
                })
                .catch(err => { this.errorMessage = err.message; });
            } else {
                this.addEvent();
            }
        },
        addEvent() {
            if (!this.selectedDay || !this.newEventTitle.trim()) return;
            const payload = {
                title: this.newEventTitle.trim(),
                eventDate: this.selectedDay.dateStr,
                eventTime: this.newEventTime || null,
                userId: parseInt(this.userId)
            };
            fetch('/api/events', {
                method: 'POST',
                headers: this.getAuthHeaders(),
                body: JSON.stringify(payload)
            })
            .then(res => this.handleFetch(res))
            .then(res => res.json())
            .then(created => {
                const dateStr = created.eventDate;
                if (!this.eventsByDate[dateStr]) {
                    this.$set(this.eventsByDate, dateStr, []);
                }
                this.eventsByDate[dateStr].push(created);
                // Refresh selected day to reflect new event
                const updatedCell = this.calendarDays.find(c => c.dateStr === dateStr);
                if (updatedCell) this.selectedDay = updatedCell;
                this.closeEventModal();
            })
            .catch(err => { this.errorMessage = err.message; });
        },
        toggleEventCompleted(event) {
            const previous = !!event.completed;
            this.$set(event, 'completed', !previous);
            fetch(`/api/events/${event.id}/completed`, {
                method: 'PUT',
                headers: this.getAuthHeaders(),
                body: JSON.stringify({ completed: !previous })
            })
            .then(res => this.handleFetch(res))
            .catch(err => {
                this.$set(event, 'completed', previous);
                this.errorMessage = err.message;
            });
        },
        saveEventOrder() {
            if (!this.selectedDay) return;
            const ids = this.selectedDay.events.map(e => e.id);
            fetch('/api/events/reorder', {
                method: 'PUT',
                headers: this.getAuthHeaders(),
                body: JSON.stringify({ eventIds: ids })
            })
            .then(res => this.handleFetch(res))
            .catch(err => {
                this.errorMessage = err.message;
                this.loadMonthData();
            });
        },
        deleteEvent(id) {
            if (!confirm(I18N.t('confirm.delete_event'))) return;
            fetch(`/api/events/${id}`, {
                method: 'DELETE',
                headers: this.getAuthHeaders()
            })
            .then(res => this.handleFetch(res))
            .then(() => {
                for (const dateStr in this.eventsByDate) {
                    this.eventsByDate[dateStr] = this.eventsByDate[dateStr].filter(e => e.id !== id);
                }
                const updatedCell = this.calendarDays.find(c => c.dateStr === this.selectedDay.dateStr);
                if (updatedCell) this.selectedDay = updatedCell;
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

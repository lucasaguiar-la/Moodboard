🇧🇷 [Leia em Português](README.pt-BR.md)

<p align="left">
  <img src="./frontend/images/logo/logo/png/moodboard-horizontal.png" alt="Moodboard" width="280">
</p>

[![CI](https://github.com/lucasaguiar-la/Project-Diary/actions/workflows/ci.yml/badge.svg)](https://github.com/lucasaguiar-la/Project-Diary/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

Moodboard is a full-stack web app for tracking how you feel and what you do each day. You write short notes tagged with one of eight moods, keep daily habits with streaks, plan appointments in a calendar, log water intake, and share checklists with other people in invite-only groups. The interface is available in English and Brazilian Portuguese.

<img src="./frontend/images/homepage-preview%20(en-US).png" alt="Moodboard landing page" width="720">

## Features

- **Mood board:** notes tagged with one of eight emotions, each with its own color and icon, plus filtering by mood.
- **Mood history:** dominant mood and distribution over time.
- **Habits:** daily activities with a streak counter and a "pending today" view.
- **Calendar:** monthly view showing each day's moods (with the time they were logged), completed habits and appointments, which can be reordered by drag and drop.
- **Water tracking:** bottles per day against a configurable goal, shown as a bottle that fills up.
- **Groups and shared lists:** invite codes, several lists per group, items that reset every day without losing history, and a per-list log of who completed what and when.
- **Accounts:** sign up, log in and password recovery by e-mail.
- **Bilingual and responsive:** English and pt-BR with locale-aware dates (MM/DD/YYYY vs. DD/MM/YYYY), usable from phone to desktop.

## Architecture

```mermaid
flowchart LR
    B[Browser] --> N["nginx :8420<br/>static files, rate limiting,<br/>security headers"]
    N -->|/api/*| A["Spring Boot API :8421"]
    A --> P[("PostgreSQL 16")]
    A -.->|SMTP| M[Mail server]
```

nginx is the only entry point: it serves the frontend and proxies `/api` to the backend, which is never published to the host. PostgreSQL is bound to `127.0.0.1` for local administration only.

| Layer | Stack |
|---|---|
| Backend | Java 17, Spring Boot 3.4, Spring Data JPA, Bean Validation |
| Auth | JWT (JJWT), BCrypt |
| Database | PostgreSQL 16 |
| Frontend | Vue 2 (no build step), Bootstrap 5, Bootstrap Icons, all served locally from `frontend/vendor/` |
| Infrastructure | Docker Compose, nginx |
| Tests / CI | JUnit 5 + MockMvc on H2, GitHub Actions |

## Engineering notes

**Authorization.** Identity comes only from the JWT. Controllers never trust a `userId` sent by the client: `/user/{id}` routes return 403 for anyone else, resources owned by another user return 404, and group or list operations require membership (or ownership for changes). This is covered by integration tests that run two users against each other.

**Input and abuse protection.** Every request body is validated (sizes, e-mail format, 8-72 character passwords) and e-mails are normalized so accounts cannot be duplicated by letter case. nginx rate-limits login, sign-up, password recovery and group joining per client IP, and the API temporarily locks an e-mail after five failed logins. Errors are mapped to proper HTTP statuses by a global handler, without leaking internals.

**Hardening.** The app refuses to start without a strong `JWT_SECRET`. nginx sends a Content-Security-Policy, `X-Frame-Options`, `X-Content-Type-Options`, `Referrer-Policy` and `Permissions-Policy`. The backend container runs as a non-root user, and every service restarts automatically.

**Frontend without a toolchain.** The pages are plain HTML with Vue 2 templates. Internationalization is a small in-house module (dictionaries, `data-i18n` attributes and a Vue `$t` helper) instead of a library. The landing page's rotating sphere of mood faces is drawn with vanilla JavaScript: points placed on a sphere, projected to 2D, with spring physics reacting to mouse and touch.

**Trade-offs.** Vue 2 compiles templates in the browser, so the CSP needs `'unsafe-eval'`. The JWT is kept in `localStorage`. The schema is managed by Hibernate (`ddl-auto=update`) rather than migrations.

## Getting started

Requirements: Docker with Compose.

```bash
cp .env.example .env      # then edit the values (see below)
docker compose up -d --build
```

Open `http://localhost:8420`. On first run the default moods are seeded automatically.

| Variable | Purpose |
|---|---|
| `DB_NAME`, `DB_USER`, `DB_PASSWORD` | PostgreSQL credentials (no defaults in the code) |
| `JWT_SECRET` | Required, at least 32 random characters (`openssl rand -base64 48`) |
| `JWT_EXPIRATION_MS` | Token lifetime, 24 h by default |
| `JWT_REMEMBER_EXPIRATION_MS` | Token lifetime when "Remember me" is checked, 30 days by default |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP for password recovery (it does not send without them) |
| `FRONTEND_URL` | Public URL used in e-mailed links |
| `APP_TIMEZONE` | Time zone that defines "today" for habits and lists, `America/Sao_Paulo` by default |

Useful commands:

```bash
docker compose logs -f backend            # wait for "Started MoodboardApplication"
docker compose up -d --build frontend     # after editing files in frontend/
docker compose down                       # stop, keep the data
docker compose down -v                    # stop and delete the database volume
./scripts/backup.sh                       # compressed pg_dump with retention (see the script header for cron)
```

### Tests

```bash
cd backend/moodboard
mvn test
```

The suite runs against an in-memory H2 database, so it needs no running services, and it also runs on every push through GitHub Actions.

### Running the backend outside Docker

```bash
docker compose up -d postgres
set -a; source .env; set +a
export DB_URL=jdbc:postgresql://localhost:5433/$DB_NAME
cd backend/moodboard && mvn spring-boot:run     # listens on :8081 unless SERVER_PORT is set
```

## API overview

All routes except the account ones require `Authorization: Bearer <token>`.

| Resource | Routes |
|---|---|
| Users | `POST /api/users/{register,login,forgot-password,reset-password}` |
| Notes | `POST /api/notes`, `GET /api/notes/user/{id}`, `GET\|PUT\|DELETE /api/notes/{id}` |
| Moods | `GET /api/moods`, `GET /api/moods/user/{id}?year=&month=` |
| Habits | `GET /api/activities/user/{id}`, `POST /api/activities`, `DELETE /api/activities/{id}`, `POST /api/activities/{id}/complete`, `DELETE /api/activities/{id}/complete/today`, `GET /api/activities/user/{id}/{streak,completions}` |
| Calendar | `GET /api/events/user/{id}?year=&month=`, `POST /api/events`, `PUT\|DELETE /api/events/{id}`, `PUT /api/events/reorder` |
| Water | `GET /api/water/user/{id}`, `POST /api/water/{increment,decrement}`, `GET /api/water/user/{id}/history` |
| Groups | `GET /api/groups/user/{id}`, `POST /api/groups`, `POST /api/groups/join`, `GET\|PUT\|DELETE /api/groups/{id}`, `GET /api/groups/{id}/members`, `DELETE /api/groups/{id}/members/{userId}` |
| Shared lists | `GET /api/shared-lists/group/{id}`, `POST /api/shared-lists`, `GET\|PUT\|DELETE /api/shared-lists/{id}`, `GET /api/shared-lists/{id}/{items,history}`, `POST /api/shared-lists/items`, `PUT\|DELETE /api/shared-lists/items/{id}`, `POST\|DELETE /api/shared-lists/items/{id}/complete[/today]` |

## Project structure

```text
backend/moodboard/            Spring Boot API (controller / service / repository / model / dto)
  src/test/                   integration tests (access control, validation, login lockout)
frontend/
  index.html                  landing page
  screen/                     one HTML page per feature
  scripts/                    one script per page, plus i18n.js, lang/{en,pt}.js and sidebar.js
  style/index.css             shared styles
  vendor/                     Vue, Bootstrap, icons, SortableJS (served locally)
  nginx.conf                  proxy, rate limiting and security headers
scripts/backup.sh             database backup
docker-compose.yml
.github/workflows/ci.yml      tests and image builds on every push
```

## License

MIT. See [LICENSE](LICENSE).

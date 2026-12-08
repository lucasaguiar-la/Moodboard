🇺🇸 [Read in English](README.md)

<p align="left">
  <img src="./frontend/images/logo/logo/png/moodboard-horizontal.png" alt="Moodboard" width="280">
</p>

[![CI](https://github.com/lucasaguiar-la/Project-Diary/actions/workflows/ci.yml/badge.svg)](https://github.com/lucasaguiar-la/Project-Diary/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

O Moodboard é uma aplicação web fullstack para acompanhar como você se sente e o que faz a cada dia. Você escreve notas curtas associadas a um de oito humores, mantém hábitos diários com sequência de dias, organiza compromissos num calendário, registra a água bebida e compartilha checklists com outras pessoas em grupos por convite. A interface está disponível em inglês e português do Brasil.

<img src="./frontend/images/homepage-preview%20(pt-BR).png" alt="Página inicial do Moodboard" width="720">

## Funcionalidades

- **Mural de emoções:** notas associadas a uma de oito emoções, cada uma com cor e ícone próprios, e filtro por humor.
- **Histórico de humor:** humor predominante e distribuição ao longo do tempo.
- **Hábitos:** atividades diárias com contador de sequência e visão das pendências do dia.
- **Agenda:** calendário mensal com o humor de cada dia (com o horário em que foi registrado), hábitos concluídos e compromissos, que podem ser reordenados arrastando.
- **Controle de água:** garrafas por dia em relação a uma meta configurável, mostradas numa garrafa que enche.
- **Grupos e listas compartilhadas:** códigos de convite, várias listas por grupo, itens que reiniciam todo dia sem perder o histórico e um registro por lista de quem concluiu o quê e quando.
- **Contas:** cadastro, login e recuperação de senha por e-mail.
- **Bilíngue e responsivo:** inglês e pt-BR com datas adequadas a cada idioma (MM/DD/YYYY e DD/MM/YYYY), de celular a desktop.

## Arquitetura

```mermaid
flowchart LR
    B[Navegador] --> N["nginx :8420<br/>arquivos estáticos, limite de tentativas,<br/>cabeçalhos de segurança"]
    N -->|/api/*| A["API Spring Boot :8421"]
    A --> P[("PostgreSQL 16")]
    A -.->|SMTP| M[Servidor de e-mail]
```

O nginx é a única porta de entrada: serve o frontend e encaminha `/api` ao backend, que nunca é publicado no host. O PostgreSQL fica preso a `127.0.0.1`, apenas para administração local.

| Camada | Tecnologias |
|---|---|
| Backend | Java 17, Spring Boot 3.4, Spring Data JPA, Bean Validation |
| Autenticação | JWT (JJWT), BCrypt |
| Banco de dados | PostgreSQL 16 |
| Frontend | Vue 2 (sem build), Bootstrap 5, Bootstrap Icons, tudo servido localmente em `frontend/vendor/` |
| Infraestrutura | Docker Compose, nginx |
| Testes / CI | JUnit 5 + MockMvc com H2, GitHub Actions |

## Notas de engenharia

**Autorização.** A identidade vem apenas do JWT. Os controllers nunca confiam em um `userId` enviado pelo cliente: rotas `/user/{id}` respondem 403 para outra pessoa, recursos de outro usuário respondem 404 e operações em grupos e listas exigem ser membro (ou dono, para alterar). Isso é coberto por testes de integração que colocam dois usuários um contra o outro.

**Entrada e abuso.** Todo corpo de requisição é validado (tamanhos, formato do e-mail, senhas de 8 a 72 caracteres) e os e-mails são normalizados para que a diferença entre maiúsculas e minúsculas não duplique contas. O nginx limita por IP as tentativas de login, cadastro, recuperação de senha e entrada em grupo, e a API bloqueia temporariamente um e-mail após cinco logins errados. Um tratador global converte erros em status HTTP corretos, sem expor detalhes internos.

**Endurecimento.** A aplicação não inicia sem um `JWT_SECRET` forte. O nginx envia Content-Security-Policy, `X-Frame-Options`, `X-Content-Type-Options`, `Referrer-Policy` e `Permissions-Policy`. O container do backend roda sem privilégios de root e todos os serviços reiniciam automaticamente.

**Frontend sem toolchain.** As páginas são HTML puro com templates Vue 2. A internacionalização é um módulo próprio e pequeno (dicionários, atributos `data-i18n` e um helper `$t` no Vue) em vez de uma biblioteca. A esfera giratória de rostos da landing page é desenhada com JavaScript puro: pontos distribuídos numa esfera, projetados em 2D, com física de molas que reage ao mouse e ao toque.

**Decisões e limites.** O Vue 2 compila os templates no navegador, então a CSP precisa de `'unsafe-eval'`. O JWT fica no `localStorage`. O esquema do banco é gerido pelo Hibernate (`ddl-auto=update`) e não por migrações.

## Como começar

Requisito: Docker com Compose.

```bash
cp .env.example .env      # depois edite os valores (veja abaixo)
docker compose up -d --build
```

Acesse `http://localhost:8420`. Na primeira execução, as emoções padrão são inseridas automaticamente.

| Variável | Para que serve |
|---|---|
| `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Credenciais do PostgreSQL (sem valores padrão no código) |
| `JWT_SECRET` | Obrigatório, no mínimo 32 caracteres aleatórios (`openssl rand -base64 48`) |
| `JWT_EXPIRATION_MS` | Validade do token, 24 h por padrão |
| `JWT_REMEMBER_EXPIRATION_MS` | Validade do token com "Lembrar de mim" marcado, 30 dias por padrão |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP da recuperação de senha (sem eles o e-mail não é enviado) |
| `FRONTEND_URL` | URL pública usada nos links enviados por e-mail |
| `APP_TIMEZONE` | Fuso que define o "hoje" de atividades e listas, `America/Sao_Paulo` por padrão |

Comandos úteis:

```bash
docker compose logs -f backend            # aguarde "Started MoodboardApplication"
docker compose up -d --build frontend     # depois de editar arquivos em frontend/
docker compose down                       # derruba os serviços, mantém os dados
docker compose down -v                    # derruba e apaga o volume do banco
./scripts/backup.sh                       # pg_dump compactado com retenção (veja o cabeçalho do script para o cron)
```

### Testes

```bash
cd backend/moodboard
mvn test
```

A suíte roda contra um H2 em memória, então não precisa de nenhum serviço ativo, e também executa a cada push pelo GitHub Actions.

### Backend fora do Docker

```bash
docker compose up -d postgres
set -a; source .env; set +a
export DB_URL=jdbc:postgresql://localhost:5433/$DB_NAME
cd backend/moodboard && mvn spring-boot:run     # escuta em :8081, a menos que SERVER_PORT esteja definido
```

## Visão geral da API

Todas as rotas, exceto as de conta, exigem `Authorization: Bearer <token>`.

| Recurso | Rotas |
|---|---|
| Usuários | `POST /api/users/{register,login,forgot-password,reset-password}` |
| Notas | `POST /api/notes`, `GET /api/notes/user/{id}`, `GET\|PUT\|DELETE /api/notes/{id}` |
| Emoções | `GET /api/moods`, `GET /api/moods/user/{id}?year=&month=` |
| Hábitos | `GET /api/activities/user/{id}`, `POST /api/activities`, `DELETE /api/activities/{id}`, `POST /api/activities/{id}/complete`, `DELETE /api/activities/{id}/complete/today`, `GET /api/activities/user/{id}/{streak,completions}` |
| Agenda | `GET /api/events/user/{id}?year=&month=`, `POST /api/events`, `PUT\|DELETE /api/events/{id}`, `PUT /api/events/reorder` |
| Água | `GET /api/water/user/{id}`, `POST /api/water/{increment,decrement}`, `GET /api/water/user/{id}/history` |
| Grupos | `GET /api/groups/user/{id}`, `POST /api/groups`, `POST /api/groups/join`, `GET\|PUT\|DELETE /api/groups/{id}`, `GET /api/groups/{id}/members`, `DELETE /api/groups/{id}/members/{userId}` |
| Listas compartilhadas | `GET /api/shared-lists/group/{id}`, `POST /api/shared-lists`, `GET\|PUT\|DELETE /api/shared-lists/{id}`, `GET /api/shared-lists/{id}/{items,history}`, `POST /api/shared-lists/items`, `PUT\|DELETE /api/shared-lists/items/{id}`, `POST\|DELETE /api/shared-lists/items/{id}/complete[/today]` |

## Estrutura do projeto

```text
backend/moodboard/            API Spring Boot (controller / service / repository / model / dto)
  src/test/                   testes de integração (acesso, validação, bloqueio de login)
frontend/
  index.html                  landing page
  screen/                     uma página HTML por funcionalidade
  scripts/                    um script por página, mais i18n.js, lang/{en,pt}.js e sidebar.js
  style/index.css             estilos compartilhados
  vendor/                     Vue, Bootstrap, ícones, SortableJS (servidos localmente)
  nginx.conf                  proxy, limite de tentativas e cabeçalhos de segurança
scripts/backup.sh             backup do banco
docker-compose.yml
.github/workflows/ci.yml      testes e build das imagens a cada push
```

## Licença

MIT. Veja o arquivo [LICENSE](LICENSE).

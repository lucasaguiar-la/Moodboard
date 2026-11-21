<p align="left">
  <img src="./frontend/images/logo/logo/png/moodboard-horizontal-colorido-600.png" alt="Moodboard" width="300">
</p>

# Moodboard

Moodboard é uma aplicação fullstack de registro e acompanhamento de emoções e rotina. Permite registrar anotações diárias associadas a um estado de humor, acompanhar padrões emocionais ao longo do tempo, manter hábitos com sequência de dias consecutivos, organizar compromissos num calendário e controlar a ingestão diária de água, tudo em um só lugar.

## Preview

<div style="max-width: 700px; overflow: hidden;">
  <img src="./frontend/images/homepage-preview.png" alt="Página inicial do Moodboard" style="width: 100%; height: auto;">
</div>

## Tecnologias

- **Backend:** Java 17, Spring Boot 3.4, Spring Data JPA
- **Frontend:** Vue.js 2 (via CDN, sem build step), Bootstrap 5, Bootstrap Icons
- **Banco de dados:** PostgreSQL 16
- **Autenticação:** JWT (JJWT), BCrypt para hash de senha
- **E-mail:** Spring Mail (SMTP), usado no fluxo de recuperação de senha
- **Infraestrutura:** Docker, Docker Compose, nginx (proxy reverso e servidor de arquivos estáticos)

## Funcionalidades

- Cadastro, login e recuperação de senha por e-mail com token temporário
- Mural de emoções: anotações diárias associadas a uma de 8 emoções (feliz, amor, calma, surpresa, neutralidade, ansiedade, tristeza, raiva), cada uma com uma cor baseada em teoria das cores, legenda visual e filtro por humor
- Histórico de humor com cards coloridos por emoção, humor predominante e distribuição de humor no período
- Dashboard de hábitos: cadastro de atividades diárias, sequência de dias consecutivos ("Constância"), pendências do dia e total de hábitos cadastrados
- Agenda com calendário mensal, mostrando humor do dia, compromissos e dias em que a sequência de hábitos foi mantida
- Controle de hidratação: registro de garrafas bebidas no dia, meta diária configurável (em litros ou garrafas) e visualização em uma garrafa que enche conforme a meta é atingida
- Grupos com listas de tarefas compartilhadas: criação de grupos com código de convite, N listas por grupo, itens com conclusão diária (reset implícito, sem apagar histórico) e uma página de histórico por lista mostrando quem concluiu cada item, em que data e horário
- Interface em português e inglês, com seletor de idioma (a escolha fica salva no navegador e o e-mail de recuperação de senha sai no idioma escolhido)
- Navegação por barra lateral fixa no desktop (expande ao passar o mouse) e menu colapsável no mobile
- Interface responsiva, testada em telas de smartphone, tablet e desktop

## Arquitetura

```
Navegador
  |
  v
nginx : 8420 (host)
  |-- /* ---------> arquivos estáticos (HTML, JS, CSS)
  |-- /api/* -----> backend : 8421 (interno)
                        |
                        v
                   PostgreSQL : 5432 (interno)
                   exposto em 5433 no host para acesso administrativo
```

O backend nunca é exposto diretamente ao host: todo o tráfego passa pelo nginx.

## Estrutura do projeto

```text
Moodboard/
├── backend/
│   └── moodboard/
│       ├── Dockerfile
│       ├── pom.xml
│       └── src/main/java/com/moodboard/app/
│           ├── controller/       # endpoints REST
│           ├── database/         # seed inicial de emoções
│           ├── dto/              # objetos de request e response
│           ├── filter/           # validação de JWT
│           ├── model/            # entidades JPA
│           ├── repository/       # interfaces Spring Data
│           ├── service/          # regras de negócio
│           └── util/             # geração e validação de token
├── frontend/
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── index.html                # landing page
│   ├── images/
│   ├── style/
│   │   └── index.css             # estilos compartilhados por todas as páginas
│   ├── screen/
│   │   ├── login.html
│   │   ├── register.html
│   │   ├── forgot-password.html
│   │   ├── reset-password.html
│   │   ├── notes.html            # mural de emoções
│   │   ├── mood-history.html     # histórico de humor
│   │   ├── dashboard.html        # hábitos e sequência de dias
│   │   ├── agenda.html           # calendário
│   │   ├── water.html            # controle de hidratação
│   │   ├── groups.html           # grupos do usuário
│   │   ├── group.html            # detalhe do grupo (membros e listas)
│   │   ├── shared-list.html      # checklist da lista compartilhada
│   │   └── shared-list-history.html  # histórico de conclusões da lista
│   └── scripts/
│       ├── sidebar.js            # navegação compartilhada (injetada em todas as páginas autenticadas)
│       ├── mood-colors.js        # paleta de cores por emoção (compartilhada)
│       └── ...                   # um script por página, mesmo nome do HTML
├── docker-compose.yml
├── .env.example              # modelo das variáveis de ambiente (copie para .env)
├── scripts/backup.sh         # backup do banco
└── .github/workflows/ci.yml  # testes e build a cada push
```

## Configuração

Copie o arquivo de exemplo e preencha os valores:

```bash
cp .env.example .env
```

O `.env.example` documenta todas as variáveis (banco, JWT, e-mail e URL pública). Pontos importantes:

- `JWT_SECRET` é **obrigatório** e precisa ter no mínimo 32 caracteres aleatórios (`openssl rand -base64 48`). A aplicação se recusa a iniciar com um segredo ausente ou fraco. O token expira em 24 h (`JWT_EXPIRATION_MS`).
- `DB_PASSWORD` deve ser uma senha forte e única. Não há senha padrão no código.
- As variáveis `MAIL_*` alimentam o envio do e-mail de recuperação de senha; **sem elas o envio não funciona**. Para testes, um serviço como Mailtrap ou Ethereal evita disparar e-mails reais.
- O Postgres fica acessível apenas em `127.0.0.1:5433` (administração local). Não exponha a porta do banco à internet.

## Como executar

### Via Docker (recomendado)

Sobe todos os serviços com um único comando. O nginx serve o frontend na porta 8420 e encaminha as requisições de API para o backend.

```bash
docker compose up -d --build
```

Acompanhe os logs até a mensagem `Started MoodboardApplication`:

```bash
docker compose logs -f backend
```

Acesse: `http://localhost:8420`

Na primeira execução, as emoções padrão são inseridas automaticamente no banco.

```bash
# Derrubar os serviços mantendo os dados do banco
docker compose down

# Derrubar e apagar o volume do banco (dados perdidos)
docker compose down -v

# Rebuild de um serviço específico
docker compose up -d --build backend
```

### Desenvolvimento local

**Backend:**

```bash
cd backend/moodboard
./mvnw spring-boot:run
```

**Frontend:**

O frontend não tem build step, é servido como arquivos estáticos. Para desenvolvimento local, basta um servidor HTTP simples apontando para a pasta `frontend/`:

```bash
cd frontend
python -m http.server 8888
```

## Endpoints principais da API

Todos os endpoints, exceto os de autenticação, exigem o header:

```
Authorization: Bearer <token>
```

| Recurso | Endpoints |
|---|---|
| Usuários | `POST /api/users/register`, `POST /api/users/login`, `POST /api/users/forgot-password`, `POST /api/users/reset-password` |
| Notas | `POST/GET/PUT/DELETE /api/notes`, `GET /api/notes/user/{userId}` |
| Emoções | `GET /api/moods`, `GET /api/moods/user/{userId}?year=&month=` |
| Hábitos | `GET/POST/DELETE /api/activities`, `POST /api/activities/{id}/complete`, `GET /api/activities/user/{userId}/streak`, `GET /api/activities/user/{userId}/completed-dates?year=&month=` |
| Agenda | `GET/POST/PUT/DELETE /api/events`, `GET /api/events/user/{userId}?year=&month=` |
| Água | `GET /api/water/user/{userId}`, `POST /api/water/increment`, `POST /api/water/decrement`, `GET /api/water/user/{userId}/history` |
| Grupos | `GET /api/groups/user/{userId}`, `GET /api/groups/{groupId}`, `POST /api/groups`, `POST /api/groups/join`, `GET /api/groups/{groupId}/members` |
| Listas compartilhadas | `GET /api/shared-lists/group/{groupId}`, `POST /api/shared-lists`, `GET /api/shared-lists/{listId}/items`, `POST /api/shared-lists/items`, `DELETE /api/shared-lists/items/{itemId}`, `POST /api/shared-lists/items/{itemId}/complete`, `DELETE /api/shared-lists/items/{itemId}/complete/today`, `GET /api/shared-lists/{listId}/history` |

## Segurança

- **Autorização:** cada requisição usa o usuário do token JWT; o `userId` enviado pelo cliente é ignorado. Rotas `/user/{id}` respondem 403 para outro usuário, e recursos de outra pessoa (notas, eventos, atividades) respondem 404. Grupos e listas exigem ser membro (ou dono, para alterar/excluir).
- **Validação:** todos os corpos de requisição são validados (tamanhos máximos, e-mail válido, senha de 8 a 72 caracteres); o e-mail é normalizado e único sem distinção de maiúsculas/minúsculas.
- **Força bruta:** o nginx limita tentativas em login, cadastro, recuperação de senha e entrada em grupo (HTTP 429), e o backend bloqueia temporariamente um e-mail após 5 falhas de login seguidas. O limite usa o IP real do cliente via `CF-Connecting-IP` (faixas do Cloudflare e redes privadas em `frontend/cloudflare-realip.inc`; atualize as faixas do Cloudflare de tempos em tempos).
- **Cabeçalhos:** CSP, `X-Frame-Options`, `X-Content-Type-Options`, `Referrer-Policy` e `Permissions-Policy` no nginx. As bibliotecas (Vue, Bootstrap, ícones, SortableJS) são servidas localmente em `frontend/vendor/`, sem CDN. Limitação conhecida: o Vue 2 compila os templates no navegador e exige `'unsafe-eval'` na CSP.
- **Containers:** backend sem root, reinício automático, banco só em `127.0.0.1`.
- **Limitações conhecidas / próximos passos:** o token fica em `localStorage` (um cookie HttpOnly com refresh/revogação é o próximo passo), o esquema é gerido por `ddl-auto=update` (migrar para Flyway) e ainda não há verificação de e-mail nem 2FA.

## Operação

```bash
./scripts/backup.sh          # backup do banco (pg_dump compactado) em ~/moodboard-backups, mantendo os 14 mais recentes
```

Agende o backup com cron (exemplo no cabeçalho do script). Os testes rodam com `cd backend/moodboard && mvn test` (banco H2 em memória) e a cada push no GitHub Actions (`.github/workflows/ci.yml`).

## Backlog

Funcionalidades planejadas para os próximos ciclos, ainda não implementadas:

- Compartilhar histórico de humor entre membros de um grupo (só a emoção/cor, nunca o conteúdo da nota).
- Compartilhar a constância (sequência de dias) de hábitos entre membros de um grupo (só o número, sem nomes ou quantidade de atividades).
- Compartilhar meta e quantidade de água entre membros de um grupo — requer migrar a meta diária (hoje só em `localStorage`) para um campo persistido no backend.
- Aviso in-app de "beba mais água" entre membros de um grupo, limitado a 1 notificação por dia por destinatário.

## Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](./LICENSE) para mais detalhes.

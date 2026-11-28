# News Hub

Редакционный новостной портал: лента статей с категориями и статусами публикации, поиск по заголовку/аннотации/автору, пагинация, карточки «featured», редакторский workflow (DRAFT → PUBLISHED → ARCHIVED) и статистика по категориям.

**Стек:** Vue 3 · TypeScript · Pinia · Vite (frontend) + Java 17 · Spring Boot 3.3 · Spring Data JPA · REST (backend). БД: H2 (dev) либо PostgreSQL + Flyway (profile `postgres`).

**Архитектура backend:** слои controller → service (interface + Impl) → repository, DTO-records + Bean Validation, маппер, глобальная обработка ошибок (единый JSON `ApiError`), пагинация/сортировка/поиск (`PageResponse<T>` + `Pageable`), документация OpenAPI (Swagger UI), **Spring Security + JWT** (роли ADMIN / EDITOR / READER).

**Frontend концепт:** редакционный/журнальный лейаут — крупные обложки, featured-блок, ленты по рубрикам, страница чтения статьи.

## Авторизация

Все эндпоинты `/api/articles/**` защищены JWT. Чтение (`GET`) доступно любому вошедшему пользователю (READER, EDITOR, ADMIN); создание/редактирование (`POST`/`PUT`) — ролям **EDITOR** и **ADMIN**; удаление (`DELETE`) — только **ADMIN**.

Демо-аккаунты (создаются при старте):
- **admin / admin123** — ADMIN (полный доступ, включая удаление)
- **editor / editor123** — EDITOR (создание и редактирование статей)
- **reader / reader123** — READER (только просмотр)

Поток: `POST /api/auth/login { username, password }` → `{ token, username, role }`; токен шлётся в заголовке `Authorization: Bearer <token>`.

## API (кратко)

- `POST /api/auth/login` → `{ token, username, role }`
- `GET /api/articles?category=&status=&q=&page=0&size=12` → `PageResponse<ArticleResponse>` (`content[]`, `page`, `size`, `totalElements`, `totalPages`, `last`). Сортировка по умолчанию: `publishedAt desc nulls last`, затем `createdAt desc`.
- `GET /api/articles/{id}` → `ArticleResponse` (404 через `ApiError`, если не найдено)
- `POST /api/articles` → `ArticleResponse` 201 (EDITOR/ADMIN). Slug генерируется из заголовка.
- `PUT /api/articles/{id}` → `ArticleResponse` (EDITOR/ADMIN)
- `DELETE /api/articles/{id}` → 204 (ADMIN)
- `GET /api/articles/stats` → `{ total, published, drafts, byCategory: [{ category, count }] }`

`Category`: WORLD · TECH · BUSINESS · SPORTS · CULTURE · SCIENCE. `ArticleStatus`: DRAFT · PUBLISHED · ARCHIVED.

## Быстрый старт через Docker (всё одной командой) ⭐

Нужен только Docker-движок — подойдёт **OrbStack** (drop-in замена Docker Desktop).
```bash
cd news-hub
docker compose up --build
```
Поднимутся **PostgreSQL + backend + frontend**. Открой **http://localhost:8093** и войди (`admin / admin123`, `editor / editor123` или `reader / reader123`).
- Frontend (nginx): http://localhost:8093
- Backend API / Swagger: http://localhost:8084/swagger-ui.html
- PostgreSQL: host-порт **5435** (внутри сети контейнеров — 5432), БД `news_hub`.
- Остановить: `docker compose down` (добавь `-v`, чтобы стереть данные БД).

## Запуск вручную (dev)

Нужны **JDK 17+**, **Node 18+** и **Maven** (или открой `backend` в IntelliJ IDEA). Открой два терминала.

### 1. Backend (Spring Boot, порт 8084)

**Вариант A — без БД (dev, in-memory H2):**
```bash
cd news-hub/backend
mvn spring-boot:run
```
По умолчанию активен профиль `dev`: H2 в памяти, данные засеиваются автоматически (`DataSeeder`).
- REST API: http://localhost:8084/api/articles
- Swagger UI: http://localhost:8084/swagger-ui.html
- H2-консоль: http://localhost:8084/h2-console

**Вариант B — PostgreSQL + Flyway (профиль `postgres`):**
```bash
# 1) поднять Postgres в контейнере (из папки news-hub)
cd news-hub
docker compose up -d db                    # контейнер news-postgres на host-порту 5435

# 2) запустить backend на профиле postgres (из папки backend)
cd backend
SPRING_PROFILES_ACTIVE=postgres mvn spring-boot:run
```
Flyway сам создаст схему и засеет данные (`src/main/resources/db/migration`: `V1__schema.sql`, `V2__seed_articles.sql`, `V3__seed_users.sql`). Остановить БД: `docker compose down` (добавь `-v`, чтобы стереть том с данными).

> Параметры подключения можно переопределить переменными окружения: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`.

### 2. Frontend (Vite dev-server, порт 5176)
```bash
cd news-hub/frontend
npm install
npm run dev
```
Открой http://localhost:5176 — Vite проксирует `/api` на бэкенд (8084).

## Тесты
```bash
cd backend && mvn test
```
- `ArticleServiceImplTest` — модульные тесты бизнес-логики (Mockito): генерация slug, отметка `publishedAt`, агрегаты статистики.
- `ArticleControllerTest` — MockMvc + Spring Security (401/403/201/валидация, роли READER/EDITOR/ADMIN).
- `PostgresIntegrationTest` — интеграционный на **реальном PostgreSQL** через Testcontainers (проверяет Flyway-миграции и сид). Требует запущенного Docker (OrbStack).

## CI
`.github/workflows/ci-news.yml` — на каждый push/PR гоняет тесты бэкенда (`mvn -f backend/pom.xml verify`, с Docker для Testcontainers) и сборку фронтенда (`npm ci && npm run build`).

## Сборка production
```bash
cd backend  && mvn clean package     # jar в target/
cd frontend && npm run build         # статика в dist/
```

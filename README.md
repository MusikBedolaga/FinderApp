# Finder (MVP)

Монорепозиторий платформы знакомств: микросервисы на **Spring Boot 3 (Java 17)**, фронт на **React (Vite)**, ML на **Python (FastAPI, scikit-learn)**. В репозитории **нет** C# / .NET / `.csproj` / `.sln`.

Инфраструктура: **Docker Compose**, **PostgreSQL**, **MongoDB**, **Redis**, **Kafka** (+ ZooKeeper), **API Gateway**.

## Структура

| Каталог | Описание |
|---------|----------|
| `backend/finder-common` | Формат `ApiResponse`, исключения, контракты |
| `backend/api-gateway` | Spring Cloud Gateway: маршрутизация, CORS, JWT, `X-User-Id` / `X-User-Role`, rate limit (Redis, профиль `docker`) |
| `backend/auth-service` | Регистрация, **JWT (access)**, refresh в Redis, `user.registered` → Kafka |
| `backend/profile-service` | Профили MongoDB, `user.registered` → читает, `profile.updated` → пишет |
| `backend/match-service` | Свайпы/матчи PostgreSQL, `finder.match.created` при **взаимном лайке** |
| `backend/chat-service` | Чаты/сообщения MongoDB, **вызов ML до сохранения**, Kafka, WebSocket |
| `backend/notification-service` | Уведомления PG из Kafka |
| `backend/admin-service` | Админ: пользователи, модерация (часть сценариев) |
| `ml-service` | FastAPI: `/predict`, `POST /train`, `/health` → `models/toxic_model.joblib` |
| `frontend` | SPA: **только API Gateway** (`VITE_API_BASE` = gateway URL или в Docker **относительный** `/api` за nginx) |
| `infra` | `docker-compose.yml`, `init-postgres.sh` |
| `docs/events.md` | **Топики Kafka** и согласование с compose |

## Требования

- Docker 24+ и Docker Compose v2
- (Опционально) JDK 17, Maven 3.9+ — локальная сборка JAR

## Запуск (рекомендуется)

Из **корня** репозитория:

```bash
docker compose -f infra/docker-compose.yml up --build
```

Или:

```bash
cd infra
docker compose up --build
```

- Первый старт **ml-service** может обучить модель (том `../ml-service/models`); при большом `TRAIN_MAX_ROWS` это занимает время — **chat-service** ждёт **healthy** ML (см. `depends_on`).
- **UI:** http://localhost:3000 (nginx, `/api` и `/ws` → **api-gateway**)
- **API (только gateway):** http://localhost:8080  
- **Сводка OpenAPI (агрегатор):** http://localhost:8080/gateway-api-docs.html  
- Прямые порты сервисов (8081–8086) для отладки; в проде наружу только gateway.

### Встроенный админ

- Email: `admin@finder.local` / пароль: `Admin123!` (env `FINDER_BOOTSTRAP_*`)
- В JWT claim `role` = `ADMIN` для ` /api/admin/** `

## Поведение (проверки)

1. **JWT** выдаёт **auth-service** (`POST /api/auth/login`, `register`).
2. **Защищённые** эндпоинты: на **api-gateway** — JWT-фильтр (кроме публичных `POST` auth: register/login/refresh/forgot/reset/verify/logout); микросервисы дублируют OAuth2 Resource Server.
3. **chat-service** вызывает **ml-service** `POST /predict` **до** сохранения сообщения; при `ban` — `MESSAGE_BLOCKED`, без записи в Mongo.
4. **match-service** при **взаимном LIKE** создаёт запись матча и публикует **`finder.match.created`**.
5. **chat-service** подписан на **`finder.match.created`** и создаёт документ чата (`MatchCreatedListener`).

События Kafka — см. **`docs/events.md`**.

## Локальная разработка (без полного стека)

1. Поднять PostgreSQL, MongoDB, Redis, Kafka (см. `infra/init-postgres.sh`).
2. ML: `cd ml-service && pip install -r requirements.txt` → `uvicorn app.main:app --port 8000` или `POST /train` при наличии `data/labeled.csv`.
3. Бэкенд: `mvn -pl backend/auth-service -am package -DskipTests` и т.д., порты 8081–8086, **8080** — gateway.
4. Фронт: `cd frontend && npm install && npm run dev` — в `.env.development` **VITE_API_BASE=http://localhost:8080** (только gateway).

## Проверка health после Docker

```bash
./scripts/check-services.sh
```

(ожидает открытые порты 8080–8086 и 8000 на localhost)

## API (кратко)

- `POST /api/auth/register`, `login`, `refresh`, `GET /api/auth/me`
- Профили, лента, матчи, чаты, уведомления, админ — через **gateway** (`/api/...`).

Формат: `{ "success": true, "data": ... }` при успехе.

## Секреты

В Docker: `FINDER_JWT_SECRET` (общий для auth/gateway/…); только для non-prod.

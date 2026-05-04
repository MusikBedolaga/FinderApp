# События Kafka (Finder)

Топики создаются в `infra/docker-compose.yml` (job `finder-kafka-topics`) и должны совпадать с константами в сервисах.

| Топик | Создаёт | Потребители (основные) |
|--------|---------|------------------------|
| `user.registered` | auth-service (после регистрации) | profile-service, notification-service |
| `profile.updated` | profile-service (обновление профиля) | (подписки по мере развития) |
| `finder.swipe.created` | match-service (каждый свайп) | — (MVP, лог/аналитика) |
| `finder.match.created` | match-service (взаимный лайк) | **chat-service** (создание чата), notification-service |
| `finder.message.new` | chat-service (новое сообщение, превью уведомления) | notification-service |
| `finder.message.created` | chat-service (сообщение прошло ML) | notification-service |
| `finder.message.blocked` | chat-service (токсичность) | notification-service, **admin-service** (лог в PostgreSQL) |

## Инварианты

- `finder.match.created` — JSON с `matchId`, `userA`, `userB` (см. `MatchEventPayload` / `MatchEventPayloadDto`).
- `chat-service` **не** создаёт чат в HTTP при матче, а по событию `finder.match.created` (`MatchCreatedListener`).
- `send` в chat вызывает **ml-service** `/predict` до записи в MongoDB.

## Имена в коде

- `backend/match-service/.../Topics.java` — `MATCH_CREATED`, `SWIPE_CREATED`
- `backend/chat-service/.../Topics.java` — `MATCH_CREATED`, `MESSAGE_*`
- `backend/notification-service/.../Topics.java` — слушают match/message/user

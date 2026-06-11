# Мастер-классы

Видеоуроки по вязанию, оригами и рисованию. Видео подбираются из Rutube и отображаются через iframe.

## Запуск

**Требования:** Docker

```bash
cp .env.example .env      # секреты уже заполнены для демо
docker compose up --build
```

Первый запуск занимает 5–10 минут (Maven скачивает зависимости).

| | |
|---|---|
| Сайт | http://localhost:8080 |
| Swagger | http://localhost:8080/swagger-ui |
| Health | http://localhost:8080/actuator/health |

## Демо-аккаунты

| Email | Пароль | Роль |
|---|---|---|
| `demo@example.com` | `demo123` | Пользователь |
| `admin@example.com` | `admin123` | Админ (CRUD уроков) |

На сайте есть кнопка быстрого демо-входа.

## Секреты

Все секреты хранятся в `.env` (не попадает в git — добавлен в `.gitignore`).  
Для продакшена замените значения в `.env`:

```
POSTGRES_PASSWORD=  # пароль базы данных
JWT_SECRET=         # минимум 32 символа
```

## База данных

PostgreSQL поднимается автоматически через Docker. Схема накатывается Flyway при старте — ручное создание таблиц не нужно.

Подключение через DBeaver: `localhost:5432`, база `masterclass`, пользователь `masterclass`, пароль из `POSTGRES_PASSWORD` в `.env`.

## API

Префикс `/api`. Защищённые эндпоинты требуют заголовок `Authorization: Bearer <token>`.

| Метод | Путь | Доступ | Статус |
|---|---|---|---|
| POST | `/auth/register` | все | 201 |
| POST | `/auth/login` | все | 200 |
| GET | `/auth/me` | авторизован | 200 / 401 |
| GET | `/home` | все | 200 |
| GET | `/categories` | все | 200 |
| GET | `/categories/{code}/lessons` | все | 200 |
| GET | `/lessons/search?product=` | все | 200 / 400 |
| GET | `/lessons/{id}` | все | 200 / 404 |
| POST | `/lessons` | ADMIN | 201 / 403 |
| PUT | `/lessons/{id}` | ADMIN | 200 / 404 |
| DELETE | `/lessons/{id}` | ADMIN | 204 / 404 |
| GET | `/favorites` | авторизован | 200 / 401 |
| POST | `/favorites` | авторизован | 201 / 401 |
| DELETE | `/favorites/{lessonId}` | авторизован | 204 / 401 |

Ошибки возвращаются в формате:
```json
{"timestamp":"...","status":400,"error":"Bad Request","message":"..."}
```

## Тесты

```bash
mvn test
```

- 4 unit-теста: `LessonServiceTest`, `FavoriteServiceTest`, `AuthServiceValidationTest`, `RutubeSearchJsonParserTest`
- 3 интеграционных теста с Testcontainers: `AuthIntegrationTest`, `LessonIntegrationTest`, `FavoriteIntegrationTest`

Postman-коллекция: `postman/MasterClass.postman_collection.json`

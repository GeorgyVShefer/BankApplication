## Bank Cards REST API

REST API для управления пользователями, картами и переводами. JWT-аутентификация, роли (ADMIN/USER), CRUD, поиск, переводы.

### Запуск локально
- Требования: Java 17+, Maven 3.9+
- БД: PostgreSQL 16 (по умолчанию `bank:bank@localhost:5432/bank`)
- Команды:
```
mvn clean package
java -jar target/BankCards-0.0.1-SNAPSHOT.jar
```
Swagger UI: `http://localhost:8080/swagger-ui.html`

### Запуск в Docker
```
docker compose up -d --build
```
Переменные окружения приложения задаются в `docker-compose.yml`.

### Конфигурация
- `src/main/resources/application.yml`: datasource, Liquibase, Swagger, JWT, CORS
- CORS: параметры `app.cors.*` можно переопределить через переменные окружения `CORS_*`

### Аутентификация
- Вход: `POST /api/auth/login` с `{username, password}` -> `token`
- Используйте заголовок `Authorization: Bearer <token>`

### Основные эндпоинты
- `/api/users/**` — только ADMIN
- `/api/cards/**` — ADMIN/USER (создание — ADMIN)
- `/api/transactions/**` — ADMIN/USER

### Обработка ошибок
Централизованный обработчик `GlobalExceptionHandler` возвращает формат:
```
{
  "timestamp": "2025-08-12T10:00:00",
  "status": 400,
  "error": "Некорректный запрос",
  "message": "Описание ошибки",
  "path": "/api/...",
  "fieldErrors": {"field": "reason"}
}
```

### Тесты
- Юнит-тесты сервисов: `CardServiceImplTest`, `TransactionServiceImplTest`, `UserServiceImplTest`
- Запуск: `mvn test`

### Миграции БД
- Liquibase: `src/main/resources/db/migration` (`changelog.yaml` и `changes/*`)

### Технологии
- Spring Boot, Spring Security (JWT), Spring Data JPA, Liquibase, PostgreSQL
- MapStruct, Lombok, Swagger/OpenAPI

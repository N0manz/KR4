# Контрольная работа №4 — Технологии разработки серверных приложений

Задания КР4 (изначально на FastAPI) выполнены на **Java 21 + Spring Boot 3.5**.
Соответствие технологий:

| Из задания (Python/FastAPI) | В этом проекте (Java/Spring)            |
|-----------------------------|------------------------------------------|
| FastAPI                     | Spring Web (Spring MVC)                  |
| SQLAlchemy                  | Spring Data JPA / Hibernate              |
| Alembic (миграции БД)       | **Liquibase**                            |
| Pydantic (валидация)        | Bean Validation (`jakarta.validation`)   |
| `@app.exception_handler`    | **`@RestControllerAdvice`** (`GlobalExceptionHandler`) |
| SQLite                      | H2 (файловая БД)                         |
| pytest                      | **JUnit 5**                              |
| unittest.mock               | **Mockito**                              |
| pytest-asyncio / httpx      | MockMvc async dispatch + **Awaitility**  |
| Faker                       | datafaker                                |

## Требования

- JDK 21
- Maven (можно использовать встроенный `mvnw` / `mvnw.cmd`)

## Установка и запуск

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Приложение поднимается на `http://localhost:8080`.
H2-консоль: `http://localhost:8080/h2-console`
(JDBC URL `jdbc:h2:file:./data/kr4db`, пользователь `sa`, без пароля).

При первом запуске Liquibase автоматически применяет миграции и создаёт
таблицу `product` с двумя записями.

## Проверка функциональности

### Задание 9.1 — миграции БД (Liquibase)

Миграции лежат в `src/main/resources/db/changelog/`:

- `001-create-product.xml` — создаёт таблицу `product` (`id`, `title`, `price`,
  `count`) и добавляет 2 записи;
- `002-add-product-description.xml` — добавляет колонку `description` (`NOT NULL`).

```bash
curl http://localhost:8080/products
curl http://localhost:8080/products/1
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{"title":"USB Hub","price":790.00,"count":5,"description":"4-port hub"}'
```

### Задание 10.1 — пользовательская обработка ошибок

Кастомные исключения `CustomExceptionA` (409) и `CustomExceptionB` (404)
обрабатываются в `GlobalExceptionHandler` и возвращают единый формат ошибки.

```bash
# CustomExceptionA -> 409
curl "http://localhost:8080/demo/exception-a?balance=10&amount=100"
# CustomExceptionB -> 404
curl http://localhost:8080/demo/exception-b/999
```

### Задание 10.2 — валидация данных запроса

`POST /users` принимает JSON и валидирует его (Bean Validation).
Ошибки валидации возвращаются как `422` с перечнем проблем.

```bash
# Невалидные данные -> 422
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"username":"","age":15,"email":"bad","password":"short"}'
```

### Задания 11.1 / 11.2 — три эндпоинта и тесты

- `POST   /users`      — регистрация пользователя (асинхронно, 201)
- `GET    /users/{id}` — получение пользователя (200 / 404)
- `DELETE /users/{id}` — удаление пользователя (204 / 404)

```bash
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","age":25,"email":"alice@example.com","password":"password1"}'
curl http://localhost:8080/users/1
curl -X DELETE http://localhost:8080/users/1
```

## Тестирование

```bash
mvnw.cmd test        # Windows
./mvnw test          # Linux / macOS
```

Тесты (`src/test/java`) используют **JUnit 5**, **Mockito** и **Awaitility**:

| Файл                       | Что проверяет                                              |
|----------------------------|------------------------------------------------------------|
| `ProductMigrationTest`     | задание 9.1 — миграции Liquibase применились               |
| `DemoControllerTest`       | задание 10.1 — кастомные исключения и их обработчики        |
| `UserValidationTest`       | задание 10.2 — валидация запроса и формат ошибок           |
| `UserServiceTest`          | задание 11.1 — unit-тесты сервиса с моками (Mockito)        |
| `UserServiceAsyncTest`     | задание 11.2 — асинхронная регистрация (Awaitility)        |
| `UserControllerAsyncTest`  | задание 11.2 — асинхронные тесты всех трёх эндпоинтов      |

Тесты выполняются на in-memory БД H2 и не оставляют файлов.

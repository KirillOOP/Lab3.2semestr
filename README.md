# Password Manager — Лабораторна робота 03 (REST API на Spring Boot)

## Опис проекту

REST-сервіс для зберігання та управління паролями, реалізований за архітектурою **MVC** на основі **Spring Boot 3**. Проект демонструє повний стек розробки: контролер → сервіс → репозиторій, з валідацією вхідних даних, шифруванням паролів (BCrypt), обробкою виключень та юніт/інтеграційним тестуванням.

---

## Технологічний стек

| Компонент | Технологія |
|-----------|-----------|
| Фреймворк | Spring Boot 3.2 |
| Мова | Java 17 |
| Шар даних | Spring Data JPA + H2 (in-memory) |
| Безпека | Spring Security (HTTP Basic + BCrypt) |
| Валідація | Jakarta Bean Validation |
| Тестування | JUnit 5, Mockito, MockMvc |
| Складання | Maven |

---

## Структура проекту

```
password-manager/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/lab/passwordmanager/
    │   │   ├── Application.java              ← Точка входу (@SpringBootApplication)
    │   │   ├── model/
    │   │   │   └── Password.java             ← JPA-сутність
    │   │   ├── dto/
    │   │   │   ├── PasswordRequest.java      ← DTO для вхідних запитів
    │   │   │   └── ErrorResponse.java        ← DTO для відповідей з помилками
    │   │   ├── repository/
    │   │   │   └── PasswordRepository.java   ← Spring Data JPA репозиторій
    │   │   ├── service/
    │   │   │   └── PasswordService.java      ← Бізнес-логіка (шифрування, CRUD)
    │   │   ├── controller/
    │   │   │   └── PasswordController.java   ← REST-контролер (@RestController)
    │   │   ├── exception/
    │   │   │   ├── PasswordNotFoundException.java
    │   │   │   └── GlobalExceptionHandler.java ← @RestControllerAdvice
    │   │   └── config/
    │   │       └── SecurityConfig.java       ← Spring Security конфігурація
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/lab/passwordmanager/
            ├── controller/
            │   └── PasswordControllerTest.java   ← @WebMvcTest
            ├── service/
            │   └── PasswordServiceTest.java      ← @ExtendWith(MockitoExtension)
            ├── repository/
            │   └── PasswordRepositoryTest.java   ← @DataJpaTest
            └── PasswordManagerIntegrationTest.java ← @SpringBootTest
```

---

## REST API

Базова URL: `http://localhost:8080/api/passwords`

Автентифікація: **HTTP Basic** → логін `admin`, пароль `admin123`

| Метод | URL | Опис | Код відповіді |
|-------|-----|------|---------------|
| GET | `/api/passwords` | Список усіх записів | 200 |
| GET | `/api/passwords/{id}` | Отримати запис за ID | 200 / 404 |
| GET | `/api/passwords/search?q=...` | Пошук за username | 200 |
| POST | `/api/passwords` | Створити новий запис | 201 |
| PUT | `/api/passwords/{id}` | Оновити запис | 200 / 404 |
| DELETE | `/api/passwords/{id}` | Видалити запис | 204 / 404 |

### Тіло запиту (POST / PUT)

```json
{
  "service": "gmail",
  "username": "user@gmail.com",
  "password": "mySecret123",
  "notes": "Робочий акаунт"
}
```

### Приклад відповіді

```json
{
  "id": 1,
  "service": "gmail",
  "username": "user@gmail.com",
  "password": "$2a$10$...hashed...",
  "notes": "Робочий акаунт"
}
```

---

## Запуск проекту

### Передумови

- Java 17+
- Maven 3.8+

### Команди

```bash
# Склонувати / перейти до теки
cd password-manager

# Збирання та запуск тестів
mvn clean test

# Запуск програми
mvn spring-boot:run
```

Після запуску:
- API доступний на `http://localhost:8080`
- H2 консоль: `http://localhost:8080/h2-console`  
  (JDBC URL: `jdbc:h2:mem:passworddb`, User: `sa`, Password: пусто)

---

## Архітектурні рівні (MVC)

```
HTTP Request
     │
     ▼
┌─────────────────────────────┐
│  PasswordController         │  ← Шар контролерів
│  @RestController            │    Обробка HTTP, маршрутизація,
│  @RequestMapping            │    серіалізація JSON
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│  PasswordService            │  ← Сервісний шар
│  @Service                   │    Бізнес-логіка,
│                             │    шифрування BCrypt
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│  PasswordRepository         │  ← Шар доступу до даних
│  JpaRepository<Password,    │    Spring Data JPA,
│               Long>         │    автогенерація запитів
└──────────────┬──────────────┘
               │
               ▼
         H2 in-memory DB
```

---

## Тестування

### Запуск тестів

```bash
mvn test
```

### Типи тестів

| Клас | Анотація | Що тестує |
|------|----------|-----------|
| `PasswordControllerTest` | `@WebMvcTest` | HTTP-запити, маршрутизація, статус-коди |
| `PasswordServiceTest` | `@ExtendWith(MockitoExtension)` | Бізнес-логіка, шифрування, виключення |
| `PasswordRepositoryTest` | `@DataJpaTest` | JPA-запити, пошук у БД |
| `PasswordManagerIntegrationTest` | `@SpringBootTest` | Повний CRUD-сценарій наскрізно |

---

## Ключові концепції REST (відповідно до лабораторної)

| HTTP Метод | CRUD операція | Семантика |
|------------|---------------|-----------|
| GET | Read | Ідемпотентний. Повертає представлення ресурсу |
| POST | Create | Не ідемпотентний. Створює новий ресурс, повертає 201 |
| PUT | Update | Ідемпотентний. Повністю замінює ресурс |
| DELETE | Delete | Ідемпотентний. Видаляє ресурс, повертає 204 |

---

## Безпека

- Усі ендпоїнти захищені **HTTP Basic Authentication**
- Паролі зберігаються у вигляді **BCrypt-хешу** (ніколи у відкритому вигляді)
- Конфігурація — `SecurityConfig.java` (клас `@Configuration`)
- `SecurityCreationPolicy.STATELESS` — сесії не зберігаються

---

## Автор

Лабораторна робота 03 — Розробка REST-сервісу на базі Spring Boot

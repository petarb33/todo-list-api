# Todolist

[![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![Gradle](https://img.shields.io/badge/Gradle-Build-02303A?logo=gradle&logoColor=white)](https://gradle.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-Auth-6DB33F?logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Flyway](https://img.shields.io/badge/Flyway-Migrations-CC0200?logo=flyway&logoColor=white)](https://flywaydb.org/)
[![JWT](https://img.shields.io/badge/JWT-Auth-000000?logo=jsonwebtokens&logoColor=white)](https://github.com/jwtk/jjwt)
[![Bucket4j](https://img.shields.io/badge/Bucket4j-Rate%20Limiting-blue)](https://github.com/bucket4j/bucket4j)
[![Lombok](https://img.shields.io/badge/Lombok-Boilerplate-red)](https://projectlombok.org/)
[![JUnit5](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)](https://junit.org/junit5/)

A production-oriented task management REST API built with Spring Boot,
secured with JWT authentication. Built to demonstrate testing, authentication, rate limiting, and robust error handling.
## 1. Tech Stack

- **Language / Runtime:** Java 17
- **Build tool:** Gradle (wrapper included — `gradlew` / `gradlew.bat`)
- **Framework:** Spring Boot 4.1.0
  - `spring-boot-starter-webmvc` — REST controllers
  - `spring-boot-starter-data-jpa` — Hibernate/JPA persistence
  - `spring-boot-starter-security` — authentication/authorization
  - `spring-boot-starter-validation` — request validation
  - `spring-boot-devtools` — dev-time hot reload
- **Database:** MySQL (`com.mysql:mysql-connector-j`), accessed via Spring Data JPA (`ddl-auto=none`)
- **Migrations:** Flyway (`spring-boot-starter-flyway`, `flyway-mysql`) — schema is fully managed by migration scripts, not Hibernate
- **Auth:** JJWT (`io.jsonwebtoken:jjwt-api` / `jjwt-impl` / `jjwt-jackson` 0.12.6) + Spring Security, stateless JWT sessions
- **Rate limiting:** Bucket4j 8.7.0
- **Other:** Lombok (boilerplate reduction)
- **Testing:** JUnit 5, Mockito, AssertJ

## 2. Folder Structure

```
todolist/
├── build.gradle                 Dependencies & build config
├── settings.gradle               Root project name
├── gradlew, gradlew.bat          Gradle wrapper
├── src/main/java/com/petarb/todolist/
│   ├── TodolistApplication.java  Spring Boot entry point
│   ├── config/
│   │   └── SecurityConfig.java           Security filter chain, password encoder, auth manager
│   ├── controllers/
│   │   ├── AuthController.java           /auth/register, /auth/login
│   │   └── TaskController.java           /api/task CRUD endpoints
│   ├── services/
│   │   ├── AuthService.java              Register/login business logic
│   │   └── TaskService.java              Task CRUD business logic
│   ├── repositories/
│   │   ├── AppUserRepository.java        Spring Data JPA repo for users
│   │   └── TaskRepository.java           Spring Data JPA repo for tasks
│   ├── models/
│   │   ├── AppUser.java                  JPA entity → `users` table
│   │   └── Task.java                     JPA entity → `tasks` table
│   ├── dto/
│   │   ├── RegisterRequest.java, LoginRequest.java, AuthResponse.java
│   │   └── TaskRequest.java, TaskResponse.java
│   ├── security/
│   │   ├── JwtService.java               Token generation/validation
│   │   ├── JwtAuthFilter.java             Reads Bearer header, populates SecurityContext
│   │   ├── CustomUserDetailsService.java  Loads AppUser by email for Spring Security
│   │   ├── AppUserPrincipal.java          UserDetails wrapper around AppUser
│   │   ├── RestAuthenticationEntryPoint.java  JSON 401 response for unauthenticated requests
│   │   └── LoginRateLimitFilter.java      Bucket4j-based rate limiting filter
│   ├── exceptions/
│   │   ├── GlobalExceptionHandler.java   @ControllerAdvice → RFC 7807 ProblemDetail responses
│   │   ├── EmailAlreadyExistsException.java
│   │   ├── TaskAlreadyExistsException.java
│   │   ├── TaskNotFoundException.java
│   │   └── TaskOwnershipException.java
│   └── resources/
│       ├── application.properties        DB, JWT, Flyway config
│       └── db/migration/V1__init_schema.sql  Initial schema (users + tasks tables)
├── src/test/java/com/petarb/todolist/
│   ├── TodolistApplicationTests.java  Spring context load smoke test
│   ├── services/AuthServiceTest.java  Unit tests for AuthService
│   ├── services/TaskServiceTest.java  Unit tests for TaskService
│   ├── security/JwtServiceTest.java   Unit tests for JwtService
│   └── integration/
│       ├── AbstractIntegrationTest.java        Shared Testcontainers/MockMvc base
│       ├── AuthControllerIntegrationTest.java  Full-stack tests for /auth/*
│       └── TaskControllerIntegrationTest.java  Full-stack tests for /api/task
└── src/test/resources/application-test.properties  Test-profile config (JWT secret, etc.)
```

## 3. Install / Run

### Prerequisites
- JDK 17
- A running MySQL server reachable at `localhost:3307`, with a database named `todolist_db` created (Flyway will create/manage the tables on startup)

### Environment variables

| Variable | Purpose |
|---|---|
| `DB_PASSWORD` | Password for the MySQL `root` user |
| `JWT_SECRET` | HMAC signing secret for JWTs (must be at least 32 bytes for HS256) |

### Commands

```bash
# Build
./gradlew build

# Run (dev)
./gradlew bootRun

# Run tests
./gradlew test

# Run the packaged jar
java -jar build/libs/todolist-0.0.1-SNAPSHOT.jar
```

The app starts on Spring Boot's default port, `8080`. JWTs expire after 1 hour (`jwt.expiration-ms=3600000` in `application.properties`).

## 4. Endpoints

### Auth (`AuthController`) — public

| Method | Path | Description |
|---|---|---|
| POST | `/auth/register` | Register a new user (email + password) → returns JWT, email, role |
| POST | `/auth/login` | Authenticate a user → returns JWT, email, role |

### Tasks (`TaskController`) — requires `Authorization: Bearer <token>`

| Method | Path | Description |
|---|---|---|
| POST | `/api/task` | Create a task (title, description) for the authenticated user. Returns 409 if a task with the same title already exists for that user. |
| GET | `/api/task` | List the authenticated user's tasks, paginated (default page size 20, sorted by `createdAt` ascending). |
| PUT | `/api/task/{id}` | Update a task's title/description. Only the owner may update it. |
| DELETE | `/api/task/{id}` | Delete a task. Only the owner may delete it. Returns 204 No Content. |

## 5. How to Run the Endpoints

```bash
# Register
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}'

# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}'

# Create a task
curl -X POST http://localhost:8080/api/task \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy milk","description":"2 litres"}'

# List tasks
curl http://localhost:8080/api/task?page=0&size=20 \
  -H "Authorization: Bearer <TOKEN>"

# Update a task
curl -X PUT http://localhost:8080/api/task/1 \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy oat milk","description":"2 litres, oat"}'

# Delete a task
curl -X DELETE http://localhost:8080/api/task/1 \
  -H "Authorization: Bearer <TOKEN>"
```

## 6. Authentication, Testing, Rate Limiting & Error Handling

### Authentication
Stateless JWT auth configured in `SecurityConfig` (CSRF disabled, `SessionCreationPolicy.STATELESS`).

- `JwtService` issues tokens with the user's email as subject and a `role` claim, signed with HMAC using `jwt.secret`.
- `JwtAuthFilter` runs once per request (before `UsernamePasswordAuthenticationFilter`), reads the `Authorization: Bearer <token>` header, validates it, and populates `SecurityContextHolder` via `CustomUserDetailsService` / `AppUserPrincipal`.
- Passwords are hashed with `BCryptPasswordEncoder` (strength 12).
- Public endpoints: `/auth/register`, `/auth/login`. Everything else requires a valid bearer token.
- Unauthenticated requests receive a JSON 401 from `RestAuthenticationEntryPoint`.

### Testing
JUnit 5 + Mockito + AssertJ, located under `src/test/java/com/petarb/todolist/`:

**Unit tests** (mocked dependencies, no Spring context/database):
- `services/AuthServiceTest` — register/login logic, including duplicate-email and bad-credentials paths
- `services/TaskServiceTest` — task CRUD logic, including ownership checks and not-found/duplicate-title failures
- `security/JwtServiceTest` — token generation, validation, expiration, and cross-secret invalidation

**Integration tests** (`integration/`, full Spring context + real MySQL via Testcontainers, driven through `MockMvc` end-to-end — real HTTP → Security filter chain → controller → service → Flyway-migrated database):
- `AbstractIntegrationTest` — shared base: starts a `mysql:8.0` Testcontainers container (wired in via `@ServiceConnection`), activates the `test` Spring profile, and wraps each test in a rolled-back transaction for isolation
- `TodolistApplicationTests` — Spring context load smoke test, extends `AbstractIntegrationTest`
- `AuthControllerIntegrationTest` — register/login happy paths, duplicate email (409), validation errors (400), bad credentials (401)
- `TaskControllerIntegrationTest` — full task CRUD, cross-user ownership (403), not-found (404), duplicate title (409), and unauthenticated access (401)

The `test` Spring profile disables the Bucket4j rate limiter (`LoginRateLimitFilter` is annotated `@Profile("!test")`) so integration tests aren't flaky due to hitting `/auth/*` rate limits.

Run with `./gradlew test`. **Integration tests require Docker to be running** (Testcontainers pulls and starts the MySQL container automatically). Reports are written to `build/reports/tests/test/index.html`.

### Rate Limiting
**`LoginRateLimitFilter`** (Bucket4j-based, the primary mechanism) — a servlet filter applied to all requests, keyed by client IP (`X-Forwarded-For` or remote address). `/auth/*` requests are limited to 10/minute; all other requests to 100/minute. Successful requests get an `X-Rate-Limit-Remaining` header; requests over the limit get `429 Too Many Requests` with a `Retry-After` header and a JSON body.

### Error Handling
`GlobalExceptionHandler` (`@ControllerAdvice`) converts exceptions into RFC 7807 `ProblemDetail` JSON responses:

| Exception | Status | Title |
|---|---|---|
| `EmailAlreadyExistsException` | 409 Conflict | Email Already Registered |
| Validation errors (`MethodArgumentNotValidException`) | 400 Bad Request | Invalid Request (includes a field → message error map) |
| `AuthenticationException` | 401 Unauthorized | Authentication Failed |
| `TaskNotFoundException` | 404 Not Found | Task Not Found |
| `TaskOwnershipException` | 403 Forbidden | Task Owner Error |
| `TaskAlreadyExistsException` | 409 Conflict | Task Already Exists |

Two error paths sit outside this `@ControllerAdvice` and format their JSON slightly differently: unauthenticated-access errors (`RestAuthenticationEntryPoint`, 401) and rate-limit-exceeded errors (`LoginRateLimitFilter`, 429).
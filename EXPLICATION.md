# Student Management API — Full Project Explanation

This document explains **everything** about the project: what it does, how it is built, what Maven is, how to run it with Maven, how authentication works, how Swagger and Postman are wired, and how to test it.

---

## 1. What the project is

A small **REST API** built with **Spring Boot** for managing **students**.

- Each student has: `id` (auto-generated), `name`, `level`.
- Full CRUD: Create, Read (all / by id / by level), Update, Delete.
- Data is stored in **PostgreSQL**.
- All endpoints (except login) are protected with **JWT** (JSON Web Token) authentication.
- API is documented with **Swagger / OpenAPI** (`/swagger-ui.html`).
- A **Postman collection** is included under `postman/`.

The app is **stateless**: you log in once to get a JWT, then send that token in the `Authorization: Bearer <token>` header on every following request.

---

## 2. Tech stack

| Component | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.1.1 |
| Web layer | Spring Web (Spring MVC, REST) |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL (JDBC driver) |
| Security | Spring Security (stateless, CSRF disabled) |
| JWT | `io.jsonwebtoken:jjwt` 0.12.5 |
| Validation | Spring Boot Validation starter |
| API docs | springdoc-openapi 3.2.1 (Swagger UI) |
| Build tool | Maven 3.9+ (Maven Wrapper included) |
| Tests | JUnit 5, Spring Boot Test, Spring Security Test |

---

## 3. What is Maven?

**Maven** is a build automation and dependency management tool for Java projects.

### 3.1 Core concepts

- **`pom.xml`** (Project Object Model): the configuration file at the project root. It declares the project identity, dependencies, plugins, and build settings.
- **Dependencies**: external libraries (JARs) your code needs. Maven downloads them automatically from a central repository (Maven Central) into your local repository (`~/.m2/repository`).
- **Plugins**: tools that perform build tasks (compiler, test runner, Spring Boot packaging, etc.).
- **Lifecycle**: Maven runs builds as a sequence of **phases**. The default lifecycle phases (in order) are:
  1. `validate` — check the project is correct.
  2. `compile` — compile main source code.
  3. `test` — run unit tests.
  4. `package` — package compiled code into a JAR/WAR.
  5. `verify` — run integration tests.
  6. `install` — install the artifact into your local repository.
  7. `deploy` — copy to a remote repository.

  When you run a phase, Maven runs **all previous phases** first. E.g. `mvn package` runs validate → compile → test → package.

- **Scopes**: `compile` (default), `provided`, `runtime`, `test`. E.g. PostgreSQL driver is `runtime`, test libs are `test`.
- **Maven Wrapper (`mvnw` / `mvnw.cmd`)**: a small script shipped with the project that downloads the correct Maven version automatically. You don't need to install Maven to use it.

### 3.2 The `pom.xml` of this project (key parts)

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.1.1</version>
</parent>

<groupId>hamabenhama</groupId>
<artifactId>spring</artifactId>
<version>0.0.1-SNAPSHOT</version>

<properties>
    <java.version>21</java.version>
</properties>
```

- `parent`: inherits Spring Boot's dependency versions and plugin config.
- `groupId:artifactId:version` uniquely identifies this project (`hamabenhama:spring:0.0.1-SNAPSHOT`).
- `java.version=21` tells the compiler to target Java 21.

Dependencies include: `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `postgresql`, `spring-boot-starter-security`, `jjwt-*`, `spring-boot-starter-validation`, `springdoc-openapi-starter-webmvc-ui`.

The `spring-boot-maven-plugin` lets you run the app with `mvn spring-boot:run` and package an executable JAR.

### 3.3 Useful Maven commands

| Command | What it does |
| --- | --- |
| `mvn clean` | Deletes the `target/` folder (compiled classes, JAR). |
| `mvn compile` | Compiles main Java sources into `target/classes`. |
| `mvn test` | Compiles + runs tests (`*Tests.java`). |
| `mvn package` | Compiles + tests + builds the JAR in `target/`. |
| `mvn package -DskipTests` | Packages without running tests. |
| `mvn spring-boot:run` | Runs the Spring Boot application directly. |
| `mvn dependency:tree` | Prints the dependency tree (useful to debug conflicts). |
| `mvn clean install` | Full build + installs the JAR into your local `~/.m2` repo. |

On Windows, replace `mvn` with `.\mvnw.cmd` if you use the wrapper.

---

## 4. Prerequisites

1. **JDK 21** — verify with `java -version`.
2. **Maven 3.9+** (optional if using the wrapper) — verify with `mvn -version`.
3. **PostgreSQL** running on port `5432`.
4. A REST client (optional): Postman, Insomnia, or `curl`.

---

## 5. Database setup (PostgreSQL)

The default config expects a database `spring_db`, user `postgres`, password `hama123`.

```sql
CREATE DATABASE spring_db;
-- (optional) ALTER USER postgres WITH PASSWORD 'hama123';
```

Hibernate is configured with `ddl-auto=update`, so the `students` table is created/updated automatically at startup.

---

## 6. Configuration

File: `src/main/resources/application.properties`

```properties
spring.application.name=spring
spring.datasource.url=jdbc:postgresql://localhost:5432/spring_db
spring.datasource.username=postgres
spring.datasource.password=hama123
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Server starts on port **8080** by default. Change with `server.port=8081`.

---

## 7. Project structure

```
TP-SPRING/
├── pom.xml                              # Maven config & dependencies
├── mvnw, mvnw.cmd                       # Maven Wrapper
├── EXPLICATION.md                       # This file
├── README.md
├── postman/                             # Postman collection (YAML)
│   └── collections/soa/
│       ├── login.request.yaml
│       ├── create.request.yaml
│       ├── getlist.request.yaml
│       ├── getbyid.request.yaml
│       ├── put.request.yaml
│       └── delete.request.yaml
└── src/
    ├── main/
    │   ├── java/hamabenhama/spring/
    │   │   ├── Application.java                # Entry point (@SpringBootApplication)
    │   │   ├── Controller/
    │   │   │   ├── AuthController.java         # POST /api/auth/login
    │   │   │   └── StudentController.java     # /api/students CRUD
    │   │   ├── Service/StudentService.java      # Business logic
    │   │   ├── Repository/StudentRepo.java     # Spring Data JPA
    │   │   ├── Entity/StudentEntity.java       # JPA entity ("students" table)
    │   │   ├── config/
    │   │   │   ├── SecurityConfig.java         # Security filter chain, CORS, in-memory user
    │   │   │   ├── JwtAuthenticationFilter.java# Reads/validates Bearer token
    │   │   │   ├── JwtService.java             # Token generation/validation (HS256, 24h)
    │   │   │   └── OpenAPIConfig.java          # Swagger/OpenAPI config
    │   │   └── exception/
    │   │       ├── NotFoundException.java
    │   │       └── GlobalExceptionHandler.java # 404/500 handling
    │   └── resources/application.properties
    └── test/java/hamabenhama/spring/
        ├── ApplicationTests.java               # contextLoads smoke test
        └── StudentApiIntegrationTest.java     # POST/GET/PUT/DELETE integration test
```

---

## 8. Architecture

Flow: **Controller → Service → Repository → Database**. Security runs in front of controllers as a servlet filter.

- `StudentController` exposes REST endpoints under `/api/students`.
- `StudentService` contains business logic and throws `NotFoundException` when a student is missing.
- `StudentRepo` extends `JpaRepository` and adds `findByLevel` and `findByNameContainingIgnoreCase`.
- `StudentEntity` is mapped to the `students` table (`id`, `name`, `level`).

---

## 9. Authentication (JWT) flow

1. `POST /api/auth/login` with `{"username":"admin","password":"password"}`.
2. `AuthenticationManager` verifies credentials (in-memory user `admin` / `password`, role `ADMIN`, `{noop}` plain-text password for demo).
3. `JwtService.generateToken` creates an HS256 JWT valid for **24 hours**.
4. Response: `{"token":"<JWT>"}`.
5. Send the token on every protected request:
   ```
   Authorization: Bearer <token>
   ```
6. `JwtAuthenticationFilter` reads the header, validates the token with `JwtService`, and sets the Spring Security context.

Security rules (`SecurityConfig`):
- CSRF disabled, stateless sessions.
- Public: `/api/auth/login`, Swagger paths (`/v3/api-docs/**`, `/swagger-ui/**`).
- All other paths require authentication.
- Missing/wrong token → `401 Unauthorized`.

---

## 10. API endpoints

Base URL: `http://localhost:8080`

| Method | Endpoint | Auth | Description | Success |
| --- | --- | --- | --- | --- |
| POST | `/api/auth/login` | No | Log in, get JWT | 200 + `{"token":...}` |
| GET | `/api/students` | Yes | List all students | 200 + array |
| GET | `/api/students/{id}` | Yes | Get one student | 200 + object |
| POST | `/api/students` | Yes | Create a student | 201 + object |
| PUT | `/api/students/{id}` | Yes | Update a student | 200 + object |
| DELETE | `/api/students/{id}` | Yes | Delete a student | 204 No Content |
| GET | `/api/students/level/{level}` | Yes | List by level | 200 + array |

Student JSON shape:
```json
{ "id": 1, "name": "Ahmed", "level": "L2" }
```

Errors: missing/wrong token → 401; student not found → 404.

---

## 11. Swagger / OpenAPI

- Dependency: `springdoc-openapi-starter-webmvc-ui` 3.2.1.
- UI: http://localhost:8080/swagger-ui.html (or `/swagger-ui/index.html`)
- Spec: http://localhost:8080/v3/api-docs
- Config: `OpenAPIConfig` defines the `bearerAuth` HTTP bearer (JWT) scheme applied globally.
- In Swagger UI: call `/api/auth/login` → copy the `token` → click **Authorize** → paste the token → test the protected endpoints.

---

## 12. Postman collection

Located in `postman/collections/soa/`. Variables: `base_url`, `token`, `student_id`.

Recommended run order:
1. `login` — stores the JWT into `token`.
2. `create` (POST) — stores the new student's `id` into `student_id`.
3. `getlist` (GET all) / `getbyid` (GET by id).
4. `put` (PUT update).
5. `delete` (DELETE).

Each request has `pm.test` assertions (status codes and body checks).

---

## 13. How to run the project with Maven

### 13.1 Option A — Maven Wrapper (recommended, no Maven install needed)

Windows (PowerShell / CMD):
```powershell
.\mvnw.cmd spring-boot:run
```
macOS / Linux:
```bash
./mvnw spring-boot:run
```

### 13.2 Option B — installed Maven
```bash
mvn spring-boot:run
```

### 13.3 Option C — build a JAR and run it
```bash
mvn clean package -DskipTests
java -jar target/spring-0.0.1-SNAPSHOT.jar
```

The API is ready when you see:
```
Started Application in X.XXX seconds
```
Quick check (login):
```powershell
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"password\"}"
```

---

## 14. Running the tests

```bash
mvn test
```

Tests:
- `ApplicationTests.contextLoads()` — starts the full Spring context (needs a reachable PostgreSQL `spring_db`).
- `StudentApiIntegrationTest` — runs a full POST/GET/PUT/DELETE cycle against a random port.

To build without tests:
```bash
mvn clean package -DskipTests
```

---

## 15. Troubleshooting

| Problem | Cause / fix |
| --- | --- |
| `Unsupported class file major version` | Maven running on older JDK. Set `JAVA_HOME` to JDK 21. |
| `Connection refused: localhost:5432` | PostgreSQL not running, or `spring_db` missing. Check service + `application.properties`. |
| `password authentication failed` | Wrong DB credentials. Adjust `application.properties`. |
| `401 Unauthorized` on `/api/students` | Missing/expired `Authorization: Bearer <token>` header. Log in again. |
| `404` for unknown student | Expected — `NotFoundException` → 404. |
| Port 8080 in use | Stop the other process or set `server.port=8081`. |
| `mvnw` fails first run | Wrapper downloads Maven from Central; check internet/proxy. |
| Swagger UI not loading | Ensure springdoc 3.2.1 (Boot 4 compatible) and security permits `/swagger-ui/**`, `/v3/api-docs/**`. |

---

## 16. Notes for production

- Replace the hard-coded JWT secret in `JwtService` with a value from an environment variable / secret manager.
- Replace the in-memory `{noop}` user with a real user store (e.g. `users` table with BCrypt).
- Never use `ddl-auto=update` in production; use Flyway/Liquibase.
- Disable Swagger in production (`springdoc.api-docs.enabled=false`, `springdoc.swagger-ui.enabled=false`) or protect it.
- Keep `spring.jpa.show-sql=false` outside development.

---

## 17. Quick start (TL;DR)

```powershell
# 1. Create DB (once)
# CREATE DATABASE spring_db;

# 2. Run
.\mvnw.cmd spring-boot:run

# 3. Login
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"password\"}"

# 4. Use the returned token
# Swagger UI: http://localhost:8080/swagger-ui.html
```
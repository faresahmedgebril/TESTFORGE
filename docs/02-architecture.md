# 02 — System Architecture

## 1. Architecture decision

Use a **JavaFX desktop client + Java Spring Boot REST API + MariaDB**. This keeps application code in Java, supports multiple users against one central data store, and prevents database credentials from being embedded in every desktop installation.

## 2. Technology baseline

| Component | Baseline | Reason |
|---|---|---|
| JDK | Java 25 LTS | Current LTS line |
| Desktop UI | JavaFX 25 | Native Java UI; designed for JDK 25 |
| API | Spring Boot 4.2.0 | Java REST API, validation, security and dependency injection |
| Database | MariaDB 10.11 LTS line | Relational DBMS with constraints, indexes and transactions |
| Persistence | JDBC + MariaDB Connector/J 4.0.0 + Flyway | Explicit SQL and ordered, versioned migrations |
| Build | Maven multi-module | Shared build and dependency management |
| Tests | JUnit 6.1.3 | Unit and integration test foundation |

Use compatible patch releases from the selected release lines when implementation begins.

## 3. Modules and responsibilities

```
testforge/
├── pom.xml                         # Parent Maven build
├── testforge-common/
│   └── src/main/java/...           # DTOs, shared enums, API contracts
├── testforge-datastructures/
│   └── src/main/java/...           # Generic custom data structures + algorithms
├── testforge-api/
│   ├── controller/                 # REST endpoints, request/response mapping
│   ├── service/                    # Business rules and transaction orchestration
│   ├── repository/                 # Repository interfaces and JDBC implementations
│   ├── security/                   # Authentication, password hashing, role checks
│   └── src/main/resources/db/      # Flyway SQL migrations
├── testforge-desktop/
│   └── src/main/java/...           # JavaFX views, view controllers, API client
└── docs/
```

Tests should live beside the module they validate under `src/test/java`. Avoid a large shared test module unless a real common test fixture is needed.

## 4. Dependency direction

- Desktop → Common (DTOs/enums) and HTTP API client.
- API → Common, Data Structures, JDBC/MariaDB, Flyway and Spring Boot.
- Data Structures → Java standard library only.
- Common → Java standard library only.
- Common and Data Structures must not depend on JavaFX or Spring.
- The desktop client must not depend on MariaDB Connector/J.

## 5. Runtime request flow

1. JavaFX view gathers input and calls a client-side controller.
2. API client sends an HTTP request with the authenticated session/token.
3. Spring controller validates request shape and delegates to a service.
4. Service checks permissions and business rules.
5. Repository executes parameterized SQL within the service's transaction boundary.
6. API returns a DTO; JavaFX updates the screen.

## 6. REST resource outline

| Resource | Example endpoints |
|---|---|
| Authentication | `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` |
| Projects | `GET/POST /api/projects`, `GET/PATCH /api/projects/{id}` |
| Requirements | `GET/POST /api/projects/{id}/requirements` |
| Test suites | `GET/POST /api/projects/{id}/suites` |
| Test cases | `GET/POST /api/suites/{id}/test-cases`, `PATCH /api/test-cases/{id}` |
| Test plans/runs | `POST /api/test-plans`, `POST /api/test-plans/{id}/runs` |
| Results | `POST /api/test-runs/{id}/results` |
| Defects | `GET/POST /api/defects`, `PATCH /api/defects/{id}/status` |
| Reports | `GET /api/projects/{id}/quality-summary` |

Endpoint names are proposed contracts; confirm them in the API design before implementation.

## 7. Security baseline

- Store password hashes, never plaintext passwords.
- Use BCrypt or Spring Security's recommended password encoder.
- Enforce role and project membership checks on every protected API operation.
- Use prepared statements; never concatenate user input into SQL.
- Keep DB credentials in environment variables or local untracked config.
- Use least-privilege DB credentials and TLS for non-local connections.
- Do not log passwords, tokens or sensitive user data.
- Validate uploaded files and impose size/type limits if attachments are added later.

## 8. Error handling

Use a consistent API error shape with a stable error code, human-readable message, field errors when relevant, and a correlation/request ID. Do not expose SQL, stack traces, secrets or internal database details to the desktop client.

## 9. Local database development\n\nUse the existing XAMPP MariaDB 10.11.x service for local development. The previously configured local port was 3307; confirm it in XAMPP before running the API. Keep the JDBC URL and credentials in local environment variables or an untracked profile. For local-only development without TLS, Connector/J 4.0 supports an explicit local `sslMode=disable`; do not disable TLS for remote/production connections. The MariaDB 4.0 connector defaults to TLS verification, so development and production connection settings must be kept separate.\n\n## 10. Official version references

- Oracle identifies JDK 25 as the latest LTS release: https://www.oracle.com/java/technologies/downloads/\n- MariaDB 10.11 LTS maintenance information: https://mariadb.org/about/\n- MariaDB Connector/J 4.0.0 stable release: https://mariadb.org/connector-java/all-releases/
- JavaFX 25 is designed for JDK 25: https://docs.oracle.com/en/java/java-components/javafx/25/release-notes/
- Spring Boot 4.2.0 announcement: https://spring.io/blog/2026/11/19/spring-boot-4-2-0-available-now/
- MySQL Connector/J 26.10.0 is recommended and supports MySQL 8.4 and later: https://dev.mysql.com/doc/relnotes/connector-j/en/news-26-10-0.html
- JUnit 6.1.3 GA release: https://github.com/junit-team/junit-framework

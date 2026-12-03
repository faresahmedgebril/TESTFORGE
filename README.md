# TestForge

TestForge is a Java-based software testing and quality management platform connecting QA Engineers, Developers, and Project Managers. It manages requirements, test design, execution evidence, defects, traceability, and quality reporting in one project workspace.

> **Current state:** initial design baseline and application scaffold. Features beyond the health endpoint and JavaFX navigation shell are not yet implemented.

## Technology baseline

| Layer | Technology |
|---|---|
| Runtime | Java 25 LTS |
| Build | Maven multi-module |
| Desktop UI | JavaFX 25 |
| API | Spring Boot 4.2 |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL 8.x / InnoDB |
| Schema management | Flyway |
| Security | Spring Security (initial API guard; authentication flow is a planned implementation item) |
| Unit tests | JUnit Jupiter |
| Integration tests | Spring Boot Test + Testcontainers |

The official Spring Boot 4.2 system requirements support Java 17 through 27; JavaFX 25 is compatible with JDK 25. See the JavaFX and Spring Boot documentation linked below.

## Repository modules

- `testforge-domain` — business concepts and pure domain algorithms.
- `testforge-api` — Spring Boot REST API, authorization boundary, persistence and Flyway migrations.
- `testforge-desktop` — JavaFX desktop client.
- `docs/` — requirements, architecture, database design, data structures, V-Model, API, UX and delivery plan.

## Design documents

1. [Product Requirements](docs/01_PRODUCT_REQUIREMENTS.md)
2. [Architecture and Database Design](docs/02_ARCHITECTURE_AND_DATABASE.md)
3. [Data Structures and Algorithms](docs/03_DATA_STRUCTURES_AND_ALGORITHMS.md)
4. [V-Model and Test Strategy](docs/04_V_MODEL_AND_TEST_STRATEGY.md)
5. [Jira Backlog and Delivery Plan](docs/05_JIRA_BACKLOG_AND_DELIVERY_PLAN.md)
6. [JavaFX UI/UX Design](docs/06_UI_UX_DESIGN.md)
7. [REST API Design](docs/07_API_DESIGN.md)
8. [Initial Test Case Catalogue](docs/08_TEST_CASE_CATALOG.md)

## Prerequisites

- JDK 25 (set `JAVA_HOME` to the JDK installation).
- Maven 3.6.3+; Maven 3.9.x is recommended.
- MySQL 8.4 (Docker Compose is provided for local development).
- Git.

Verify the tools:

```bash
java -version
mvn -version
```

## Local database setup

A Docker Compose service is included and maps MySQL to **127.0.0.1:3308** so it does not collide with another local MySQL/MariaDB service.

```powershell
Copy-Item .env.example .env
docker compose up -d
```

The local compose password is for development only. Change it in `.env`; never reuse it outside your machine.

Configure the API run environment in PowerShell or your IDE:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3308/testforge?serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-password"
```

The default local password in `.env.example` must match the API's `DB_PASSWORD`. Flyway applies the versioned migrations in `testforge-api/src/main/resources/db/migration` when the API starts.

## Build and test

From the repository root:

```bash
mvn clean verify
```

Package the API and its domain dependency, then run the executable jar:

```bash
mvn -pl testforge-api -am package
java -jar testforge-api/target/testforge-api-0.1.0-SNAPSHOT.jar
```

The health endpoint is:

```text
GET http://localhost:8080/api/v1/health
```

The initial desktop shell can be launched from IntelliJ IDEA by running `com.testforge.desktop.TestForgeDesktopApp`. The JavaFX Maven plugin is also configured in the desktop module.

## V-Model delivery rule

Test design is created alongside each requirements/design stage:
- Business requirements ↔ Acceptance tests
- Software requirements ↔ System tests
- Architecture and interfaces ↔ Integration tests
- Detailed class/module design ↔ Unit tests

No feature is Done because code was merely written. Its mapped acceptance criteria and test evidence must pass.

## Important implementation notes

- JavaFX must call the API; it must never connect directly to MySQL.
- Authorization is enforced by the API, not by hiding UI controls.
- Test execution attempts are append-only so retesting does not erase earlier evidence.
- Requirement coverage and execution pass rate are separate metrics.
- Never commit real credentials, refresh tokens, user datasets, or private test evidence.

## Official references

- [Java SE 25](https://www.oracle.com/java/technologies/downloads/)
- [Spring Boot 4.2 System Requirements](https://docs.spring.io/spring-boot/system-requirements.html)
- [OpenJFX documentation](https://openjfx.io/openjfx-docs/index.html)

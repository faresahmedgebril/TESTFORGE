# TESTFORGE

**A Java-based Software Quality Management Platform** connecting QA Engineers, Developers, and Project Managers through one controlled testing workflow.

## Product goal

TESTFORGE manages the complete quality workflow: requirements → test design → test execution → defect tracking → quality reporting. It is designed as a six-person academic software project with explicit Database, Data Structures, Software Engineering, and Testing deliverables.

## MVP scope

- User authentication and role-based access: QA Engineer, Developer, Project Manager, Admin.
- Projects, modules and requirement records.
- Test suites, test cases, ordered test steps and requirement traceability.
- Test plans, execution runs and Pass / Fail / Blocked results.
- Defect reports with reproduction steps, expected/actual results, severity and priority.
- Role-aware dashboards, audit history and quality reports.

## Proposed technical baseline

| Layer | Technology |
|---|---|
| Language | Java 25 LTS |
| Desktop client | JavaFX 25 |
| API | Spring Boot 4.2.0 |
| Database | MariaDB 10.11 LTS line |
| Persistence | Java JDBC + MariaDB Connector/J 4.0.0 + Flyway SQL migrations |
| Build | Maven |
| Automated tests | JUnit 6.1.3 |

The UI, API and business logic are Java. SQL is used for the relational schema and database queries; it is not possible to define a relational database schema in Java alone. The existing XAMPP MariaDB instance can be used for local development; keep its current port in local, untracked configuration.

## Architecture

A multi-module Java solution:

- `testforge-common` — shared domain contracts, DTOs and enums.
- `testforge-datastructures` — custom generic structures used by actual workflows.
- `testforge-api` — Spring Boot REST API, security, services, JDBC repositories and migrations.
- `testforge-desktop` — JavaFX client consuming the API.

The desktop client never connects directly to MySQL. Database credentials remain on the API side.

## V-Model

| Left side | Matching right-side test level |
|---|---|
| User requirements | Acceptance testing |
| System requirements | System testing |
| High-level architecture | Integration testing |
| Detailed component/class design | Unit testing |
| Coding | Implementation |

Every requirement must have a unique ID, acceptance criteria and test traceability.

## Project documents

- [Product requirements](docs/01-requirements.md)
- [System architecture](docs/02-architecture.md)
- [Database design](docs/03-database-design.md)
- [Data Structures and Algorithms](docs/04-data-structures.md)
- [V-Model test strategy](docs/05-v-model-testing.md)
- [Six-person team allocation](docs/06-team-allocation.md)
- [Git and code collaboration workflow](docs/07-development-workflow.md)
- [System architecture diagram](docs/diagrams/system-architecture.mmd)
- [ER diagram](docs/diagrams/erd.mmd)
- [V-Model diagram](docs/diagrams/v-model.mmd)

## Current implementation status

This branch contains the initial design baseline and team work breakdown. The application modules and business features are not implemented yet. Treat the requirements and architecture as the agreed starting point, then update them through reviewed pull requests as implementation decisions are validated.

## Jira

The backlog is maintained in the `TFG` project under four Epics: Database, Data Structures, Java Software, and V-Model Testing. Each of the six team members has one task in each Epic.

## Engineering rules

1. UI code must not execute SQL.
2. Business rules belong in services, not controllers or JavaFX views.
3. Repositories own SQL and persistence mapping.
4. Passwords must be hashed; secrets must never be committed.
5. Custom data structures must be tested and used by a real workflow.
6. Every pull request must link a Jira issue and include test evidence.
7. Main must stay buildable; merge only after review and CI checks.

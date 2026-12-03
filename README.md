# TESTFORGE

**A simple JavaFX-based Software Testing Management System backed by MySQL.**

TESTFORGE brings QA Engineers, Developers, and Project Managers into one clear workflow: manage requirements, design test cases, execute tests, record defects, and review project quality.

> **Project approach:** keep the implementation understandable for a six-person team. Use Java, JavaFX, JDBC, and MySQL without unnecessary backend services or complicated infrastructure.

## Features

- Users, roles, projects, and project requirements.
- Test suites, test cases, preconditions, test data, and ordered test steps.
- Requirement-to-test-case traceability.
- Test plans and execution runs.
- **Pass**, **Fail**, and **Blocked** results.
- Defect reports with reproduction steps, expected/actual results, severity, and priority.
- Project dashboards and basic quality reports.

## Technology

| Area | Technology |
|---|---|
| Programming language | Java |
| User interface | JavaFX + FXML + CSS |
| Database | MySQL 8.4 |
| Database access | JDBC + MySQL Connector/J |
| Build | Maven |
| Automated tests | JUnit 5 |
| Design pattern | MVC + Service + DAO |
| Development lifecycle | V-Model |

The application is a Java desktop program that connects to MySQL through JDBC. **There is no Spring Boot service, REST API, or separate backend server in this version.**

## Architecture

```
JavaFX Screens (FXML)
        |
        v
Controllers
        |
        v
Services (business rules and validation)
        |
        v
DAO / JDBC (SQL and database operations)
        |
        v
      MySQL
```

- **View:** JavaFX screens written in FXML and styled with CSS.
- **Controller:** handles screen actions and calls services.
- **Service:** contains business rules and validation.
- **DAO:** contains JDBC database operations and prepared SQL statements.
- **Model:** Java classes representing users, projects, requirements, test cases, runs, results, and defects.
- **Data Structures:** custom structures used in real application workflows.

Read [ARCHITECTURE.md](ARCHITECTURE.md) for the full design.

## Data Structures

| Structure | Application use |
|---|---|
| Doubly Linked List | Ordered test steps and previous/next navigation |
| Stack | Undoing unsaved test-step edits |
| Circular Queue | Batch test execution in FIFO order |
| Hash Table | Fast lookup of test cases in the current execution batch |
| Binary Heap / Priority Queue | Selecting high-priority or high-risk tests first |

Each implementation must have clear methods, boundary-case tests, and a short time/space complexity explanation.

## V-Model

| Development/design work | Matching test level |
|---|---|
| User requirements | Acceptance testing |
| System requirements | System testing |
| High-level design | Integration testing |
| Detailed class/component design | Unit testing |
| Coding | Implementation |

Every requirement gets a unique ID and measurable acceptance criteria. Related test cases and execution evidence are recorded in the Requirements Traceability Matrix (RTM).

## Repository guide

| Path | Contents |
|---|---|
| `ARCHITECTURE.md` | Main system architecture |
| `docs/01-requirements.md` | Product scope and requirements |
| `docs/02-architecture.md` | JavaFX layers and package structure |
| `docs/03-database-design.md` | Proposed MySQL entities and database rules |
| `docs/04-data-structures.md` | Data structures and their use |
| `docs/05-v-model-testing.md` | V-Model, test levels, and quality gates |
| `docs/06-team-allocation.md` | Six-person task distribution |
| `docs/07-development-workflow.md` | Git workflow and Definition of Done |
| `docs/08-code-walkthrough-ar.md` | Arabic code-explanation standard |
| `docs/diagrams/` | Architecture, ERD, and V-Model diagrams |

## Getting started

1. Install a JDK, Maven, and MySQL Server.
2. Create a local database named `testforge_db`.
3. Add your local connection settings in an untracked configuration file or environment variables.
4. Run the SQL migration scripts in order.
5. Build and run the JavaFX application with Maven.

Build commands and the exact configuration will be added with the runnable Java project skeleton. Never commit real database credentials.

## Team workflow

The Jira project is **TFG**. Its backlog contains four Epics and 24 Tasks. Every team member has one task in each area: Database, Data Structures, Software, and Testing.

For each task:
- Create one feature branch linked to its Jira issue.
- Commit a focused change.
- Add or update tests.
- Open a pull request and request a teammate review.
- Merge only after the build and relevant tests pass.

## Project status

**Current milestone: requirements and architecture baseline.**

The documentation and Jira backlog are prepared. JavaFX screens, Java classes, MySQL migrations, and automated tests still need implementation. The team's supplied ERD and Software/Testing documents will be reviewed before their designs are treated as final.

## Project links

- [GitHub repository](https://github.com/faresahmedgebril/TESTFORGE)
- [Jira board](https://gebrilfares972.atlassian.net/jira/software/projects/TFG/boards/68)

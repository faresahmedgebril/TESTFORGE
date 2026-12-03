# TESTFORGE

**A simple JavaFX-based Software Testing Management System backed by MySQL.**

TESTFORGE brings QA Engineers, Developers, and Project Managers into one clear workflow: manage requirements, design test cases, execute tests, record defects, and review project quality.

> Project approach: keep the implementation understandable for a six-person student team. Use plain Java, JavaFX, JDBC, and MySQL. Avoid unnecessary backend services, frameworks, and complicated infrastructure.

## What TESTFORGE does

- Manage users, roles, projects, and project requirements.
- Create test suites, test cases, preconditions, test data, and ordered test steps.
- Link test cases to requirements through traceability.
- Create test plans and execution runs.
- Record **Pass**, **Fail**, and **Blocked** results.
- Report defects with steps to reproduce, expected result, actual result, severity, and priority.
- Show dashboards and simple quality reports.

## Technology

| Area | Technology |
|---|---|
| Programming language | Java |
| User interface | JavaFX + FXML + CSS |
| Database | MySQL 8.4 |
| Database access | JDBC + MySQL Connector/J |
| Build | Maven |
| Unit testing | JUnit 5 |
| Approach | MVC + Service + DAO + V-Model |

The application is a Java desktop program. It connects directly to MySQL through JDBC. There is no Spring Boot service, REST API, or separate backend server in this version.

## Architecture at a glance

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
DAO / JDBC (SQL queries and persistence)
        |
        v
      MySQL
```

- **Model:** Java classes representing users, projects, requirements, test cases, runs, results, and defects.
- **View:** JavaFX screens written in FXML and styled with CSS.
- **Controller:** handles screen actions and calls services.
- **Service:** contains the business rules; it does not write SQL.
- **DAO:** contains JDBC database operations and prepared SQL statements.
- **Data Structures:** custom, tested structures used in real application workflows.

See [ARCHITECTURE.md](ARCHITECTURE.md) for the full architecture and [docs/02-architecture.md](docs/02-architecture.md) for the implementation layout.

## Data Structures

The project will demonstrate data structures through real features, not disconnected examples:

| Structure | Where it is used |
|---|---|
| Doubly Linked List | Ordered test steps and previous/next navigation |
| Stack | Undoing unsaved test-step edits |
| Circular Queue | Running a batch of test cases in FIFO order |
| Hash Table | Fast lookup of test cases in the current execution batch |
| Binary Heap / Priority Queue | Selecting high-priority or high-risk tests first |

Each implementation will include clear methods, boundary-case tests, and a short explanation of its time complexity.

## V-Model and testing

Every requirement gets an ID and measurable acceptance criteria. Its test cases are linked in the Requirements Traceability Matrix (RTM).

| Design side | Matching test level |
|---|---|
| User requirements | Acceptance testing |
| System requirements | System testing |
| High-level design | Integration testing |
| Detailed class/component design | Unit testing |
| Coding | Implementation |

## Repository guide

| Path | Contents |
|---|---|
| `ARCHITECTURE.md` | Main system architecture |
| `docs/01-requirements.md` | Product scope and requirements |
| `docs/02-architecture.md` | Application layers and Java package structure |
| `docs/03-database-design.md` | Proposed entities and database rules |
| `docs/04-data-structures.md` | Data structures and their real use |
| `docs/05-v-model-testing.md` | V-Model, test levels, and quality gates |
| `docs/06-team-allocation.md` | Six-person work distribution |
| `docs/07-development-workflow.md` | Git workflow and Definition of Done |
| `docs/08-code-walkthrough-ar.md` | Arabic code-explanation template |
| `docs/diagrams/` | Architecture, ERD, and V-Model diagrams |

## Getting started

1. Install a JDK, Maven, and MySQL Server.
2. Create a local MySQL database named `testforge_db`.
3. Copy the example configuration and add your local connection settings. Never commit passwords.
4. Run the SQL migration scripts in order.
5. Build and run the JavaFX application with Maven.

The exact commands and configuration will be added with the runnable project skeleton. Do not place real database credentials in GitHub.

## Team collaboration

The Jira project is **TFG**. The backlog contains four Epics and 24 Tasks, with one Database, one Data Structures, one Software, and one Testing task per team member.

Use one feature branch per Jira task. Every pull request must:
- Link the Jira issue.
- Explain what changed.
- Include test evidence.
- Be reviewed by a teammate.
- Keep the project buildable.

## Project status

**Current milestone:** requirements and architecture baseline.

The documentation and Jira backlog are prepared. The JavaFX application, SQL migrations, and automated test code still need implementation. The supplied ERD and Software/Testing documents will be reviewed before those designs are treated as final.

## Project management

- Jira project: [TESTFORG (TFG)](https://gebrilfares972.atlassian.net/jira/software/projects/TFG/boards/68)
- GitHub repository: [faresahmedgebril/TESTFORGE](https://github.com/faresahmedgebril/TESTFORGE)

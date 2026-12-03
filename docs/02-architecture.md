# 02 — JavaFX + MySQL Implementation Architecture

This is the agreed simple implementation architecture for TESTFORGE.

## Technology

- Java
- JavaFX, FXML and CSS
- MySQL 8.4
- JDBC and MySQL Connector/J
- Maven
- JUnit 5

No Spring Boot and no REST API are used in this version.

## Layer flow

```
JavaFX View → Controller → Service → DAO (JDBC) → MySQL
```

- **View:** displays fields, tables, buttons and dialogs.
- **Controller:** handles the user's actions and calls a service.
- **Service:** checks permissions, validates data and applies business rules.
- **DAO:** contains SQL and maps database rows into Model objects.
- **Model:** holds data such as User, Project, Requirement, TestCase, TestRun and Defect.
- **Data Structures:** custom generic structures used by specific service workflows.

A controller must not contain SQL. A service must not contain SQL. A DAO must not contain screen code.

## Package structure

```
com.testforge
├── app
├── controller
├── model
├── service
├── dao
├── datastructure
└── util
```

Resources:

```
src/main/resources
├── fxml
├── css
└── db
```

## Simple example: save a test case

1. The user presses Save on the test-case screen.
2. `TestCaseController` reads the title, priority and selected suite.
3. `TestCaseService` checks required fields and user permissions.
4. `TestCaseDAO` inserts the test case using a `PreparedStatement`.
5. MySQL returns the inserted ID.
6. The controller shows a success message and refreshes the table.

## MySQL connection rules

- Database: `testforge_db`.
- Local host/port example: `localhost:3306`.
- Driver: MySQL Connector/J.
- Credentials must be stored locally and excluded from Git.
- Use try-with-resources and prepared statements.
- Use transactions when multiple related tables are changed together.

## Folder layout

See the detailed tree in [ARCHITECTURE.md](../ARCHITECTURE.md). Keep one Maven project until the codebase gives a real reason to split it.

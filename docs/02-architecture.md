# 02 — JavaFX + JDBC Architecture

The agreed active stack is Java 21, JavaFX, FXML/CSS, JDBC, MySQL 8.x, Maven and JUnit 5.

```text
JavaFX View → Controller → Service → DAO (JDBC) → MySQL
```

- **View:** displays forms, tables, dialogs and navigation.
- **Controller:** reads UI input, invokes a service and refreshes the view.
- **Service:** validates input, checks global/project permissions and applies workflow rules.
- **DAO:** contains prepared SQL statements, JDBC mapping and transactions.
- **Model:** immutable records for users, projects, requirements, test cases, runs and defects.
- **Data Structures:** custom generic structures used by in-memory workflows.

A controller must not contain SQL. A service must not contain SQL. A DAO must not contain screen code.

## Maven project layout

```text
TESTFORGE/
├── pom.xml
├── database/schema.sql
├── src/main/java/com/testforge/
│   ├── app/
│   ├── config/
│   ├── controller/
│   ├── dao/
│   ├── datastructure/
│   ├── model/
│   ├── service/
│   └── util/
├── src/main/resources/
│   ├── fxml/
│   └── css/
└── src/test/java/com/testforge/
```

## Example: save a test case

1. The user enters a case key, title, priority and expected result.
2. `WorkspaceController` reads the fields.
3. `WorkspaceService` validates them and checks the project role.
4. `TestCaseDAO` obtains or creates the project's General suite.
5. It inserts the case, optional first step and optional requirement link in one JDBC transaction.
6. The controller reloads the table.

## MySQL connection rules

- Canonical database: `testforge`.
- Use MySQL Connector/J.
- Read secrets from environment or `~/.testforge/config.properties`.
- Use prepared statements for every dynamic value.
- Use try-with-resources for JDBC resources.
- Use transactions for multi-table writes.
- Never commit local passwords or production credentials.

No Spring Boot, REST API, microservices or ORM is part of this version.

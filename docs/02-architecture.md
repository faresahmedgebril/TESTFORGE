# 02 — JavaFX + JDBC Architecture

The active stack is Java 21, JavaFX, FXML/CSS, JDBC, SQLite, Maven and JUnit 5.

```text
JavaFX View → Controller → Service → DAO (JDBC) → DatabaseConfig → SQLite file
```

- **View:** displays forms, tables, dialogs and navigation.
- **Controller:** reads UI input, invokes services and refreshes the view.
- **Service:** validates input, checks global/project permissions and applies workflow rules.
- **DAO:** contains prepared SQL statements, JDBC mapping and transactions.
- **Model:** represents users, projects, requirements, test cases, runs and defects.
- **Data Structures:** custom generic structures used by in-memory workflows.

A controller must not contain SQL. A service must not contain SQL. A DAO must not contain screen code. The current workspace controller still builds several tab contents programmatically; splitting those pages into focused controllers is a maintainability improvement, not a claim about the current structure.

## Maven project layout

```text
TESTFORGE/
├── pom.xml
├── archive/
│   ├── database-mysql8-legacy.sql
│   └── database-sqlserver.sql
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
│   ├── css/
│   ├── database/schema-sqlite.sql
│   └── fxml/
└── src/test/java/com/testforge/
```

## Example: save a test case

1. The user enters a case key, title, priority and expected result.
2. `WorkspaceController` reads the fields.
3. `WorkspaceService` validates them and checks the project role.
4. `TestCaseDAO` obtains or creates the project's General suite.
5. It inserts the case, optional first step and optional requirement link in a JDBC transaction.
6. The controller reloads the table.

The current form accepts one initial step. A multi-step editor and step reordering are future work.

## SQLite connection rules

- Canonical active database: a local SQLite file at `~/.testforge/testforge.db`.
- The active schema is `src/main/resources/database/schema-sqlite.sql`.
- `DatabaseInitializer` applies the schema during application startup.
- `DatabaseConfig.getConnection()` is the shared connection factory for every DAO.
- Configure the file path with `TESTFORGE_DB_URL`, JVM property `-Dtestforge.db.url`, or `db.url` in `~/.testforge/config.properties`.
- The JDBC URL must begin with `jdbc:sqlite:`.
- Use prepared statements for dynamic values, try-with-resources for JDBC resources and transactions for multi-table writes.
- Do not commit local configuration, database files or secrets.

The old MySQL 8 and SQL Server scripts are retained under `archive/` for historical reference. They are not used by this application.

No Spring Boot, REST API, microservices or ORM is part of this version.

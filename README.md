# TESTFORGE

**A Java desktop application for managing software testing and quality workflows.**

TESTFORGE uses **Java 21 + JavaFX + FXML/CSS + JDBC + SQLite + Maven + JUnit 5**. It is a single Maven desktop application. It does not use Spring Boot, a REST API, an ORM, or a separate backend service.

## MVP modules

- First-administrator bootstrap and login with salted PBKDF2-HMAC-SHA256 password hashes.
- Project creation and project-member roles.
- Requirements with project-level identifiers and priorities.
- Test suites, test cases, and ordered test steps.
- Test runs, priority-based case scheduling, and PASS / FAIL / BLOCKED execution.
- Defect creation and controlled status transitions, comments, and run-case traceability.
- Execution summary and open-defect reporting.
- Five custom data structures with JUnit tests.

## Architecture

`JavaFX View (FXML/CSS) → Controller → Service → DAO (JDBC) → DatabaseConfig → SQLite file`

Navigation is handled by the JavaFX workspace tabs. The workspace FXML provides the tab host; the current `WorkspaceController` builds the individual tab content. Services validate input and permissions; DAOs execute prepared SQL statements. Every DAO uses the same `DatabaseConfig` connection factory and the same SQLite database file. Connections are opened for an operation and closed with try-with-resources; the database file remains the shared persistent store.

## Requirements

- JDK 21
- Maven 3.9+
- No database server is required
- Internet access once, for Maven dependency resolution

## Database location

On first launch, TESTFORGE creates the database and required tables automatically at:

```text
~/.testforge/testforge.db
```

On Windows, this normally resolves to:

```text
C:\Users\<your-user>\.testforge\testforge.db
```

The location can be overridden in `~/.testforge/config.properties`:

```properties
db.url=jdbc:sqlite:C:/Users/your-user/.testforge/testforge.db
```

The environment variable `TESTFORGE_DB_URL` or JVM property `-Dtestforge.db.url=jdbc:sqlite:...` can also override the location. Do not configure a MySQL or SQL Server JDBC URL; this version uses SQLite.

## Setup and run

1. Open the project in NetBeans or IntelliJ.
2. Allow Maven to download dependencies.
3. Build and test:

   ```bash
   mvn clean verify
   ```

4. Run the desktop app:

   ```bash
   mvn javafx:run
   ```

5. On first launch, create the first administrator. The admin can create users, create projects, and grant project roles.

The application calls `DatabaseInitializer` before showing the login screen. It creates missing tables, indexes, and reporting views in the same SQLite file. No manual SQL Server/MySQL service startup is needed.

## Verification

GitHub Actions builds on JDK 21 and runs the JUnit suite plus an isolated SQLite JDBC persistence test. The integration test creates a temporary database, verifies project-to-requirement-to-test-case traceability, records a failed execution, creates a linked defect, checks reports, and verifies foreign-key integrity.

## Existing MySQL data

The SQLite database is a new local data file. Existing data in a MySQL database is not deleted or copied automatically. Export and migration should be performed separately if the old database contains records that need to be retained.

## Archived database scripts

The old MySQL 8 and SQL Server scripts are preserved under `archive/` for historical reference only. They are not used by the current application. The active schema is `src/main/resources/database/schema-sqlite.sql`.

## Design references

The dashboard and test-management images in the repository are visual references. Their sample numbers and names are mock data, not preloaded database records. The Cafe Zarda project is unrelated and is not part of TESTFORGE.

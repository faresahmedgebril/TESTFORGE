# TESTFORGE

**A JavaFX + MySQL software testing management system.**

This repository contains the project documentation and the complete implementation bundle.

## Get the implementation

Download [the JavaFX source project](implementation/TESTFORGE-implementation.zip), then extract it. It creates a folder named `TESTFORGE/` containing the Maven project, Java source, JavaFX FXML/CSS, JUnit tests and the active MySQL schema.

```bash
cd TESTFORGE
mysql -u root -p < database/schema.sql
mvn clean javafx:run
```

Requirements: JDK 21, Maven 3.9+, and MySQL 8.x. Configure the database through environment variables or `~/.testforge/config.properties`; never commit local credentials.

## Included modules

- Login with PBKDF2 password hashes and first-Admin setup.
- Dashboard and quality metrics.
- Projects and project memberships.
- Requirements and requirement-to-test-case traceability.
- Test suites, test cases and ordered steps.
- Test runs, priority-based scheduling and PASS / FAIL / BLOCKED execution.
- Defect creation from failed execution, assignment, comments and status workflow.
- Execution and traceability reports.
- Five custom data structures with JUnit tests.

## Architecture

`JavaFX FXML/CSS → Controller → Service → DAO/JDBC → MySQL`

The active build is a single Java desktop application. It does not use Spring Boot, REST, React, an ORM, or a separate backend server.

Read [ARCHITECTURE.md](ARCHITECTURE.md) and the [implementation and testing documents](docs/) for design decisions, role rules, database relationships, V-Model, team allocation and workflow.

## Database note

The active MySQL schema is inside the implementation bundle at `TESTFORGE/database/schema.sql`. The pre-existing root-level file named `database` is a legacy SQL Server/T-SQL script and must not be imported for this JavaFX build.

## Verification

GitHub Actions runs Maven compilation and JUnit tests by extracting the source bundle and executing `mvn clean test`. The app needs a locally configured MySQL server to run interactively; automated database integration testing is not included in the current JUnit suite.

## Design references

The original dashboard, projects and test-case mockups remain in the repository as visual references. The values shown in those images are sample data, not records preloaded into the database.
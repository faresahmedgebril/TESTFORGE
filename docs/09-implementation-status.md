# 09 — Current Implementation Status

## Active baseline

The active application is the Java 21 / JavaFX / JDBC / SQLite Maven project on `main`. The SQLite delivery was merged through [Pull Request #9](https://github.com/faresahmedgebril/TESTFORGE/pull/9).

Reviewed main commit: `11b4ed56c07bf10d1d24b08a1ea2ec1dabfa1b98`.

The earlier MySQL/JDBC implementation branch and its SQL schema are historical references. They are not the active runtime configuration.

## Implemented

- Standard Maven layout under `src/main/java`, `src/main/resources` and `src/test/java`.
- Java 21, JavaFX, FXML/CSS, JDBC, SQLite, Maven and JUnit 5.
- First-administrator bootstrap and login with salted PBKDF2-HMAC-SHA256 password hashes.
- One central SQLite connection factory used by all DAOs.
- Automatic schema initialization before the login screen is displayed.
- User and project membership operations with service-layer role checks.
- Project, requirement, test-case, test-run, execution and defect workflows.
- Same-project requirement/test-case and failed-run/defect traceability checks.
- Controlled defect status transitions, comments, reporting queries and audit-log writes.
- Five custom data structures: doubly linked list, circular queue, stack, hash table and binary heap.
- Unit tests and an isolated SQLite JDBC persistence integration test.

## Automated verification

The GitHub Actions workflow on the reviewed `main` commit completed successfully:

- [Main CI run — 16 December 2026](https://github.com/faresahmedgebril/TESTFORGE/actions/runs/49688580571)
- Runner: Ubuntu; Java distribution: Temurin JDK 21.
- Build command: `mvn --batch-mode --no-transfer-progress clean verify`.
- Result: **success**.
- The workflow runs the JUnit suite and the SQLite persistence integration test without requiring an external database server.

The integration test uses a temporary SQLite database. It creates linked user, project, requirement, test-case, run, execution, defect, comment and audit records; checks report totals; verifies requirement-to-case linkage; and runs SQLite foreign-key validation.

This evidence confirms the automated build and database persistence test on CI. It does not confirm that the JavaFX GUI has been manually accepted on the target Windows laptop.

## Current application pages

The workspace currently provides Dashboard, Projects, Users & Access (Admin), Requirements, Test Cases, Test Runs & Execution, Defects and Reports tabs. The workspace tab host is loaded from FXML; the tab content is currently assembled in `WorkspaceController`.

## Known limitations and review findings

- JDBC/database calls are synchronous in JavaFX event handlers. Slow database operations can block the UI thread; move them to JavaFX `Task` / `Service` workers and update controls on the JavaFX Application Thread.
- `WorkspaceController` contains the construction and event handling for multiple pages. Separate page controllers/FXML files would improve maintainability and testability.
- The test-case form currently stores one initial step only. A multi-step editor, step ordering and editing are not complete.
- Edit/delete coverage is incomplete across the entities.
- Defect comments can be added, but a dedicated comment-history panel is not implemented.
- Reports show summary values; PDF/Excel export is not implemented.
- The current JUnit suite does not include a dedicated project-role authorization matrix or automated JavaFX UI acceptance tests.
- Existing MySQL records are not migrated automatically into the new SQLite file.
- Manual end-to-end GUI acceptance on the target Windows machine remains a required release check.

Do not describe this application as production-ready until the local GUI acceptance path and remaining workflow gaps are addressed.

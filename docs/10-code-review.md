# 10 — Code Review Report

## Review target and scope

- Repository: `faresahmedgebril/TESTFORGE`
- Reviewed baseline: `main` at `11b4ed56c07bf10d1d24b08a1ea2ec1dabfa1b98`
- Active runtime: Java 21, JavaFX, FXML/CSS, JDBC and SQLite.
- Review scope: Maven layout, startup and database initialization, controllers, services, DAOs, data structures, automated tests, CI and repository documentation.

This report describes the code present in the reviewed repository. Results from a separate local sandbox or a MariaDB experiment are not treated as evidence for this SQLite branch.

## Overall assessment

The repository is a structured JavaFX/JDBC MVP with a working centralized SQLite persistence path and a successful JDK 21 CI build. It is suitable for continued development and a local demonstration after manual verification.

It should not yet be described as production-ready. The most important remaining engineering concern is synchronous database work on the JavaFX Application Thread, followed by controller separation, incomplete screen workflows and missing UI/authorization test coverage.

## What is implemented

- Maven-standard source and resource layout.
- JavaFX login and first-administrator bootstrap.
- PBKDF2-HMAC-SHA256 password hashing.
- One shared SQLite file and one connection factory used by the DAOs.
- Automatic schema initialization at application startup.
- User/project membership, requirements, test cases, test runs, execution results and defect workflows.
- Service-level role checks and same-project traceability checks.
- Controlled defect status transitions, comments, audit writes and summary reporting.
- Five custom data structures with JUnit tests.
- A SQLite persistence integration test that uses an isolated temporary database.

## Findings

### 1. Database work runs on the JavaFX Application Thread

**Severity: High**

The shared button helper in `WorkspaceController` invokes `safe(action)` directly from the JavaFX event handler. The action then calls `WorkspaceService`, whose methods synchronously call JDBC DAOs. The controller also loads project selectors and initial page data synchronously.

A slow query, disk operation or locked database can therefore freeze the interface until the operation returns.

**Recommended fix:** execute database work in JavaFX `Task` or `Service` workers. Keep control updates on the JavaFX Application Thread, show a loading state, disable duplicate submissions while work is active and surface errors through a consistent UI handler.

### 2. One controller owns several workspace pages

**Severity: Medium**

`WorkspaceController` builds Dashboard, Projects, Users & Access, Requirements, Test Cases, Test Runs, Defects and Reports in one class. It mixes layout creation, input parsing, event handling, data loading and status feedback.

**Recommended fix:** split each page into a focused controller and FXML view. Keep shared navigation/session state in a small workspace coordinator and move reusable table/form helpers into dedicated UI utilities.

### 3. The test-case UI supports only one initial step

**Severity: Medium**

The current Test Cases form exposes one field labelled for the first test step. `WorkspaceService.createTestCase` receives one step value and stores that initial step. The UI does not provide an editor for adding, removing or reordering multiple steps.

**Recommended fix:** add a step editor backed by the existing step model/table. Support multiple actions, expected results, ordering and editing, with validation for empty or duplicate positions.

### 4. Several user-facing workflows remain incomplete

**Severity: Medium**

The current Reports tab displays a summary as text; file export is not implemented. Defect comments can be added, but the page does not display a dedicated comment-history panel. Edit/delete coverage is not complete across all entities.

**Recommended fix:** prioritize the flows required by the project acceptance criteria. Add report export only after the summary calculations are validated, and add comment history and entity editing with service-level permission checks.

### 5. Authorization behavior needs dedicated automated tests

**Severity: Medium**

Role checks are implemented in `WorkspaceService`, but the current test source tree does not contain a dedicated `WorkspaceService` or role-matrix test class. The SQLite integration test exercises DAO persistence, not the complete allow/deny matrix for Admin, Project Manager, Tester and Viewer.

**Recommended fix:** add tests for each role against representative read, create, update and membership operations. Include cross-project access attempts and assert that denied actions do not write data.

### 6. JavaFX UI acceptance is not covered by CI

**Severity: Medium**

The CI workflow runs Maven verification and the automated JUnit/SQLite persistence suite. It does not launch the JavaFX desktop UI or execute a full acceptance journey on the target Windows machine.

**Recommended fix:** perform and record a manual Windows acceptance pass for bootstrap, login, project setup, requirement/test-case creation, test execution, defect workflow and reporting. Consider TestFX or another UI automation approach if the project scope requires repeatable GUI tests.

### 7. Email normalization should use a stable locale

**Severity: Low**

`AuthService` lowercases email addresses with the default JVM locale, while other service code uses `Locale.ROOT`. Locale-sensitive casing can produce inconsistent normalized values on machines configured with certain locales.

**Recommended fix:** use `toLowerCase(Locale.ROOT)` consistently when normalizing email addresses.

## Verification evidence

The reviewed `main` commit completed the GitHub Actions workflow successfully on 16 December 2026:

- [GitHub Actions run](https://github.com/faresahmedgebril/TESTFORGE/actions/runs/49688580571)
- Java: Temurin JDK 21.
- Command: `mvn --batch-mode --no-transfer-progress clean verify`.
- Result: success.

The repository contains JUnit tests for the five custom data structures, password hashing and defect state transitions, plus `SqlitePersistenceIntegrationTest`. The integration test creates linked records in a temporary SQLite database, checks the reporting summary, verifies requirement-to-test-case linkage, checks defect comments and runs `PRAGMA foreign_key_check`.

## Not verified by this review

- Manual launch and acceptance on the user's Windows laptop.
- Visual/layout correctness at the target screen resolution.
- Actual concurrent multi-user usage.
- Automatic migration of records from the old MySQL database.
- A MariaDB integration run for the active SQLite implementation.
- Production deployment, backup/restore and operational monitoring.

## Recommended implementation order

1. Move JDBC calls off the JavaFX Application Thread.
2. Add authorization and authentication service tests.
3. Complete the multi-step test-case editor and the core missing CRUD flows.
4. Separate workspace pages into smaller controllers/views.
5. Add comment history and report export if required by acceptance criteria.
6. Execute and record the complete manual Windows acceptance path.

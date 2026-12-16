# 01 — TESTFORGE Product Requirements

## Product statement
TESTFORGE is a JavaFX desktop application for managing project requirements, test design, execution, defects and quality reporting.

## Users and access
- **Admin:** creates users and projects, manages project membership and global configuration.
- **Project Manager:** manages assigned project work and project membership.
- **Tester:** creates and links requirements and test cases, runs tests and reports defects.
- **Viewer:** read-only access to an assigned project.

The database stores `ADMIN` / `USER` as the global role and `PROJECT_MANAGER` / `TESTER` / `VIEWER` as project roles. Permission checks are implemented in the service layer.

## Functional requirements
| ID | Requirement | Acceptance evidence |
|---|---|---|
| FR-01 | First-time setup creates one initial Admin account; users can log in with email and password. | Bootstrap persistence and authentication scenarios. |
| FR-02 | User passwords are stored as salted PBKDF2-HMAC-SHA256 hashes. | Hash differs per salt; correct and incorrect password verification. |
| FR-03 | Admin can create users and projects and assign project membership roles. | Account, project and membership persistence checks. |
| FR-04 | Project members can view assigned project records according to their role. | Positive and negative authorization checks. |
| FR-05 | Testers and Project Managers can create project requirements with unique project keys, descriptions and priorities. | Required-field, uniqueness and project-boundary checks. |
| FR-06 | Testers and Project Managers can create test cases with suite, priority, expected result and step data. | Test-case/step persistence and validation checks. |
| FR-07 | Test cases can be linked to requirements in the same project. | Traceability and cross-project rejection tests. |
| FR-08 | Testers and Project Managers can create runs, add project test cases, and record PASS / FAIL / BLOCKED. | Run lifecycle, duplicate-case and execution-result checks. |
| FR-09 | FAIL requires an actual result or execution note. | Negative and positive failed-execution checks. |
| FR-10 | Failed execution can create a defect linked to the same project's failed run case. | Defect creation and traceability check. |
| FR-11 | Defects support controlled statuses and comments. | Allowed/forbidden state transitions and comments. |
| FR-12 | Project dashboards show execution totals, pass rate and open defects. | Reports reconcile against saved execution/defect records. |
| FR-13 | Important actions are recorded in the audit log. | Actor, project, entity, action and timestamp checks. |

## Non-functional requirements
- **Security:** prepared statements, password hashing, local database configuration and service-level authorization.
- **Integrity:** foreign keys, unique constraints, transactions for multi-table operations and same-project trace checks.
- **Maintainability:** clear Controller → Service → DAO boundaries.
- **Testability:** JUnit tests run independently of a live database; persistence integration tests use an isolated SQLite file.
- **Usability:** forms provide clear validation errors and the interface remains navigable with keyboard/mouse.
- **Traceability:** requirements link to test cases and failures can link to defects.

## Core workflow
1. Admin creates the initial account, users and project.
2. Admin or Project Manager assigns project members.
3. Tester or Project Manager records requirements and creates test suites/cases.
4. Test cases are linked to requirements in the same project.
5. Tester creates a test run and schedules selected cases.
6. Tester records PASS / FAIL / BLOCKED results.
7. A failure can be linked to a defect; team members update its status and add comments.
8. Project users review execution and defect summaries.

## MVP boundaries
Included: authentication bootstrap, users and membership, projects, requirements, test design, test execution, defect workflow, audit writes and dashboard/report summaries.

Future work: a full multi-step case editor, comprehensive edit/delete flows for every entity, attachments, report export, a dedicated defect-comment history view, asynchronous database operations and automated JavaFX UI acceptance tests. These are not claimed complete.

## Technology decision
The active implementation is one Java 21 JavaFX desktop application using FXML/CSS, JDBC, SQLite, Maven and JUnit 5. The database is a local SQLite file initialized by the application. There is no Spring Boot, REST API, ORM or external database server in this version.

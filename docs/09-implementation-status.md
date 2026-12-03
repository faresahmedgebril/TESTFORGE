# Implementation status

## Branch delivery

The JavaFX/JDBC implementation is being prepared on branch `implementation/javafx-jdbc-mvp`. It uses one root Maven project and the active MySQL schema at `database/schema.sql`. It is intentionally separate from `main` until code review and CI verification are complete.

## Implemented in this branch

- Maven project targeting Java 21, JavaFX and MySQL Connector/J.
- Login and first-administrator bootstrap with PBKDF2-HMAC-SHA256.
- Project/member, requirement, test-case, run/execution, defect and report DAO/service flows.
- Service-level project permission checks and audit events.
- Five custom data structure implementations and JUnit tests.
- JavaFX FXML login/workspace shells with project, requirement, test-case, run, defect, users/access and report tabs.
- MySQL schema for the 13-table design, two reporting views and one stored procedure.

## Verification still required

- GitHub Actions Maven build must pass against the branch.
- Live MySQL 8 setup and DAO smoke tests are not claimed complete.
- Full manual acceptance flow remains: first Admin → user/project → requirement → test case → run → FAIL → linked defect → report.
- The UI is an MVP; detailed edit/delete flows, richer multi-step case editing, attachment uploads and exportable reports remain future work.

Do not call this production-ready until Maven CI, database integration and full acceptance tests are green.

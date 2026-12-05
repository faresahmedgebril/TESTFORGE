# TESTFORGE — Active System Architecture

## 1. Technology decision

The active MVP is one **Java 21 desktop application** built with JavaFX, FXML, CSS, JDBC and MySQL 8.x. Maven manages dependencies and JUnit 5 verifies the data structures and business rules.

No Spring Boot, REST API, web frontend, ORM, or separate backend server is part of this version. Historical proposals that mention those technologies are not active implementation instructions.

## 2. Runtime architecture

```text
JavaFX Views (FXML + CSS)
          ↓
      Controllers
          ↓
       Services     validation, permissions, business rules
          ↓
     DAO / JDBC     prepared statements, transactions, row mapping
          ↓
      MySQL 8.x     database: testforge
```

Controllers handle UI events and refresh views. Services own validation, role checks and workflow decisions. DAOs own SQL. Models represent persisted or session data. Never place SQL in controllers or business rules in FXML.

## 3. Package structure

```text
com.testforge
├── app             JavaFX entry point
├── config          JDBC connection configuration
├── controller      Login and workspace controllers
├── model           User, Project, Requirement, TestCase, Run, Defect
├── service         Authentication, permissions and quality workflows
├── dao             JDBC repositories and SQL operations
├── datastructure   Doubly linked list, queue, stack, hash table, heap
└── util            PBKDF2 password hashing
```

Resources live under `src/main/resources/fxml` and `src/main/resources/css`. JUnit tests live under `src/test/java`.

## 4. Screens and database ownership

| Screen | Primary data |
|---|---|
| Login / first Admin | `users` |
| Dashboard | `vw_project_execution_summary`, `vw_open_defects_by_severity` |
| Projects / access | `projects`, `project_members`, `users` |
| Requirements | `requirements`, `requirement_test_cases` |
| Test Design | `test_suites`, `test_cases`, `test_case_steps` |
| Test Runs | `test_runs`, `test_run_cases` |
| Defects | `defects`, `defect_comments` |
| Audit / Reports | `audit_logs`, reporting views, `sp_project_execution_summary` |

## 5. Active database baseline

The canonical MySQL database name is **`testforge`**. Its installation script is `database/schema.sql`. The schema contains these 13 tables:

`users`, `projects`, `project_members`, `requirements`, `test_suites`, `test_cases`, `test_case_steps`, `requirement_test_cases`, `test_runs`, `test_run_cases`, `defects`, `defect_comments`, `audit_logs`.

It also defines `vw_project_execution_summary`, `vw_open_defects_by_severity` and `sp_project_execution_summary`.

The old SQL Server script is archived at `archive/database-sqlserver.sql`; it is not the MySQL schema.

## 6. Access model

- `users.global_role`: `ADMIN` or `USER`.
- `project_members.project_role`: `PROJECT_MANAGER`, `TESTER` or `VIEWER`.
- Admin manages global accounts, projects and project membership.
- Project Manager manages project work and membership.
- Tester creates requirements/test cases, executes runs and reports defects.
- Viewer has read-only project access.

All project permission checks happen in the service layer. Hiding UI controls is not an authorization mechanism.

## 7. Core workflow rules

1. A requirement and linked test case must belong to the same project.
2. A run case can appear only once per test run.
3. PASS / FAIL / BLOCKED results record executor and execution timestamp.
4. FAIL requires an actual result or an explanatory execution note.
5. A defect linked to execution must reference a failed `run_case_id` from the same project.
6. Defect status transitions are validated centrally; reopening is explicit.
7. Projects with execution history should be archived rather than hard-deleted.
8. Pass rate = `PASS / (PASS + FAIL + BLOCKED)`; NOT_RUN is reported separately.
9. Important state changes are written to `audit_logs`.

## 8. Data structures

| Structure | Workflow role |
|---|---|
| Doubly linked list | Ordered in-memory draft of a test step |
| Stack | LIFO undo history primitive, covered by JUnit |
| Circular queue | FIFO run scheduling after priority selection |
| Hash table | In-memory case lookup by ID during run scheduling |
| Binary heap | Select high-priority test cases before queueing |

These structures do not replace MySQL tables or indexes.

## 9. Database configuration and secrets

Default JDBC URL:

```text
jdbc:mysql://localhost:3306/testforge?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
```

Configuration is read from environment variables first, then `~/.testforge/config.properties`. Real credentials must never be committed. Use a least-privilege MySQL account.

## 10. Verification status

- JUnit verifies the custom structures, PBKDF2 hash/verify behavior and defect workflow rules.
- CI runs `mvn clean verify` on JDK 21.
- DAO integration against a live MySQL 8 instance and the full acceptance flow must be run locally before final hand-off.

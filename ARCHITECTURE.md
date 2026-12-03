# TESTFORGE — Active Architecture

## 1. Technology decision

TESTFORGE's active MVP is a **Java 21 desktop application** built with JavaFX, FXML, CSS, JDBC and MySQL 8.x. The older project handbook describes a Spring Boot / Thymeleaf web concept; it remains a historical requirements reference only. Do not build a REST API, React client, Spring service or ORM for this version.

## 2. Runtime architecture

```text
JavaFX Views (FXML + CSS)
          ↓
     Controllers
          ↓
      Services  — validation, permissions, business rules
          ↓
    DAO / JDBC  — prepared statements, row mapping, transactions
          ↓
    MySQL 8.x / InnoDB
```

Controllers handle UI events and refresh views. Services own business rules and authorization. DAOs own SQL and JDBC. Models represent users, projects and workflow values. Do not place SQL in controllers or business rules in FXML.

## 3. Package structure

```text
com.testforge
├── app             Application entry point and AppContext
├── config          Database connection and local configuration
├── controller      Login and main workspace controllers
├── model           Session, roles, execution and defect states
├── service         Authentication, permissions and quality workflows
├── dao             JDBC repositories / queries
├── datastructure   Custom list, stack, queue, hash table and heap
└── util            Password hashing and shared utilities
```

Resources are under `src/main/resources/fxml` and `src/main/resources/css`. JUnit tests are under `src/test/java`. Keep one Maven project for this MVP.

## 4. Screens and data ownership

| Screen | Main database objects |
|---|---|
| Login / first Admin | `users` |
| Dashboard | `vw_project_execution_summary`, `vw_open_defects_by_severity` |
| Projects / team | `projects`, `project_members`, `users` |
| Requirements | `requirements`, `requirement_test_cases` |
| Test Suites | `test_suites` |
| Test Cases / steps | `test_cases`, `test_case_steps` |
| Test Runs / execution | `test_runs`, `test_run_cases` |
| Defects / comments | `defects`, `defect_comments` |
| Reports / audit | reporting views, `audit_logs` |

## 5. Database baseline

The active schema is `database/schema.sql`, database name **`testforge`**, matching the user-supplied MySQL 8.x file and ERD. It has 13 tables:

`users`, `projects`, `project_members`, `requirements`, `test_suites`, `test_cases`, `test_case_steps`, `requirement_test_cases`, `test_runs`, `test_run_cases`, `defects`, `defect_comments`, `audit_logs`.

It also defines `vw_project_execution_summary`, `vw_open_defects_by_severity` and `sp_project_execution_summary`. There are no `roles`, `user_roles`, `test_plans` or `test_results` tables in this baseline. Do not write code against those names without an approved migration.

The root-level file named `database` in the original repository is an old SQL Server/T-SQL script. Do not import it into MySQL.

## 6. Access model

- `users.global_role`: `ADMIN` or `USER`.
- `project_members.project_role`: `PROJECT_MANAGER`, `TESTER` or `VIEWER`.
- Admin manages global accounts.
- Project Manager manages the project and memberships.
- Tester can design and execute cases within the project.
- Viewer has read-only access.
- Enforce permission checks in the service layer, not only by hiding UI controls.

## 7. Core business rules

1. Requirements, test cases and runs must belong to the same project before trace links are created.
2. One test case can appear only once in a test run.
3. PASS / FAIL / BLOCKED results store the executor and execution time.
4. FAIL requires an actual result or an explanatory execution note.
5. A defect created from a failed run case stores the source `run_case_id` from the database record.
6. Defects move through controlled statuses; reopen is explicit.
7. Projects with execution history are archived, not hard-deleted.
8. Pass rate = `PASS / (PASS + FAIL + BLOCKED)`. `NOT_RUN` is reported separately.
9. Important state changes are recorded in `audit_logs`.

## 8. Data structures in the application

| Structure | Workflow role |
|---|---|
| Doubly linked list | Ordered in-memory test-step editing |
| Stack | LIFO draft-step operation |
| Circular queue | FIFO test-run execution batch |
| Hash table | In-memory lookup of cases by ID in a batch |
| Binary heap | Priority ordering before enqueueing test cases |

These structures do not replace relational tables or MySQL indexes. Each has JUnit edge-case tests.

## 9. Database connection and secrets

Example JDBC URL:

```text
jdbc:mysql://localhost:3306/testforge?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
```

Read configuration from environment variables first, then `~/.testforge/config.properties`. The real password/config file must never be committed. Use a least-privilege MySQL account. Because this is a desktop application connecting directly to MySQL, credentials on a workstation are not a server-side security boundary.

## 10. Verification scope

- Unit tests: custom data structures, PBKDF2 password hashing and pure workflow rules.
- Integration tests still required against a local MySQL instance: DAO persistence, FK rejection, transactions and report views.
- System acceptance path: login → project → requirement → test case → test run → FAIL → linked defect → report.
- Full Maven/JavaFX build and live DB run must be confirmed on a workstation with JDK 21, Maven and MySQL installed.
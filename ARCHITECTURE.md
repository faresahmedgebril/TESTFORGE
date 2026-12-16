# TESTFORGE — Active System Architecture

## 1. Technology decision

The active MVP is one **Java 21 desktop application** built with JavaFX, FXML, CSS, JDBC and SQLite. Maven manages dependencies and JUnit 5 verifies the data structures, business rules and persistence workflow.

No Spring Boot, REST API, web frontend, ORM, database server or separate backend service is part of this version.

## 2. Runtime architecture

\`\`\`text
JavaFX Views (FXML + CSS)
          ↓
      Controllers       Navigation and UI events
          ↓
       Services         Validation, permissions, business rules
          ↓
        DAOs            Prepared SQL, transactions, row mapping
          ↓
    DatabaseConfig      One central SQLite connection factory
          ↓
   ~/.testforge/testforge.db
\`\`\`

Controllers handle UI events and refresh views. Services own validation, role checks and workflow decisions. DAOs own SQL. All DAOs obtain connections from the same \`DatabaseConfig\` class, which opens connections to one SQLite file. Each operation closes its own connection safely; this is not a separate database per page.

## 3. Package structure

\`\`\`text
com.testforge
├── app             JavaFX entry point
├── config          DatabaseConfig and DatabaseInitializer
├── controller      Login and workspace controllers
├── model           User, Project, Requirement, TestCase, Run, Defect
├── service         Authentication, permissions and quality workflows
├── dao             JDBC SQL operations and row mapping
├── datastructure   Doubly linked list, queue, stack, hash table, heap
└── util            PBKDF2 password hashing
\`\`\`

Resources live under \`src/main/resources/fxml\`, \`src/main/resources/css\` and \`src/main/resources/database\`. JUnit tests live under \`src/test/java\`.

## 4. Screens and database ownership

| Screen | Primary data |
|---|---|
| Login / first Admin | \`users\` |
| Dashboard | \`vw_project_execution_summary\`, \`vw_open_defects_by_severity\` |
| Projects / access | \`projects\`, \`project_members\`, \`users\` |
| Requirements | \`requirements\`, \`requirement_test_cases\` |
| Test Design | \`test_suites\`, \`test_cases\`, \`test_case_steps\` |
| Test Runs | \`test_runs\`, \`test_run_cases\` |
| Defects | \`defects\`, \`defect_comments\` |
| Audit / Reports | \`audit_logs\`, reporting views |

## 5. Active database baseline

The SQLite schema is \`src/main/resources/database/schema-sqlite.sql\`. It creates 13 tables: users, projects, project_members, requirements, test_suites, test_cases, test_case_steps, requirement_test_cases, test_runs, test_run_cases, defects, defect_comments and audit_logs.

It also defines \`vw_project_execution_summary\` and \`vw_open_defects_by_severity\`. SQLite does not support stored procedures; reporting is provided through views and DAO queries.

## 6. Access model

- \`users.global_role\`: \`ADMIN\` or \`USER\`.
- \`project_members.project_role\`: \`PROJECT_MANAGER\`, \`TESTER\` or \`VIEWER\`.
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
5. A defect linked to execution must reference a failed \`run_case_id\` from the same project.
6. Defect status transitions are validated centrally; reopening is explicit.
7. Projects with execution history should be archived rather than hard-deleted.
8. Pass rate = \`PASS / (PASS + FAIL + BLOCKED)\`; NOT_RUN is reported separately.
9. Important state changes are written to \`audit_logs\`.

## 8. Data structures

| Structure | Workflow role |
|---|---|
| Doubly linked list | Ordered in-memory draft of a test step |
| Stack | LIFO undo history primitive, covered by JUnit |
| Circular queue | FIFO run scheduling after priority selection |
| Hash table | In-memory case lookup by ID during run scheduling |
| Binary heap | Select high-priority test cases before queueing |

These structures do not replace SQLite tables or indexes.

## 9. Database configuration

Default database file: \`~/.testforge/testforge.db\`.

The application creates its parent directory and initializes tables on startup. The path can be overridden through \`TESTFORGE_DB_URL\`, JVM property \`testforge.db.url\`, or \`db.url\` in \`~/.testforge/config.properties\`. All configured JDBC URLs must use the \`jdbc:sqlite:\` prefix.

Each DAO obtains a short-lived connection through \`DatabaseConfig.getConnection()\`. Foreign-key enforcement and a busy timeout are applied to every connection; WAL journaling is enabled during initialization.

## 10. Verification status

- JUnit verifies custom data structures, PBKDF2 hash/verify behavior and defect workflow rules.
- SQLite integration tests exercise the persistence workflow in an isolated temporary database.
- CI runs \`mvn clean verify\` on JDK 21.
- The full JavaFX acceptance flow should still be run locally in NetBeans or IntelliJ before final hand-off.

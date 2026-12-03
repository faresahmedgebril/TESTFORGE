# TestForge — Architecture and Database Design

**Status:** Proposed baseline 0.1  
**Principle:** Java-only application code, clear boundaries, relational integrity, and traceability-first domain design.

## 1. Proposed technology stack

| Concern | Choice | Reason |
|---|---|---|
| Language | Java 25 LTS | Stable baseline and broad library compatibility |
| Build | Maven | Reproducible builds and dependency management |
| Desktop UI | JavaFX 25 | Native Java UI; no HTML/JavaScript frontend |
| Backend | Spring Boot 4.2 REST API | Centralizes business rules, authorization and transactions |
| Persistence | Spring Data JPA / Hibernate | Typed repositories and relational mapping |
| Database | MySQL 8.x with InnoDB | Relational constraints, transactions and indexing |
| Schema migration | Flyway | Versioned, reviewable database changes |
| Security | Spring Security + BCrypt + short-lived access token | Central authorization and password protection |
| Validation | Jakarta Bean Validation | Consistent request validation |
| Unit tests | JUnit Jupiter + Mockito (versions managed by the Spring Boot BOM) | Fast isolated service/domain tests |
| API/database tests | Spring Boot 4.2 Test + Testcontainers where available | Verify real integration behaviour |
| UI tests | TestFX | JavaFX interaction tests |
| Coverage | JaCoCo | Coverage reporting, not a substitute for assertions |
| Logging | SLF4J / Logback | Consistent diagnostics without sensitive data |

Pin compatible dependency versions in the Maven parent/BOM. Avoid arbitrary versions in individual modules.

## 2. System architecture

Use a client-server architecture even though both sides are Java. JavaFX is the presentation client; Spring Boot is the single source of business rules and data access. The desktop client must never connect directly to MySQL.

    Users (Admin / Manager / QA / Developer)
                     |
                     v
             JavaFX Desktop UI
                     |
            HTTPS REST / JSON
                     |
                     v
             Spring Boot API
                     |
              Spring Security
                     |
              Controllers
                     |
            Application Services
                     |
          Domain Model / Rules
                     |
           Spring Data Repositories
                     |
                     v
                   MySQL
                     ^
                     |
              Flyway Migrations

Request flow:
1. JavaFX sends a typed request to the REST API.
2. Spring Security authenticates the request and checks role/project permissions.
3. Controller validates request shape and delegates to an application service.
4. Service enforces domain rules and opens a transaction where required.
5. Repository reads/writes entities in MySQL.
6. Service returns a DTO; controller maps it to an HTTP response.
7. JavaFX renders the response and displays validation/error messages.

## 3. Code organization

Recommended Maven multi-module structure:

    testforge/
    ├── pom.xml
    ├── testforge-domain/
    │   └── src/main/java/.../domain/
    │       ├── model/
    │       ├── enums/
    │       ├── rules/
    │       └── exceptions/
    ├── testforge-api/
    │   └── src/main/java/.../api/
    │       ├── config/
    │       ├── security/
    │       ├── controller/
    │       ├── dto/
    │       ├── mapper/
    │       ├── service/
    │       ├── repository/
    │       └── validation/
    ├── testforge-desktop/
    │   └── src/main/java/.../desktop/
    │       ├── app/
    │       ├── navigation/
    │       ├── controller/
    │       ├── viewmodel/
    │       ├── client/
    │       └── validation/
    ├── testforge-api/src/main/resources/db/migration/
    └── docs/

Keep domain rules independent from JavaFX, HTTP and persistence. Controllers should not contain SQL or business calculations. Repositories should not make permission decisions. Use DTOs at API boundaries; do not serialize JPA entities directly.

## 4. Domain relationships

- One User has many Role assignments through UserRoles.
- One User may own multiple Projects.
- Projects and Users are many-to-many through ProjectMembers.
- A Project owns many Requirements, TestSuites, TestRuns and Defects.
- A TestSuite contains many TestCases; each TestCase has ordered TestSteps.
- Requirements and TestCases are many-to-many through RequirementTestCases.
- A TestRun contains many TestRunCases (the immutable selected-case snapshot); each TestRunCase references one TestCase.
- A TestRunCase has a current display status (Not Run, Pass, Fail, Blocked) and may have many append-only TestExecution attempts.
- TestExecution stores only an actual attempt (Pass, Fail, Blocked), executor, actual result, and attempt number.
- A Defect may link to several TestExecutions through DefectExecutions.
- A Defect has many DefectComments.
- Important user actions create AuditLogs.

## 5. Relational schema baseline

Use InnoDB, BIGINT generated primary keys, UTC timestamps, utf8mb4, and explicit foreign-key names. Use DECIMAL only for actual decimal quantities; never use floating point for IDs or counters.

| Table | Important columns | Constraints / indexes |
|---|---|---|
| users | user_id, email, password_hash, full_name, is_active, created_at, updated_at | PK; unique normalized email |
| roles | role_id, role_code, role_name | PK; unique role_code |
| user_roles | user_id, role_id | Composite PK; both FKs |
| projects | project_id, project_key, name, description, owner_id, status, created_at | PK; unique project_key; index owner_id |
| project_members | project_id, user_id, project_role, joined_at | Composite PK; FKs; index user_id |
| requirements | requirement_id, project_id, requirement_key, title, description, priority, status, created_by, created_at | PK; unique(project_id, requirement_key); index project_id/status |
| test_suites | suite_id, project_id, name, description, created_by, created_at | PK; index project_id |
| test_cases | test_case_id, suite_id, case_key, title, preconditions, priority, test_type, is_active, created_by | PK; unique(suite_id, case_key); index suite_id/priority |
| test_steps | step_id, test_case_id, step_order, action, test_data, expected_result | PK; unique(test_case_id, step_order); ordered index |
| requirement_test_cases | requirement_id, test_case_id, linked_at, linked_by | Composite PK; reverse index(test_case_id) |
| test_runs | test_run_id, project_id, run_name, environment, build_version, status, started_by, started_at, finished_at | PK; indexes project_id/started_at and status |
| test_run_cases | test_run_id, test_case_id, execution_order, current_status | Composite PK; unique(run_id, execution_order); FKs; status index |
| test_executions | execution_id, test_run_id, test_case_id, attempt_no, executed_by, result, actual_result, notes, started_at, finished_at | PK; composite FK to test_run_cases; unique(run_id, test_case_id, attempt_no); indexes run_id/result and test_case_id |
| defects | defect_id, project_id, defect_key, title, description, steps_to_reproduce, expected_result, actual_result, severity, priority, status, reported_by, assigned_to, created_at, resolved_at | PK; unique(project_id, defect_key); indexes project_id/status/severity and assigned_to/status |
| defect_executions | defect_id, execution_id, relationship_type | Composite PK; FKs; reverse index(execution_id) |
| defect_comments | comment_id, defect_id, author_id, body, created_at, updated_at | PK; index defect_id/created_at |
| attachments | attachment_id, project_id, uploaded_by, storage_key, original_name, mime_type, size_bytes, checksum, created_at | PK; index project_id; validate size/type |
| audit_logs | audit_id, actor_id, project_id, entity_type, entity_id, action, before_json, after_json, occurred_at | PK; indexes project_id/occurred_at and entity_type/entity_id |

## 6. Data integrity rules

- Normalize emails before storage and enforce uniqueness in the database.
- Use composite keys for pure junction tables (user_roles, requirement_test_cases).
- Prevent duplicate project-scoped requirement and defect identifiers.
- Use unique step ordering within each test case.
- Use explicit attempt_no so retesting never overwrites prior execution evidence.
- Use transactions when creating a defect from an execution or completing a test run.
- Prefer soft deactivation (is_active) for users and test cases where history must remain intact.
- Avoid cascading deletion of requirements, executions, defects and audit evidence.
- Restrict uploads by MIME type, maximum size, generated storage key and checksum. Store bytes outside the relational database for the MVP; store metadata in attachments.

## 7. Indexing and query design

Start with indexes matching screens and reports:
- project workspaces: project_members(user_id) and projects(owner_id);
- requirements: (project_id, status) and unique (project_id, requirement_key);
- test-case browsing: (suite_id, priority) and ordered test_steps(test_case_id, step_order);
- test-run monitoring: (project_id, started_at) and (test_run_id, result);
- defect queues: (project_id, status, severity) and (assigned_to, status).

Use EXPLAIN with representative data before adding indexes. Indexes consume storage and slow writes, so do not index every column.

## 8. Transaction boundaries

- Creating a test case with steps and requirement links is one transaction.
- Starting a run and snapshotting its selected test cases in test_run_cases is one transaction.
- Recording an execution attempt and updating the selected run-case current_status is one transaction.
- Recording an execution and creating linked defects is one transaction.
- Changing a defect status and writing its audit record is one transaction.
- Dashboard reads are read-only and paginated; aggregate queries should run in the database where practical.

## 9. Security baseline

- Hash passwords; never encrypt them reversibly or store plaintext.
- Enforce authorization in the API on every endpoint and verify project membership.
- Use prepared statements/JPA parameters; never build SQL by string concatenation.
- Validate DTOs on the server; client validation is only a usability feature.
- Keep secrets in environment variables or ignored local configuration.
- Never commit tokens, passwords, production data or real user evidence.
- Record security-sensitive role, membership and defect-state changes in audit_logs.


## 10. Version baseline and licensing note

The current repository baseline targets **JDK 25 LTS + JavaFX 25 + Spring Boot 4.2.0**. Spring Boot 4.2.0 supports Java 17 through 27 and Maven 3.6.3 or later. JavaFX 25 is an LTS line and runs on JDK 25. Use a current OpenJDK distribution such as Eclipse Temurin for development, and pin exact patch updates in CI once the team freezes the environment.

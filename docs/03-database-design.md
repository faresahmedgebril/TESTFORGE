# 03 — Database Design

## 1. Design goals

The database is the source of truth for TESTFORGE. Design for referential integrity, traceability and auditability first. Target Third Normal Form (3NF); add denormalized report tables only after measuring a real query bottleneck and documenting the trade-off.

## 2. Proposed entities

| Table | Purpose | Key relationships |
|---|---|---|
| users | User identity, display name, email, password hash, active flag | M:N roles; M:N projects |
| roles | QA_ENGINEER, DEVELOPER, PROJECT_MANAGER, ADMIN | M:N users |
| user_roles | User-to-role junction | FK users, FK roles |
| projects | Project metadata and lifecycle status | 1:M requirements, suites, plans; M:N users |
| project_members | Project membership and project-level participation | FK projects, FK users |
| requirements | Requirement ID, title, detail, priority, acceptance criteria, status | FK project; M:N test cases |
| test_suites | Logical grouping of test cases | FK project |
| test_cases | Title, objective, preconditions, test data, priority, status | FK suite; M:N requirements; 1:M steps |
| test_steps | Ordered action/data/expected-result records | FK test case |
| requirement_test_cases | Traceability junction | FK requirement, FK test case |
| test_plans | Selected test scope and planned window | FK project |
| test_plan_cases | Test cases included in a plan | FK plan, FK test case |
| test_runs | One execution cycle for a plan | FK plan, FK executor |
| test_results | One case outcome in one run, actual result and notes | FK run, FK test case, FK executor |
| defects | Defect detail, severity, priority, status and assignment | FK project, FK test case, optional FK result/reporter/assignee |
| audit_logs | Who changed what and when | optional FK actor; polymorphic entity reference |

## 3. Cardinalities

- User ↔ Role: many-to-many through `user_roles`.
- User ↔ Project: many-to-many through `project_members`.
- Project → Requirement, TestSuite, TestPlan, Defect: one-to-many.
- TestSuite → TestCase: one-to-many.
- TestCase → TestStep: one-to-many.
- Requirement ↔ TestCase: many-to-many through `requirement_test_cases`.
- TestPlan ↔ TestCase: many-to-many through `test_plan_cases`.
- TestPlan → TestRun: one-to-many.
- TestRun → TestResult: one-to-many.
- TestResult → Defect: zero-to-many (a single failure may lead to more than one tracked defect if the team chooses that workflow).

## 4. Important constraints

- `users.email` must be UNIQUE and normalized consistently (trim + lower-case).
- `projects.project_key` must be UNIQUE.
- Requirement IDs should be unique within a project: UNIQUE(project_id, requirement_key).
- Test-case IDs should be unique within a project: UNIQUE(project_id, test_case_key).
- Test-step order should be unique within its test case: UNIQUE(test_case_id, step_order).
- Junction tables should have composite unique/primary keys to prevent duplicate links.
- Defect severity and priority are separate concepts and must use separate columns.
- A test result must belong to a run and a test case.
- Use explicit status values and valid transitions; never accept arbitrary free-text state names.
- Use foreign keys with deliberate delete behavior. Do not cascade-delete historical execution evidence.

## 5. Indexing strategy

Start with indexes for:
- Every foreign-key column used in joins.
- `projects.project_key`, `users.email`.
- `requirements(project_id, status, priority)`.
- `test_cases(suite_id, status, priority)`.
- `test_results(run_id, outcome)`.
- `defects(project_id, status, severity, priority)`.
- `test_runs(plan_id, created_at)`.

Do not add indexes blindly. Check query plans with EXPLAIN and measure read/write impact.

## 6. Transaction boundaries

At minimum, one execution-result save should atomically:
1. Validate that the run is open and the case belongs to its plan.
2. Insert the result.
3. If requested, create a defect and link it to the result.
4. Add the audit event.
5. Commit only if every step succeeds; otherwise roll back.

## 7. Data handling rules

- Use `BIGINT` or generated numeric keys for internal primary keys; use stable human-readable keys for display.
- Use `VARCHAR` for bounded text, `TEXT` for longer descriptions, and UTC timestamps.
- Use `DECIMAL` for any actual decimal measurements; do not use floating-point for exact business values.
- Store password hashes only.
- Avoid storing lists in CSV/text fields; model relationships with junction tables.
- Audit logs should preserve historical evidence even when current records are archived.

## 8. Deliverables

- ERD: [diagrams/erd.mmd](diagrams/erd.mmd)
- Data dictionary (table purpose, column, type, nullability, key and validation rule).
- Ordered Flyway migrations under `testforge-api/src/main/resources/db/migration`.
- Seed data using valid, linked example records.
- Repository integration tests for CRUD, constraints and rollback.

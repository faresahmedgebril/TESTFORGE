# Database Design — Draft Baseline

## 1. Database objectives

The schema must preserve business relationships, prevent invalid cross-project links, support historical test evidence, and provide efficient dashboard queries. Normalize transactional entities first; add indexes for measured query paths rather than duplicating data prematurely.

Proposed engine: MySQL with InnoDB, utf8mb4, foreign keys, transactions, and explicit indexes.

## 2. Main entities

| Entity | Purpose | Important constraints |
|---|---|---|
| app_user | Platform accounts | Unique username and email; password_hash only |
| role | Platform/project role definitions | Unique role code |
| permission | Permission catalogue | Unique permission code |
| user_role | Global account role mapping | Composite primary key |
| role_permission | Role-to-permission mapping | Composite primary key |
| project | Workspace and project key | Unique project key |
| project_member | Project-scoped user membership | Composite key; one row per project/user/role |
| requirement | Business/system requirement | Unique key within project |
| design_artifact | Architecture, component, interface, or detailed design item | Unique key within project |
| requirement_design | Requirement-to-design traceability | Composite key |
| test_suite | Group of test cases | Unique key within project |
| test_case | Reusable test definition | Unique key within suite |
| test_step | Ordered action/data/expected-result step | Unique step order within a test case |
| requirement_test_case | Requirement coverage mapping | Composite key |
| test_cycle | Planned execution campaign | Unique key within project |
| test_execution | Historical execution attempt | Multiple attempts per test case are allowed |
| defect | Defect record | Unique key within project |
| execution_defect | Link between execution evidence and defect | Composite key |
| audit_event | Business change history | Indexed by project and time |

## 3. Relationships

- One project has many members, requirements, design artifacts, test suites, test cycles, and defects.
- A user can belong to many projects; a project can contain many users.
- A requirement can link to multiple design artifacts and multiple test cases.
- A test suite contains many test cases; a test case contains ordered test steps.
- A test cycle contains many execution attempts; a test case can be executed repeatedly across cycles.
- A test execution may be linked to one or more defects.
- An audit event belongs to a project and records the actor and affected entity.

## 4. Normalization rules

- Store users once; do not duplicate names/emails in execution and defect tables.
- Store project membership and role mapping separately from the account.
- Store each test step as a row, not as a comma-separated or JSON list.
- Store requirement/design/test-case traceability as junction tables.
- Store actual execution results separately from the reusable test-case definition.
- Do not store a calculated pass rate or coverage percentage as authoritative data; calculate it from filtered source records.
- Avoid a polymorphic trace table with entity_type/entity_id as the only foreign-key mechanism in the MVP. Explicit junction tables provide enforceable referential integrity.

## 5. Critical indexes

- app_user(username), app_user(email)
- project(project_key)
- requirement(project_id, requirement_key), requirement(project_id, status)
- design_artifact(project_id, artifact_key)
- test_suite(project_id, suite_key)
- test_case(suite_id, case_key), test_case(priority)
- test_cycle(project_id, cycle_key), test_cycle(project_id, status)
- test_execution(cycle_id, result), test_execution(test_case_id, started_at)
- defect(project_id, status), defect(project_id, severity, priority)
- audit_event(project_id, created_at)

## 6. Transaction boundaries

- Create project + initial manager membership: one transaction.
- Add requirement + trace links: one transaction.
- Create test case + ordered steps + requirement links: one transaction.
- Record execution + audit event: one transaction.
- Create defect from execution + execution_defect link + audit event: one transaction.
- Defect status update + audit event: one transaction.

A transaction either commits all related changes or none of them.

## 7. Historical integrity

A test case is a reusable definition; an execution is evidence that a particular version was tested at a particular time. Execution rows must retain the observed result, actual result, environment, executor, and timestamps even when the test case changes later. Store a test-case version number or immutable snapshot reference with each execution.

## 8. Migration/reconciliation gate

The repository contains a prior documentation archive with a database SQL file and ERD images. This draft schema has not been validated against those artifacts. Before implementing it:
1. Extract and review the existing SQL and ERD.
2. Map each existing table/relationship to this draft.
3. Identify missing features and conflicting names/keys.
4. Keep compatible existing structures.
5. Produce a versioned migration plan for changes.
6. Obtain team review before applying any destructive migration.

Do not run docs/sql/001_initial_schema.sql against a database that contains valuable data without a reviewed backup and migration plan.
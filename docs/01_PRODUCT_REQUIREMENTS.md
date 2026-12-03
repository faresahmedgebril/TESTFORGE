# TestForge — Product Requirements Baseline

**Status:** Draft 0.1
**Delivery model:** V-Model
**Implementation constraint:** Java across the application
**Quality priorities:** database integrity, meaningful data structures, maintainable software design, and test evidence.

## Product vision

TestForge is a role-based software quality management platform for small development teams and academic projects. It connects QA Engineers, Developers, and Project Managers through one workflow for requirements, test design, test execution, defect reporting, and quality review.

Its core value is traceability: a team can move from a requirement to its test cases, execution evidence, and defects, then use that evidence to judge release readiness.

## Actors and permissions

| Role | Responsibilities | Permission boundary |
|---|---|---|
| Administrator | Manage users, roles, and platform configuration | Platform-wide administration |
| Project Manager | Create projects, manage members, review progress and release readiness | Project oversight; cannot silently alter test evidence |
| QA Engineer | Create requirements and test assets, execute tests, report defects, retest fixes | Test design and execution |
| Developer | View assigned defects, investigate, comment, submit fixes, change defect status | Defect workflow; cannot rewrite original execution evidence |

Every action must be authorized by the server. Hiding a JavaFX button is not an authorization control.

## MVP scope

Included: authentication and RBAC; user/project management; project requirements; test suites, test cases and ordered steps; requirement-to-test-case traceability; test runs with environment/build metadata; execution outcomes (Pass, Fail, Blocked, Not Run); defects with reproduction details, severity, priority, status and assignment; defect-to-execution links; dashboards; and audit history.

Deferred: cloud multi-tenancy, third-party integrations, automated browser execution, AI-generated tests/triage, billing, enterprise SSO, and native mobile apps.

## Functional requirements

| ID | Requirement | Acceptance evidence |
|---|---|---|
| FR-001 | Authenticate registered users using email and password. | Valid credentials open the correct workspace; invalid credentials disclose no account/password detail. |
| FR-002 | Enforce role permissions on the server. | API tests prove allowed and denied actions for each role. |
| FR-003 | Administrator creates, deactivates and assigns user roles. | Changes persist and appear in audit history. |
| FR-004 | Manager creates projects and manages members. | Project key is unique; unauthorized users cannot access project data. |
| FR-005 | QA Engineer creates project requirements. | Each requirement has a stable project-scoped ID and title/description. |
| FR-006 | QA Engineer creates suites, cases and ordered steps. | Step order is deterministic; invalid cases cannot be saved. |
| FR-007 | Requirements and test cases support many-to-many traceability. | Traceability appears in both directions; duplicate links are prevented. |
| FR-008 | QA Engineer creates test runs with environment and build information. | Run captures creator, project, environment, build, status and timestamps. |
| FR-009 | Tester records execution attempts for cases in a run. | Each attempt records result, actual result, executor, timestamps and attempt number. |
| FR-010 | Tester creates defects from failed executions. | Defect includes reproduction steps, expected/actual results, severity, priority and evidence links. |
| FR-011 | Developer updates assigned defect workflow fields and comments. | Unauthorized roles cannot resolve or reassign defects outside their permissions. |
| FR-012 | Manager views project-level quality metrics. | Dashboard values reconcile with persisted runs, executions and defects. |
| FR-013 | Preserve an audit trail for important changes. | Tests verify actor, action, target, timestamp and before/after values where applicable. |

## Non-functional requirements

- NFR-001 Data integrity: primary keys, foreign keys, unique constraints and transactions.
- NFR-002 Security: strong password hashing, server-side authorization, validation, parameterized persistence and no secret logging.
- NFR-003 Performance: ordinary paginated list queries target under 2 seconds on the agreed local dataset and hardware.
- NFR-004 Maintainability: layered architecture, dependency injection, DTOs, centralized validation and consistent exception handling.
- NFR-005 Reliability: failed operations must not leave partial run or defect data.
- NFR-006 Usability: actionable validation errors; status is not conveyed by color alone.
- NFR-007 Testability: business rules can be tested without JavaFX or a live database.
- NFR-008 Portability: document supported desktop OS, JDK and MySQL versions.
- NFR-009 Traceability: every functional requirement maps to verification activity before release.
- NFR-010 Recovery: document backup, restore and migration procedures.

## Primary use-case flow

1. Administrator creates users and assigns roles.
2. Manager creates a project and adds QA Engineers and Developers.
3. QA Engineer records requirements and creates a suite, cases, steps and requirement links.
4. QA Engineer starts a run for a selected build/environment.
5. Tester executes cases and records results.
6. A failed execution is used to report a defect with reproducible evidence.
7. Developer investigates and moves the defect through its workflow.
8. QA Engineer retests the fix and records a new execution attempt.
9. Manager reviews traceability, defect status and execution metrics before release.

## Definition of Done

A feature is complete only when its requirement and design are documented; database constraints/migration are included where needed; business logic is in the service layer; authorization and validation are covered; unit and integration tests pass; mapped V-Model evidence is attached or referenced; critical/high defects are resolved or explicitly risk-accepted; and documentation/GitHub pull request are updated.

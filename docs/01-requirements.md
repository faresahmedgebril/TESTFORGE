# Requirements and Use Cases

## 1. Actors

- Project Manager (PM)
- QA Engineer (QA)
- Developer (DEV)
- Platform Administrator (ADMIN)

## 2. Functional requirements

| ID | Requirement | Priority | Primary actor |
|---|---|---|---|
| FR-001 | The system shall authenticate active users and provide logout. | Must | All |
| FR-002 | The system shall enforce role permissions on the server for every protected operation. | Must | ADMIN |
| FR-003 | A PM shall create, edit, archive, and view projects. | Must | PM |
| FR-004 | A PM shall add project members and assign project-scoped roles. | Must | PM |
| FR-005 | A PM or QA shall create, update, version, and review requirements. | Must | PM, QA |
| FR-006 | A user shall register design artifacts and link them to requirements. | Must | PM, QA, DEV |
| FR-007 | A QA user shall create test suites, test cases, preconditions, and ordered test steps. | Must | QA |
| FR-008 | A QA user shall create a test cycle and select test cases for execution. | Must | QA |
| FR-009 | A QA user shall record Pass, Fail, Blocked, or Not Run, plus actual result, environment, executor, and timestamps. | Must | QA |
| FR-010 | A QA user shall create a defect from a failed execution and retain the execution link. | Must | QA |
| FR-011 | A DEV user shall view assigned defects, record investigation, and update defect status. | Must | DEV |
| FR-012 | The system shall show requirement coverage, execution totals, pass/fail rates, and defect summaries. | Must | PM, QA |
| FR-013 | The system shall show traceability links and impacted downstream artifacts for a changed requirement. | Should | PM, QA, DEV |
| FR-014 | The system shall record audit events for important changes to requirements, executions, memberships, and defects. | Should | ADMIN, PM |
| FR-015 | A user shall search and filter projects, requirements, test cases, executions, and defects by supported fields. | Should | All |
| FR-016 | The system shall preserve execution history when a test case is edited for a later version. | Should | QA |

## 3. Non-functional requirements

| ID | Quality attribute | Requirement |
|---|---|---|
| NFR-001 | Security | Passwords must be stored as strong one-way password hashes; plaintext passwords must never be logged or stored. |
| NFR-002 | Authorization | Project membership and role must be checked in the backend for every project-scoped command/query. |
| NFR-003 | Data integrity | Foreign keys, unique constraints, transactions, and input validation must protect business data. |
| NFR-004 | Reliability | A failed transaction must not leave a partially created execution or defect link. |
| NFR-005 | Performance | Normal list/search operations must use pagination and indexed filter columns. |
| NFR-006 | Maintainability | Presentation, application, domain, persistence, and API responsibilities must remain separated. |
| NFR-007 | Usability | Forms must show field-level validation and preserve user input after recoverable errors. |
| NFR-008 | Auditability | Important business state changes must retain actor, action, entity, and timestamp. |
| NFR-009 | Compatibility | The approved JDK and JavaFX versions must be documented and consistent across all team machines. |
| NFR-010 | Testability | Business rules must be testable without launching the JavaFX desktop application. |

## 4. Core use cases

### UC-01 — Create project
1. PM signs in.
2. PM selects Create Project.
3. PM enters a unique project key, name, and description.
4. System validates required fields and key uniqueness.
5. System creates the project and records an audit event.
6. PM becomes the initial project manager/member.

Alternative: duplicate project key → reject creation and show a clear validation message.

### UC-02 — Create and trace a requirement
1. QA or PM opens a project.
2. User creates a uniquely keyed requirement with title, type, priority, version, and description.
3. User links one or more design artifacts.
4. System validates project consistency and stores the trace links.
5. Requirement appears in the coverage view.

### UC-03 — Design a test case
1. QA opens a test suite.
2. QA creates a test case with title, priority, preconditions, and version.
3. QA adds ordered steps containing action, test data, and expected result.
4. QA links the test case to one or more requirements.
5. System validates that all linked items belong to the same project.

### UC-04 — Execute a test case
1. QA opens a test cycle.
2. QA selects a test case and opens an execution record.
3. QA performs the steps in the target application.
4. QA records outcome, actual result, environment, and optional notes/evidence reference.
5. System stores the execution as an immutable historical record.
6. If the outcome is Fail, the UI offers Create Defect.

### UC-05 — Report and resolve a defect
1. QA creates a defect from a failed execution.
2. QA records a concise title, reproducible description, severity, and priority.
3. System links the defect to the execution.
4. Developer reviews the defect and updates investigation/fix status.
5. QA verifies the fix in a later execution.
6. Defect is closed only after the agreed verification rule is satisfied.

### UC-06 — Review quality
1. PM opens the project dashboard.
2. System displays requirement coverage, test execution totals, pass/fail/blocked/not-run counts, and defect distribution.
3. PM filters by test cycle or release/build.
4. Every metric can be traced to the underlying records.

## 5. Business rules

- BR-001: Not Run means no execution result has been observed; it must never be counted as Pass.
- BR-002: Actual Result is mandatory for Pass, Fail, and Blocked outcomes.
- BR-003: A defect created from a test failure must retain the source execution.
- BR-004: A user may access a project only when an active membership and sufficient role permissions exist, except for a platform administrator.
- BR-005: Requirement, design artifact, test case, execution, and defect links must not cross project boundaries.
- BR-006: Test execution records are historical evidence; editing a test case must not rewrite old executions.
- BR-007: Project keys, requirement keys, suite keys, case keys, and defect keys must be unique within their defined scope.
- BR-008: Dashboard metrics must state their numerator/denominator and filter context.
# 01 — Product Scope and Requirements

## 1. Product statement

TESTFORGE is a shared software quality management platform for QA Engineers, Developers and Project Managers. It organises the flow from requirement definition to test design, execution, defect resolution and quality reporting.

## 2. Users and permissions

| Role | Main responsibilities |
|---|---|
| QA Engineer | Create requirements-linked test suites/cases, execute tests, report defects, review coverage |
| Developer | View assigned defects, update defect status, add fix notes and participate in retesting |
| Project Manager | Manage projects/members, monitor progress, review quality metrics and reports |
| Admin | Manage users, global roles and system configuration |

Role checks must be performed by the API/service layer. Hiding a button in JavaFX is not authorization.

## 3. Functional requirements

| ID | Requirement | Acceptance evidence |
|---|---|---|
| FR-01 | Users can authenticate and end a session securely. | Valid login succeeds; invalid login fails with a generic message. |
| FR-02 | The system enforces role-based permissions. | Positive and negative permission tests for all roles. |
| FR-03 | Users with permission can create and manage projects and project members. | Project CRUD and membership tests. |
| FR-04 | Project requirements have unique IDs, descriptions, priority and measurable acceptance criteria. | Requirement validation and uniqueness tests. |
| FR-05 | QA users can create suites, test cases, preconditions, test data and ordered steps. | Test-case authoring and step-order tests. |
| FR-06 | Test cases can be linked to one or more requirements. | Traceability and coverage queries. |
| FR-07 | Users can create plans and execution runs and record Pass / Fail / Blocked results. | Execution workflow tests and correct run totals. |
| FR-08 | A failed result can create or link a defect. | Defect-to-result and defect-to-test-case traceability. |
| FR-09 | Defects capture reproduction steps, expected/actual results, environment, severity and priority. | Required-field and defect lifecycle tests. |
| FR-10 | Users can view project-level quality dashboards and reports according to their permissions. | Report reconciliation against stored records. |
| FR-11 | Important changes are recorded in an audit trail. | Actor/action/entity/timestamp audit tests. |

## 4. Non-functional requirements

- **NFR-01 Security:** passwords are hashed; database credentials remain server-side; API endpoints enforce authorization.
- **NFR-02 Data integrity:** foreign keys, uniqueness rules, constraints and transactions protect relational consistency.
- **NFR-03 Maintainability:** layered architecture, small classes, clear interfaces and documented dependency direction.
- **NFR-04 Testability:** business rules are testable without launching the JavaFX client or requiring a live database.
- **NFR-05 Performance:** large lists are paginated; high-use foreign keys and filter columns are indexed based on query plans.
- **NFR-06 Usability:** forms show clear validation messages and support keyboard navigation.
- **NFR-07 Traceability:** every approved requirement maps to test cases and recorded test evidence.

## 5. Core workflows

### Workflow A — Define and design tests
1. Project Manager creates a project and adds members.
2. QA Engineer records requirements and acceptance criteria.
3. QA Engineer creates a test suite and test cases.
4. Each test case is linked to one or more requirements.
5. Ordered steps, test data and expected results are saved.

### Workflow B — Execute and report
1. QA Engineer creates a test plan and execution run.
2. The run schedules selected test cases.
3. Tester records Pass, Fail or Blocked with actual result and notes.
4. A failed result can create a linked defect.
5. Developer updates the defect; QA retests and records evidence.
6. Project Manager reviews coverage, execution totals and open defects.

## 6. MVP boundaries

Included: projects, requirements, test design, test execution, defect lifecycle, role-based dashboards, RTM and test reports.

Not included in the first release: AI-generated tests, external CI integrations, mobile applications, multi-tenant SaaS billing, and automated browser testing of third-party applications. These can be future extensions.

## 7. Assumptions to validate

- The target is a Java desktop client with a Java API server, not a browser-only web application.
- All team members will use the same agreed database version and migration scripts.
- The six team members will be added to Jira before tickets are assigned to real accounts.
- Detailed documentation in the repository's ZIP archive still needs to be reviewed; this baseline is based on the repository README and the current Jira project brief.

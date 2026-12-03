# TestForge — Project Charter

## 1. Purpose

Build a Java-based test management application that gives QA Engineers, Developers, and Project Managers a shared, auditable view of software quality. The core academic goals are to demonstrate strong relational database design, practical data structures and algorithms, and disciplined software engineering using the V-Model.

## 2. Problem statement

Test work is often scattered across spreadsheets, messages, and disconnected defect lists. This makes it difficult to maintain requirement coverage, know which tests were actually executed, preserve actual results, connect failures to defects, and report release readiness. TestForge centralizes these activities and preserves their relationships.

## 3. Product outcome

A user can create a project, register requirements, connect design artifacts, create test cases and steps, plan a test cycle, execute tests, report defects from failures, and review coverage and defect metrics.

## 4. Stakeholders and users

| Persona | Main responsibilities | Main value |
|---|---|---|
| Project Manager | Projects, members, work assignment, release review | Progress and quality visibility |
| QA Engineer | Requirements review, test design, execution, defect reporting | Traceable and repeatable testing |
| Developer | Defect triage, investigation, fix status | Actionable defects with context |
| Platform Administrator | Accounts, roles, access, configuration | Controlled platform operation |

## 5. MVP scope

Included:
- Login/logout and project-scoped role authorization.
- Project, member, and requirement management.
- Design artifact register and trace links.
- Test suite, test case, and test step management.
- Test cycle planning and test execution.
- Defect creation, assignment, severity, priority, and status.
- Requirement coverage, execution summary, and defect dashboard.
- Audit events for important state changes.

Excluded from MVP:
- Running Selenium/Appium automation from inside TestForge.
- CI/CD provider integrations.
- Email/SMS notifications.
- Multi-tenant commercial billing.
- AI-generated test cases.
- Advanced attachment storage and external cloud integrations.

## 6. Success criteria

1. A complete path can be demonstrated: Requirement → Design Artifact → Test Case → Test Execution → Defect.
2. Every executed test has a recorded status and actual result; Not Run is never reported as Pass.
3. A failed execution can be linked to one or more defects.
4. Project-level role restrictions are enforced by the backend, not only by the UI.
5. Core business rules and custom data structures have automated unit tests.
6. Database constraints prevent duplicate project keys, duplicate test-case keys within a suite, and invalid foreign-key references.
7. The team can demonstrate requirement-to-test coverage and defect status from a dashboard.

## 7. Constraints and assumptions

- Java is the implementation language for the desktop client, API, services, persistence code, and automated tests.
- MySQL is the proposed relational database. The final version and existing schema must be agreed after reconciling the documentation archive.
- JavaFX is selected for the desktop user interface to avoid a separate JavaScript frontend.
- Spring Boot exposes a REST API so UI and business logic remain separate.
- The design is an initial baseline, not evidence that the product has already been implemented.
- The archive in the repository is an existing source of truth that must be reviewed before any destructive schema change.

## 8. Key risks

| Risk | Impact | Mitigation |
|---|---|---|
| Existing ERD/SQL conflicts with the proposed model | Rework and data loss | Reconcile both designs and create a migration plan before coding |
| Too many features in the first release | Late delivery | Freeze MVP and move automation/integrations to later releases |
| Weak role checks in the client only | Unauthorized actions | Enforce permission policies in every service use case |
| Data structures added only for marks | Artificial design | Use graph, hash index, and heap in real traceability/scheduling workflows |
| Tests written only at the end | Late defect discovery | Define verification cases during every V-Model design stage |
| Team modules do not integrate | Integration delay | Agree contracts and perform weekly integration builds |

## 9. Definition of Done

A feature is Done only when:
- Its requirement and acceptance criteria are approved.
- Its code follows the module boundaries and naming conventions.
- Unit and relevant integration tests pass.
- Authorization and validation are covered.
- The corresponding traceability links are maintained.
- No critical/high unresolved defect remains for the feature.
- Technical notes and the Jira ticket are updated.
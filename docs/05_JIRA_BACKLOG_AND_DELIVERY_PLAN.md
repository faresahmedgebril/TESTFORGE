# TestForge — Delivery Plan and Jira Backlog

**Planning basis:** V-Model; incremental delivery inside each approved phase.  
**Jira workspace inspection:** 2026-12-03. Visible Jira projects were DEMO CART (DC), cyberjocx (KAN), and an example project (SAM1). No Jira Software project named TestForge was visible. Do not place TestForge issues into another product's project.

## 1. Jira setup target

Create a dedicated Jira Software project:
- Name: TestForge
- Suggested key: TF
- Template: Scrum. A team-managed project is adequate for a small class team; company-managed is preferable only if workflows, permissions and board configuration will be centrally administered.
- Board: TestForge Scrum Board
- Components: Requirements, Architecture, Database, Backend, JavaFX, Testing, Security, Documentation.
- Labels: v-model, database, data-structures, backend, javafx, qa, security, documentation.

Suggested workflow:
Backlog → To Do → In Progress → Code Review → Ready for Test → Testing → Done

Defect workflow:
New → Triaged → Assigned → In Progress → Fixed → Ready for Retest → Verified → Closed
Alternate outcomes: Reopened, Rejected and Deferred.

## 2. Epic structure

| Epic | Outcome | V-Model side |
|---|---|---|
| TF-E01 Requirements and Scope | Approved scope, use cases, FR/NFR, acceptance criteria | Requirements / acceptance design |
| TF-E02 Architecture and Database | Java architecture, ERD, schema, migrations, security model | System and detailed design |
| TF-E03 Identity and Project Management | Authentication, roles, users, projects, membership | Implementation + integration/system tests |
| TF-E04 Requirements and Test Management | Requirements, suites, cases, steps, traceability | Implementation + unit/system tests |
| TF-E05 Test Execution and Defects | Runs, attempts, results, defect workflow, retest | Implementation + integration/system tests |
| TF-E06 Dashboards and Release Quality | Metrics, traceability view, release-readiness summary | System / acceptance validation |
| TF-E07 Verification, Security and Release | Automated tests, performance/security checks, docs, acceptance | All right-hand V-model levels |

## 3. Initial work items

Create each item under its matching epic once the dedicated Jira project is available.

### TF-E01 — Requirements and Scope
- Task: Confirm actors, role boundaries and MVP scope.
- Task: Review FR/NFR and assign stable requirement IDs.
- Task: Write primary use cases and acceptance criteria.
- Task: Review requirements for ambiguity, duplication and testability.
- Test task: Design acceptance scenarios from business requirements.

### TF-E02 — Architecture and Database
- Task: Create Maven multi-module Java project skeleton.
- Task: Review client-server architecture and module boundaries.
- Task: Produce domain class diagram and API contract.
- Task: Finalize ERD, keys, constraints and indexes.
- Task: Create Flyway V1 schema migration and seed reference roles.
- Task: Implement repositories and transaction boundaries.
- Task: Document selected data structures and algorithm complexity.
- Test task: Review schema constraints and migration from an empty database.

### TF-E03 — Identity and Project Management
- Story: User login and logout.
- Story: Administrator manages users and roles.
- Story: Manager creates projects and manages project members.
- Test task: Authentication, role matrix and project-isolation integration tests.

### TF-E04 — Requirements and Test Management
- Story: QA manages requirements.
- Story: QA creates test suites and test cases.
- Story: QA defines ordered steps and expected results.
- Story: QA maps test cases to one or more requirements.
- Test task: Requirement coverage and duplicate-link unit/integration tests.

### TF-E05 — Test Execution and Defects
- Story: QA creates test runs with build/environment metadata.
- Story: QA executes cases and records attempts.
- Story: QA reports defects from failed executions.
- Story: Developer works assigned defects and adds comments.
- Story: QA retests fixes without overwriting prior results.
- Test task: Execution lifecycle, defect transitions and transaction rollback tests.

### TF-E06 — Dashboards and Release Quality
- Story: Manager views execution status and pass/fail distribution.
- Story: Manager views defect distribution by severity/status/assignee.
- Story: Team reviews requirement traceability and uncovered requirements.
- Test task: Reconcile dashboard aggregates against database fixtures.

### TF-E07 — Verification, Security and Release
- Task: Add automated build and test checks to GitHub Actions.
- Task: Add test coverage reporting and agreed quality gates.
- Task: Perform authorization and input-validation review.
- Task: Run representative database and dashboard performance checks.
- Task: Complete regression testing and acceptance walkthrough.
- Task: Prepare installation, configuration, backup, restore and user documentation.
- Task: Record final V-Model traceability and release decision.

## 4. Delivery sequence

Do not start all modules in parallel. Respect design dependencies.

| Phase | Primary deliverable | Exit gate |
|---|---|---|
| 0. Requirements | Scope, FR/NFR, use cases, acceptance tests | Requirements baseline approved |
| 1. Design | Architecture, API contracts, ERD, data structures, test design | Design review passed |
| 2. Foundation | Maven build, database migrations, security skeleton, CI | Clean build and migration test |
| 3. Core management | Users, roles, projects, requirements, test assets | Unit + integration checks pass |
| 4. Execution | Runs, execution attempts, defects, retesting | End-to-end QA/dev workflow passes |
| 5. Quality visibility | Traceability and dashboards | Metrics reconcile with source records |
| 6. Verification and release | Regression, security, performance, acceptance, documentation | Acceptance and release gates passed |

## 5. Jira issue-writing standard

Every Story/Task should include purpose, scope, observable Given/When/Then acceptance criteria, design reference, test evidence, dependencies and labels. Do not close work because code was written; close it when acceptance criteria and mapped test evidence are satisfied.

## 6. Sprint planning

Use 1-week or 2-week iterations only after team capacity and member availability are known. Keep each sprint small enough to finish, review and test. Avoid assigning items before the team roster and Jira accounts are confirmed.

Suggested first iteration: requirements baseline, architecture review, ERD review, Java project skeleton and CI build. Do not pull full UI functionality into the first iteration.

## 7. Current Jira setup blocker

The connected Jira workspace does not expose a TestForge Jira Software project. The available Atlassian project-creation operation creates an Atlas Project, not a Jira Software project. Available Jira write operations can create issues inside an existing Jira project, but using KAN or DC would mix TestForge work with unrelated work. Therefore this backlog is prepared but not imported. Create Jira Software project key TF first; then create the epics, child issues, Scrum board, components and issue links.

# Team and Delivery Plan

## 1. Suggested five-person responsibility split

| Role | Primary ownership | Shared responsibilities |
|---|---|---|
| 1. Product/BA & Project Coordinator | Scope, requirements, acceptance criteria, V-Model, Jira hygiene | Reviews each milestone and signs off requirement baseline |
| 2. Database Engineer | ERD, normalization, SQL schema, indexes, JDBC repository design | Reviews transactions and data-integrity tests |
| 3. Data Structures & Domain Engineer | Domain model, custom HashTable, Graph, Heap, Stack/List | Unit tests and algorithm documentation |
| 4. Backend Engineer | Spring Boot API, application services, authorization, error handling | API/integration tests and integration builds |
| 5. Desktop UI & QA Coordinator | JavaFX screens, client integration, test execution workflows | TestFX/manual UI checks and acceptance evidence |

This is ownership, not a silo. Every contributor reviews pull requests and helps verify the end-to-end flow. The QA role must challenge the implementation independently, including the work owned by the UI/QA coordinator.

## 2. Delivery phases and gates

### Phase 0 — Requirements and design baseline
Deliverables:
- Product charter and scope.
- Approved functional/non-functional requirements.
- Use cases and acceptance criteria.
- Reconciled ERD and SQL baseline.
- Architecture and module contracts.
- V-Model verification map.

Gate: no implementation begins until the team agrees on the schema and module/API contracts.

### Phase 1 — Foundations
Deliverables:
- Maven parent and module skeleton.
- Database schema and migration baseline.
- Domain entities/enums.
- Custom data-structure implementations and unit tests.
- Authentication and project membership foundation.

Gate: clean build, database migration works on an empty dev database, and core data structures pass tests.

### Phase 2 — Test management
Deliverables:
- Requirement register and trace links.
- Design artifact register.
- Test suite/case/step editor.
- Test cycle planner.
- Execution recording.

Gate: QA can execute a test and preserve actual result and test-case version.

### Phase 3 — Defect workflow and reporting
Deliverables:
- Defect creation from failed execution.
- Developer assignment/status workflow.
- Traceability and impact analysis.
- Project dashboard and audit view.

Gate: full requirement-to-defect demonstration and dashboard reconciliation.

### Phase 4 — Verification and release
Deliverables:
- Full V-Model test execution.
- Security/authorization review.
- Performance and usability checks.
- Defect triage and release decision.
- Setup guide and final demonstration.

Gate: release exit criteria in docs/05-v-model-and-test-strategy.md are met.

## 3. Team working agreements

- One Jira issue per independently reviewable deliverable.
- Every issue has purpose, scope, acceptance criteria, and dependencies.
- Branch naming: feature/TF-KEY-short-name or fix/TF-KEY-short-name.
- Commit naming: [TF-KEY] concise action.
- Pull requests require at least one reviewer and passing tests.
- Do not commit database credentials, API tokens, or real user data.
- Merge only after the branch builds and the issue's acceptance criteria are checked.
- Keep main buildable; use short-lived feature branches.
- Integrate modules weekly rather than waiting until the end.

## 4. Suggested milestone order

1. Confirm old ERD/SQL and approve target schema.
2. Agree module contracts and create the Maven skeleton.
3. Implement schema + repositories + domain contracts.
4. Implement data structures and algorithm tests.
5. Implement requirements and traceability.
6. Implement test case design and execution.
7. Implement defect workflow.
8. Complete dashboard and acceptance evidence.
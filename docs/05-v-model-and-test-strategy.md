# V-Model and Test Strategy

## 1. Process rule

TestForge follows the V-Model. Verification planning starts while each development artifact is being defined, not after implementation finishes. Every approved requirement must have an acceptance criterion and an identified verification method.

## 2. V-Model mapping

| Left side — definition | Matching right side — verification | Evidence |
|---|---|---|
| Business/user requirements | Acceptance testing | Approved user scenarios and UAT results |
| System requirements | System testing | End-to-end functional and non-functional test results |
| High-level architecture | Integration testing | API/service/database/client integration results |
| Detailed component/class design | Unit testing | JUnit tests for domain rules, algorithms, and services |
| Implementation | Code review, static checks, build | Review record, compilation, and automated test report |

The coding phase sits at the bottom of the V. The verification levels move upward on the right and trace back to the matching specification level.

## 3. Test levels

### Unit testing
- Domain invariants and state transitions.
- Requirement and defect validation rules.
- Custom hash table, graph, heap, stack, and linked-list behavior.
- Application service policy decisions using mocks/fakes where appropriate.

### Integration testing
- JDBC repositories against a disposable MySQL instance.
- Foreign-key, unique-key, rollback, and transaction behavior.
- Multi-repository workflows such as create execution + audit event.
- Testcontainers may provide reproducible database test instances.

### API testing
- Authentication, authorization, request validation, response codes, pagination, and error mapping.
- Verify that users cannot read or modify projects where they lack membership.
- Verify that a failed execution cannot create an invalid defect link.

### Desktop UI testing
- JavaFX navigation, form validation, role-specific controls, and API error handling.
- TestFX or a documented manual UI checklist may be used.
- UI hiding is not accepted as proof of authorization; verify the API independently.

### System and acceptance testing
- Complete PM, QA, and Developer workflows.
- Requirement traceability and impact analysis.
- Dashboard values compared with source records.
- UAT against the agreed acceptance criteria.

## 4. Functional test scenarios

| ID | Scenario | Expected result |
|---|---|---|
| SYS-001 | PM creates project with a unique key | Project and initial membership are committed together |
| SYS-002 | Duplicate project key is submitted | Request is rejected; no duplicate row is created |
| SYS-003 | QA links a test case to a requirement in another project | Request is rejected |
| SYS-004 | QA records a Fail execution | Actual result is mandatory and execution is stored as Fail |
| SYS-005 | QA reports a defect from a failed execution | Defect and execution link are committed atomically |
| SYS-006 | Developer attempts to edit a project membership without permission | API returns 403; no data changes |
| SYS-007 | PM reviews dashboard after mixed outcomes | Counts match source executions for the selected cycle |
| SYS-008 | Requirement is changed | Impact analysis identifies downstream artifacts without rewriting old executions |
| SYS-009 | Test case is updated after an earlier execution | Historical execution retains its tested version and actual result |
| SYS-010 | Database operation fails midway through a multi-row workflow | Transaction rolls back all related writes |

## 5. Non-functional verification

- Security: password handling, authorization boundaries, SQL parameter binding, log redaction.
- Performance: pagination and indexed queries under representative data volume.
- Reliability: rollback tests and repeatable startup/shutdown.
- Usability: clear form errors, confirmation of destructive actions, accessible labels.
- Maintainability: module dependency checks and review of controller/service/persistence boundaries.

## 6. Defect severity and priority

Severity describes impact; priority describes urgency. They are separate fields. Suggested severity levels: Critical, High, Medium, Low. Suggested priorities: Critical, High, Medium, Low. The team must approve examples and definitions before execution.

## 7. Exit criteria

A release candidate is eligible for acceptance when:
- All Must requirements have passed their mapped acceptance tests or have an approved waiver.
- No open Critical or High defect remains.
- All integration tests pass against the agreed database schema.
- Role/permission tests pass at API level.
- Dashboard totals reconcile with execution and defect records.
- The requirements traceability matrix contains evidence links for all Must requirements.
- The build and test report are reproducible by another team member.

## 8. Test data policy

Use synthetic users and project data. Never place real passwords, personal customer data, or production credentials in test fixtures or screenshots.
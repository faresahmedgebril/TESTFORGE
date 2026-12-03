# TestForge — V-Model and Test Strategy

**Process:** V-Model (verification on the left, corresponding validation on the right).  
**Rule:** test design begins while the matching requirement/design artifact is being written. Testing is not postponed until coding is complete.

## 1. V-Model mapping

    VERIFICATION                                  VALIDATION
    Business needs / project scope  -----------> Acceptance testing
    Software requirements (FR/NFR)  -----------> System testing
    System / architecture design    -----------> Integration testing
    Detailed module design          -----------> Unit testing
                         IMPLEMENTATION
                              |
                         CODE REVIEW

| Development artifact | Verification activity | Corresponding test level | Evidence |
|---|---|---|---|
| Business needs / scope | Stakeholder review and scope approval | Acceptance testing | Approved acceptance scenarios |
| Software requirements (FR/NFR) | Review ambiguity, consistency and testability | System testing | Requirement-to-system-test traceability |
| System / architecture design | Architecture, interface and data-flow review | Integration testing | API, repository and database integration tests |
| Detailed module design | Class/interface review and algorithm walkthrough | Unit testing | JUnit tests for services, validators, comparators and algorithms |
| Implementation | Static checks, peer review, build checks | Unit tests execute first | Pull request and CI results |

## 2. Test levels

### Unit testing
Target domain rules and application services in isolation:
- role policy helpers;
- requirement and defect key validation;
- test-step ordering;
- run creation and attempt numbering;
- defect priority comparator;
- coverage calculations;
- state-transition rules.

Use JUnit 5 and Mockito. Tests should be deterministic and fast. Do not mock every object; test pure domain logic directly.

### Integration testing
Verify component boundaries:
- controller to service;
- service to repository;
- JPA mapping and transaction rollback;
- foreign keys and unique constraints;
- authentication and role authorization;
- requirement/test-case link persistence;
- test-run/execution/defect relationships.

Prefer a real MySQL-compatible test database through Testcontainers where available. If H2 is used for quick local tests, maintain a separate MySQL integration suite because H2 is not proof of MySQL behaviour.

### System testing
Verify end-to-end features against approved requirements:
- login and role-specific navigation;
- project membership and isolation;
- requirement and test-case lifecycle;
- test-run creation and execution;
- defect creation, assignment, comments, resolution and retest;
- dashboard accuracy and empty states;
- pagination, validation and error handling.

### Acceptance testing
Use stakeholder-readable scenarios and acceptance criteria in 01_PRODUCT_REQUIREMENTS.md. Demonstrate the complete workflow with synthetic data. The manager must be able to trace a requirement through a test case and execution to any linked defect.

## 3. Additional test types

| Type | Target | Minimum evidence |
|---|---|---|
| Functional | All FRs | Passed test cases linked to requirement IDs |
| Security | Auth, authorization, input handling, uploads | Negative role tests, invalid-input tests, dependency review |
| Database | Schema, constraints, indexes, migrations | Clean install, upgrade, rollback/recovery rehearsal |
| Usability | JavaFX workflows | Task walkthrough and recorded issues |
| Performance | List/search/dashboard/run preparation | Timings with dataset size, environment and query plan |
| Compatibility | Supported JDK and desktop OS | Build and smoke test for each declared environment |
| Regression | Existing features | Automated regression suite per pull request/release |

## 4. Traceability matrix template

| Requirement ID | Design reference | Test case ID | Test level | Latest result | Defect link |
|---|---|---|---|---|---|
| FR-001 | Authentication design | TC-AUTH-001 | System / Integration | Pending | — |
| FR-002 | Authorization matrix | TC-SEC-001 | Integration / System | Pending | — |
| FR-007 | Requirement-test mapping | TC-TRACE-001 | Unit / Integration | Pending | — |
| FR-009 | Execution state model | TC-RUN-001 | Unit / System | Pending | — |
| FR-010 | Defect workflow | TC-DEF-001 | Integration / System | Pending | — |
| NFR-003 | Query/index design | TC-PERF-001 | Performance | Pending | — |

Use stable names: TC-AREA-NNN for test cases and REQ-AREA-NNN for detailed requirements if Jira IDs are not canonical identifiers.

## 5. Defect lifecycle

Proposed lifecycle:

New → Triaged → Assigned → In Progress → Fixed → Ready for Retest → Verified → Closed

Alternate outcomes: Rejected, Duplicate, Deferred and Reopened.

Rules:
- A developer may mark an item Fixed; QA verification is still required.
- QA creates a new execution attempt to verify a fix.
- A failed retest reopens the defect and preserves all previous attempts.
- A manager may defer a defect only with a reason and recorded risk acceptance.
- Closing a defect never deletes its execution evidence.

## 6. Entry and exit criteria

| Level | Entry criteria | Exit criteria |
|---|---|---|
| Unit | Module design reviewed; code compiles | Planned unit tests pass; no unresolved critical unit defect |
| Integration | Unit tests pass; interface contracts agreed | Cross-component tests pass; transaction and persistence checks pass |
| System | Integrated build deployed to test environment | FR/NFR system tests executed; critical/high defects resolved or formally accepted |
| Acceptance | Release candidate and scenarios approved | Stakeholder scenarios pass; traceability reviewed; release decision recorded |

## 7. Test case standard

Each test case should contain ID, title, linked requirements, module, type, priority, preconditions, test data, ordered steps, expected results, environment/build, actual result, status, executor, timestamps, evidence, linked defects and retest history.

Expected and actual results must be separate. A Failed test must explain the observed deviation and should normally link to a defect.

## 8. Quality gates

- Gate 1 — Requirements baseline: requirements are unambiguous, measurable and approved.
- Gate 2 — Design baseline: architecture, ERD, interfaces and data-structure choices reviewed.
- Gate 3 — Implementation complete: code review passed, build succeeds, unit tests pass.
- Gate 4 — Integration/System complete: mapped tests executed; no unresolved critical defects.
- Gate 5 — Acceptance/release: traceability complete, release risks documented, stakeholder acceptance recorded.

Coverage percentages are indicators, not proof of quality. Report requirement coverage, test execution coverage, pass rate, defect severity and unresolved risk separately.

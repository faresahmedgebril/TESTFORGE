# 05 — V-Model Verification and Validation Strategy

## 1. Development and test correspondence

| V-Model left side | Work product | Matching test level | Evidence |
|---|---|---|---|
| User/business requirements | Product requirements and use cases | Acceptance testing | Acceptance scenarios and sign-off checklist |
| System requirements | Functional/non-functional requirements | System testing | End-to-end test results |
| High-level architecture | Module, API and database architecture | Integration testing | API + database + module integration results |
| Detailed design | Classes, interfaces, algorithms and SQL contracts | Unit testing | JUnit results and code coverage |
| Coding | Java modules and SQL migrations | Build/static checks | Maven build, CI logs and review |

## 2. Test levels

### Unit testing
Validate isolated domain rules, service methods and every custom data structure. Use JUnit; mock external repositories when testing pure business logic.

### Integration testing
Validate controller/service/repository interactions, JDBC mappings, MariaDB constraints, transaction rollback and Flyway migrations against an isolated MariaDB database.

### System testing
Validate complete user workflows: login, project setup, requirements, test design, execution, defect tracking and reports. Verify role-based behavior and negative scenarios.

### Acceptance testing
Run scenarios derived directly from user requirements with the expected project roles. Confirm the system meets the agreed user workflow and quality gates.

## 3. Requirement-to-test mapping

| Requirement | Verification at design/implementation | Final test level |
|---|---|---|
| FR-01 Authentication | Password encoder and session service unit tests; auth integration tests | System + acceptance |
| FR-02 Role permissions | Permission service unit tests and protected endpoint integration tests | System + acceptance |
| FR-03 Projects | Project service/repository tests | System + acceptance |
| FR-04 Requirements | Validation and repository tests | System + acceptance |
| FR-05 Test design | Linked-list and test-case service unit tests | System |
| FR-06 Traceability | Junction repository and coverage query tests | Integration + system |
| FR-07 Execution | Queue/priority scheduler and transaction tests | Integration + system |
| FR-08 Defects | Defect service and result-link integration tests | System |
| FR-09 Defect fields | Validation and persistence tests | System + acceptance |
| FR-10 Reports | Query and report aggregation tests | System + acceptance |
| FR-11 Audit | Audit service/repository transaction tests | Integration + system |

The detailed RTM must contain the actual Test Case IDs and execution evidence before the final demo.

## 4. Entry and exit criteria

| Level | Entry criteria | Exit criteria |
|---|---|---|
| Unit | Approved detailed design; code compiles | Relevant unit tests pass; no unexplained failures |
| Integration | Unit-tested modules; stable interfaces | Cross-module and DB contracts pass; rollback/data-integrity tests pass |
| System | Integrated build; test environment and data ready | Critical workflows pass; no unresolved blocker defects |
| Acceptance | Requirements baseline and acceptance tests approved | Stakeholders accept the workflows or record explicit exceptions |

## 5. Defect severity and release gate

- Critical: blocks a core workflow, compromises access control, or risks data corruption.
- High: major feature unusable with no reasonable workaround.
- Medium: feature partially works or workaround exists.
- Low: cosmetic or minor usability issue.

Release candidate gate:
- All critical and high-severity acceptance scenarios pass.
- No open Critical defects.
- Any open High defect has an explicit owner and documented acceptance decision.
- Requirement traceability is complete for all in-scope requirements.
- Build and automated tests are green.
- Known limitations and residual risks are documented.

## 6. Test evidence fields

Every executed test must record:
- Test Case ID and Requirement ID(s).
- Build/version and environment.
- Tester and execution timestamp.
- Test data reference.
- Expected result and actual result.
- Pass / Fail / Blocked status.
- Linked defect ID and retest evidence when failed.

## 7. Test summary

The final report must include total test cases, executed, passed, failed, blocked, not run, requirement coverage, open defects by severity, retest status, risks and release recommendation.

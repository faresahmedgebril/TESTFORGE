# 05 — V-Model Verification and Validation Strategy

## Development / test correspondence
| Development side | Work product | Matching test level | Evidence |
|---|---|---|---|
| User requirements | Product requirements and use cases | Acceptance testing | Acceptance scenarios |
| System requirements | Functional and non-functional requirements | System testing | End-to-end workflow results |
| High-level design | JavaFX layers, DAO contracts and SQLite schema | Integration testing | SQLite JDBC persistence test |
| Detailed design | Classes, methods, workflow rules and SQL statements | Unit testing | JUnit test results |
| Coding | Java source and SQLite schema | Build/static checks | Maven CI and code review |

## Test levels
- **Unit:** custom data structures, password hashing and defect-workflow rules with JUnit 5.
- **Persistence integration:** DAO/JDBC mapping, constraints, transactions and reporting views against a disposable SQLite file created in a temporary test directory.
- **System:** complete JavaFX workflows across project roles. This requires a manual desktop pass; CI does not launch the JavaFX application.
- **Acceptance:** scenarios derived from the agreed requirements and demonstrated to the project team. No completed target-machine acceptance record is included in this repository.

## Current automated test inventory
The repository contains unit tests for the five custom data structures, password hashing and defect state transitions, plus `SqlitePersistenceIntegrationTest` for the persistence workflow. The integration test creates linked user/project/requirement/test-case/run/defect records, verifies report totals and checks SQLite foreign-key integrity.

The current automated suite does not constitute full JavaFX UI acceptance coverage. In particular, add focused tests for login behavior and service-level authorization rules.

## Requirement-to-test mapping
| Requirement | Existing evidence | Remaining verification |
|---|---|---|
| FR-01/02 Authentication | PBKDF2 hash/verify unit tests; first-admin persistence is exercised through the DAO integration test | Login success/failure and account-state UI scenarios |
| FR-03/04 User/project permissions | Role checks and membership rules are implemented in the service layer | Dedicated role-matrix tests for allowed and denied actions |
| FR-05 Requirements | Requirement insert and project linkage are exercised in persistence integration | UI validation and duplicate-key scenarios |
| FR-06 Test design | Test-case and first-step persistence are exercised in persistence integration | Multi-step editor, ordering and UI scenarios |
| FR-07 Traceability | Requirement-to-case linkage and same-project checks are represented in persistence/service logic | Cross-project negative acceptance scenarios |
| FR-08/09 Execution | Run creation, case scheduling, failed result and report totals are exercised in persistence integration | Full PASS / FAIL / BLOCKED desktop scenarios |
| FR-10 Defects | Failed run-case to defect linkage is exercised in persistence integration | Defect form validation and negative UI scenarios |
| FR-11 Defect lifecycle | Allowed and rejected state transitions have JUnit tests; comments persistence is exercised in integration | Comment-history UI and full status workflow acceptance |
| FR-12 Reports | Summary counts and pass rate are asserted in persistence integration | Manual reconciliation on the desktop dashboard/report tabs |
| FR-13 Audit | Audit insert is exercised in persistence integration | Broader audit-event coverage |

## Entry / exit criteria
- **Unit:** related code compiles; exit when the corresponding JUnit tests pass.
- **Integration:** unit-tested code and an isolated SQLite file are ready; exit when JDBC, foreign-key, transaction and report checks pass.
- **System:** integrated desktop build and test data are ready; exit when core workflows pass and no blocker defect remains.
- **Acceptance:** requirements and scenarios are approved; exit when the team accepts the workflows or records explicit exceptions.

## Release gate
- Maven `clean verify` is green on JDK 21.
- SQLite persistence integration passes.
- Critical and high-severity acceptance scenarios pass on the target machine.
- No open Critical defect.
- Requirement traceability is complete for in-scope requirements.
- Known limitations and residual risks are documented.
- Manual JavaFX launch and end-to-end acceptance have been recorded.

## Evidence fields
Every test execution should record Test Case ID, Requirement ID(s), build/environment, tester, timestamp, test data, expected and actual result, status, linked defect and retest evidence.

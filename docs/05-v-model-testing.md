# 05 — V-Model Verification and Validation Strategy

## Development / test correspondence
| Development side | Work product | Matching test level | Evidence |
|---|---|---|---|
| User requirements | Product requirements and use cases | Acceptance testing | Acceptance scenarios |
| System requirements | Functional and non-functional requirements | System testing | End-to-end test results |
| High-level design | JavaFX layers, DAO contracts and database ERD | Integration testing | JDBC and workflow integration results |
| Detailed design | Classes, methods, workflow rules and SQL statements | Unit testing | JUnit test results |
| Coding | Java source and SQL schema | Build/static checks | Maven CI and code review |

## Test levels
- **Unit:** custom data structures, password hashing and pure workflow rules with JUnit.
- **DAO integration:** JDBC mapping, constraints, transactions and reporting views against a disposable MySQL 8 database.
- **System:** complete JavaFX-to-MySQL workflows across project roles.
- **Acceptance:** scenarios derived from the agreed requirements and demonstrated to the project team.

## Requirement-to-test mapping
| Requirement | Unit / integration evidence | Final test level |
|---|---|---|
| FR-01/02 Authentication | AuthService, PBKDF2 verification and bootstrap persistence | System + acceptance |
| FR-03/04 User/project permissions | DAO and service authorization tests | System + acceptance |
| FR-05 Requirements | Validation, unique keys and repository persistence | System |
| FR-06 Test design | Step data, suite and test-case persistence | System |
| FR-07 Traceability | Same-project FK/link checks | Integration + system |
| FR-08/09 Execution | Scheduling, duplicate prevention, result and run-status rules | Integration + system |
| FR-10 Defects | Failed run-case link and project boundary | System |
| FR-11 Defect lifecycle | State-transition unit tests and comments persistence | System |
| FR-12 Reports | View/query reconciliation against stored records | Integration + acceptance |
| FR-13 Audit | Audit insert and transaction behavior | Integration + system |

## Entry / exit criteria
- Unit: code compiles and detailed design is agreed; exit when related unit tests pass.
- Integration: unit-tested code and disposable MySQL database are ready; exit when JDBC, FK, transaction and report checks pass.
- System: integrated build and test data are ready; exit when core workflows pass and no blocker defect remains.
- Acceptance: requirements and scenarios are approved; exit when the team accepts the workflows or records explicit exceptions.

## Release gate
- Maven build and unit suite are green.
- Critical and high-severity acceptance scenarios pass.
- No open Critical defect.
- Requirement traceability is complete for in-scope requirements.
- Known limitations and residual risks are documented.
- Live MySQL integration and the end-to-end acceptance path have been executed.

## Evidence fields
Every test execution should record Test Case ID, Requirement ID(s), build/environment, tester, timestamp, test data, expected and actual result, status, linked defect and retest evidence.
